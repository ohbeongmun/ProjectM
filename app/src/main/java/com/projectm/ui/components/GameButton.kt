package com.projectm.ui.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.config.GameConfig

/** 글자 버튼. 높이는 최소 48dp (명세서 2장) */
@Composable
fun GameButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = GameConfig.MIN_TOUCH_DP.dp),
    ) {
        Text(text, fontSize = 18.sp)
    }
}
