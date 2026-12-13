package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.projectm.data.BalanceData
import kotlin.math.sqrt

/**
 * 플로팅 조이스틱 (명세서 4.2).
 * - 이 액터가 덮는 영역(화면 왼쪽 절반)을 누르면 그 자리에 생기고, 손을 떼면 사라진다
 * - 방향만 쓴다. 중심에서 데드존 안쪽이면 멈춤
 * - 처음 누른 손가락만 따라간다 (다른 손가락으로 회피 버튼을 누를 수 있다)
 */
class Joystick(
    private val shapes: ShapeRenderer,
    controls: BalanceData.Controls,
) : Actor() {

    /** 지금 이동 방향. 길이 0(멈춤) 또는 1. */
    val direction = Vector2()

    private val radiusDp = controls.joystickRadiusDp
    private val deadZoneDp = controls.joystickDeadZoneDp

    private var pointer = NO_POINTER
    private val origin = Vector2()
    private val touch = Vector2()

    val isActive: Boolean get() = pointer != NO_POINTER

    init {
        addListener(object : InputListener() {
            override fun touchDown(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                if (isActive) return false
                this@Joystick.pointer = pointer
                origin.set(x, y)
                touch.set(x, y)
                updateDirection()
                return true
            }

            override fun touchDragged(event: InputEvent, x: Float, y: Float, pointer: Int) {
                if (pointer != this@Joystick.pointer) return
                touch.set(x, y)
                updateDirection()
            }

            override fun touchUp(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int) {
                if (pointer == this@Joystick.pointer) reset()
            }
        })
    }

    /** 조이스틱을 놓은 상태로 되돌린다 (일시정지 등). */
    fun reset() {
        pointer = NO_POINTER
        direction.setZero()
    }

    private fun updateDirection() {
        val dx = touch.x - origin.x
        val dy = touch.y - origin.y
        val length = sqrt(dx * dx + dy * dy)
        if (length < UiScale.dp(deadZoneDp)) direction.setZero() else direction.set(dx / length, dy / length)
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        if (!isActive) return
        val radius = UiScale.dp(radiusDp)
        val cx = x + origin.x
        val cy = y + origin.y

        // 손잡이는 반경 안으로 제한해서 그린다
        var kx = touch.x - origin.x
        var ky = touch.y - origin.y
        val length = sqrt(kx * kx + ky * ky)
        if (length > radius) {
            kx = kx / length * radius
            ky = ky / length * radius
        }

        batch.end()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = batch.projectionMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = BASE
        shapes.circle(cx, cy, radius, 48)
        shapes.color = KNOB
        shapes.circle(cx + kx, cy + ky, radius * KNOB_RATIO, 32)
        shapes.end()
        batch.begin()
    }

    private companion object {
        const val NO_POINTER = -1
        const val KNOB_RATIO = 0.4f
        val BASE = Color(1f, 1f, 1f, 0.18f)
        val KNOB = Color(1f, 1f, 1f, 0.45f)
    }
}
