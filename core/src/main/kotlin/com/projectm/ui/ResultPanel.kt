package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/**
 * 결과 화면 (명세서 11.5): 승리/패배, 걸린 시간, 처치 수, 획득 소울, "메인 메뉴로" 버튼.
 * 걸린 시간: 승리는 보스 처치 시각, 패배는 사망·시간 초과·나가기 시각 (결과가 정해진 프레임의 시간).
 * 소울을 보유 소울에 더하고 저장하는 것은 8단계.
 */
class ResultPanel(
    shapes: ShapeRenderer,
    fonts: Fonts,
    private val texts: Texts,
    onMainMenu: () -> Unit,
) : Panel(shapes, DIM) {

    private val title = TextLabel(fonts, "", 3f)
    private val time = TextLabel(fonts, "", 1.5f)
    private val kills = TextLabel(fonts, "", 1.5f)
    private val souls = TextLabel(fonts, "", 1.5f, SOUL_COLOR)
    private val menuButton = UiButton(shapes, fonts, texts.toMainMenu, onClick = onMainMenu)

    init {
        addActor(title)
        addActor(time)
        addActor(kills)
        addActor(souls)
        addActor(menuButton)
    }

    /** 결과가 정해질 때 한 번 부른다 */
    fun show(victory: Boolean, seconds: Int, killCount: Int, soulCount: Int) {
        title.text = if (victory) texts.victory else texts.defeat
        title.textColor.set(if (victory) VICTORY_COLOR else DEFEAT_COLOR)
        time.text = texts.resultTime(Hud.formatTime(seconds))
        kills.text = texts.resultKills(killCount)
        souls.text = texts.resultSouls(soulCount)
        menuButton.resetPress()
        isVisible = true
        toFront()
    }

    override fun layoutPanel() {
        centerBox(width * 0.5f, height * 0.8f)
        val box = backdrop.box
        val pad = UiScale.dp(20f)
        val innerW = box.width - pad * 2f
        val bh = buttonHeight(0.12f)
        val titleH = box.height * 0.26f
        var top = box.y + box.height - pad
        title.setBounds(box.x + pad, top - titleH, innerW, titleH)
        top -= titleH
        val lineH = (top - (box.y + pad * 2f + bh)) / 3f
        time.setBounds(box.x + pad, top - lineH, innerW, lineH)
        kills.setBounds(box.x + pad, top - lineH * 2f, innerW, lineH)
        souls.setBounds(box.x + pad, top - lineH * 3f, innerW, lineH)
        menuButton.setBounds(box.x + box.width / 2f - innerW * 0.35f, box.y + pad, innerW * 0.7f, bh)
    }

    private companion object {
        const val DIM = 0.7f
        val VICTORY_COLOR: Color = Color.valueOf("FFD866")
        val DEFEAT_COLOR: Color = Color.valueOf("E05555")
        val SOUL_COLOR: Color = Color.valueOf("C8A0FF")
    }
}
