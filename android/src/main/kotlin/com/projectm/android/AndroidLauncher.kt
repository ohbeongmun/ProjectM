package com.projectm.android

import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedDispatcher
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.projectm.ProjectMGame

/** 안드로이드 실행 진입점. 가로 고정은 AndroidManifest의 sensorLandscape로 한다. */
class AndroidLauncher : AndroidApplication() {

    private lateinit var game: ProjectMGame

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 디버그 빌드(debuggable)에서만 테스트 영역을 보인다 (명세서 11.4). 릴리스 빌드는 false
        val debuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        game = ProjectMGame(debuggable)
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true   // 몰입 모드: 상태 표시줄·내비게이션 바 숨김
            useWakelock = true        // 화면 꺼짐 방지
            renderUnderCutout = true  // 노치 영역까지 그린다. 버튼·글자는 안전 영역 안에 둔다
            useAccelerometer = false  // 쓰지 않는 센서는 끈다 (배터리)
            useCompass = false
            useGyroscope = false
        }
        initialize(game, config)

        // 안드로이드 13 이상: 뒤로 가기 제스처가 키 이벤트로 오지 않으므로 콜백으로 받아 게임에 넘긴다.
        // 12 이하는 Gdx.input.setCatchKey(BACK) 로 받는 키 이벤트가 GameScreen 으로 간다.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) {
                Gdx.app.postRunnable { game.handleBack() }
            }
        }
    }
}
