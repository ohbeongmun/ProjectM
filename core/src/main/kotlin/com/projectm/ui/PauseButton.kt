package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor

/**
 * 일시정지 버튼 (명세서 11.2): 오른쪽 위, 경험치 바 바로 아래. 48dp, 안전 영역 안.
 */
class PauseButton(
    private val shapes: ShapeRenderer,
    onClick: () -> Unit,
) : Actor() {

    private val press = PressListener({ isVisible }, onClick)

    init {
        addListener(press)
    }

    fun resetPress() = press.reset()

    /** 화면 크기가 바뀔 때 오른쪽 위(안전 영역 안, [topOffsetDp] 아래)에 다시 놓는다 */
    fun layout(screenWidth: Float, screenHeight: Float, topOffsetDp: Float) {
        val size = UiScale.dp(SIZE_DP)
        val margin = UiScale.dp(MARGIN_DP)
        setSize(size, size)
        setPosition(
            screenWidth - Gdx.graphics.safeInsetRight - margin - size,
            screenHeight - Gdx.graphics.safeInsetTop - UiScale.dp(topOffsetDp) - margin - size,
        )
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        UiShapes.begin(batch, shapes)
        shapes.color = if (press.isPressed) BACK_PRESSED else BACK
        shapes.rect(x, y, width, height)
        // 세로 막대 두 개
        val barW = width * 0.14f
        val barH = height * 0.46f
        val by = y + (height - barH) / 2f
        shapes.color = ICON
        shapes.rect(x + width * 0.32f, by, barW, barH)
        shapes.rect(x + width * 0.54f, by, barW, barH)
        UiShapes.end(batch, shapes)
    }

    private companion object {
        const val SIZE_DP = 48f
        const val MARGIN_DP = 8f
        val BACK = Color(0f, 0f, 0f, 0.4f)
        val BACK_PRESSED = Color(1f, 1f, 1f, 0.3f)
        val ICON = Color(1f, 1f, 1f, 0.9f)
    }
}
