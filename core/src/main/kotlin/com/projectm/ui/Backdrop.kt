package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener

/**
 * 창 바탕: 자기 영역 전체를 어둡게 덮고 터치를 모두 받아 뒤로 새지 않게 한다.
 * [box] 크기가 0 보다 크면 그 자리에 테두리 있는 상자를 그린다.
 */
class Backdrop(
    private val shapes: ShapeRenderer,
    dimAlpha: Float = 0.6f,
) : Actor() {

    private val dim = Color(0f, 0f, 0f, dimAlpha)
    /** 스테이지 좌표. 비워 두면 상자 없음 */
    val box = Rectangle()

    init {
        addListener(object : InputListener() {
            override fun touchDown(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int): Boolean = true
        })
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        UiShapes.begin(batch, shapes)
        shapes.color = dim
        shapes.rect(x, y, width, height)
        if (box.width > 0f && box.height > 0f) {
            UiShapes.box(shapes, box.x, box.y, box.width, box.height, UiScale.dp(BORDER_DP), BOX_BORDER, BOX_FILL)
        }
        UiShapes.end(batch, shapes)
    }

    private companion object {
        const val BORDER_DP = 3f
        val BOX_FILL: Color = Color.valueOf("1F2530")
        val BOX_BORDER: Color = Color.valueOf("8A94A8")
    }
}
