package com.projectm.game.entities

import com.projectm.config.GameConfig
import com.projectm.game.Vec2
import kotlin.math.min
import kotlin.math.sqrt

/**
 * 드롭 아이템 (명세서 9.1, 10.2, 8.5): 경험치 젬, 회복 아이템, 보물상자.
 * 젬·회복은 획득 범위에 들어오면 끌려와 플레이어에게 닿을 때 획득된다.
 * 보물상자는 끌려오지 않고 직접 닿아야 획득한다. SimplePool 로 재사용한다.
 */
class Pickup {

    enum class Kind { Exp, Heal, Chest }

    var kind = Kind.Exp
        private set
    val position = Vec2()
    /** 젬: 경험치. 회복: 쓰지 않음 (회복량은 GameConfig.HEAL_ITEM_RATIO) */
    var value = 0
    /** 한 번 끌려오기 시작하면 끝까지 따라온다 */
    var attracted = false
        private set

    val canBeAttracted: Boolean get() = kind != Kind.Chest

    /** 닿았다고 보는 거리에 더하는 아이템 크기 */
    val touchRadius: Float get() = if (kind == Kind.Chest) GameConfig.CHEST_HALF_SIZE else 0f

    fun init(kind: Kind, x: Float, y: Float, value: Int) {
        this.kind = kind
        position.set(x, y)
        this.value = value
        attracted = false
    }

    fun attract() {
        attracted = true
    }

    /** 플레이어 쪽으로 [speed]로 다가간다. 닿으면(거리 [reach] 이하) true */
    fun pullToward(target: Vec2, speed: Float, dt: Float, reach: Float): Boolean {
        val dx = target.x - position.x
        val dy = target.y - position.y
        val d = sqrt(dx * dx + dy * dy)
        if (d <= reach) return true
        val step = min(speed * dt, d)
        position.x += dx / d * step
        position.y += dy / d * step
        return d - step <= reach
    }

    fun reset() {
        value = 0
        attracted = false
    }
}
