package com.projectm.game

import com.badlogic.gdx.math.RandomXS128
import com.badlogic.gdx.math.Vector2
import com.projectm.data.EliteData
import com.projectm.data.EnemyData
import com.projectm.data.SpawnData
import com.projectm.map.TileMap
import kotlin.math.max
import kotlin.math.min

/**
 * 일반 적 생성 (명세서 7.4).
 *
 * 생성 위치: 카메라 화면을 사방으로 spawnMargin(1u) 넓힌 사각형의 테두리 위에서,
 * **맵 경계 안쪽에 있는 부분만** 골라 무작위로 정한다. 맵 밖 지점을 안으로 끌어당기지 않으므로
 * 화면 안에 적이 생기지 않는다. 플레이어가 구석에 있으면 맵 안쪽 방향의 화면 밖에서만 생긴다.
 */
class Spawner(
    private val data: SpawnData,
    private val random: RandomXS128,
    /** 정예 충돌 반경 (맵 안에 온전히 들어가게) */
    private val eliteRadius: Float,
) {
    private var currentPhase: SpawnData.Phase? = null
    private var timeToNext = 0f
    /** 다음에 나올 정예 (spawn.json elites 번호) */
    private var nextElite = 0

    // 테두리 네 변(위·아래·왼쪽·오른쪽) 중 맵 안에 있는 구간. 매번 새로 만들지 않도록 재사용
    private val segStart = FloatArray(4)
    private val segEnd = FloatArray(4)
    private val segFixed = FloatArray(4)
    private val point = Vector2()

    /** 화면 범위 [viewLeft]~[viewRight], [viewBottom]~[viewTop] (u). [aliveNormal]은 살아 있는 일반 적 수. */
    fun update(
        dt: Float, elapsed: Float,
        viewLeft: Float, viewBottom: Float, viewRight: Float, viewTop: Float,
        map: TileMap, aliveNormal: Int,
        spawn: (EnemyData.EnemyType, Float, Float) -> Unit,
        spawnElite: (EliteData.EliteType, Float, Float) -> Unit,
    ) {
        // 정예: 등장 시각이 지나면 한 마리씩 (시간 건너뛰기로 여러 개를 지나도 모두 나옴)
        val elites = data.elites
        while (nextElite < elites.size && elapsed >= elites[nextElite].time) {
            val type = elites[nextElite].elite
            nextElite++
            if (pickSpawnPoint(viewLeft, viewBottom, viewRight, viewTop, map, eliteRadius, point)) {
                spawnElite(type, point.x, point.y)
            }
        }

        val phase = data.phaseAt(elapsed) ?: run {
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
            if (!pickSpawnPoint(viewLeft, viewBottom, viewRight, viewTop, map, radius, point)) break
            spawn(phase.enemy, point.x, point.y)
        }
    }

    /**
     * 보스 등장 위치 (명세서 8.1): 화면 바깥 위쪽 가운데. 위쪽이 맵 밖이면 7.4 규칙대로
     * 맵 안쪽 방향의 화면 밖. 그마저 없으면 맵 안 위쪽 가장자리.
     */
    fun bossSpawnPoint(
        viewLeft: Float, viewBottom: Float, viewRight: Float, viewTop: Float,
        map: TileMap, radius: Float, out: Vector2,
    ) {
        val x = ((viewLeft + viewRight) / 2f).coerceIn(map.minX + radius, map.maxX - radius)
        val y = viewTop + data.spawnMargin
        if (y <= map.maxY - radius) {
            out.set(x, y)
            return
        }
        if (pickSpawnPoint(viewLeft, viewBottom, viewRight, viewTop, map, radius, out)) return
        out.set(x, map.maxY - radius)
    }

    /** 생성 지점을 고른다. 맵 안에 가능한 테두리가 없으면 false. */
    private fun pickSpawnPoint(
        viewLeft: Float, viewBottom: Float, viewRight: Float, viewTop: Float,
        map: TileMap, radius: Float, out: Vector2,
    ): Boolean {
        val m = data.spawnMargin
        val left = viewLeft - m
        val right = viewRight + m
        val bottom = viewBottom - m
        val top = viewTop + m

        // 적이 맵 안에 온전히 들어가는 범위
        val minX = map.minX + radius
        val maxX = map.maxX - radius
        val minY = map.minY + radius
        val maxY = map.maxY - radius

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
