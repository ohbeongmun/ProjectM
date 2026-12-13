package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.utils.Align
import com.projectm.data.PassiveData
import com.projectm.data.WeaponData
import com.projectm.progression.Inventory

/**
 * 일시정지 창 위쪽의 보유 무기·패시브 칸 (명세서 11.3): 색 사각형 + 이름 + 레벨.
 * 무기를 먼저, 그 뒤에 패시브를 얻은 순서대로 놓는다. 빈 칸은 테두리만.
 * 글자는 창을 열 때([refresh]) 한 번만 만든다.
 */
class SlotsView(
    private val shapes: ShapeRenderer,
    private val fonts: Fonts,
    private val texts: Texts,
    private val weapons: WeaponData,
    private val passives: PassiveData,
    slotCount: Int,
) : Actor() {

    private val count = slotCount
    private val names = Array(count) { "" }
    private val levels = Array(count) { "" }
    private val colors = arrayOfNulls<Color>(count)
    private val evolved = BooleanArray(count)
    private val layout = GlyphLayout()

    init {
        touchable = Touchable.disabled
    }

    fun refresh(inventory: Inventory) {
        var i = 0
        for (w in 0 until inventory.weapons.size) {
            if (i >= count) break
            val weapon = inventory.weapons[w]
            val info = weapons.info(weapon.id)
            evolved[i] = weapon.isEvolved
            names[i] = if (weapon.isEvolved) texts.evolutionName(info) else texts.name(info)
            levels[i] = if (weapon.isEvolved) texts.evolvedTag else "Lv ${weapon.level}"
            colors[i] = info.color
            i++
        }
        for (p in 0 until inventory.passiveOrder.size) {
            if (i >= count) break
            val id = inventory.passiveOrder[p]
            val info = passives[id]
            evolved[i] = false
            names[i] = texts.name(info)
            levels[i] = "Lv ${inventory.passiveLevel(id)}"
            colors[i] = info.color
            i++
        }
        while (i < count) {
            names[i] = ""
            levels[i] = ""
            colors[i] = null
            evolved[i] = false
            i++
        }
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val gap = UiScale.dp(GAP_DP)
        val slotW = (width - gap * (count - 1)) / count
        val square = minOf(slotW * 0.5f, height * 0.42f)
        val squareY = y + height - square - UiScale.dp(6f)

        UiShapes.begin(batch, shapes)
        for (i in 0 until count) {
            val sx = x + i * (slotW + gap)
            UiShapes.box(shapes, sx, y, slotW, height, UiScale.dp(BORDER_DP), BORDER, FILL)
            val c = colors[i] ?: continue
            shapes.color = c
            shapes.rect(sx + (slotW - square) / 2f, squareY, square, square)
        }
        UiShapes.end(batch, shapes)

        for (i in 0 until count) {
            if (names[i].isEmpty()) continue
            val sx = x + i * (slotW + gap)
            fonts.scale(NAME_SCALE)
            layout.setText(fonts.font, names[i], Color.WHITE, slotW - UiScale.dp(4f), Align.center, true)
            fonts.font.draw(batch, layout, sx + UiScale.dp(2f), squareY - UiScale.dp(6f))
            fonts.scale(LEVEL_SCALE)
            layout.setText(fonts.font, levels[i], if (evolved[i]) EVOLVE_COLOR else LEVEL_COLOR, slotW, Align.center, false)
            fonts.font.draw(batch, layout, sx, y + UiScale.dp(6f) + layout.height)
        }
    }

    private companion object {
        const val GAP_DP = 8f
        const val BORDER_DP = 2f
        const val NAME_SCALE = 1.0f
        const val LEVEL_SCALE = 1.0f
        val FILL: Color = Color.valueOf("2A3140")
        val BORDER: Color = Color.valueOf("5A6478")
        val LEVEL_COLOR: Color = Color.valueOf("9FE0A0")
        val EVOLVE_COLOR: Color = Color.valueOf("FF8AD8")
    }
}
