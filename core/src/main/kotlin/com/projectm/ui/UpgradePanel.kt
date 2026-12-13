package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.data.UpgradeId
import com.projectm.meta.SaveData
import com.projectm.meta.Upgrades

/**
 * 영구 강화 패널 (명세서 10.2): 위에 보유 소울, 강화 6개를 카드로 (3×2).
 * 카드: 이름, 단계 n/3, 효과(지금 → 다음), 구매 버튼(다음 비용).
 * 소울이 부족하거나 최대 단계면 구매 버튼이 어둡고 눌리지 않는다. 초기화(환불) 없음.
 */
class UpgradePanel(
    shapes: ShapeRenderer,
    private val fonts: Fonts,
    private val texts: Texts,
    private val upgrades: Upgrades,
    private val saveData: SaveData,
    private val onBought: () -> Unit,
) : Panel(shapes) {

    private val title = TextLabel(fonts, texts.upgradesTitle, 2f)
    private val souls = TextLabel(fonts, "", 1.4f, SOUL_COLOR)

    private inner class Card(val id: UpgradeId) {
        val box = CardBox(shapes)
        val name = TextLabel(fonts, texts.name(upgrades.data[id]), 1.3f)
        val level = TextLabel(fonts, "", 1.1f, LEVEL_COLOR)
        val effect = TextLabel(fonts, "", 1.1f, EFFECT_COLOR)
        val buy = UiButton(shapes, fonts, "", 1.1f) { buy(id) }
    }

    private val cards = UpgradeId.entries.map { Card(it) }
    private val closeButton = UiButton(shapes, fonts, texts.close) { hide() }

    init {
        addActor(title)
        addActor(souls)
        for (c in cards) {
            addActor(c.box)
            addActor(c.name)
            addActor(c.level)
            addActor(c.effect)
            addActor(c.buy)
        }
        addActor(closeButton)
    }

    fun show() {
        refresh()
        for (c in cards) c.buy.resetPress()
        closeButton.resetPress()
        isVisible = true
        toFront()
    }

    fun hide() {
        isVisible = false
    }

    private fun buy(id: UpgradeId) {
        if (upgrades.buy(id)) {
            onBought()
            refresh()
        }
    }

    /** 글자와 버튼 상태를 지금 값으로 (열 때와 살 때만) */
    private fun refresh() {
        souls.text = texts.ownedSouls(saveData.souls)
        val max = upgrades.data.maxLevel
        for (c in cards) {
            val info = upgrades.data[c.id]
            val lv = upgrades.level(c.id)
            c.level.text = texts.upgradeLevel(lv, max)
            val now = texts.upgradeEffect(info, upgrades.totalAt(c.id, lv))
            c.effect.text = if (upgrades.isMaxLevel(c.id)) now else now + ARROW + texts.upgradeEffect(info, upgrades.totalAt(c.id, lv + 1))
            c.buy.text = if (upgrades.isMaxLevel(c.id)) texts.maxed else texts.buy(upgrades.nextCost(c.id))
            c.buy.enabled = upgrades.canBuy(c.id)
        }
    }

    override fun layoutPanel() {
        centerBox(width * 0.85f, height * 0.9f)
        val box = backdrop.box
        val pad = UiScale.dp(16f)
        val innerW = box.width - pad * 2f
        val titleH = box.height * 0.11f
        val bh = buttonHeight(0.1f)
        var top = box.y + box.height - pad
        title.setBounds(box.x + pad, top - titleH, innerW * 0.6f, titleH)
        souls.setBounds(box.x + pad + innerW * 0.6f, top - titleH, innerW * 0.4f, titleH)
        top -= titleH + pad / 2f

        val gridBottom = box.y + pad * 2f + bh
        val cols = 3
        val rows = (cards.size + cols - 1) / cols
        val gap = UiScale.dp(10f)
        val cardW = (innerW - gap * (cols - 1)) / cols
        val cardH = (top - gridBottom - gap * (rows - 1)) / rows
        val cardPad = UiScale.dp(8f)
        val buyH = maxOf(UiScale.dp(UiButton.MIN_HEIGHT_DP), cardH * 0.3f)
        val lineH = (cardH - buyH - cardPad * 3f) / 3f
        for (i in cards.indices) {
            val c = cards[i]
            val cx = box.x + pad + (i % cols) * (cardW + gap)
            val cy = top - (i / cols + 1) * cardH - (i / cols) * gap
            c.box.setBounds(cx, cy, cardW, cardH)
            var ly = cy + cardH - cardPad
            c.name.setBounds(cx + cardPad, ly - lineH, cardW - cardPad * 2f, lineH)
            ly -= lineH
            c.level.setBounds(cx + cardPad, ly - lineH, cardW - cardPad * 2f, lineH)
            ly -= lineH
            c.effect.setBounds(cx + cardPad, ly - lineH, cardW - cardPad * 2f, lineH)
            c.buy.setBounds(cx + cardPad, cy + cardPad, cardW - cardPad * 2f, buyH)
        }
        closeButton.setBounds(box.x + box.width / 2f - innerW / 6f, box.y + pad, innerW / 3f, bh)
    }

    private companion object {
        const val ARROW = "  ->  "
        val SOUL_COLOR: Color = Color.valueOf("C8A0FF")
        val LEVEL_COLOR: Color = Color.valueOf("9FE0A0")
        val EFFECT_COLOR: Color = Color.valueOf("E0E4EC")
    }
}
