package com.projectm.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.projectm.ProjectMGame
import com.projectm.audio.SoundId
import com.projectm.ui.ConfirmDialog
import com.projectm.ui.SettingsPanel
import com.projectm.ui.TextLabel
import com.projectm.ui.UiButton
import com.projectm.ui.UiScale
import com.projectm.ui.UpgradePanel

/**
 * 메인 메뉴 (명세서 11.6): 게임 시작 / 영구 강화 / 설정 / 종료.
 * - 영구 강화·설정은 메뉴 위에 뜨는 패널 (명세서 3장)
 * - 뒤로 가기: 열린 창이 있으면 닫고, 없으면 "게임을 종료할까요?" (명세서 3.3)
 */
class MainMenuScreen(game: ProjectMGame) : MenuScreen(game) {

    private val title = TextLabel(fonts, texts.appTitle, 3f, TITLE_COLOR)
    private val startButton = UiButton(shapes, fonts, texts.menuStart) { game.showCharacterSelect() }
    private val upgradesButton = UiButton(shapes, fonts, texts.menuUpgrades) { upgradePanel.show() }
    private val settingsButton = UiButton(shapes, fonts, texts.menuSettings) { settingsPanel.show() }
    private val quitButton = UiButton(shapes, fonts, texts.menuQuit) { askQuit() }
    private val buttons = listOf(startButton, upgradesButton, settingsButton, quitButton)

    private val settingsPanel = SettingsPanel(
        shapes, fonts, texts, game.settings,
        onChanged = { game.audio.applyVolume() },
        onClosed = { game.save() },
    )
    private val upgradePanel = UpgradePanel(
        shapes, fonts, texts, game.upgrades, game.saveData,
    ) { game.audio.play(SoundId.UpgradeBuy) } // 저장은 Upgrades.buy 가 한다
    private val confirm = ConfirmDialog(shapes, fonts, texts)

    init {
        stage.addActor(title)
        for (b in buttons) stage.addActor(b)
        stage.addActor(upgradePanel)
        stage.addActor(settingsPanel)
        stage.addActor(confirm)
    }

    private fun askQuit() {
        confirm.show(texts.quitAppConfirm) { Gdx.app.exit() }
    }

    override fun onBack() {
        when {
            confirm.isVisible -> confirm.cancel()
            settingsPanel.isVisible -> settingsPanel.hide()
            upgradePanel.isVisible -> upgradePanel.hide()
            else -> askQuit()
        }
    }

    override fun layout(w: Float, h: Float) {
        val top = h - Gdx.graphics.safeInsetTop
        val bottom = Gdx.graphics.safeInsetBottom.toFloat()
        val safeH = top - bottom
        val bw = maxOf(w * 0.3f, UiScale.dp(220f))
        val bh = maxOf(safeH * 0.12f, UiScale.dp(UiButton.MIN_HEIGHT_DP))
        val gap = safeH * 0.03f
        val cx = Gdx.graphics.safeInsetLeft + (w - Gdx.graphics.safeInsetLeft - Gdx.graphics.safeInsetRight) / 2f

        title.setBounds(cx - w / 2f, top - safeH * 0.3f, w, safeH * 0.25f)
        var y = top - safeH * 0.3f - gap - bh
        for (b in buttons) {
            b.setBounds(cx - bw / 2f, y, bw, bh)
            y -= bh + gap
        }
        settingsPanel.setBounds(0f, 0f, w, h)
        upgradePanel.setBounds(0f, 0f, w, h)
        confirm.setBounds(0f, 0f, w, h)
    }

    private companion object {
        val TITLE_COLOR: Color = Color.valueOf("FFD866")
    }
}
