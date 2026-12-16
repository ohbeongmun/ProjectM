package com.projectm.game.entities

import com.projectm.game.Vec2
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * 플레이어 투사체 (단검·유도 구슬, 명세서 8장, libGDX판에서 옮김). SimplePool 로 재사용한다.
 * 같은 적은 한 번만 맞히고, 최대 명중 수에 닿으면 사라진다.
 * 유도 투사체는 대상 쪽으로 초당 turnRateDeg 까지 방향을 튼다.
 */
class Projectile {

    enum class Style { Blade, Orb }

    var style = Style.Blade
        private set
    val position = Vec2()
    /** 진행 방향 단위 벡터 (넉백 방향으로도 쓴다) */
    val direction = Vec2()
    var speed = 0f
        private set
    var lifeLeft = 0f
        private set
    var damage = 0f
        private set
    var knockback = 0f
        private set
    var hitRadius = 0f
        private set

    private var hitsLeft = 0
    private val hitSerials = IntArray(MAX_HITS)
    private var hitCount = 0

    // 유도
    var isHoming = false
        private set
    private var target: Enemy? = null
    private var targetSerial = 0
    private var turnRateRad = 0f

    val isDone: Boolean get() = lifeLeft <= 0f || hitsLeft <= 0

    fun init(
        style: Style,
        x: Float, y: Float, dirX: Float, dirY: Float,
        speed: Float, lifetime: Float, damage: Float, maxHits: Int, knockback: Float, hitRadius: Float,
    ) {
        this.style = style
        position.set(x, y)
        direction.set(dirX, dirY)
        this.speed = speed
        lifeLeft = lifetime
        this.damage = damage
        hitsLeft = maxHits.coerceIn(1, MAX_HITS)
        this.knockback = knockback
        this.hitRadius = hitRadius
        hitCount = 0
        isHoming = false
        target = null
    }

    fun setHoming(target: Enemy?, turnRateDeg: Float) {
        isHoming = true
        turnRateRad = Math.toRadians(turnRateDeg.toDouble()).toFloat()
        setTarget(target)
    }

    fun setTarget(enemy: Enemy?) {
        target = enemy
        targetSerial = enemy?.serial ?: 0
    }

    /** 대상이 죽었거나 풀에서 다른 적으로 재사용됐으면 false */
    val hasValidTarget: Boolean
        get() {
            val t = target ?: return false
            return t.alive && t.serial == targetSerial
        }

    fun update(dt: Float) {
        if (isHoming && hasValidTarget) steerToTarget(dt)
        position.x += direction.x * speed * dt
        position.y += direction.y * speed * dt
        lifeLeft -= dt
    }

    private fun steerToTarget(dt: Float) {
        val t = target ?: return
        val current = atan2(direction.y, direction.x)
        val desired = atan2(t.position.y - position.y, t.position.x - position.x)
        var diff = desired - current
        while (diff > PI_F) diff -= TWO_PI
        while (diff < -PI_F) diff += TWO_PI
        val maxTurn = turnRateRad * dt
        val angle = current + diff.coerceIn(-maxTurn, maxTurn)
        direction.set(cos(angle), sin(angle))
    }

    fun hasHit(enemy: Enemy): Boolean {
        for (i in 0 until hitCount) if (hitSerials[i] == enemy.serial) return true
        return false
    }

    fun recordHit(enemy: Enemy) {
        if (hitCount < MAX_HITS) hitSerials[hitCount++] = enemy.serial
        hitsLeft--
    }

    /** 사라지게 한다 (맵 밖 등) */
    fun expire() {
        lifeLeft = 0f
    }

    /** 풀에 돌려줄 때 */
    fun reset() {
        lifeLeft = 0f
        hitsLeft = 0
        hitCount = 0
        isHoming = false
        target = null
    }

    private companion object {
        /** 진화 무기(C3)까지 담을 수 있는 크기 */
        const val MAX_HITS = 8
        const val PI_F = Math.PI.toFloat()
        const val TWO_PI = 2f * PI_F
    }
}
