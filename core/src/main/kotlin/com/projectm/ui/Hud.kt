package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.projectm.game.GameWorld

/**
 * 인게임 HUD 글자·바 (명세서 11.2).
 * - 맨 위: 화면 폭 전체 경험치 바, 오른쪽 끝에 "Lv n"
 * - 그 아래 가운데: 생존 시간 mm:ss
 * - 보스전 중에만: 생존 시간 아래 보스 HP 바, 그 아래 남은 제한 시간 (6단계)
 * 일시정지 버튼은 [PauseButton], 체력 바·화살표·회피 게이지는 캨릭터 주변(Player). 터치는 받지 않는다.
 * 노치 쪽(안전 영역 밖)에는 글자를 두지 않는다.
 * HUD에는 테스트·디버그 표시를 두지 않는다 (명세서 11.2).
 */
class Hud(
    private val world: GameWorld,
    private val shapes: ShapeRenderer,
    private val fonts: Fonts,
) : Actor() {

    private val font = fonts.font
    private val layout = GlyphLayout()

    /** 값이 바뀔 때만 글자를 새로 만든다 (매 프레임 문자열을 만들지 않도록) */
    private var shownSeconds = -1
    private var timeText = ""
    private var shownLevel = -1
    private var levelText = ""
    private var shownBossSeconds = -1
    private var bossTimeText = ""

    init {
        touchable = Touchable.disabled
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val left = x + Gdx.graphics.safeInsetLeft
        val right = x + width - Gdx.graphics.safeInsetRight
        val top = y + height - Gdx.graphics.safeInsetTop
        val barHeight = UiScale.dp(EXP_BAR_HEIGHT_DP)
        val barY = top - barHeight

        // 경험치 바 (ShapeRenderer 로 그리려고 잠깐 batch 를 끊는다)
        batch.end()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = batch.projectionMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = BAR_BACK
        shapes.rect(left, barY, right - left, barHeight)
        shapes.color = EXP_FILL
        shapes.rect(left, barY, (right - left) * world.experience.progress, barHeight)
        shapes.end()
        batch.begin()

        // 레벨: 바 오른쪽 끝, 바 안에 세로 가운데
        val level = world.experience.level
        if (level != shownLevel) {
            shownLevel = level
            levelText = "Lv $level"
        }
        font.color = Color.WHITE
        fonts.scale(LEVEL_SCALE)
        layout.setText(font, levelText)
        font.draw(
            batch, layout,
            right - layout.width - UiScale.dp(SIDE_MARGIN_DP),
            barY + (barHeight + layout.height) / 2f,
        )

        // 생존 시간: 바 아래 가운데
        val seconds = world.timer.wholeSeconds
        if (seconds != shownSeconds) {
            shownSeconds = seconds
            timeText = formatTime(seconds)
        }
        val timeTop = barY - UiScale.dp(TIME_GAP_DP)
        fonts.scale(TIME_SCALE)
        layout.setText(font, timeText)
        font.draw(batch, layout, x + (width - layout.width) / 2f, timeTop)

        val boss = world.boss
        if (world.isBossFight && boss != null) drawBoss(batch, timeTop - layout.height, boss.hpRatio)
    }

    /** 보스 HP 바와 남은 제한 시간. [aboveY] 는 생존 시간 글자의 아래쪽 */
    private fun drawBoss(batch: Batch, aboveY: Float, hpRatio: Float) {
        val barWidth = width * BOSS_BAR_WIDTH_RATIO
        val barHeight = UiScale.dp(BOSS_BAR_HEIGHT_DP)
        val barX = x + (width - barWidth) / 2f
        val barY = aboveY - UiScale.dp(BOSS_GAP_DP) - barHeight

        batch.end()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = batch.projectionMatrix
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = BAR_BACK
        shapes.rect(barX, barY, barWidth, barHeight)
        shapes.color = BOSS_FILL
        shapes.rect(barX, barY, barWidth * hpRatio.coerceIn(0f, 1f), barHeight)
        shapes.end()
        batch.begin()

        // 남은 시간은 올림 (0초가 보이는 순간 = 시간 종료)
        val seconds = kotlin.math.ceil(world.bossTimeLeft).toInt()
        if (seconds != shownBossSeconds) {
            shownBossSeconds = seconds
            bossTimeText = formatTime(seconds)
        }
        font.color = BOSS_TIME_COLOR
        fonts.scale(BOSS_TIME_SCALE)
        layout.setText(font, bossTimeText)
        font.draw(batch, layout, x + (width - layout.width) / 2f, barY - UiScale.dp(BOSS_GAP_DP))
        font.color = Color.WHITE
    }

    companion object {
        /** 일시정지 버튼이 이 바 바로 아래에 놓인다 */
        const val EXP_BAR_HEIGHT_DP = 16f
        private const val SIDE_MARGIN_DP = 8f
        private const val TIME_GAP_DP = 8f
        private const val LEVEL_SCALE = 1.1f
        private const val TIME_SCALE = 1.8f
        private val BAR_BACK = Color(0f, 0f, 0f, 0.55f)
        private val EXP_FILL: Color = Color.valueOf("5BC0EB")
        private const val BOSS_BAR_WIDTH_RATIO = 0.4f
        private const val BOSS_BAR_HEIGHT_DP = 10f
        private const val BOSS_GAP_DP = 6f
        private const val BOSS_TIME_SCALE = 1.3f
        private val BOSS_FILL: Color = Color.valueOf("C83C3C")
        private val BOSS_TIME_COLOR: Color = Color.valueOf("FFD27A")

        fun formatTime(totalSeconds: Int): String {
            val m = totalSeconds / 60
            val s = totalSeconds % 60
            return (if (m < 10) "0$m" else "$m") + ":" + (if (s < 10) "0$s" else "$s")
        }
    }
}
