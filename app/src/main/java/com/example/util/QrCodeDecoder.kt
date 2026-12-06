package com.example.util

import android.graphics.Bitmap
import java.nio.charset.StandardCharsets
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code decoder (Byte mode, ECC Level L, Versions 1..14)
 * paired with [QrCodeGenerator] so QR codes from ThemeEditor & CrossPlatform export can
 * be imported from gallery images or camera frames with zero external QR dependencies.
 */
object QrCodeDecoder {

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
    }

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

    fun decodeBitmap(bitmap: Bitmap): String? {
        val maxSide = 480
        val scale = maxOf(bitmap.width, bitmap.height).toFloat() / maxSide
        val target = if (scale > 1.15f) {
            val w = (bitmap.width / scale).roundToInt().coerceAtLeast(32)
            val h = (bitmap.height / scale).roundToInt().coerceAtLeast(32)
            Bitmap.createScaledBitmap(bitmap, w, h, true)
        } else bitmap
        val pixels = IntArray(target.width * target.height)
        target.getPixels(pixels, 0, target.width, 0, 0, target.width, target.height)
        return decodeArgbPixels(pixels, target.width, target.height)
    }

    fun decodeLuminancePlane(lum: ByteArray, width: Int, height: Int, rowStride: Int): String? {
        if (width < 21 || height < 21) return null
        val step = (maxOf(width, height) / 360).coerceAtLeast(1)
        val sw = width / step
        val sh = height / step
        val gray = IntArray(sw * sh)
        for (y in 0 until sh) {
            val srcRow = y * step * rowStride
            for (x in 0 until sw) {
                gray[y * sw + x] = lum[srcRow + x * step].toInt() and 0xFF
            }
        }
        return decodeGrayBuffer(gray, sw, sh)
    }

    fun decodeArgbPixels(pixels: IntArray, width: Int, height: Int): String? {
        if (width < 21 || height < 21 || pixels.size < width * height) return null
        val gray = IntArray(width * height)
        for (i in 0 until width * height) {
            val c = pixels[i]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            gray[i] = (r * 30 + g * 59 + b * 11) / 100
        }
        return decodeGrayBuffer(gray, width, height)
    }

    private fun decodeGrayBuffer(gray: IntArray, width: Int, height: Int): String? {
        val threshold = computeOtsuThreshold(gray)
        val binary = BooleanArray(width * height) { gray[it] < threshold }

        // Pass 1: Finder pattern detection
        val finders = detectFinderCenters(binary, width, height)
        if (finders.size >= 3) {
            val ordered = orderFinderPatterns(finders)
            if (ordered != null) {
                val (tl, tr, bl) = ordered
                val avgMod = (tl.modSize + tr.modSize + bl.modSize) / 3f
                val distTop = hypot((tr.x - tl.x).toDouble(), (tr.y - tl.y).toDouble())
                val distLeft = hypot((bl.x - tl.x).toDouble(), (bl.y - tl.y).toDouble())
                val estDim = (((distTop + distLeft) / 2.0) / avgMod + 7.0).roundToInt()
                val candidates = listOf(estDim, estDim - 4, estDim + 4)
                    .map { (((it - 17) / 4f).roundToInt().coerceIn(1, 20)) * 4 + 17 }
                    .distinct()
                for (dim in candidates) {
                    val sampled = sampleFromThreeFinders(binary, width, height, dim, tl, tr, bl)
                    decodeMatrix(sampled, dim)?.let { return it }
                }
            }
        }

        // Pass 2: Axis-aligned bounding-box grid fallback (great for clean PNG exports & screenshots)
        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (binary[y * width + x]) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX - minX >= 20 && maxY - minY >= 20) {
            val boxW = (maxX - minX + 1).toFloat()
            val boxH = (maxY - minY + 1).toFloat()
            for (spec in VERSION_SPECS) {
                val dim = spec.version * 4 + 17
                val sampled = BooleanArray(dim * dim)
                for (r in 0 until dim) {
                    val py = (minY + ((r + 0.5f) / dim) * boxH).toInt().coerceIn(0, height - 1)
                    for (c in 0 until dim) {
                        val px = (minX + ((c + 0.5f) / dim) * boxW).toInt().coerceIn(0, width - 1)
                        sampled[r * dim + c] = binary[py * width + px]
                    }
                }
                if (looksLikeFinderCorners(sampled, dim)) {
                    decodeMatrix(sampled, dim)?.let { return it }
                }
            }
        }

        return null
    }

    fun decodeMatrix(matrix: QrCodeGenerator.QrMatrix): String? =
        decodeMatrix(matrix.modules.toBooleanArray(), matrix.size)

    fun decodeMatrix(modules: BooleanArray, size: Int): String? {
        val version = (size - 17) / 4
        if (version !in 1..20 || version * 4 + 17 != size) return null
        val spec = VERSION_SPECS.firstOrNull { it.version == version } ?: return null

        val mask = decodeMaskIndex(modules, size) ?: return null
        val isFunction = BooleanArray(size * size)
        markFunctionPatterns(spec, size, isFunction)

        val unmasked = modules.clone()
        for (r in 0 until size) {
            for (c in 0 until size) {
                val idx = r * size + c
                if (!isFunction[idx] && shouldInvert(mask, r, c)) {
                    unmasked[idx] = !unmasked[idx]
                }
            }
        }

        val rawBits = extractCodewordBits(unmasked, size, isFunction)
        val totalCodewords = spec.totalCodewords
        if (rawBits.size < totalCodewords * 8) return null

        val codewords = IntArray(totalCodewords) { cwIdx ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or rawBits[cwIdx * 8 + b]
            }
            v
        }

        val dataBytes = deinterleaveAndCorrect(codewords, spec) ?: return null
        return parseByteModeData(dataBytes, spec)
    }

    private fun decodeMaskIndex(modules: BooleanArray, size: Int): Int? {
        var rawA = 0
        for (i in 0..5) rawA = rawA or ((if (modules[8 * size + i]) 1 else 0) shl i)
        rawA = rawA or ((if (modules[8 * size + 7]) 1 else 0) shl 6)
        rawA = rawA or ((if (modules[8 * size + 8]) 1 else 0) shl 7)
        rawA = rawA or ((if (modules[7 * size + 8]) 1 else 0) shl 8)
        for (i in 9 until 15) rawA = rawA or ((if (modules[(14 - i) * size + 8]) 1 else 0) shl i)

        var rawB = 0
        for (i in 0 until 8) rawB = rawB or ((if (modules[(size - 1 - i) * size + 8]) 1 else 0) shl i)
        for (i in 8 until 15) rawB = rawB or ((if (modules[8 * size + (size - 15 + i)]) 1 else 0) shl i)

        var bestDist = Int.MAX_VALUE
        var bestMask: Int? = null
        // Check all 8 masks for ECC Level L (01xxx)
        for (mask in 0 until 8) {
            val data = (0b01 shl 3) or mask
            var rem = data
            repeat(10) { rem = (rem shl 1) xor ((rem ushr 9) * 0x537) }
            val expected = ((data shl 10) or rem) xor 0x5412
            val dA = Integer.bitCount(rawA xor expected)
            val dB = Integer.bitCount(rawB xor expected)
            val d = minOf(dA, dB)
            if (d < bestDist) {
                bestDist = d
                bestMask = mask
            }
        }
        return if (bestDist <= 3) bestMask else null
    }

    private fun markFunctionPatterns(spec: VersionSpec, size: Int, isFunction: BooleanArray) {
        fun mark(r: Int, c: Int) {
            if (r in 0 until size && c in 0 until size) isFunction[r * size + c] = true
        }
        for (i in 0 until size) {
            mark(6, i)
            mark(i, 6)
        }
        for (dy in -4..4) {
            for (dx in -4..4) {
                mark(3 + dy, 3 + dx)
                mark(3 + dy, size - 4 + dx)
                mark(size - 4 + dy, 3 + dx)
            }
        }
        val centers = spec.alignmentCenters
        for (r in centers) {
            for (c in centers) {
                val isCorner = (r == 6 && c == 6) ||
                    (r == 6 && c == centers.last()) ||
                    (r == centers.last() && c == 6)
                if (!isCorner) {
                    for (dy in -2..2) {
                        for (dx in -2..2) mark(r + dy, c + dx)
                    }
                }
            }
        }
        for (i in 0..8) {
            if (i != 6) {
                mark(8, i)
                mark(i, 8)
            }
        }
        for (i in 0 until 8) {
            mark(8, size - 1 - i)
            mark(size - 1 - i, 8)
        }
        mark(size - 8, 8)
        if (spec.version >= 7) {
            for (i in 0 until 18) {
                val a = size - 11 + (i % 3)
                val b = i / 3
                mark(a, b)
                mark(b, a)
            }
        }
    }

    private fun shouldInvert(mask: Int, r: Int, c: Int): Boolean = when (mask) {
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

    private fun extractCodewordBits(modules: BooleanArray, size: Int, isFunction: BooleanArray): List<Int> {
        val bits = ArrayList<Int>(size * size)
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
                        bits.add(if (modules[idx]) 1 else 0)
                    }
                }
            }
            upward = !upward
            rightCol -= 2
        }
        return bits
    }

    private fun deinterleaveAndCorrect(codewords: IntArray, spec: VersionSpec): IntArray? {
        val ecLen = spec.ecCodewordsPerBlock
        val blockCount = spec.numBlocksGroup1 + spec.numBlocksGroup2
        val blocks = Array(blockCount) { idx ->
            val dataLen = if (idx < spec.numBlocksGroup1) spec.dataCodewordsGroup1 else spec.dataCodewordsGroup2
            IntArray(dataLen + ecLen)
        }
        val dataLengths = IntArray(blockCount) { idx ->
            if (idx < spec.numBlocksGroup1) spec.dataCodewordsGroup1 else spec.dataCodewordsGroup2
        }

        var pos = 0
        val maxDataLen = maxOf(spec.dataCodewordsGroup1, spec.dataCodewordsGroup2)
        for (i in 0 until maxDataLen) {
            for (b in 0 until blockCount) {
                if (i < dataLengths[b]) blocks[b][i] = codewords[pos++]
            }
        }
        for (i in 0 until ecLen) {
            for (b in 0 until blockCount) {
                blocks[b][dataLengths[b] + i] = codewords[pos++]
            }
        }

        val out = IntArray(spec.totalDataCodewords)
        var outPos = 0
        for (b in 0 until blockCount) {
            val block = blocks[b]
            if (!rsCorrectBlock(block, ecLen)) return null
            for (i in 0 until dataLengths[b]) {
                out[outPos++] = block[i]
            }
        }
        return out
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun gfInv(a: Int): Int = if (a == 0) 0 else GF_EXP[255 - GF_LOG[a]]

    private fun rsCorrectBlock(codeword: IntArray, ecLen: Int): Boolean {
        val n = codeword.size
        val syndromes = IntArray(ecLen)
        var hasError = false
        for (i in 0 until ecLen) {
            var eval = 0
            val alpha = GF_EXP[i]
            for (c in codeword) {
                eval = gfMul(eval, alpha) xor c
            }
            syndromes[i] = eval
            if (eval != 0) hasError = true
        }
        if (!hasError) return true

        // Berlekamp-Massey for up to ecLen/2 errors
        var sigma = intArrayOf(1)
        var bPoly = intArrayOf(1)
        var l = 0
        var m = 1
        var bVal = 1
        for (r in 0 until ecLen) {
            var delta = syndromes[r]
            for (i in 1 until sigma.size) {
                delta = delta xor gfMul(sigma[i], syndromes[r - i])
            }
            if (delta != 0) {
                val scale = gfMul(delta, gfInv(bVal))
                val newLen = maxOf(sigma.size, bPoly.size + m)
                val nextSigma = IntArray(newLen)
                System.arraycopy(sigma, 0, nextSigma, 0, sigma.size)
                for (i in bPoly.indices) {
                    nextSigma[i + m] = nextSigma[i + m] xor gfMul(scale, bPoly[i])
                }
                if (2 * l <= r) {
                    bPoly = sigma
                    l = r + 1 - l
                    bVal = delta
                    m = 1
                } else {
                    m++
                }
                sigma = nextSigma
            } else {
                m++
            }
        }
        if (l > ecLen / 2) return false

        // Chien search
        val errorPositions = ArrayList<Int>(l)
        val errorLocs = ArrayList<Int>(l)
        for (pos in 0 until n) {
            val invX = GF_EXP[(255 - pos) % 255]
            var eval = 0
            var pow = 1
            for (coef in sigma) {
                eval = eval xor gfMul(coef, pow)
                pow = gfMul(pow, invX)
            }
            if (eval == 0) {
                errorPositions.add(n - 1 - pos)
                errorLocs.add(invX)
            }
        }
        if (errorPositions.size != l) return false

        // Compute Omega(x) = (S(x) * Sigma(x)) mod x^ecLen
        val omega = IntArray(ecLen)
        for (i in 0 until ecLen) {
            var sum = 0
            for (j in sigma.indices) {
                if (i - j >= 0) sum = sum xor gfMul(sigma[j], syndromes[i - j])
            }
            omega[i] = sum
        }

        // Forney algorithm
        for (k in errorPositions.indices) {
            val xiInv = errorLocs[k]
            var num = 0
            var pow = 1
            for (coef in omega) {
                num = num xor gfMul(coef, pow)
                pow = gfMul(pow, xiInv)
            }
            var den = 0
            pow = 1
            var i = 1
            while (i < sigma.size) {
                den = den xor gfMul(sigma[i], pow)
                pow = gfMul(pow, gfMul(xiInv, xiInv))
                i += 2
            }
            if (den == 0) return false
            val errMag = gfMul(num, gfInv(den))
            codeword[errorPositions[k]] = codeword[errorPositions[k]] xor errMag
        }
        return true
    }

    private fun parseByteModeData(dataBytes: IntArray, spec: VersionSpec): String? {
        var bitOffset = 0
        fun readBits(count: Int): Int? {
            if (bitOffset + count > dataBytes.size * 8) return null
            var v = 0
            for (i in 0 until count) {
                val idx = bitOffset + i
                val bit = (dataBytes[idx / 8] ushr (7 - (idx % 8))) and 1
                v = (v shl 1) or bit
            }
            bitOffset += count
            return v
        }

        val mode = readBits(4) ?: return null
        if (mode != 0b0100) return null
        val lenBits = if (spec.version <= 9) 8 else 16
        val byteCount = readBits(lenBits) ?: return null
        if (byteCount <= 0 || bitOffset + byteCount * 8 > dataBytes.size * 8) return null
        val bytes = ByteArray(byteCount) {
            (readBits(8) ?: return null).toByte()
        }
        return String(bytes, StandardCharsets.UTF_8)
    }

    private data class FinderHit(val x: Float, val y: Float, val modSize: Float)

    private fun computeOtsuThreshold(gray: IntArray): Int {
        val hist = IntArray(256)
        for (v in gray) hist[v.coerceIn(0, 255)]++
        val total = gray.size
        var sum = 0L
        for (i in 0..255) sum += i.toLong() * hist[i]
        var sumB = 0L
        var wB = 0
        var maxVar = -1.0
        var bestSum = 0
        var bestCount = 0
        for (t in 0..255) {
            wB += hist[t]
            if (wB == 0) continue
            val wF = total - wB
            if (wF == 0) break
            sumB += t.toLong() * hist[t]
            val mB = sumB.toDouble() / wB
            val mF = (sum - sumB).toDouble() / wF
            val varBetween = wB.toDouble() * wF.toDouble() * (mB - mF) * (mB - mF)
            if (varBetween > maxVar + 1e-6) {
                maxVar = varBetween
                bestSum = t
                bestCount = 1
            } else if (kotlin.math.abs(varBetween - maxVar) <= 1e-6) {
                bestSum += t
                bestCount++
            }
        }
        return if (bestCount > 0) (bestSum / bestCount).coerceIn(1, 254) else 128
    }

    private fun matches11311(counts: IntArray): Boolean {
        val total = counts[0] + counts[1] + counts[2] + counts[3] + counts[4]
        if (total < 7) return false
        val mod = total / 7f
        val maxVar = mod * 0.55f
        return abs(mod - counts[0]) < maxVar &&
            abs(mod - counts[1]) < maxVar &&
            abs(3f * mod - counts[2]) < 3f * maxVar &&
            abs(mod - counts[3]) < maxVar &&
            abs(mod - counts[4]) < maxVar
    }

    private fun detectFinderCenters(binary: BooleanArray, width: Int, height: Int): List<FinderHit> {
        val hits = ArrayList<FinderHit>()
        val step = (height / 140).coerceAtLeast(1)
        var y = 0
        while (y < height) {
            val counts = IntArray(5)
            var state = 0
            for (x in 0 until width) {
                val isDark = binary[y * width + x]
                if (isDark) {
                    if (state == 1 || state == 3) state++
                    counts[state]++
                } else {
                    if (state == 0 || state == 2 || state == 4) {
                        if (state == 4) {
                            if (matches11311(counts)) {
                                val cx = x - counts[4] - counts[3] - counts[2] / 2f
                                val mod = (counts.sum()) / 7f
                                verticalFinderCenter(binary, width, height, cx.roundToInt(), y, counts[2])?.let { cy ->
                                    hits.add(FinderHit(cx, cy, mod))
                                }
                            }
                            counts[0] = counts[2]
                            counts[1] = counts[3]
                            counts[2] = counts[4]
                            counts[3] = 1
                            counts[4] = 0
                            state = 3
                        } else {
                            state++
                            counts[state] = 1
                        }
                    } else {
                        counts[state]++
                    }
                }
            }
            y += step
        }

        // Cluster nearby hits
        val clustered = ArrayList<FinderHit>()
        for (h in hits) {
            val idx = clustered.indexOfFirst {
                hypot((it.x - h.x).toDouble(), (it.y - h.y).toDouble()) < maxOf(6f, it.modSize * 3f)
            }
            if (idx < 0) clustered.add(h)
            else {
                val cur = clustered[idx]
                clustered[idx] = FinderHit((cur.x + h.x) / 2f, (cur.y + h.y) / 2f, (cur.modSize + h.modSize) / 2f)
            }
        }
        return clustered
    }

    private fun verticalFinderCenter(
        binary: BooleanArray,
        width: Int,
        height: Int,
        cx: Int,
        startY: Int,
        maxCenterCount: Int
    ): Float? {
        if (cx !in 0 until width) return null
        val counts = IntArray(5)
        var y = startY
        while (y >= 0 && binary[y * width + cx]) {
            counts[2]++; y--
        }
        if (y < 0) return null
        while (y >= 0 && !binary[y * width + cx] && counts[1] <= maxCenterCount) {
            counts[1]++; y--
        }
        if (y < 0 || counts[1] > maxCenterCount) return null
        while (y >= 0 && binary[y * width + cx] && counts[0] <= maxCenterCount) {
            counts[0]++; y--
        }
        if (counts[0] > maxCenterCount) return null

        y = startY + 1
        while (y < height && binary[y * width + cx]) {
            counts[2]++; y++
        }
        if (y >= height) return null
        while (y < height && !binary[y * width + cx] && counts[3] <= maxCenterCount) {
            counts[3]++; y++
        }
        if (y >= height || counts[3] > maxCenterCount) return null
        while (y < height && binary[y * width + cx] && counts[4] <= maxCenterCount) {
            counts[4]++; y++
        }
        if (counts[4] > maxCenterCount) return null
        if (!matches11311(counts)) return null
        return (y - counts[4] - counts[3] - counts[2] / 2f)
    }

    private fun orderFinderPatterns(hits: List<FinderHit>): Triple<FinderHit, FinderHit, FinderHit>? {
        if (hits.size < 3) return null
        val top3 = hits.take(3)
        val a = top3[0]
        val b = top3[1]
        val c = top3[2]
        val dAB = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
        val dBC = hypot((b.x - c.x).toDouble(), (b.y - c.y).toDouble())
        val dCA = hypot((c.x - a.x).toDouble(), (c.y - a.y).toDouble())
        val (tl, p1, p2) = when {
            dBC >= dAB && dBC >= dCA -> Triple(a, b, c)
            dCA >= dAB && dCA >= dBC -> Triple(b, a, c)
            else -> Triple(c, a, b)
        }
        // Cross product (p1 - tl) x (p2 - tl): in screen coords (Y down), positive means p2 is clockwise from p1 -> (tr, bl)
        val cross = (p1.x - tl.x) * (p2.y - tl.y) - (p1.y - tl.y) * (p2.x - tl.x)
        val (tr, bl) = if (cross >= 0f) p1 to p2 else p2 to p1
        return Triple(tl, tr, bl)
    }

    private fun sampleFromThreeFinders(
        binary: BooleanArray,
        width: Int,
        height: Int,
        dim: Int,
        tl: FinderHit,
        tr: FinderHit,
        bl: FinderHit
    ): BooleanArray {
        val span = (dim - 7).toFloat().coerceAtLeast(1f)
        val ux = (tr.x - tl.x) / span
        val uy = (tr.y - tl.y) / span
        val vx = (bl.x - tl.x) / span
        val vy = (bl.y - tl.y) / span
        val originX = tl.x - 3.5f * ux - 3.5f * vx
        val originY = tl.y - 3.5f * uy - 3.5f * vy

        val out = BooleanArray(dim * dim)
        for (r in 0 until dim) {
            for (c in 0 until dim) {
                val px = (originX + (c + 0.5f) * ux + (r + 0.5f) * vx).roundToInt().coerceIn(0, width - 1)
                val py = (originY + (c + 0.5f) * uy + (r + 0.5f) * vy).roundToInt().coerceIn(0, height - 1)
                out[r * dim + c] = binary[py * width + px]
            }
        }
        return out
    }

    private fun looksLikeFinderCorners(m: BooleanArray, size: Int): Boolean {
        return m[0] && m[3 * size + 3] && !m[1 * size + 1] &&
            m[size - 1] && m[(size - 8) * size + 8] && m[(size - 1) * size]
    }
}
