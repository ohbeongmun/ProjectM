package com.projectm.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Group

/**
 * 화면 위에 뜨는 창의 공통 틀. 화면 전체를 어둡게 덮는 [backdrop] 위에 자식들을 놓는다.
 * 화면 크기가 바뀌면 [layoutPanel] 로 자식을 다시 배치한다. 처음에는 숨겨져 있다.
 */
abstract class Panel(protected val shapes: ShapeRenderer, dimAlpha: Float = 0.6f) : Group() {

    protected val backdrop = Backdrop(shapes, dimAlpha)

    init {
        isTransform = false
        isVisible = false
        addActor(backdrop)
    }

    override fun sizeChanged() {
        super.sizeChanged()
        backdrop.setBounds(0f, 0f, width, height)
        layoutPanel()
    }

    /** [width]·[height] 가 정해진 뒤 자식 배치 */
    protected abstract fun layoutPanel()

    /** 가운데 상자를 [boxW]×[boxH] 로 정하고 backdrop 에 그리게 한다 (안전 영역 안으로 줄임) */
    protected fun centerBox(boxW: Float, boxH: Float) {
        val safeW = width - Gdx.graphics.safeInsetLeft - Gdx.graphics.safeInsetRight
        val safeH = height - Gdx.graphics.safeInsetTop - Gdx.graphics.safeInsetBottom
        val w = minOf(boxW, safeW)
        val h = minOf(boxH, safeH)
        val left = Gdx.graphics.safeInsetLeft + (safeW - w) / 2f
        val bottom = Gdx.graphics.safeInsetBottom + (safeH - h) / 2f
        backdrop.box.set(left, bottom, w, h)
    }

    /** 버튼 높이: 화면 높이 비율과 최소 48dp 중 큰 값 */
    protected fun buttonHeight(ratio: Float): Float = maxOf(UiScale.dp(UiButton.MIN_HEIGHT_DP), height * ratio)
}
