package com.projectm.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.utils.Align

/**
 * 캐릭터 선택 버튼 (명세서 11.6): 몸 색 원, 이름, 시작 무기. 탭하면 [onClick].
 */
class CharacterCard(
    private val shapes: ShapeRenderer,
    private val fonts: Fonts,
    private val bodyColor: Color,
    private val name: String,
    private val startWeapon: String,
    onClick: () -> Unit,
) : Actor() {

    private val layout = GlyphLayout()
    private val press = PressListener({ isVisible }, onClick)

    init {
        addListener(press)
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val cx = x + width / 2f
        val circleY = y + height * 0.62f
        val r = minOf(width, height) * 0.18f

        UiShapes.begin(batch, shapes)
        UiShapes.box(
            shapes, x, y, width, height, UiScale.dp(BORDER_DP),
            if (press.isPressed) BORDER_PRESSED else BORDER, if (press.isPressed) FILL_PRESSED else FILL,
        )
        // 인게임과 같은 모양: 어두운 테두리 + 몸 색 원 (명세서 13장)
        shapes.color = BODY_BORDER
        shapes.circle(cx, circleY, r, 40)
        shapes.color = bodyColor
        shapes.circle(cx, circleY, r * (1f - BODY_BORDER_RATIO), 40)
        UiShapes.end(batch, shapes)

        fonts.scale(NAME_SCALE)
        layout.setText(fonts.font, name, Color.WHITE, width, Align.center, false)
        fonts.font.draw(batch, layout, x, y + height * 0.3f + layout.height / 2f)
        fonts.scale(WEAPON_SCALE)
        layout.setText(fonts.font, startWeapon, WEAPON_COLOR, width, Align.center, true)
        fonts.font.draw(batch, layout, x, y + height * 0.14f + layout.height / 2f)
    }

    private companion object {
        const val BORDER_DP = 3f
        const val NAME_SCALE = 2f
        const val WEAPON_SCALE = 1.2f
        /** 인게임 플레이어: 반경 0.3u 중 테두리 0.05u */
        const val BODY_BORDER_RATIO = 0.05f / 0.3f
        val FILL: Color = Color.valueOf("2A3140")
        val FILL_PRESSED: Color = Color.valueOf("3D4760")
        val BORDER: Color = Color.valueOf("8A94A8")
        val BORDER_PRESSED: Color = Color.valueOf("FFD866")
        val BODY_BORDER: Color = Color.valueOf("2B2F36")
        val WEAPON_COLOR: Color = Color.valueOf("C8D0E0")
    }
}
