package com.example.ui.wallpaper

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Available procedural particle & interactive physics live wallpaper presets.
 */
enum class ParticleWallpaperPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val isLive: Boolean
) {
    NONE("none", "Выкл", "Обычный фон темы", false),
    AURORA_DRIFT("aurora_drift", "Аврора", "Светящиеся сферы и потоки", true),
    CONSTELLATION("constellation", "Созвездие", "Узлы и оптические связи", true),
    GRAVITY_SPARKS("gravity_sparks", "Гравитация", "Искры с притяжением касания", true),
    LIQUID_ORBS("liquid_orbs", "Жидкое стекло", "Упругие капли и столкновения", true),
    CYBER_RAIN("cyber_rain", "Квантовый дождь", "Скошенные световые нити", true);

    companion object {
        fun fromId(raw: String?): ParticleWallpaperPreset =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: NONE
    }
}

/**
 * Defines how pointer touch and drag interactions affect particle velocity.
 */
enum class ParticleTouchMode(val label: String) {
    ATTRACT("Притяжение"),
    REPEL("Отталкивание"),
    SWIRL("Вихрь"),
    OFF("Выкл");

    companion object {
        fun fromRaw(raw: String?): ParticleTouchMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ATTRACT
    }
}

/**
 * Device-local configuration for the procedural particle & physics wallpaper engine.
 */
data class ParticleWallpaperConfig(
    val preset: ParticleWallpaperPreset = ParticleWallpaperPreset.NONE,
    val density: Float = 0.62f,
    val speed: Float = 0.68f,
    val touchMode: ParticleTouchMode = ParticleTouchMode.ATTRACT,
    val touchStrength: Float = 0.78f,
    val gyroEnabled: Boolean = true,
    val connectLines: Boolean = true,
    val useThemeColors: Boolean = true,
    val customAccentHex: String = "",
    val overlayOnPhoto: Boolean = false,
    val photoDimAlpha: Float = 0.42f
) {
    fun clamped(): ParticleWallpaperConfig = copy(
        density = density.coerceIn(MIN_DENSITY, MAX_DENSITY),
        speed = speed.coerceIn(MIN_SPEED, MAX_SPEED),
        touchStrength = touchStrength.coerceIn(MIN_TOUCH_STRENGTH, MAX_TOUCH_STRENGTH),
        customAccentHex = customAccentHex.trim().take(9),
        photoDimAlpha = photoDimAlpha.coerceIn(MIN_PHOTO_DIM, MAX_PHOTO_DIM)
    )

    fun particleCountForPreset(): Int {
        val d = density.coerceIn(MIN_DENSITY, MAX_DENSITY)
        return when (preset) {
            ParticleWallpaperPreset.NONE -> 0
            ParticleWallpaperPreset.AURORA_DRIFT -> (6 + (d * 10f).toInt()).coerceIn(6, 16)
            ParticleWallpaperPreset.CONSTELLATION -> (18 + (d * 38f).toInt()).coerceIn(18, 56)
            ParticleWallpaperPreset.GRAVITY_SPARKS -> (22 + (d * 46f).toInt()).coerceIn(22, 68)
            ParticleWallpaperPreset.LIQUID_ORBS -> (6 + (d * 10f).toInt()).coerceIn(6, 16)
            ParticleWallpaperPreset.CYBER_RAIN -> (20 + (d * 44f).toInt()).coerceIn(20, 64)
        }
    }

    companion object {
        const val MIN_DENSITY = 0.20f
        const val MAX_DENSITY = 1.00f
        const val MIN_SPEED = 0.20f
        const val MAX_SPEED = 1.60f
        const val MIN_TOUCH_STRENGTH = 0.20f
        const val MAX_TOUCH_STRENGTH = 1.50f
        const val MIN_PHOTO_DIM = 0.00f
        const val MAX_PHOTO_DIM = 0.80f

        val Default = ParticleWallpaperConfig()

        val PresetSwatches = listOf(
            "#38BDF8",
            "#3B82F6",
            "#10B981",
            "#F59E0B",
            "#F43F5E",
            "#A855F7",
            "#E2E8F0"
        )
    }
}

/**
 * Pure JVM simulation body using normalized [0f..1f] world coordinates.
 * Keeping coordinates normalized keeps the simulation resolution-independent
 * across compact phones, foldables, tablets, and small preview cards.
 */
data class ParticleBody(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var phase: Float,
    var alpha: Float,
    var toneIndex: Int,
    var prevX: Float = x,
    var prevY: Float = y
)

data class ParticleRipple(
    var x: Float,
    var y: Float,
    var radius: Float,
    var life: Float // 1.0 -> 0.0
)

/**
 * Deterministic, pure-JVM 2D particle physics simulation.
 * Handles wall bounce/wrap, sphere-sphere elastic collisions (Liquid Orbs),
 * touch attract/repel/swirl forces, gyro tilt gravity, and tap shockwave ripples.
 */
class ParticleSimulation(
    initialSeed: Long = 20260420L
) {
    private val rng = Random(initialSeed)
    val bodies: MutableList<ParticleBody> = mutableListOf()
    val ripples: MutableList<ParticleRipple> = mutableListOf()
    private var activePreset: ParticleWallpaperPreset = ParticleWallpaperPreset.NONE
    private var timeSec: Float = 0f

    fun syncConfig(config: ParticleWallpaperConfig) {
        val safe = config.clamped()
        val targetCount = safe.particleCountForPreset()
        if (safe.preset != activePreset) {
            activePreset = safe.preset
            bodies.clear()
            ripples.clear()
            timeSec = 0f
            repeat(targetCount) { idx ->
                bodies.add(spawnBody(idx, safe.preset))
            }
            return
        }
        while (bodies.size < targetCount) {
            bodies.add(spawnBody(bodies.size, safe.preset))
        }
        while (bodies.size > targetCount) {
            bodies.removeAt(bodies.lastIndex)
        }
    }

    fun triggerRipple(normX: Float, normY: Float, strength: Float = 1.0f) {
        val rx = normX.coerceIn(0f, 1f)
        val ry = normY.coerceIn(0f, 1f)
        if (ripples.size >= MAX_RIPPLES) {
            ripples.removeAt(0)
        }
        ripples.add(ParticleRipple(x = rx, y = ry, radius = 0.02f, life = 1.0f))

        // Immediate radial shockwave impulse on nearby particles
        val impulse = 0.42f * strength.coerceIn(0.2f, 1.8f)
        for (i in bodies.indices) {
            val b = bodies[i]
            val dx = b.x - rx
            val dy = b.y - ry
            val distSq = dx * dx + dy * dy
            if (distSq in 0.0001f..0.14f) {
                val dist = sqrt(distSq)
                val falloff = (1f - dist / 0.374f).coerceIn(0f, 1f)
                b.vx += (dx / dist) * impulse * falloff
                b.vy += (dy / dist) * impulse * falloff
            }
        }
    }

    /**
     * Advances the physics simulation by [rawDtSec] (clamped to <= 0.05s for stability).
     *
     * @param touchNormX optional normalized pointer X in [0..1]
     * @param touchNormY optional normalized pointer Y in [0..1]
     * @param tiltX normalized device tilt X in roughly [-1..1]
     * @param tiltY normalized device tilt Y in roughly [-1..1]
     */
    fun step(
        rawDtSec: Float,
        config: ParticleWallpaperConfig,
        touchNormX: Float? = null,
        touchNormY: Float? = null,
        tiltX: Float = 0f,
        tiltY: Float = 0f
    ) {
        val safe = config.clamped()
        if (safe.preset == ParticleWallpaperPreset.NONE) return
        if (activePreset != safe.preset || bodies.isEmpty()) {
            syncConfig(safe)
        }

        val dt = rawDtSec.coerceIn(0.001f, MAX_DT_SEC)
        val speedScale = safe.speed
        timeSec += dt * speedScale

        val gx = if (safe.gyroEnabled) tiltX.coerceIn(-1f, 1f) * 0.22f else 0f
        val gy = if (safe.gyroEnabled) tiltY.coerceIn(-1f, 1f) * 0.22f else 0f

        for (i in bodies.indices) {
            val b = bodies[i]
            b.prevX = b.x
            b.prevY = b.y
            b.phase += dt * (0.7f + 0.6f * speedScale)

            when (safe.preset) {
                ParticleWallpaperPreset.AURORA_DRIFT -> {
                    b.vx += (cos((timeSec * 0.5f + b.phase).toDouble()).toFloat() * 0.03f + gx * 0.28f) * dt
                    b.vy += (sin((timeSec * 0.42f + b.phase * 1.15f).toDouble()).toFloat() * 0.03f + gy * 0.28f) * dt
                    b.vx *= 0.985f
                    b.vy *= 0.985f
                }

                ParticleWallpaperPreset.CONSTELLATION -> {
                    b.vx += gx * 0.20f * dt
                    b.vy += gy * 0.20f * dt
                    val spd = sqrt(b.vx * b.vx + b.vy * b.vy)
                    val targetSpd = 0.035f * speedScale + 0.015f
                    if (spd > 0.0005f) {
                        val blend = if (spd > targetSpd * 3.5f) 0.94f else 0.996f
                        b.vx *= blend
                        b.vy *= blend
                    }
                }

                ParticleWallpaperPreset.GRAVITY_SPARKS -> {
                    b.vx += (gx * 0.55f + sin(b.phase.toDouble()).toFloat() * 0.04f) * dt
                    b.vy += (gy * 0.55f + 0.06f) * dt
                    b.vx *= 0.988f
                    b.vy *= 0.988f
                }

                ParticleWallpaperPreset.LIQUID_ORBS -> {
                    b.vx += gx * 0.42f * dt
                    b.vy += (gy * 0.42f + sin((timeSec * 0.3f + b.phase).toDouble()).toFloat() * 0.025f) * dt
                    b.vx *= 0.992f
                    b.vy *= 0.992f
                }

                ParticleWallpaperPreset.CYBER_RAIN -> {
                    val baseVy = (0.34f + (b.id % 5) * 0.06f) * speedScale
                    val baseVx = -0.09f * speedScale + gx * 0.26f
                    b.vx += (baseVx - b.vx) * (dt * 3.5f)
                    b.vy += (baseVy - b.vy) * (dt * 3.5f)
                }

                ParticleWallpaperPreset.NONE -> Unit
            }

            // Apply pointer touch force field
            if (touchNormX != null && touchNormY != null && safe.touchMode != ParticleTouchMode.OFF) {
                val tx = touchNormX - b.x
                val ty = touchNormY - b.y
                val distSq = tx * tx + ty * ty
                val maxRange = 0.42f
                if (distSq in 0.00015f..(maxRange * maxRange)) {
                    val dist = sqrt(distSq)
                    val falloff = (1f - dist / maxRange)
                    val nx = tx / dist
                    val ny = ty / dist
                    val force = safe.touchStrength * (0.48f + falloff * 0.92f) * falloff
                    when (safe.touchMode) {
                        ParticleTouchMode.ATTRACT -> {
                            b.vx += nx * force * dt
                            b.vy += ny * force * dt
                        }
                        ParticleTouchMode.REPEL -> {
                            b.vx -= nx * force * 1.25f * dt
                            b.vy -= ny * force * 1.25f * dt
                        }
                        ParticleTouchMode.SWIRL -> {
                            // Tangential vortex + gentle inward pull
                            b.vx += (-ny * force * 1.25f + nx * force * 0.28f) * dt
                            b.vy += (nx * force * 1.25f + ny * force * 0.28f) * dt
                        }
                        ParticleTouchMode.OFF -> Unit
                    }
                }
            }

            // Clamp velocity to avoid tunneling on fast drags
            val maxV = if (safe.preset == ParticleWallpaperPreset.CYBER_RAIN) 1.4f else 0.72f
            val vMag = sqrt(b.vx * b.vx + b.vy * b.vy)
            if (vMag > maxV) {
                val ratio = maxV / vMag
                b.vx *= ratio
                b.vy *= ratio
            }

            b.x += b.vx * dt
            b.y += b.vy * dt

            // Boundary behavior
            when (safe.preset) {
                ParticleWallpaperPreset.CYBER_RAIN -> {
                    if (b.y > 1.12f || b.x < -0.14f || b.x > 1.14f) {
                        b.x = rng.nextFloat() * 1.2f - 0.1f
                        b.y = -0.05f - rng.nextFloat() * 0.18f
                        b.prevX = b.x
                        b.prevY = b.y
                    }
                }
                ParticleWallpaperPreset.AURORA_DRIFT -> {
                    val margin = 0.22f
                    if (b.x < -margin) b.x = 1f + margin
                    if (b.x > 1f + margin) b.x = -margin
                    if (b.y < -margin) b.y = 1f + margin
                    if (b.y > 1f + margin) b.y = -margin
                }
                else -> {
                    val r = b.radius.coerceAtMost(0.12f)
                    if (b.x < r) {
                        b.x = r
                        b.vx = abs(b.vx) * 0.88f
                    } else if (b.x > 1f - r) {
                        b.x = 1f - r
                        b.vx = -abs(b.vx) * 0.88f
                    }
                    if (b.y < r) {
                        b.y = r
                        b.vy = abs(b.vy) * 0.88f
                    } else if (b.y > 1f - r) {
                        b.y = 1f - r
                        b.vy = -abs(b.vy) * 0.88f
                    }
                }
            }
        }

        // Elastic pairwise sphere-sphere collisions for Liquid Orbs
        if (safe.preset == ParticleWallpaperPreset.LIQUID_ORBS) {
            resolveOrbCollisions()
        }

        // Advance shockwave ripples
        val iter = ripples.iterator()
        while (iter.hasNext()) {
            val r = iter.next()
            r.radius += dt * 0.56f
            r.life -= dt * 1.45f
            if (r.life <= 0f) {
                iter.remove()
            }
        }
    }

    private fun resolveOrbCollisions() {
        for (i in 0 until bodies.size) {
            val a = bodies[i]
            for (j in i + 1 until bodies.size) {
                val b = bodies[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val minDist = (a.radius + b.radius) * 0.92f
                val distSq = dx * dx + dy * dy
                if (distSq in 0.000001f..(minDist * minDist)) {
                    val dist = sqrt(distSq)
                    val nx = dx / dist
                    val ny = dy / dist
                    val overlap = (minDist - dist) * 0.5f
                    a.x -= nx * overlap
                    a.y -= ny * overlap
                    b.x += nx * overlap
                    b.y += ny * overlap

                    val dvx = b.vx - a.vx
                    val dvy = b.vy - a.vy
                    val relNormal = dvx * nx + dvy * ny
                    if (relNormal < 0f) {
                        val restitution = 0.86f
                        val impulse = -(1f + restitution) * relNormal * 0.5f
                        a.vx -= impulse * nx
                        a.vy -= impulse * ny
                        b.vx += impulse * nx
                        b.vy += impulse * ny
                    }
                }
            }
        }
    }

    private fun spawnBody(id: Int, preset: ParticleWallpaperPreset): ParticleBody {
        val angle = rng.nextDouble(0.0, PI * 2.0)
        return when (preset) {
            ParticleWallpaperPreset.AURORA_DRIFT -> ParticleBody(
                id = id,
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                vx = (cos(angle) * 0.025).toFloat(),
                vy = (sin(angle) * 0.02).toFloat(),
                radius = 0.14f + rng.nextFloat() * 0.16f,
                phase = rng.nextFloat() * 6.28f,
                alpha = 0.24f + rng.nextFloat() * 0.22f,
                toneIndex = id % 3
            )
            ParticleWallpaperPreset.CONSTELLATION -> ParticleBody(
                id = id,
                x = 0.05f + rng.nextFloat() * 0.90f,
                y = 0.05f + rng.nextFloat() * 0.90f,
                vx = (cos(angle) * (0.022 + rng.nextDouble() * 0.035)).toFloat(),
                vy = (sin(angle) * (0.022 + rng.nextDouble() * 0.035)).toFloat(),
                radius = 0.006f + rng.nextFloat() * 0.008f,
                phase = rng.nextFloat() * 6.28f,
                alpha = 0.45f + rng.nextFloat() * 0.45f,
                toneIndex = id % 3
            )
            ParticleWallpaperPreset.GRAVITY_SPARKS -> ParticleBody(
                id = id,
                x = 0.05f + rng.nextFloat() * 0.90f,
                y = 0.05f + rng.nextFloat() * 0.90f,
                vx = (cos(angle) * (0.04 + rng.nextDouble() * 0.08)).toFloat(),
                vy = (sin(angle) * (0.04 + rng.nextDouble() * 0.08)).toFloat(),
                radius = 0.005f + rng.nextFloat() * 0.008f,
                phase = rng.nextFloat() * 6.28f,
                alpha = 0.50f + rng.nextFloat() * 0.45f,
                toneIndex = id % 3
            )
            ParticleWallpaperPreset.LIQUID_ORBS -> ParticleBody(
                id = id,
                x = 0.12f + rng.nextFloat() * 0.76f,
                y = 0.12f + rng.nextFloat() * 0.76f,
                vx = (cos(angle) * (0.035 + rng.nextDouble() * 0.045)).toFloat(),
                vy = (sin(angle) * (0.035 + rng.nextDouble() * 0.045)).toFloat(),
                radius = 0.046f + rng.nextFloat() * 0.058f,
                phase = rng.nextFloat() * 6.28f,
                alpha = 0.28f + rng.nextFloat() * 0.30f,
                toneIndex = id % 3
            )
            ParticleWallpaperPreset.CYBER_RAIN -> {
                val x = rng.nextFloat()
                val y = rng.nextFloat()
                ParticleBody(
                    id = id,
                    x = x,
                    y = y,
                    vx = -0.08f,
                    vy = 0.30f + rng.nextFloat() * 0.28f,
                    radius = 0.003f + rng.nextFloat() * 0.004f,
                    phase = rng.nextFloat() * 6.28f,
                    alpha = 0.30f + rng.nextFloat() * 0.50f,
                    toneIndex = id % 3,
                    prevX = x,
                    prevY = y
                )
            }
            ParticleWallpaperPreset.NONE -> ParticleBody(
                id = id, x = 0.5f, y = 0.5f, vx = 0f, vy = 0f,
                radius = 0f, phase = 0f, alpha = 0f, toneIndex = 0
            )
        }
    }

    companion object {
        const val MAX_DT_SEC = 0.05f
        const val MAX_RIPPLES = 5
    }
}
