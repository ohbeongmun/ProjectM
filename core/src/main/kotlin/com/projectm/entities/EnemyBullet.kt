package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Pool

/**
 * 정예·보스의 탄 (명세서 7.3·8.3). libGDX Pool 로 재사용한다.
 * 플레이어에게 맞으면 사라진다. 무적(회피) 중에는 통과한다. 수명이 끝나거나 맵 경계에 닿으면 사라진다.
 */
class EnemyBullet : Pool.Poolable {

    val position = Vector2()
    private val velocity = Vector2()
    var radius = 0f
        private set
    var damage = 0f
        private set
    private var lifeLeft = 0f

    val isDone: Boolean get() = lifeLeft <= 0f

    fun init(x: Float, y: Float, dirX: Float, dirY: Float, speed: Float, lifetime: Float, damage: Float, radius: Float) {
        position.set(x, y)
        velocity.set(dirX, dirY).scl(speed)
        lifeLeft = lifetime
        this.damage = damage
        this.radius = radius
    }

    fun update(dt: Float) {
        position.mulAdd(velocity, dt)
        lifeLeft -= dt
    }

    fun expire() {
        lifeLeft = 0f
    }

    /** 임시 그래픽: 지름 0.2u 분홍 원 + 흰 테두리 (명세서 13장). [shapes]는 Filled 모드 */
    fun draw(shapes: ShapeRenderer) {
        shapes.color = Color.WHITE
        shapes.circle(position.x, position.y, radius, 12)
        shapes.color = CORE
        shapes.circle(position.x, position.y, radius - BORDER_WIDTH, 12)
    }

    override fun reset() {
        lifeLeft = 0f
    }

    private companion object {
        const val BORDER_WIDTH = 0.03f
        val CORE: Color = Color.valueOf("FF5FA8")
    }
}
