package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Pool

/**
 * 플레이어 투사체 (단검·유도 구슬). libGDX Pool 로 재사용한다.
 * 같은 적은 한 번만 맞히고, 최대 명중 수에 닿으면 사라진다.
 * 유도 투사체는 대상 쪽으로 초당 [turnRateDeg]까지 방향을 튼다.
 */
class Projectile : Pool.Poolable {

    enum class Style { Blade, Orb }

    var style = Style.Blade
        private set
    val position = Vector2()
    /** 진행 방향 단위 벡터 (넉백 방향으로도 쓴다) */
    val direction = Vector2()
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
    private var turnRateDeg = 0f

    // 명중 시 폭발 (유성 구슬). 반경 0이면 폭발 없음
    var explosionRadius = 0f
        private set
    var explosionRatio = 0f
        private set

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
        explosionRadius = 0f
        explosionRatio = 0f
    }

    fun setExplosion(radius: Float, ratio: Float) {
        explosionRadius = radius
        explosionRatio = ratio
    }

    fun setHoming(target: Enemy?, turnRateDeg: Float) {
        isHoming = true
        this.turnRateDeg = turnRateDeg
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
        position.mulAdd(direction, speed * dt)
        lifeLeft -= dt
    }

    private fun steerToTarget(dt: Float) {
        val t = target ?: return
        val current = MathUtils.atan2(direction.y, direction.x) * MathUtils.radiansToDegrees
        val desired = MathUtils.atan2(t.position.y - position.y, t.position.x - position.x) * MathUtils.radiansToDegrees
        var diff = desired - current
        while (diff > 180f) diff -= 360f
        while (diff < -180f) diff += 360f
        val maxTurn = turnRateDeg * dt
        val angle = current + diff.coerceIn(-maxTurn, maxTurn)
        direction.set(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle))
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

    /** 임시 그래픽. [shapes]는 Filled 모드. */
    fun draw(shapes: ShapeRenderer) {
        when (style) {
            Style.Blade -> {
                shapes.color = BLADE_COLOR
                shapes.rectLine(
                    position.x - direction.x * BLADE_HALF_LENGTH, position.y - direction.y * BLADE_HALF_LENGTH,
                    position.x + direction.x * BLADE_HALF_LENGTH, position.y + direction.y * BLADE_HALF_LENGTH,
                    BLADE_WIDTH,
                )
            }
            Style.Orb -> {
                shapes.color = ORB_GLOW
                shapes.circle(position.x, position.y, hitRadius * 1.5f, 16)
                shapes.color = ORB_COLOR
                shapes.circle(position.x, position.y, hitRadius, 16)
            }
        }
    }

    override fun reset() {
        lifeLeft = 0f
        hitsLeft = 0
        hitCount = 0
        isHoming = false
        target = null
    }

    private companion object {
        /** 진화 무기(폭풍 단검 최대 4명)까지 담을 수 있는 크기 */
        const val MAX_HITS = 8
        const val BLADE_HALF_LENGTH = 0.22f
        const val BLADE_WIDTH = 0.08f
        // 단검: 흰 짧은 막대 / 유도 구슬: 하늘색 작은 원 (명세서 13장)
        val BLADE_COLOR: Color = Color.WHITE
        val ORB_COLOR: Color = Color.valueOf("6EC8FF")
        val ORB_GLOW = Color(0.43f, 0.78f, 1f, 0.3f)
    }
}
