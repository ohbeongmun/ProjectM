package com.projectm.screens

import com.badlogic.gdx.Gdx
import com.projectm.ProjectMGame
import com.projectm.ui.CharacterCard
import com.projectm.ui.TextLabel
import com.projectm.ui.UiButton
import com.projectm.ui.UiScale

/**
 * 캐릭터 선택 (명세서 11.6): 암살자·마법사 카드 2장. 탭하면 바로 시작.
 * 뒤로 가기·"뒤로" 버튼: 메인 메뉴로 (명세서 3.3).
 */
class CharacterSelectScreen(game: ProjectMGame) : MenuScreen(game) {

    private val title = TextLabel(fonts, texts.selectTitle, 2.2f)
    private val cards = game.balance.characters.map { c ->
        CharacterCard(
            shapes, fonts, c.color, texts.name(c),
            texts.startWeapon(texts.name(game.weaponData.info(c.startWeapon))),
        ) { game.startRun(c.id) }
    }
    private val backButton = UiButton(shapes, fonts, texts.back) { onBack() }

    init {
        stage.addActor(title)
        for (c in cards) stage.addActor(c)
        stage.addActor(backButton)
    }

    override fun onBack() = game.showMainMenu()

    override fun layout(w: Float, h: Float) {
        val left = Gdx.graphics.safeInsetLeft.toFloat()
        val right = w - Gdx.graphics.safeInsetRight
        val top = h - Gdx.graphics.safeInsetTop
        val bottom = Gdx.graphics.safeInsetBottom.toFloat()
        val safeW = right - left
        val safeH = top - bottom
        val cx = left + safeW / 2f

        title.setBounds(left, top - safeH * 0.18f, safeW, safeH * 0.15f)

        val cardW = safeW * 0.28f
        val cardH = safeH * 0.55f
        val gap = safeW * 0.06f
        val total = cardW * cards.size + gap * (cards.size - 1)
        val cardY = bottom + safeH * 0.2f
        for (i in cards.indices) {
            cards[i].setBounds(cx - total / 2f + i * (cardW + gap), cardY, cardW, cardH)
        }

        val margin = UiScale.dp(16f)
        val bh = UiScale.dp(UiButton.MIN_HEIGHT_DP)
        backButton.setBounds(left + margin, bottom + margin, UiScale.dp(120f), bh)
    }
}
