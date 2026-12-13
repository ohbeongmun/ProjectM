@file:JvmName("Lwjgl3Launcher")

package com.projectm.lwjgl3

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.projectm.ProjectMGame

/** PC 실행 진입점. 폰 화면을 흉내 내 16:9 가로 창으로 연다. */
fun main() {
    // PC 빌드는 항상 개발용이라 테스트 영역을 보인다
    Lwjgl3Application(ProjectMGame(isDebugBuild = true), Lwjgl3ApplicationConfiguration().apply {
        setTitle("Project M")
        setWindowedMode(1280, 720)
        useVsync(true)
        setForegroundFPS(60) // 명세서 2장: 목표 60fps
    })
}
