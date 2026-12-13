package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/**
 * UI 액터가 도형을 그릴 때 쓰는 도우미.
 * Stage 의 batch 를 잠깐 끊고 ShapeRenderer(Filled)로 그린 뒤 다시 batch 를 연다.
 */
object UiShapes {

    fun begin(batch: Batch, shapes: ShapeRenderer) {
        batch.end()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = batch.projectionMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
    }

    fun end(batch: Batch, shapes: ShapeRenderer) {
        shapes.end()
        batch.begin()
    }

    /** 테두리 [border] 두께의 사각형: 바깥을 [borderColor], 안쪽을 [fillColor] 로 */
    fun box(
        shapes: ShapeRenderer,
        x: Float, y: Float, w: Float, h: Float,
        border: Float,
        borderColor: com.badlogic.gdx.graphics.Color,
        fillColor: com.badlogic.gdx.graphics.Color,
    ) {
        shapes.color = borderColor
        shapes.rect(x, y, w, h)
        shapes.color = fillColor
        shapes.rect(x + border, y + border, w - border * 2f, h - border * 2f)
    }
}
