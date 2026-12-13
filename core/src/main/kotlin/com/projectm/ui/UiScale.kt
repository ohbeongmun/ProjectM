package com.projectm.ui

import com.badlogic.gdx.Application
import com.badlogic.gdx.Gdx

/** UI 크기 단위 dp → 화면 픽셀 (명세서 2장: UI 크기는 dp 기준). */
object UiScale {

    /**
     * 폰은 Gdx.graphics.density (160dpi = 1).
     * PC는 모니터마다 값이 크게 달라 1로 고정한다 (1dp = 1px).
     */
    private val density: Float
        get() = if (Gdx.app.type == Application.ApplicationType.Desktop) 1f else Gdx.graphics.density

    fun dp(value: Float): Float = value * density
}
