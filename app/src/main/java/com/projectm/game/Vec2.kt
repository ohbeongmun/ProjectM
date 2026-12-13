package com.projectm.game

import kotlin.math.sqrt

/**
 * 가변 2D 벡터 (libGDX Vector2 대신, 명세서 2장). 게임 루프에서 새로 만들지 않고 값만 바꿔 재사용한다.
 */
class Vec2(var x: Float = 0f, var y: Float = 0f) {

    fun set(x: Float, y: Float): Vec2 {
        this.x = x
        this.y = y
        return this
    }

    fun set(o: Vec2): Vec2 = set(o.x, o.y)

    fun setZero(): Vec2 = set(0f, 0f)

    val isZero: Boolean get() = x == 0f && y == 0f

    fun len(): Float = sqrt(x * x + y * y)

    fun len2(): Float = x * x + y * y

    /** 길이 1로 만든다. 길이가 0이면 그대로 */
    fun nor(): Vec2 {
        val l = len()
        if (l > 0f) {
            x /= l
            y /= l
        }
        return this
    }

    fun dst2(ox: Float, oy: Float): Float {
        val dx = x - ox
        val dy = y - oy
        return dx * dx + dy * dy
    }

    fun dst2(o: Vec2): Float = dst2(o.x, o.y)
}
