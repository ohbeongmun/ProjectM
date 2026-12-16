package com.projectm.game.entities

import com.projectm.game.Vec2

/**
 * 보스의 탄 (명세서 8장, libGDX판에서 옮김). SimplePool 로 재사용한다.
 * 플레이어에게 맞으면 사라진다. 무적(회피) 중에는 통과한다. 수명이 끝나거나 맵 경계에 닿으면 사라진다.
 */
class EnemyBullet {

    val position = Vec2()
    private val velocity = Vec2()
    var radius = 0f
        private set
    var damage = 0f
        private set
    private var lifeLeft = 0f

    val isDone: Boolean get() = lifeLeft <= 0f

    fun init(x: Float, y: Float, dirX: Float, dirY: Float, speed: Float, lifetime: Float, damage: Float, radius: Float) {
        position.set(x, y)
        velocity.set(dirX * speed, dirY * speed)
        lifeLeft = lifetime
        this.damage = damage
        this.radius = radius
    }

    fun update(dt: Float) {
        position.x += velocity.x * dt
        position.y += velocity.y * dt
        lifeLeft -= dt
    }

    fun expire() {
        lifeLeft = 0f
    }

    fun reset() {
        lifeLeft = 0f
    }
}
