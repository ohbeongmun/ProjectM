package com.projectm.telegraph

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.utils.Pool
import com.projectm.entities.Player

/**
 * 낙하 장판 예고와 폭발 (명세서 9장 장판 예고 규칙). libGDX Pool 로 재사용한다.
 * - 테두리 원: 빨간 외곽선 (두께 0.05u, 불투명), 끝까지 유지
 * - 바탕: 테두리 안 전체 알파 0.15
 * - 채움 원: 반경 0 → 지정 반경, 예고 시간 동안 일정한 속도로. 알파 0.35 → 0.6
 * - 채움 원이 테두리에 닿는 순간 = 폭발 판정 (activeTime 동안). 색을 바꾸지 않고 0.15초 동안 서서히 사라짐
 */
class GroundTelegraph : Pool.Poolable {

    var x = 0f
        private set
    var y = 0f
        private set
    private var radius = 0f
    private var telegraphTime = 0f
    private var activeTime = 0f
    private var damage = 0f
    private var time = 0f
    private var hitDone = false

    val isDone: Boolean get() = time >= telegraphTime + FADE_TIME && time >= telegraphTime + activeTime

    fun init(x: Float, y: Float, radius: Float, telegraphTime: Float, activeTime: Float, damage: Float) {
        this.x = x
        this.y = y
        this.radius = radius
        this.telegraphTime = telegraphTime
        this.activeTime = activeTime
        this.damage = damage
        time = 0f
        hitDone = false
    }

    /** 폭발 판정 중 플레이어가 원 안에 있으면 한 번 피해를 준다. 맞혔으면 true */
    fun update(dt: Float, player: Player): Boolean {
        time += dt
        if (hitDone || time < telegraphTime || time > telegraphTime + activeTime) return false
        val reach = radius + player.radius
        if (player.position.dst2(x, y) > reach * reach) return false
        // 무적(회피 포함)이면 맞지 않고, 판정 시간 안에 다시 검사한다
        if (player.takeDamage(damage)) {
            hitDone = true
            return true
        }
        return false
    }

    /** 바닥 위, 캐릭터 아래에 그린다. [shapes]는 Filled 모드 */
    fun draw(shapes: ShapeRenderer) {
        val fade = if (time <= telegraphTime) 1f else (1f - (time - telegraphTime) / FADE_TIME).coerceIn(0f, 1f)
        if (fade <= 0f) return
        val progress = if (telegraphTime <= 0f) 1f else (time / telegraphTime).coerceIn(0f, 1f)

        tmp.set(RED)
        tmp.a = BASE_ALPHA * fade
        shapes.color = tmp
        shapes.circle(x, y, radius, SEGMENTS)

        tmp.a = (FILL_ALPHA_START + (FILL_ALPHA_END - FILL_ALPHA_START) * progress) * fade
        shapes.color = tmp
        shapes.circle(x, y, radius * progress, SEGMENTS)

        tmp.a = fade
        shapes.color = tmp
        drawRing(shapes, x, y, radius, BORDER)
    }

    override fun reset() {
        time = 0f
        hitDone = false
    }

    companion object {
        const val FADE_TIME = 0.15f
        private const val BORDER = 0.05f
        private const val BASE_ALPHA = 0.15f
        private const val FILL_ALPHA_START = 0.35f
        private const val FILL_ALPHA_END = 0.6f
        private const val SEGMENTS = 40
        private val RED = Color(0.95f, 0.15f, 0.15f, 1f)
        private val tmp = Color()

        /** Filled 모드에서 두께 있는 원 테두리를 삼각형으로 그린다 */
        fun drawRing(shapes: ShapeRenderer, cx: Float, cy: Float, r: Float, thickness: Float) {
            val inner = r - thickness
            val step = MathUtils.PI2 / SEGMENTS
            for (i in 0 until SEGMENTS) {
                val a0 = i * step
                val a1 = a0 + step
                val c0 = MathUtils.cos(a0)
                val s0 = MathUtils.sin(a0)
                val c1 = MathUtils.cos(a1)
                val s1 = MathUtils.sin(a1)
                val ox0 = cx + c0 * r
                val oy0 = cy + s0 * r
                val ox1 = cx + c1 * r
                val oy1 = cy + s1 * r
                val ix0 = cx + c0 * inner
                val iy0 = cy + s0 * inner
                val ix1 = cx + c1 * inner
                val iy1 = cy + s1 * inner
                shapes.triangle(ox0, oy0, ox1, oy1, ix0, iy0)
                shapes.triangle(ix0, iy0, ox1, oy1, ix1, iy1)
            }
        }
    }
}
