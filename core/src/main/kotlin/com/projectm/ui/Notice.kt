package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.projectm.data.PassiveData
import com.projectm.data.WeaponData
import com.projectm.progression.LevelUpChoice

/**
 * 보물상자 알림 (명세서 5.5). 상자를 먹으면 게임은 멈추지 않고 보상이 바로 적용되며,
 * 화면 위쪽(생존 시간 아래)에 [showTime] 초 동안 짧은 글을 띄운다. 터치는 받지 않는다.
 * 예: "진화! 폭풍 단검", "단검 Lv 4". 새 알림이 오면 이전 것을 바꾼다.
 */
class Notice(
    private val fonts: Fonts,
    private val texts: Texts,
    private val weapons: WeaponData,
    private val passives: PassiveData,
    private val showTime: Float,
    private val fallbackSouls: Int,
) : Actor() {

    private val font = fonts.font
    private val layout = GlyphLayout()
    private val color = Color(Color.WHITE)

    private var text = ""
    private var timeLeft = 0f
    private var evolved = false

    init {
        touchable = Touchable.disabled
    }

    /** 상자 보상 [reward]를 알린다 */
    fun show(reward: LevelUpChoice) {
        evolved = reward.kind == LevelUpChoice.Kind.Evolve
        text = when (reward.kind) {
            LevelUpChoice.Kind.Evolve -> texts.evolvedNotice(texts.evolutionName(weapons.info(reward.weapon!!)))
            LevelUpChoice.Kind.WeaponUp -> texts.levelText(texts.name(weapons.info(reward.weapon!!)), reward.toLevel)
            LevelUpChoice.Kind.PassiveUp -> texts.levelText(texts.name(passives[reward.passive!!]), reward.toLevel)
            else -> texts.soulsDesc(fallbackSouls)
        }
        timeLeft = showTime
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (timeLeft > 0f) timeLeft -= delta
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        if (timeLeft <= 0f) return
        val top = y + height - Gdx.graphics.safeInsetTop - UiScale.dp(TOP_OFFSET_DP)
        // 마지막 FADE_TIME 동안 서서히 사라진다
        color.set(if (evolved) EVOLVE_COLOR else Color.WHITE)
        color.a = (timeLeft / FADE_TIME).coerceIn(0f, 1f)
        font.color = color
        fonts.scale(TEXT_SCALE)
        layout.setText(font, text)
        font.draw(batch, layout, x + (width - layout.width) / 2f, top)
        font.color = Color.WHITE // 공용 글꼴이라 되돌려 둔다
    }

    private companion object {
        /** 경험치 바(16dp)·생존 시간·보스 HP 바·남은 시간 아래 */
        const val TOP_OFFSET_DP = 104f
        const val TEXT_SCALE = 1.5f
        const val FADE_TIME = 0.4f
        val EVOLVE_COLOR: Color = Color.valueOf("FF8AD8")
    }
}
