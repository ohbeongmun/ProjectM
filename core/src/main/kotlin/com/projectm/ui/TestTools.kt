package com.projectm.ui

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.game.DevOptions

/**
 * 테스트 영역 (명세서 11.4 축소판, 디버그 빌드 전용). 일시정지 창의 "테스트" 버튼으로 펼친다.
 * - 토글 (판이 바뀌어도 유지): 무적, FPS·적 수 표시. 누르면 바로 [options] 에 반영
 * - 버튼 (여러 번 누를 수 있음): 시간 +1분, 보스 즉시 소환.
 *   누른 횟수만 세어 두고, 일시정지를 풀고 재개할 때 GameScreen 이 적용한 뒤 [clearPending] 한다
 */
class TestTools(
    shapes: ShapeRenderer,
    fonts: Fonts,
    private val texts: Texts,
    private val options: DevOptions,
    private val onOptionsChanged: () -> Unit,
) : Panel(shapes) {

    /** 재개할 때 적용할 횟수 */
    var pendingMinutes = 0
        private set
    var pendingBoss = false
        private set

    private val title = TextLabel(fonts, texts.testTitle, 1.8f)
    private val invincible = UiButton(shapes, fonts, "", TEXT_SCALE) {
        options.invincible = !options.invincible
        refreshTexts()
        onOptionsChanged()
    }
    private val stats = UiButton(shapes, fonts, "", TEXT_SCALE) {
        options.showStats = !options.showStats
        refreshTexts()
        onOptionsChanged()
    }
    private val addMinute = UiButton(shapes, fonts, "", TEXT_SCALE) { pendingMinutes++; refreshTexts() }
    private val summonBoss = UiButton(shapes, fonts, "", TEXT_SCALE) { pendingBoss = true; refreshTexts() }
    private val closeButton = UiButton(shapes, fonts, texts.close, TEXT_SCALE) { hide() }

    /** 2열 배치 순서. 닫기는 맨 아래 가운데 */
    private val grid = listOf(invincible, stats, addMinute, summonBoss)

    init {
        addActor(title)
        for (b in grid) addActor(b)
        addActor(closeButton)
        refreshTexts()
    }

    fun show() {
        refreshTexts()
        for (b in grid) b.resetPress()
        closeButton.resetPress()
        isVisible = true
        toFront()
    }

    fun hide() {
        isVisible = false
    }

    fun clearPending() {
        pendingMinutes = 0
        pendingBoss = false
        refreshTexts()
    }

    /** 버튼을 눌렀을 때만 문구를 다시 만든다 (매 프레임 X) */
    private fun refreshTexts() {
        invincible.text = if (options.invincible) texts.testInvincibleOn else texts.testInvincibleOff
        stats.text = if (options.showStats) texts.testStatsOn else texts.testStatsOff
        addMinute.text = texts.withCount(texts.testAddMinute, pendingMinutes)
        summonBoss.text = texts.withCount(texts.testSummonBoss, if (pendingBoss) 1 else 0)
    }

    override fun layoutPanel() {
        centerBox(width * 0.65f, height * 0.75f)
        val box = backdrop.box
        val pad = UiScale.dp(16f)
        val gap = UiScale.dp(10f)
        val innerW = box.width - pad * 2f
        val rows = grid.size / 2 + 1 // + 닫기 줄
        val titleH = box.height * 0.16f
        val bh = maxOf(UiScale.dp(UiButton.MIN_HEIGHT_DP), (box.height - pad * 2f - titleH - gap * rows) / rows)
        val bw = (innerW - gap) / 2f

        var top = box.y + box.height - pad
        title.setBounds(box.x + pad, top - titleH, innerW, titleH)
        top -= titleH + gap
        for (i in grid.indices) {
            val row = i / 2
            val col = i % 2
            grid[i].setBounds(box.x + pad + col * (bw + gap), top - bh - row * (bh + gap), bw, bh)
        }
        closeButton.setBounds(box.x + box.width / 2f - bw / 2f, box.y + pad, bw, bh)
    }

    companion object {
        /** "시간 +1분" 한 번에 건너뛰는 초 (명세서 11.4의 테스트용 값, 밸런스 수치 아님) */
        const val SECONDS_PER_SKIP = 60f
        private const val TEXT_SCALE = 1.2f
    }
}
