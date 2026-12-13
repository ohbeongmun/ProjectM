package com.projectm.game

import com.projectm.config.GameConfig
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * 일반 적 생성 (명세서 10.4, libGDX판에서 옮김). 정예는 C3.
 *
 * 생성 위치: 카메라 화면을 사방으로 SPAWN_MARGIN(1u) 넓힌 사각형의 테두리 위에서,
 * **맵 경계 안쪽에 있는 부분만** 골라 무작위로 정한다. 맵 밖 지점을 안으로 끌어당기지 않으므로
 * 화면 안에 적이 생기지 않는다. 플레이어가 구석에 있으면 맵 안쪽 방향의 화면 밖에서만 생긴다.
 */
class Spawner(private val random: Random) {

    /** 생성할 때 부르는 함수 (적 종류, x, y) */
    fun interface SpawnFn {
        fun spawn(spec: GameConfig.EnemySpec, x: Float, y: Float)
    }

    private var currentPhase: GameConfig.SpawnPhase? = null
    private var timeToNext = 0f

    // 테두리 네 변(위·아래·왼쪽·오른쪽) 중 맵 안에 있는 구간. 매번 새로 만들지 않도록 재사용
    private val segStart = FloatArray(4)
    private val segEnd = FloatArray(4)
    private val segFixed = FloatArray(4)
    private val point = Vec2()

    /** [aliveNormal]은 살아 있는 일반 적 수 */
    fun update(dt: Float, elapsed: Float, camera: Camera, halfMapW: Float, halfMapH: Float, aliveNormal: Int, spawn: SpawnFn) {
        val phase = phaseAt(elapsed) ?: run {
            currentPhase = null // 8:00 이후 생성 종료
            return
        }
        if (phase !== currentPhase) {
            currentPhase = phase
            timeToNext = 0f // 새 구간은 바로 생성 시작
        }

        timeToNext -= dt
        if (timeToNext > 0f) return
        // 시간 건너뛰기 등으로 크게 밀려도 한 번만 생성한다
        timeToNext = max(timeToNext + phase.interval, 0f)

        // 최대 수에 닿으면 생성을 멈추고, 줄면 다시 생성한다 (정예·보스는 세지 않음)
        val room = phase.maxAlive - aliveNormal
        val n = min(phase.count, room)
        val radius = phase.enemy.radius
        for (i in 0 until n) {
            if (!pickSpawnPoint(camera, halfMapW, halfMapH, radius, point)) break
            spawn.spawn(phase.enemy, point.x, point.y)
        }
    }

    private fun phaseAt(elapsed: Float): GameConfig.SpawnPhase? {
        val phases = GameConfig.SPAWN_PHASES
        for (i in phases.indices) {
            val p = phases[i]
            if (elapsed >= p.start && elapsed < p.end) return p
        }
        return null
    }

    /** 생성 지점을 고른다. 맵 안에 가능한 테두리가 없으면 false. */
    fun pickSpawnPoint(camera: Camera, halfMapW: Float, halfMapH: Float, radius: Float, out: Vec2): Boolean {
        val m = GameConfig.SPAWN_MARGIN
        val left = camera.left - m
        val right = camera.right + m
        val bottom = camera.bottom - m
        val top = camera.top + m

        // 적이 맵 안에 온전히 들어가는 범위
        val minX = -halfMapW + radius
        val maxX = halfMapW - radius
        val minY = -halfMapH + radius
        val maxY = halfMapH - radius

        var total = 0f
        // 0: 위, 1: 아래 (y 고정, x 구간)
        total += setSegment(0, top, left, right, minY, maxY, minX, maxX)
        total += setSegment(1, bottom, left, right, minY, maxY, minX, maxX)
        // 2: 왼쪽, 3: 오른쪽 (x 고정, y 구간)
        total += setSegment(2, left, bottom, top, minX, maxX, minY, maxY)
        total += setSegment(3, right, bottom, top, minX, maxX, minY, maxY)
        if (total <= 0f) return false

        var pick = random.nextFloat() * total
        for (i in 0 until 4) {
            val length = segEnd[i] - segStart[i]
            if (length <= 0f) continue
            if (pick <= length || i == 3) {
                val along = segStart[i] + pick.coerceAtMost(length)
                if (i < 2) out.set(along, segFixed[i]) else out.set(segFixed[i], along)
                return true
            }
            pick -= length
        }
        return false
    }

    /**
     * 테두리 한 변을 맵 범위로 자른다. 변의 고정 좌표가 맵 밖이면 길이 0 (이 변은 쓰지 않음).
     * 자른 길이를 돌려준다.
     */
    private fun setSegment(
        index: Int, fixed: Float, from: Float, to: Float,
        fixedMin: Float, fixedMax: Float, alongMin: Float, alongMax: Float,
    ): Float {
        segFixed[index] = fixed
        if (fixed < fixedMin || fixed > fixedMax) {
            segStart[index] = 0f
            segEnd[index] = 0f
            return 0f
        }
        segStart[index] = max(from, alongMin)
        segEnd[index] = max(segStart[index], min(to, alongMax))
        return segEnd[index] - segStart[index]
    }
}
