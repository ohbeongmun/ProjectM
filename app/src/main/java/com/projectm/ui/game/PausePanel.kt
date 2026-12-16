package com.projectm.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.ui.components.ConfirmOverlay
import com.projectm.ui.components.GameButton

/**
 * 일시정지 창 (명세서 14.2). C1: 계속하기 / 나가기(확인 창 → 패배) 만.
 * 보유 장비 6칸·조합표는 C2·C3, 테스트 버튼은 C4.
 * 확인 창 표시 여부는 뒤로 가기도 다뤄야 해서 GameScreen 이 갖고 있다 ([confirmQuit]).
 */
@Composable
fun PausePanel(
    confirmQuit: Boolean,
    onResume: () -> Unit,
    onQuitPressed: () -> Unit,
    onQuitConfirmed: () -> Unit,
    onQuitCancelled: () -> Unit,
    /** 디버그 빌드에서만 넘긴다. null 이면 "테스트" 버튼을 보이지 않는다 (14.4) */
    onTest: (() -> Unit)? = null,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            // 뒤의 게임 화면으로 터치가 가지 않게 막는다
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("일시정지", color = Color.White, fontSize = 36.sp)
            GameButton("계속하기", Modifier.width(240.dp), onResume)
            GameButton("나가기", Modifier.width(240.dp), onQuitPressed)
            if (onTest != null) GameButton("테스트", Modifier.width(240.dp), onTest)
        }
        if (confirmQuit) {
            ConfirmOverlay("나가면 패배로 처리됩니다. 나갈까요?", onYes = onQuitConfirmed, onNo = onQuitCancelled)
        }
    }
}
