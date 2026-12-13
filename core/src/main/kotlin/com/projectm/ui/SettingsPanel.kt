package com.projectm.ui

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.meta.Settings

/**
 * 설정 창 (명세서 11.6): 배경음·효과음 볼륨, 진동 켜기/끄기, 닫기.
 * 메인 메뉴와 일시정지 창이 함께 쓴다. 값은 바로 [settings] 에 반영하고 [onChanged] 를 부른다 (볼륨 즉시 적용).
 * 창이 닫히면 [onClosed] (저장). 슬라이더를 끌 때마다 파일을 쓰지 않기 위해서다.
 */
class SettingsPanel(
    shapes: ShapeRenderer,
    fonts: Fonts,
    private val texts: Texts,
    private val settings: Settings,
    private val onChanged: () -> Unit,
    private val onClosed: () -> Unit,
) : Panel(shapes) {

    private val title = TextLabel(fonts, texts.settingsTitle, 2f)
    private val bgm = VolumeSlider(shapes, fonts, texts.bgmVolume) { settings.bgmVolume = it; onChanged() }
    private val sfx = VolumeSlider(shapes, fonts, texts.sfxVolume) { settings.sfxVolume = it; onChanged() }
    private val vibration = UiButton(shapes, fonts, "") { toggleVibration() }
    private val closeButton = UiButton(shapes, fonts, texts.close) { hide() }

    init {
        addActor(title)
        addActor(bgm)
        addActor(sfx)
        addActor(vibration)
        addActor(closeButton)
    }

    fun show() {
        bgm.value = settings.bgmVolume
        sfx.value = settings.sfxVolume
        updateVibrationText()
        vibration.resetPress()
        closeButton.resetPress()
        isVisible = true
        toFront()
    }

    fun hide() {
        if (!isVisible) return
        isVisible = false
        onClosed()
    }

    private fun toggleVibration() {
        settings.vibration = !settings.vibration
        updateVibrationText()
        onChanged()
    }

    private fun updateVibrationText() {
        vibration.text = if (settings.vibration) texts.vibrationOn else texts.vibrationOff
    }

    override fun layoutPanel() {
        centerBox(width * 0.55f, height * 0.8f)
        val box = backdrop.box
        val pad = UiScale.dp(20f)
        val innerW = box.width - pad * 2f
        val rowH = buttonHeight(0.11f)
        val gap = (box.height - pad * 2f - rowH * 5f) / 4f
        var top = box.y + box.height - pad
        fun next(): Float {
            top -= rowH
            val y = top
            top -= gap
            return y
        }
        title.setBounds(box.x + pad, next(), innerW, rowH)
        bgm.setBounds(box.x + pad, next(), innerW, rowH)
        sfx.setBounds(box.x + pad, next(), innerW, rowH)
        vibration.setBounds(box.x + pad, next(), innerW, rowH)
        closeButton.setBounds(box.x + box.width / 2f - innerW / 4f, next(), innerW / 2f, rowH)
    }
}
