package com.projectm.screens

/**
 * 안드로이드 뒤로 가기를 직접 처리하는 화면 (명세서 3.3).
 * 뒤로 가기 키(구형 안드로이드)·뒤로 가기 제스처(안드로이드 13 이상)·PC의 ESC 가 모두 여기로 온다.
 */
interface BackHandler {
    fun onBack()
}
