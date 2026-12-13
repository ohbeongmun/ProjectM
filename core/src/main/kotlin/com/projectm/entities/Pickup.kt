package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Pool
import kotlin.math.min
import kotlin.math.sqrt

/**
 * 드롭 아이템 (명세서 6.1·7.2·7.3): 경험치 젬, 소울, 회복 아이템, 보물상자.
 * 젬·소울·회복은 획득 범위에 들어오면 끌려와 플레이어에게 닿을 때 획득된다.
 * 보물상자는 끌려오지 않고 직접 닿아야 획득한다. libGDX Pool 로 재사용한다.
 */
class Pickup : Pool.Poolable {

    enum class Kind { Exp, Soul, Heal, Chest }

    var kind = Kind.Exp
        private set
    val position = Vector2()
    /** 젬: 경험치, 소울: 개수, 회복·상자: 쓰지 않음 (회복량은 balance.json drops.healRatio) */
    var value = 0
    /** 한 번 끌려오기 시작하면 끝까지 따라온다 */
    var attracted = false
        private set

    val canBeAttracted: Boolean get() = kind != Kind.Chest

    /** 닿았다고 보는 거리에 더하는 아이템 크기 */
    val touchRadius: Float get() = if (kind == Kind.Chest) CHEST_HALF else 0f

    fun init(kind: Kind, x: Float, y: Float, value: Int) {
        this.kind = kind
        position.set(x, y)
        this.value = value
        attracted = false
    }

    fun attract() {
        attracted = true
    }

    /** 플레이어 쪽으로 [speed]로 다가간다. 닿으면(거리 [reach] 이하) true. */
    fun pullToward(target: Vector2, speed: Float, dt: Float, reach: Float): Boolean {
        val dx = target.x - position.x
        val dy = target.y - position.y
        val d = sqrt(dx * dx + dy * dy)
        if (d <= reach) return true
        val step = min(speed * dt, d)
        position.x += dx / d * step
        position.y += dy / d * step
        return d - step <= reach
    }

    /** 임시 그래픽. [shapes]는 Filled 모드. */
    fun draw(shapes: ShapeRenderer) {
        val x = position.x
        val y = position.y
        when (kind) {
            Kind.Exp -> {
                // 작은 마름모. 합쳐진 젬은 조금 크다
                val s = if (value >= BIG_GEM_VALUE) BIG_SIZE else SIZE
                shapes.color = GEM_COLOR
                shapes.triangle(x - s, y, x, y + s * 1.3f, x + s, y)
                shapes.triangle(x - s, y, x, y - s * 1.3f, x + s, y)
            }
            Kind.Soul -> {
                // 작은 보라 마름모
                shapes.color = SOUL_COLOR
                shapes.triangle(x - SOUL_SIZE, y, x, y + SOUL_SIZE * 1.3f, x + SOUL_SIZE, y)
                shapes.triangle(x - SOUL_SIZE, y, x, y - SOUL_SIZE * 1.3f, x + SOUL_SIZE, y)
            }
            Kind.Heal -> {
                // 작은 흰 십자
                shapes.color = HEAL_COLOR
                shapes.rect(x - HEAL_ARM, y - HEAL_THICK, HEAL_ARM * 2f, HEAL_THICK * 2f)
                shapes.rect(x - HEAL_THICK, y - HEAL_ARM, HEAL_THICK * 2f, HEAL_ARM * 2f)
            }
            Kind.Chest -> {
                // 노란 사각형
                shapes.color = CHEST_COLOR
                shapes.rect(x - CHEST_HALF, y - CHEST_HALF, CHEST_HALF * 2f, CHEST_HALF * 2f)
            }
        }
    }

    override fun reset() {
        value = 0
        attracted = false
    }

    private companion object {
        const val SIZE = 0.1f
        const val BIG_SIZE = 0.16f
        const val BIG_GEM_VALUE = 10
        const val SOUL_SIZE = 0.1f
        const val HEAL_ARM = 0.16f
        const val HEAL_THICK = 0.055f
        const val CHEST_HALF = 0.25f
        val GEM_COLOR: Color = Color.valueOf("6FE3C1")
        val SOUL_COLOR: Color = Color.valueOf("A66BFF")
        val HEAL_COLOR: Color = Color.WHITE
        val CHEST_COLOR: Color = Color.valueOf("FFD24A")
    }
}
