package com.projectm.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.ui.components.ConfirmOverlay
import com.projectm.ui.components.GameButton

/**
 * 메인 메뉴 (명세서 14.3): 게임 시작, 종료(확인 창).
 * 뒤로 가기: 확인 창이 떠 있으면 닫고, 아니면 종료 확인 창 (3.3).
 */
@Composable
fun MainMenuScreen(onStart: () -> Unit, onQuitApp: () -> Unit) {
    var confirmQuit by remember { mutableStateOf(false) }

    BackHandler { confirmQuit = !confirmQuit }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Project M", color = Color.White, fontSize = 48.sp)
            GameButton("게임 시작", Modifier.width(240.dp), onStart)
            GameButton("종료", Modifier.width(240.dp)) { confirmQuit = true }
        }
        if (confirmQuit) {
            ConfirmOverlay("게임을 종료할까요?", onYes = onQuitApp, onNo = { confirmQuit = false })
        }
    }
}
