package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.Pool

/**
 * 폭발 그림 (유성 구슬, 명세서 13장): 하늘색 원이 퍼진다.
 * 판정은 터지는 순간에 끝나고, 이것은 잠깐 퍼지며 사라지는 그림만. Pool 재사용.
 */
class Burst : Pool.Poolable {

    private var x = 0f
    private var y = 0f
    private var radius = 0f
    private var timeLeft = 0f

    val isDone: Boolean get() = timeLeft <= 0f

    fun init(x: Float, y: Float, radius: Float) {
        this.x = x
        this.y = y
        this.radius = radius
        timeLeft = DURATION
    }

    fun update(dt: Float) {
        timeLeft -= dt
    }

    /** [shapes]는 Filled 모드 */
    fun draw(shapes: ShapeRenderer) {
        // 0 → 1 로 진행. 작게 시작해 반경까지 퍼지면서 옅어진다
        val t = (1f - timeLeft / DURATION).coerceIn(0f, 1f)
        tmp.set(COLOR)
        tmp.a = COLOR.a * (1f - t)
        shapes.color = tmp
        shapes.circle(x, y, radius * (START_SCALE + (1f - START_SCALE) * t), 20)
    }

    override fun reset() {
        timeLeft = 0f
    }

    private companion object {
        const val DURATION = 0.2f
        const val START_SCALE = 0.3f
        val COLOR = Color(0.43f, 0.78f, 1f, 0.6f)
        val tmp = Color()
    }
}
