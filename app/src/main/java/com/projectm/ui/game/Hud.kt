package com.projectm.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.config.GameConfig

/**
 * 인게임 HUD (명세서 14.1). 노치 쪽을 피해 safeDrawing 안에 둔다.
 * 생존 시간, 레벨, 경험치 바, 일시정지 버튼. 보스 정보는 C3.
 * [seconds]·[level] 은 값이 바뀔 때만 바뀌므로 그때만 재구성되고, [expProgress] 는 그리기 단계에서만 읽는다.
 */
@Composable
fun Hud(seconds: Int, level: Int, expProgress: () -> Float, onPause: () -> Unit) {
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        // 경험치 바: 화면 맨 위 가로 띠. 진행도는 그리기 단계에서만 읽어 재구성을 막는다
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(EXP_BAR_HEIGHT_DP.dp)
                .background(Color(0x66000000))
                .drawBehind { drawRect(EXP_COLOR, size = Size(size.width * expProgress(), size.height)) },
        )
        Text(
            "Lv $level",
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.align(Alignment.TopStart).padding(top = EXP_BAR_HEIGHT_DP.dp + 4.dp, start = 12.dp),
        )
        Text(
            formatTime(seconds),
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp),
        )
        // 일시정지 버튼: 오른쪽 위, 48dp
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 12.dp)
                .size(GameConfig.MIN_TOUCH_DP.dp)
                .background(Color(0x66000000), RoundedCornerShape(8.dp))
                .clickable(onClick = onPause),
            contentAlignment = Alignment.Center,
        ) {
            Text("II", color = Color.White, fontSize = 20.sp)
        }
    }
}

private const val EXP_BAR_HEIGHT_DP = 8f
private val EXP_COLOR = Color(0xFF6FE3C1)

/** mm:ss */
fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return (if (m < 10) "0$m" else "$m") + ":" + (if (s < 10) "0$s" else "$s")
}
