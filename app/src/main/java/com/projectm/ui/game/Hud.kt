package com.projectm.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 인게임 HUD (명세서 14.1). 노치 쪽을 피해 safeDrawing 안에 둔다.
 * C1: 생존 시간만. 경험치 바·레벨·보스 정보는 C2·C3, 일시정지 버튼은 다음 커밋.
 * [seconds] 는 초가 바뀔 때만 바뀌므로 이 Text 만 그때 재구성된다.
 */
@Composable
fun Hud(seconds: Int) {
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Text(
            formatTime(seconds),
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp),
        )
    }
}

/** mm:ss */
fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return (if (m < 10) "0$m" else "$m") + ":" + (if (s < 10) "0$s" else "$s")
}
