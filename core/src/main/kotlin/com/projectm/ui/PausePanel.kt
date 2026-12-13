package com.projectm.ui

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.data.PassiveData
import com.projectm.data.WeaponData
import com.projectm.progression.Inventory

/**
 * 일시정지 창 (명세서 11.3, 간소화판): 위에 보유 장비 6칸, 아래에 버튼 4개.
 * 계속하기 / 조합표 / 설정 / 나가기. 조합표·설정·나가기 확인 창은 GameScreen 이 위에 띄운다.
 * [onTest] 가 있으면(디버그 빌드) 화면 오른쪽 아래에 "테스트" 버튼을 둔다 (명세서 11.4).
 */
class PausePanel(
    shapes: ShapeRenderer,
    fonts: Fonts,
    texts: Texts,
    weapons: WeaponData,
    passives: PassiveData,
    slotCount: Int,
    onResume: () -> Unit,
    onRecipes: () -> Unit,
    onSettings: () -> Unit,
    onQuit: () -> Unit,
    onTest: (() -> Unit)? = null,
) : Panel(shapes) {

    private val title = TextLabel(fonts, texts.pauseTitle, 2.4f)
    private val slots = SlotsView(shapes, fonts, texts, weapons, passives, slotCount)
    private val buttons = listOf(
        UiButton(shapes, fonts, texts.resume, onClick = onResume),
        UiButton(shapes, fonts, texts.recipes, onClick = onRecipes),
        UiButton(shapes, fonts, texts.menuSettings, onClick = onSettings),
        UiButton(shapes, fonts, texts.quitRun, onClick = onQuit),
    )
    /** 릴리스 빌드에는 없다 */
    private val testButton = onTest?.let { UiButton(shapes, fonts, texts.testButton, TEST_TEXT_SCALE, onClick = it) }

    init {
        addActor(title)
        addActor(slots)
        for (b in buttons) addActor(b)
        testButton?.let { addActor(it) }
    }

    fun show(inventory: Inventory) {
        slots.refresh(inventory)
        for (b in buttons) b.resetPress()
        testButton?.resetPress()
        isVisible = true
    }

    fun hide() {
        isVisible = false
    }

    override fun layoutPanel() {
        // 테스트 버튼이 있으면 창과 겹치지 않게 창 폭을 줄인다
        val testSpace = if (testButton != null) UiScale.dp(TEST_WIDTH_DP + 16f) * 2f else 0f
        centerBox(minOf(width * 0.8f, width - testSpace), height * 0.85f)
        val box = backdrop.box
        val pad = UiScale.dp(20f)
        val innerW = box.width - pad * 2f
        val titleH = box.height * 0.16f
        val slotsH = box.height * 0.34f
        val bh = buttonHeight(0.12f)
        val gap = UiScale.dp(12f)

        var top = box.y + box.height - pad
        title.setBounds(box.x + pad, top - titleH, innerW, titleH)
        top -= titleH + gap
        slots.setBounds(box.x + pad, top - slotsH, innerW, slotsH)

        // 버튼 4개를 2×2 로
        val bw = (innerW - gap) / 2f
        val row1 = box.y + pad + bh + gap
        val row2 = box.y + pad
        buttons[0].setBounds(box.x + pad, row1, bw, bh)
        buttons[1].setBounds(box.x + pad + bw + gap, row1, bw, bh)
        buttons[2].setBounds(box.x + pad, row2, bw, bh)
        buttons[3].setBounds(box.x + pad + bw + gap, row2, bw, bh)

        // 테스트 버튼: 창 바깥 화면 오른쪽 아래 (안전 영역 안)
        testButton?.let {
            val tw = UiScale.dp(TEST_WIDTH_DP)
            val th = UiScale.dp(UiButton.MIN_HEIGHT_DP)
            val margin = UiScale.dp(8f)
            it.setBounds(
                width - com.badlogic.gdx.Gdx.graphics.safeInsetRight - margin - tw,
                com.badlogic.gdx.Gdx.graphics.safeInsetBottom + margin,
                tw, th,
            )
        }
    }

    private companion object {
        const val TEST_WIDTH_DP = 96f
        const val TEST_TEXT_SCALE = 1.1f
    }
}
