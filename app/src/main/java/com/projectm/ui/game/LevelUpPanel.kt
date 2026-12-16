package com.projectm.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.game.progression.LevelUpChoice
import com.projectm.ui.UiTexts

/**
 * 레벨업 패널 (명세서 14.2). 게임은 멈춰 있고(루프 취소) 카드 3장을 가로로 보여 준다.
 * 카드 하나가 화면 너비의 약 25%. 카드를 누르면 [onPick] 으로 그 번호를 알린다.
 */
@Composable
fun LevelUpPanel(cards: List<LevelUpChoice>, onPick: (Int) -> Unit) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            // 뒤의 게임 화면으로 터치가 가지 않게 막는다
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        val cardWidth = maxWidth * CARD_WIDTH_RATIO
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("레벨 업!", color = Color(0xFFFFD27A), fontSize = 32.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for (i in cards.indices) {
                    LevelUpCard(cards[i], Modifier.width(cardWidth)) { onPick(i) }
                }
            }
        }
    }
}

@Composable
private fun LevelUpCard(choice: LevelUpChoice, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2A3340))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(UiTexts.cardTitle(choice), color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center)
        val level = UiTexts.cardLevel(choice)
        if (level.isNotEmpty()) Text(level, color = Color(0xFF6FE3C1), fontSize = 16.sp)
        Text(
            UiTexts.cardDesc(choice),
            color = Color(0xFFDDDDDD),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        val hint = UiTexts.cardHint(choice)
        if (hint.isNotEmpty()) Text(hint, color = Color(0xFF9AA5B1), fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

/** 카드 한 장의 너비 = 화면 너비의 25% (14.2) */
private const val CARD_WIDTH_RATIO = 0.25f
