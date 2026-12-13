package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.Align
import com.projectm.data.PassiveData
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.progression.Inventory

/**
 * 조합표 (명세서 11.3): 5.4 진화표를 글자 목록으로. 보유 항목을 강조한다.
 * - 무기와 짝 패시브를 둘 다 가짐: 노랑 / 하나만: 흰색 / 없음: 회색 / 이미 진화: 분홍
 */
class RecipePanel(
    shapes: ShapeRenderer,
    fonts: Fonts,
    private val texts: Texts,
    private val weapons: WeaponData,
    private val passives: PassiveData,
) : Panel(shapes) {

    private val title = TextLabel(fonts, texts.recipesTitle, 2f)
    private val hint = TextLabel(fonts, texts.recipesHint, 1.1f, HINT_COLOR)
    private val lines = WeaponId.entries.map { TextLabel(fonts, "", 1.3f, Color.WHITE, Align.left) }
    private val closeButton = UiButton(shapes, fonts, texts.close) { hide() }

    init {
        addActor(title)
        addActor(hint)
        for (l in lines) addActor(l)
        addActor(closeButton)
    }

    fun show(inventory: Inventory) {
        for (i in WeaponId.entries.indices) {
            val id = WeaponId.entries[i]
            val info = weapons.info(id)
            val passive = passives[info.pairPassive]
            val weapon = inventory.weapon(id)
            val hasPassive = inventory.passiveLevel(info.pairPassive) > 0
            val label = lines[i]
            label.text = texts.recipe(texts.name(info), texts.name(passive), texts.evolutionName(info))
            label.textColor.set(
                when {
                    weapon != null && weapon.isEvolved -> EVOLVED
                    weapon != null && hasPassive -> BOTH
                    weapon != null || hasPassive -> ONE
                    else -> NONE
                },
            )
        }
        closeButton.resetPress()
        isVisible = true
        toFront()
    }

    fun hide() {
        isVisible = false
    }

    override fun layoutPanel() {
        centerBox(width * 0.7f, height * 0.85f)
        val box = backdrop.box
        val pad = UiScale.dp(20f)
        val innerW = box.width - pad * 2f
        val bh = buttonHeight(0.11f)
        val titleH = box.height * 0.14f
        val hintH = box.height * 0.08f
        var top = box.y + box.height - pad
        title.setBounds(box.x + pad, top - titleH, innerW, titleH)
        top -= titleH
        hint.setBounds(box.x + pad, top - hintH, innerW, hintH)
        top -= hintH + pad / 2f
        val listBottom = box.y + pad * 2f + bh
        val lineH = (top - listBottom) / lines.size
        for (i in lines.indices) {
            lines[i].setBounds(box.x + pad * 2f, top - lineH * (i + 1), innerW - pad * 2f, lineH)
        }
        closeButton.setBounds(box.x + box.width / 2f - innerW / 4f, box.y + pad, innerW / 2f, bh)
    }

    private companion object {
        val HINT_COLOR: Color = Color.valueOf("B79CFF")
        val BOTH: Color = Color.valueOf("FFD866")
        val ONE: Color = Color.WHITE
        val NONE: Color = Color.valueOf("7A8090")
        val EVOLVED: Color = Color.valueOf("FF8AD8")
    }
}
