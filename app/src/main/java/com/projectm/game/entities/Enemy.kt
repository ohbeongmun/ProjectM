package com.projectm.game.entities

import com.projectm.config.GameConfig
import com.projectm.game.Vec2
import kotlin.math.sqrt

/**
 * 일반 적 (명세서 10.2, libGDX판에서 옮김). SimplePool 로 재사용한다. 정예(C3)도 이 클래스를 이어받는다.
 * 매 프레임 플레이어 쪽으로 이동하고, 넉백 중에는 추적을 멈춘다 (10.5).
 */
open class Enemy {

    lateinit var spec: GameConfig.EnemySpec
        private set

    val position = Vec2()
    var hp = 0f
        protected set
    var maxHp = 0f
        protected set
    var alive = false
        private set

    var speed = 0f
        protected set
    var contactDamage = 0f
        protected set
    var exp = 0
        protected set
    var radius = 0f
        protected set
    /** 0 = 그대로 밀림, 1 = 안 밀림 */
    var knockResist = 0f
        protected set
    /** 도형 색 (0xAARRGGBB) */
    var color = 0L
        protected set
    /** 정예면 true (일반 적 수에 세지 않고, 죽으면 상자를 떨어뜨린다) */
    var isElite = false
        private set

    /** 생성할 때마다 바뀌는 번호. 풀에서 재사용돼도 다른 적으로 구분된다 */
    var serial = 0
        private set

    private val knockVelocity = Vec2()
    private var knockTimeLeft = 0f
    /** 맞으면 잠깐 흰색 (15장) */
    var flashTimeLeft = 0f
        protected set

    /** 패턴 중에는 추적을 멈춘다 (정예·보스, C3) */
    protected open val chaseLocked: Boolean get() = false

    /** 지금 접촉 피해. 돌진 중에는 패턴 피해로 바뀐다 (C3) */
    open val currentContactDamage: Float get() = contactDamage

    fun init(spec: GameConfig.EnemySpec, x: Float, y: Float, serial: Int, knockResist: Float, isElite: Boolean = false) {
        setup(spec, x, y, serial)
        this.isElite = isElite
        hp = spec.hp
        maxHp = spec.hp
        speed = spec.speed
        contactDamage = spec.contactDamage
        exp = spec.exp
        radius = spec.radius
        color = spec.color
        this.knockResist = knockResist
    }

    protected fun setup(spec: GameConfig.EnemySpec, x: Float, y: Float, serial: Int) {
        this.spec = spec
        this.serial = serial
        position.set(x, y)
        alive = true
        knockTimeLeft = 0f
        flashTimeLeft = 0f
    }

    open fun update(dt: Float, target: Vec2, halfMapW: Float, halfMapH: Float) {
        if (knockTimeLeft > 0f) {
            position.x += knockVelocity.x * dt
            position.y += knockVelocity.y * dt
            knockTimeLeft -= dt
        } else if (!chaseLocked) {
            val dx = target.x - position.x
            val dy = target.y - position.y
            val length = sqrt(dx * dx + dy * dy)
            if (length > MIN_DISTANCE) {
                val step = speed * dt / length
                position.x += dx * step
                position.y += dy * step
            }
        }
        if (flashTimeLeft > 0f) flashTimeLeft -= dt
        clampToMap(halfMapW, halfMapH)
    }

    fun clampToMap(halfMapW: Float, halfMapH: Float) {
        position.x = position.x.coerceIn(-halfMapW + radius, halfMapW - radius)
        position.y = position.y.coerceIn(-halfMapH + radius, halfMapH - radius)
    }

    /**
     * 피해를 입힌다. ([dirX], [dirY])는 넉백 방향 단위 벡터, [knockback]은 무기 넉백 거리.
     * 넉백 거리 = 무기 넉백 × (1 − 저항) (10.5). 죽으면 true.
     */
    fun takeHit(damage: Float, dirX: Float, dirY: Float, knockback: Float): Boolean {
        if (!alive) return false
        hp -= damage
        flashTimeLeft = FLASH_TIME
        val distance = knockback * (1f - knockResist)
        val stun = GameConfig.KNOCKBACK_STUN_TIME
        if (distance > 0f && stun > 0f) {
            knockVelocity.set(dirX * distance / stun, dirY * distance / stun)
            knockTimeLeft = stun
        }
        if (hp <= 0f) alive = false
        return !alive
    }

    /** 풀에 돌려줄 때 */
    fun reset() {
        alive = false
        knockTimeLeft = 0f
        flashTimeLeft = 0f
    }

    protected companion object {
        const val MIN_DISTANCE = 0.0001f
        /** 맞으면 0.1초 흰색 (명세서 15장) */
        const val FLASH_TIME = 0.1f
    }
}
