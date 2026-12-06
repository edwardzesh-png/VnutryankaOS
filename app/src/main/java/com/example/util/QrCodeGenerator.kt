package com.example.util

import java.nio.charset.StandardCharsets

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code matrix generator (Byte mode, ECC Level L, Versions 1..14)
 * so cross-platform theme presets render as genuinely scannable QR codes with zero external deps.
 */
object QrCodeGenerator {

    data class QrMatrix(
        val size: Int,
        val modules: List<Boolean>
    ) {
        fun isDark(row: Int, col: Int): Boolean = modules[row * size + col]
    }

    private data class VersionSpec(
        val version: Int,
        val totalCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val numBlocksGroup1: Int,
        val dataCodewordsGroup1: Int,
        val numBlocksGroup2: Int = 0,
        val dataCodewordsGroup2: Int = 0,
        val alignmentCenters: IntArray
    ) {
        val totalDataCodewords: Int
            get() = numBlocksGroup1 * dataCodewordsGroup1 + numBlocksGroup2 * dataCodewordsGroup2
        val maxByteCapacity: Int
            get() {
                val charCountBits = if (version <= 9) 8 else 16
                return ((totalDataCodewords * 8) - 4 - charCountBits) / 8
            }
    }

    // Standard QR Error Correction Level L table (Versions 1..14)
    private val VERSION_SPECS = listOf(
        VersionSpec(1, 26, 7, 1, 19, alignmentCenters = intArrayOf()),
        VersionSpec(2, 44, 10, 1, 34, alignmentCenters = intArrayOf(6, 18)),
        VersionSpec(3, 70, 15, 1, 55, alignmentCenters = intArrayOf(6, 22)),
        VersionSpec(4, 100, 20, 1, 80, alignmentCenters = intArrayOf(6, 26)),
        VersionSpec(5, 134, 26, 1, 108, alignmentCenters = intArrayOf(6, 30)),
        VersionSpec(6, 172, 18, 2, 68, alignmentCenters = intArrayOf(6, 34)),
        VersionSpec(7, 196, 20, 2, 78, alignmentCenters = intArrayOf(6, 22, 38)),
        VersionSpec(8, 242, 24, 2, 97, alignmentCenters = intArrayOf(6, 24, 42)),
        VersionSpec(9, 292, 30, 2, 116, alignmentCenters = intArrayOf(6, 26, 46)),
        VersionSpec(10, 346, 18, 2, 68, 2, 69, alignmentCenters = intArrayOf(6, 28, 50)),
        VersionSpec(11, 404, 20, 4, 81, alignmentCenters = intArrayOf(6, 30, 54)),
        VersionSpec(12, 466, 24, 2, 92, 2, 93, alignmentCenters = intArrayOf(6, 32, 58)),
        VersionSpec(13, 532, 26, 4, 107, alignmentCenters = intArrayOf(6, 34, 62)),
        VersionSpec(14, 581, 30, 3, 115, 1, 116, alignmentCenters = intArrayOf(6, 26, 46, 66)),
        VersionSpec(15, 655, 22, 5, 87, 1, 88, alignmentCenters = intArrayOf(6, 26, 48, 70)),
        VersionSpec(16, 733, 24, 5, 98, 1, 99, alignmentCenters = intArrayOf(6, 26, 50, 74)),
        VersionSpec(17, 815, 28, 1, 107, 5, 108, alignmentCenters = intArrayOf(6, 30, 54, 78)),
        VersionSpec(18, 901, 30, 5, 120, 1, 121, alignmentCenters = intArrayOf(6, 30, 56, 82)),
        VersionSpec(19, 991, 28, 3, 113, 4, 114, alignmentCenters = intArrayOf(6, 30, 58, 86)),
        VersionSpec(20, 1085, 28, 3, 107, 5, 108, alignmentCenters = intArrayOf(6, 34, 62, 90))
    )

    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_EXP[i + 255] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
    }

    fun encode(text: String): QrMatrix {
        val rawBytes = text.toByteArray(StandardCharsets.UTF_8)
        val spec = VERSION_SPECS.firstOrNull { rawBytes.size <= it.maxByteCapacity }
            ?: VERSION_SPECS.last()
        val payload = if (rawBytes.size > spec.maxByteCapacity) {
            rawBytes.copyOf(spec.maxByteCapacity)
        } else {
            rawBytes
        }

        val bitStream = buildDataCodewords(payload, spec)
        val finalBits = interleaveBlocks(bitStream, spec)

        val size = spec.version * 4 + 17
        val modules = BooleanArray(size * size)
        val isFunction = BooleanArray(size * size)

        drawFunctionPatterns(spec, size, modules, isFunction)
        placeCodewords(finalBits, size, modules, isFunction)

        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestModules = modules
        for (mask in 0 until 8) {
            val candidate = modules.clone()
            applyMask(mask, size, candidate, isFunction)
            drawFormatBits(mask, size, candidate, isFunction)
            val penalty = computePenalty(size, candidate)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestModules = candidate
            }
        }
        if (bestMask == 0 && bestPenalty == Int.MAX_VALUE) {
            drawFormatBits(0, size, bestModules, isFunction)
        }
        return QrMatrix(size = size, modules = bestModules.toList())
    }

    private fun buildDataCodewords(payload: ByteArray, spec: VersionSpec): IntArray {
        val totalBits = spec.totalDataCodewords * 8
        val bits = ArrayList<Int>(totalBits)

        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Byte mode = 0100
        appendBits(0b0100, 4)
        appendBits(payload.size, if (spec.version <= 9) 8 else 16)
        payload.forEach { b -> appendBits(b.toInt() and 0xFF, 8) }

        val terminatorLen = minOf(4, totalBits - bits.size)
        repeat(terminatorLen) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        var padToggle = true
        while (bits.size < totalBits) {
            appendBits(if (padToggle) 0xEC else 0x11, 8)
            padToggle = !padToggle
        }

        val codewords = IntArray(spec.totalDataCodewords)
        for (i in codewords.indices) {
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or bits[i * 8 + b]
            }
            codewords[i] = v
        }
        return codewords
    }

    private fun interleaveBlocks(data: IntArray, spec: VersionSpec): List<Int> {
        val ecLen = spec.ecCodewordsPerBlock
        val divisor = rsGeneratorPoly(ecLen)

        val dataBlocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var offset = 0

        repeat(spec.numBlocksGroup1) {
            val block = data.copyOfRange(offset, offset + spec.dataCodewordsGroup1)
            offset += spec.dataCodewordsGroup1
            dataBlocks.add(block)
            ecBlocks.add(rsComputeRemainder(block, divisor))
        }
        repeat(spec.numBlocksGroup2) {
            val block = data.copyOfRange(offset, offset + spec.dataCodewordsGroup2)
            offset += spec.dataCodewordsGroup2
            dataBlocks.add(block)
            ecBlocks.add(rsComputeRemainder(block, divisor))
        }

        val resultBytes = ArrayList<Int>(spec.totalCodewords)
        val maxDataLen = maxOf(spec.dataCodewordsGroup1, spec.dataCodewordsGroup2)
        for (i in 0 until maxDataLen) {
            for (block in dataBlocks) {
                if (i < block.size) resultBytes.add(block[i])
            }
        }
        for (i in 0 until ecLen) {
            for (block in ecBlocks) {
                resultBytes.add(block[i])
            }
        }

        val bits = ArrayList<Int>(resultBytes.size * 8 + 7)
        for (byteVal in resultBytes) {
            for (b in 7 downTo 0) {
                bits.add((byteVal ushr b) and 1)
            }
        }
        return bits
    }

    private fun rsMultiply(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var result = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(result.size + 1)
            val root = GF_EXP[i]
            for (j in result.indices) {
                next[j] = next[j] xor result[j]
                next[j + 1] = next[j + 1] xor rsMultiply(result[j], root)
            }
            result = next
        }
        return result
    }

    private fun rsComputeRemainder(data: IntArray, divisor: IntArray): IntArray {
        val ecLen = divisor.size - 1
        val rem = IntArray(ecLen)
        for (b in data) {
            val factor = b xor rem[0]
            System.arraycopy(rem, 1, rem, 0, ecLen - 1)
            rem[ecLen - 1] = 0
            for (i in 0 until ecLen) {
                rem[i] = rem[i] xor rsMultiply(divisor[i + 1], factor)
            }
        }
        return rem
    }

    private fun setFunc(
        row: Int,
        col: Int,
        dark: Boolean,
        size: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        if (row in 0 until size && col in 0 until size) {
            val idx = row * size + col
            modules[idx] = dark
            isFunction[idx] = true
        }
    }

    private fun drawFunctionPatterns(
        spec: VersionSpec,
        size: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        // Timing patterns
        for (i in 0 until size) {
            setFunc(6, i, i % 2 == 0, size, modules, isFunction)
            setFunc(i, 6, i % 2 == 0, size, modules, isFunction)
        }

        // Finder patterns + separators
        drawFinderPattern(3, 3, size, modules, isFunction)
        drawFinderPattern(3, size - 4, size, modules, isFunction)
        drawFinderPattern(size - 4, 3, size, modules, isFunction)

        // Alignment patterns
        val centers = spec.alignmentCenters
        for (r in centers) {
            for (c in centers) {
                val isCornerFinder = (r == 6 && c == 6) ||
                    (r == 6 && c == centers.last()) ||
                    (r == centers.last() && c == 6)
                if (!isCornerFinder) {
                    for (dy in -2..2) {
                        for (dx in -2..2) {
                            val dark = maxOf(kotlin.math.abs(dy), kotlin.math.abs(dx)) != 1
                            setFunc(r + dy, c + dx, dark, size, modules, isFunction)
                        }
                    }
                }
            }
        }

        // Format info placeholders + Dark module
        for (i in 0..8) {
            if (i != 6) {
                setFunc(8, i, false, size, modules, isFunction)
                setFunc(i, 8, false, size, modules, isFunction)
            }
        }
        for (i in 0 until 8) {
            setFunc(8, size - 1 - i, false, size, modules, isFunction)
            setFunc(size - 1 - i, 8, false, size, modules, isFunction)
        }
        setFunc(size - 8, 8, true, size, modules, isFunction)

        // Version info blocks (version >= 7)
        if (spec.version >= 7) {
            var rem = spec.version
            repeat(12) {
                rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25)
            }
            val bits = (spec.version shl 12) or rem
            for (i in 0 until 18) {
                val dark = ((bits ushr i) and 1) != 0
                val a = size - 11 + (i % 3)
                val b = i / 3
                setFunc(a, b, dark, size, modules, isFunction)
                setFunc(b, a, dark, size, modules, isFunction)
            }
        }
    }

    private fun drawFinderPattern(
        centerR: Int,
        centerC: Int,
        size: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        for (dy in -4..4) {
            for (dx in -4..4) {
                val dist = maxOf(kotlin.math.abs(dy), kotlin.math.abs(dx))
                val r = centerR + dy
                val c = centerC + dx
                if (r in 0 until size && c in 0 until size) {
                    setFunc(r, c, dist != 2 && dist != 4, size, modules, isFunction)
                }
            }
        }
    }

    private fun placeCodewords(
        bits: List<Int>,
        size: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        var bitIdx = 0
        var upward = true
        var rightCol = size - 1
        while (rightCol >= 1) {
            if (rightCol == 6) rightCol = 5
            for (step in 0 until size) {
                val row = if (upward) size - 1 - step else step
                for (dx in 0..1) {
                    val col = rightCol - dx
                    val idx = row * size + col
                    if (!isFunction[idx]) {
                        modules[idx] = if (bitIdx < bits.size) bits[bitIdx++] == 1 else false
                    }
                }
            }
            upward = !upward
            rightCol -= 2
        }
    }

    private fun applyMask(
        mask: Int,
        size: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        for (r in 0 until size) {
            for (c in 0 until size) {
                val idx = r * size + c
                if (isFunction[idx]) continue
                val invert = when (mask) {
                    0 -> (r + c) % 2 == 0
                    1 -> r % 2 == 0
                    2 -> c % 3 == 0
                    3 -> (r + c) % 3 == 0
                    4 -> ((r / 2) + (c / 3)) % 2 == 0
                    5 -> (r * c) % 2 + (r * c) % 3 == 0
                    6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
                    7 -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
                    else -> false
                }
                if (invert) modules[idx] = !modules[idx]
            }
        }
    }

    private fun drawFormatBits(
        mask: Int,
        size: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        // Error correction level L = 01
        val data = (0b01 shl 3) or mask
        var rem = data
        repeat(10) {
            rem = (rem shl 1) xor ((rem ushr 9) * 0x537)
        }
        val bits = ((data shl 10) or rem) xor 0x5412

        for (i in 0..5) setFunc(8, i, ((bits ushr i) and 1) != 0, size, modules, isFunction)
        setFunc(8, 7, ((bits ushr 6) and 1) != 0, size, modules, isFunction)
        setFunc(8, 8, ((bits ushr 7) and 1) != 0, size, modules, isFunction)
        setFunc(7, 8, ((bits ushr 8) and 1) != 0, size, modules, isFunction)
        for (i in 9 until 15) setFunc(14 - i, 8, ((bits ushr i) and 1) != 0, size, modules, isFunction)

        for (i in 0 until 8) setFunc(size - 1 - i, 8, ((bits ushr i) and 1) != 0, size, modules, isFunction)
        for (i in 8 until 15) setFunc(8, size - 15 + i, ((bits ushr i) and 1) != 0, size, modules, isFunction)
        setFunc(size - 8, 8, true, size, modules, isFunction)
    }

    private fun computePenalty(size: Int, modules: BooleanArray): Int {
        var penalty = 0
        // Adjacent modules in row/column
        for (r in 0 until size) {
            var runColor = false
            var runLen = 0
            for (c in 0 until size) {
                val d = modules[r * size + c]
                if (c == 0 || d != runColor) {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = d
                    runLen = 1
                } else {
                    runLen++
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        for (c in 0 until size) {
            var runColor = false
            var runLen = 0
            for (r in 0 until size) {
                val d = modules[r * size + c]
                if (r == 0 || d != runColor) {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = d
                    runLen = 1
                } else {
                    runLen++
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        // 2x2 blocks
        for (r in 0 until size - 1) {
            for (c in 0 until size - 1) {
                val v = modules[r * size + c]
                if (v == modules[r * size + c + 1] &&
                    v == modules[(r + 1) * size + c] &&
                    v == modules[(r + 1) * size + c + 1]
                ) {
                    penalty += 3
                }
            }
        }
        return penalty
    }
}
