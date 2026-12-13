package com.projectm

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * 유일한 액티비티 (명세서 2장). 화면은 모두 컴포저블이고 XML 레이아웃·Fragment 는 없다.
 * 가로 고정은 AndroidManifest 의 sensorLandscape, 몰입 모드는 여기서 시스템 바를 숨긴다.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // 노치 쪽까지 그린다. 버튼·글자는 WindowInsets.safeDrawing 안에 둔다
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        hideSystemBars()
        setContent { ProjectMApp(onQuitApp = { finish() }) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // 다른 창(알림 등)에서 돌아오면 시스템 바가 다시 보일 수 있어 다시 숨긴다
        if (hasFocus) hideSystemBars()
    }

    /** 몰입 모드: 상태 표시줄·내비게이션 바 숨김. 가장자리에서 밀면 잠깐 나타난다 */
    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
