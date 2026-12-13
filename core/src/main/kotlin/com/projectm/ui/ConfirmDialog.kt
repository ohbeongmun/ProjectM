package com.projectm.ui

import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/**
 * 확인 창: 문구 + "예" / "아니오". 뒤로 가기는 "아니오"와 같다 ([cancel]).
 */
class ConfirmDialog(
    shapes: ShapeRenderer,
    fonts: Fonts,
    texts: Texts,
) : Panel(shapes, DIM) {

    private val message = TextLabel(fonts, textScale = 1.5f)
    private var onYes: (() -> Unit)? = null
    private val yesButton = UiButton(shapes, fonts, texts.yes) { confirm() }
    private val noButton = UiButton(shapes, fonts, texts.no) { cancel() }

    init {
        addActor(message)
        addActor(yesButton)
        addActor(noButton)
    }

    fun show(text: String, onYes: () -> Unit) {
        message.text = text
        this.onYes = onYes
        yesButton.resetPress()
        noButton.resetPress()
        isVisible = true
        toFront()
    }

    fun cancel() {
        isVisible = false
        onYes = null
    }

    private fun confirm() {
        val action = onYes
        cancel()
        action?.invoke()
    }

    override fun layoutPanel() {
        centerBox(width * 0.5f, height * 0.42f)
        val box = backdrop.box
        val pad = UiScale.dp(16f)
        val bh = buttonHeight(0.11f)
        val bw = (box.width - pad * 3f) / 2f
        yesButton.setBounds(box.x + pad, box.y + pad, bw, bh)
        noButton.setBounds(box.x + pad * 2f + bw, box.y + pad, bw, bh)
        message.setBounds(box.x + pad, box.y + pad * 2f + bh, box.width - pad * 2f, box.height - pad * 3f - bh)
    }

    private companion object {
        const val DIM = 0.5f
    }
}
