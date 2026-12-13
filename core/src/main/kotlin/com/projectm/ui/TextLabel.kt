package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.utils.Align

/**
 * 글자 한 덩어리. 자기 영역 안에서 가로 [align], 세로 가운데에 그린다. 폭을 넘으면 줄을 바꾼다.
 * 터치는 받지 않는다.
 */
class TextLabel(
    private val fonts: Fonts,
    var text: String = "",
    var textScale: Float = 1.2f,
    color: Color = Color.WHITE,
    private val align: Int = Align.center,
) : Actor() {

    private val layout = GlyphLayout()
    val textColor = Color(color)

    init {
        touchable = Touchable.disabled
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        if (text.isEmpty()) return
        fonts.scale(textScale)
        layout.setText(fonts.font, text, textColor, width, align, true)
        fonts.font.draw(batch, layout, x, y + (height + layout.height) / 2f)
    }
}
