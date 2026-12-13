package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.projectm.game.GameWorld

/**
 * FPS·적 수 표시 (명세서 11.4 토글, 디버그 빌드 전용). 화면 왼쪽 위에 작게.
 * 성능 측정용으로 적 탄 수도 같이 보인다. HUD(Hud)와는 따로 둔다 (11.2: HUD 에 디버그 표시 X).
 * 값이 바뀔 때만 글자를 다시 채우고, StringBuilder 를 재사용해 새 문자열을 만들지 않는다.
 */
class DebugStats(
    private val world: GameWorld,
    private val fonts: Fonts,
    private val texts: Texts,
) : Actor() {

    private val layout = GlyphLayout()
    private val sb = StringBuilder(48)
    private var shownFps = -1
    private var shownEnemies = -1
    private var shownBullets = -1

    init {
        touchable = Touchable.disabled
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val fps = Gdx.graphics.framesPerSecond
        val enemies = world.enemies.size
        val bullets = world.enemyBulletCount
        if (fps != shownFps || enemies != shownEnemies || bullets != shownBullets) {
            shownFps = fps
            shownEnemies = enemies
            shownBullets = bullets
            sb.setLength(0)
            sb.append("FPS ").append(fps)
                .append("   ").append(texts.statsEnemies).append(' ').append(enemies)
                .append("   ").append(texts.statsBullets).append(' ').append(bullets)
        }
        fonts.scale(TEXT_SCALE)
        layout.setText(fonts.font, sb, COLOR, 0f, com.badlogic.gdx.utils.Align.left, false)
        // 경험치 바 아래, 안전 영역 안 왼쪽
        val left = x + Gdx.graphics.safeInsetLeft + UiScale.dp(MARGIN_DP)
        val top = y + height - Gdx.graphics.safeInsetTop - UiScale.dp(Hud.EXP_BAR_HEIGHT_DP + MARGIN_DP)
        fonts.font.draw(batch, layout, left, top)
    }

    private companion object {
        const val TEXT_SCALE = 1.0f
        const val MARGIN_DP = 6f
        val COLOR: Color = Color.valueOf("FFFF80")
    }
}
