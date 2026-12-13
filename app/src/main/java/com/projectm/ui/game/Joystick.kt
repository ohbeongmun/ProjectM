package com.projectm.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.projectm.config.GameConfig

private val BASE = Color(0x2EFFFFFF)
private val KNOB = Color(0x73FFFFFF)

/**
 * 조이스틱 표시 (입력은 TouchLayer). 위치는 람다로 받아 **그리기 단계에서만** 읽는다.
 * 그래서 손가락이 움직여도 재구성 없이 다시 그리기만 일어난다.
 */
@Composable
fun Joystick(originProvider: () -> Offset, knobProvider: () -> Offset, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val origin = originProvider()
        if (!origin.isSpecified) return@Canvas
        val radius = GameConfig.JOYSTICK_RADIUS_DP.dp.toPx()
        drawCircle(BASE, radius = radius, center = origin)
        drawCircle(KNOB, radius = radius * KNOB_RATIO, center = knobProvider())
    }
}

private const val KNOB_RATIO = 0.4f
