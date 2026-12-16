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
import com.projectm.ui.components.GameButton

/**
 * 결과 패널 (명세서 14.2). 승리·패배, 걸린 시간, 처치 수, "메인 메뉴로". 획득 소울은 C3.
 */
@Composable
fun ResultPanel(victory: Boolean, seconds: Int, kills: Int, onMainMenu: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (victory) "승리" else "패배",
                color = if (victory) Color(0xFFFFD27A) else Color(0xFFE0E0E0),
                fontSize = 48.sp,
            )
            Text("시간  ${formatTime(seconds)}", color = Color.White, fontSize = 22.sp)
            Text("처치  $kills", color = Color.White, fontSize = 22.sp)
            GameButton("메인 메뉴로", Modifier.width(240.dp), onMainMenu)
        }
    }
}
