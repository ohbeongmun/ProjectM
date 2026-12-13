package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener

/**
 * 볼륨 슬라이더 (명세서 11.6): 왼쪽에 이름, 오른쪽에 막대. 막대를 누르거나 끌면 0~1 로 바뀐다.
 * 값이 바뀔 때마다 [onChange].
 */
class VolumeSlider(
    private val shapes: ShapeRenderer,
    private val fonts: Fonts,
    private val label: String,
    private val onChange: (Float) -> Unit,
) : Actor() {

    var value = 1f
    private val layout = GlyphLayout()
    private var percentShown = -1
    private var percentText = ""

    init {
        addListener(object : InputListener() {
            override fun touchDown(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                setFrom(x)
                return true
            }

            override fun touchDragged(event: InputEvent, x: Float, y: Float, pointer: Int) = setFrom(x)
        })
    }

    private val trackLeft: Float get() = width * LABEL_RATIO
    private val trackWidth: Float get() = width * (1f - LABEL_RATIO - PERCENT_RATIO)

    private fun setFrom(localX: Float) {
        val v = ((localX - trackLeft) / trackWidth).coerceIn(0f, 1f)
        if (v != value) {
            value = v
            onChange(v)
        }
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val cy = y + height / 2f
        val tx = x + trackLeft
        val tw = trackWidth
        val th = UiScale.dp(TRACK_DP)
        val knob = UiScale.dp(KNOB_DP)

        UiShapes.begin(batch, shapes)
        shapes.color = TRACK
        shapes.rect(tx, cy - th / 2f, tw, th)
        shapes.color = FILL
        shapes.rect(tx, cy - th / 2f, tw * value, th)
        shapes.color = Color.WHITE
        shapes.circle(tx + tw * value, cy, knob, 24)
        UiShapes.end(batch, shapes)

        fonts.scale(TEXT_SCALE)
        layout.setText(fonts.font, label)
        fonts.font.color = Color.WHITE
        fonts.font.draw(batch, layout, x, cy + layout.height / 2f)

        val percent = Math.round(value * 100f)
        if (percent != percentShown) {
            percentShown = percent
            percentText = "$percent%"
        }
        layout.setText(fonts.font, percentText)
        fonts.font.draw(batch, layout, x + width - layout.width, cy + layout.height / 2f)
    }

    private companion object {
        const val LABEL_RATIO = 0.28f
        const val PERCENT_RATIO = 0.16f
        const val TRACK_DP = 6f
        const val KNOB_DP = 11f
        const val TEXT_SCALE = 1.3f
        val TRACK: Color = Color.valueOf("444A57")
        val FILL: Color = Color.valueOf("5BC0EB")
    }
}
