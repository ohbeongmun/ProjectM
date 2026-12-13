package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable

/** 테두리 있는 카드 바탕 (그림만, 터치는 받지 않음). 글자·버튼은 위에 따로 놓는다. */
class CardBox(private val shapes: ShapeRenderer) : Actor() {

    init {
        touchable = Touchable.disabled
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        UiShapes.begin(batch, shapes)
        UiShapes.box(shapes, x, y, width, height, UiScale.dp(BORDER_DP), BORDER, FILL)
        UiShapes.end(batch, shapes)
    }

    private companion object {
        const val BORDER_DP = 2f
        val FILL: Color = Color.valueOf("2A3140")
        val BORDER: Color = Color.valueOf("5A6478")
    }
}
