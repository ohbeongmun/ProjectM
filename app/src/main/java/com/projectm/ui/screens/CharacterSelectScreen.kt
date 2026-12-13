package com.projectm.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.game.CharacterId

/**
 * 캐릭터 선택 (명세서 14.3): 카드 2개 (도형 색, 이름, 시작 무기). 탭하면 바로 시작.
 * 뒤로 가기 → 메인 메뉴 (3.3).
 */
@Composable
fun CharacterSelectScreen(onSelect: (CharacterId) -> Unit, onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text("캐릭터 선택", color = Color.White, fontSize = 32.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                for (id in CharacterId.entries) CharacterCard(id) { onSelect(id) }
            }
        }
    }
}

@Composable
private fun CharacterCard(id: CharacterId, onClick: () -> Unit) {
    val color = Color(id.color)
    Column(
        Modifier
            .size(width = 220.dp, height = 240.dp)
            .background(Color(0xFF2A3140), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Canvas(Modifier.size(64.dp)) {
            drawCircle(Color(0xFF1A1A1A))
            drawCircle(color, radius = size.minDimension / 2f * 0.85f)
        }
        Text(displayName(id), color = Color.White, fontSize = 24.sp)
        Text("시작 무기: ${startWeaponName(id)}", color = Color(0xFFB0B8C8), fontSize = 16.sp)
    }
}

private fun displayName(id: CharacterId) = when (id) {
    CharacterId.Assassin -> "암살자"
    CharacterId.Wizard -> "마법사"
}

private fun startWeaponName(id: CharacterId) = when (id) {
    CharacterId.Assassin -> "단검"
    CharacterId.Wizard -> "유도 구슬"
}
