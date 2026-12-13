package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Pool
import com.projectm.data.EnemyData
import com.projectm.map.TileMap
import kotlin.math.sqrt

/**
 * 일반 적 (명세서 7.2). libGDX Pool 로 재사용한다. 정예([Elite])도 이 클래스를 이어받는다.
 * 매 프레임 플레이어 쪽으로 이동하고, 넉백 중에는 추적을 멈춘다 (7.5).
 * 능력치(체력·속도·접촉 피해·경험치·반경·넉백 저항)는 생성할 때 정해 둔다.
 */
open class Enemy : Pool.Poolable {

    lateinit var type: EnemyData.EnemyType
        private set

    val position = Vector2()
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

    open val isElite: Boolean get() = false

    /** 생성할 때마다 바뀌는 번호. 풀에서 재사용돼도 다른 적으로 구분된다 */
    var serial = 0
        private set

    private val knockVelocity = Vector2()
    private var knockTimeLeft = 0f
    protected var flashTimeLeft = 0f

    // 감속 (성역). 매 프레임 다시 걸어 주므로 범위를 벗어나면 곧 풀린다
    private var slowMultiplier = 1f
    private var slowTimeLeft = 0f

    /** 패턴 중에는 추적을 멈춘다 (정예·보스) */
    protected open val chaseLocked: Boolean get() = false

    /** 지금 접촉 피해. 돌진 중에는 패턴 피해로 바뀐다 */
    open val currentContactDamage: Float get() = contactDamage

    fun init(type: EnemyData.EnemyType, x: Float, y: Float, serial: Int, knockResist: Float) {
        setup(type, x, y, serial)
        hp = type.hp
        maxHp = type.hp
        speed = type.speed
        contactDamage = type.contactDamage
        exp = type.exp
        radius = type.radius
        this.knockResist = knockResist
    }

    protected fun setup(type: EnemyData.EnemyType, x: Float, y: Float, serial: Int) {
        this.type = type
        this.serial = serial
        position.set(x, y)
        alive = true
        knockTimeLeft = 0f
        flashTimeLeft = 0f
        slowMultiplier = 1f
        slowTimeLeft = 0f
    }

    open fun update(dt: Float, target: Vector2, map: TileMap) {
        if (knockTimeLeft > 0f) {
            position.mulAdd(knockVelocity, dt)
            knockTimeLeft -= dt
        } else if (!chaseLocked) {
            val dx = target.x - position.x
            val dy = target.y - position.y
            val length = sqrt(dx * dx + dy * dy)
            if (length > MIN_DISTANCE) {
                val mul = if (slowTimeLeft > 0f) slowMultiplier else 1f
                val step = speed * mul * dt / length
                position.x += dx * step
                position.y += dy * step
            }
        }
        if (flashTimeLeft > 0f) flashTimeLeft -= dt
        if (slowTimeLeft > 0f) slowTimeLeft -= dt
        clampToMap(map)
    }

    fun clampToMap(map: TileMap) {
        position.x = position.x.coerceIn(map.minX + radius, map.maxX - radius)
        position.y = position.y.coerceIn(map.minY + radius, map.maxY - radius)
    }

    /** 이동 속도를 [multiplier]배로 [duration]초 동안 (여러 번 걸리면 더 느린 쪽) */
    fun applySlow(multiplier: Float, duration: Float) {
        if (slowTimeLeft <= 0f || multiplier < slowMultiplier) slowMultiplier = multiplier
        if (duration > slowTimeLeft) slowTimeLeft = duration
    }

    /**
     * 피해를 입힌다. ([dirX], [dirY])는 넉백 방향 단위 벡터, [knockback]은 무기 넉백 거리.
     * 넉백 거리 = 무기 넉백 × (1 − 저항) (7.5). 죽으면 true.
     */
    fun takeHit(damage: Float, dirX: Float, dirY: Float, knockback: Float, stunTime: Float): Boolean {
        if (!alive) return false
        hp -= damage
        flashTimeLeft = FLASH_TIME
        val distance = knockback * (1f - knockResist)
        if (distance > 0f && stunTime > 0f) {
            knockVelocity.set(dirX, dirY).scl(distance / stunTime)
            knockTimeLeft = stunTime
        }
        if (hp <= 0f) alive = false
        return !alive
    }

    /** 임시 그래픽: 지름 0.6u 원 (충돌 반경과 같음, 13장). [shapes]는 Filled 모드로 begin 된 상태여야 한다. */
    open fun draw(shapes: ShapeRenderer) {
        shapes.color = if (flashTimeLeft > 0f) Color.WHITE else type.color
        shapes.circle(position.x, position.y, radius, 20)
    }

    override fun reset() {
        alive = false
        knockTimeLeft = 0f
        flashTimeLeft = 0f
        slowTimeLeft = 0f
    }

    protected companion object {
        const val MIN_DISTANCE = 0.0001f
        /** 맞으면 0.1초 흰색 (명세서 13장, 유일한 피격 이펙트) */
        const val FLASH_TIME = 0.1f
    }
}
