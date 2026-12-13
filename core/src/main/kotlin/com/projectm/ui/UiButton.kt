package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.utils.Align

/**
 * 글자 버튼 (사각형 + 가운데 글자). 높이는 최소 48dp 로 배치한다 (명세서 2장).
 * [enabled] 가 false 면 어둡게 그리고 눌리지 않는다.
 */
class UiButton(
    private val shapes: ShapeRenderer,
    private val fonts: Fonts,
    var text: String,
    var textScale: Float = DEFAULT_TEXT_SCALE,
    onClick: () -> Unit,
) : Actor() {

    var enabled = true
    private val layout = GlyphLayout()
    private val press = PressListener({ enabled && isVisible }, onClick)

    init {
        addListener(press)
    }

    fun resetPress() = press.reset()

    override fun draw(batch: Batch, parentAlpha: Float) {
        UiShapes.begin(batch, shapes)
        val fill = when {
            !enabled -> FILL_DISABLED
            press.isPressed -> FILL_PRESSED
            else -> FILL
        }
        UiShapes.box(shapes, x, y, width, height, UiScale.dp(BORDER_DP), if (enabled) BORDER else BORDER_DISABLED, fill)
        UiShapes.end(batch, shapes)

        fonts.scale(textScale)
        layout.setText(fonts.font, text, if (enabled) Color.WHITE else TEXT_DISABLED, width, Align.center, false)
        fonts.font.draw(batch, layout, x, y + (height + layout.height) / 2f)
    }

    companion object {
        const val DEFAULT_TEXT_SCALE = 1.4f
        /** 누르는 것의 최소 크기 (명세서 2장) */
        const val MIN_HEIGHT_DP = 48f
        private const val BORDER_DP = 2f
        private val FILL: Color = Color.valueOf("2A3140")
        private val FILL_PRESSED: Color = Color.valueOf("3D4760")
        private val FILL_DISABLED: Color = Color.valueOf("1E222B")
        private val BORDER: Color = Color.valueOf("8A94A8")
        private val BORDER_DISABLED: Color = Color.valueOf("444A57")
        private val TEXT_DISABLED: Color = Color.valueOf("6A7080")
    }
}
