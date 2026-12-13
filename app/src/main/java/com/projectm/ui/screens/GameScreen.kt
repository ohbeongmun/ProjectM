package com.projectm.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.projectm.game.CharacterId

/** 인게임 화면. 다음 커밋에서 게임 루프·그리기를 붙인다 (지금은 자리만) */
@Composable
fun GameScreen(character: CharacterId, runToken: Int, onExit: () -> Unit) {
    BackHandler(onBack = onExit)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("게임 화면 (${character.name}, 판 $runToken)", color = Color.White)
    }
}
