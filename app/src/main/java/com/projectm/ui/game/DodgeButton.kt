package com.projectm.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.config.GameConfig
import com.projectm.game.GameViewModel
import com.projectm.game.Phase

private val READY = Color(0x99FFFFFF)
private val COOLING = Color(0x44FFFFFF)
private val RING = Color(0xFFFFD27A)
private val BACK = Color(0x66000000)

/**
 * 회피 버튼 (명세서 7.3, 13장). 오른쪽 아래, 지름 80dp.
 * 누르는 순간 World.input.dodgeRequested 만 켜고, 실제 회피는 게임 루프가 한다.
 * 쿨타임 고리는 Canvas 그리기 람다 안에서 frameTick 을 읽어 그린다 (재구성 없이 다시 그리기만).
 */
@Composable
fun DodgeButton(vm: GameViewModel) {
    // 매 프레임 새로 만들지 않도록 고리 굵기와 Stroke 는 한 번만 만든다
    val ringWidth = with(LocalDensity.current) { RING_WIDTH_DP.dp.toPx() }
    val ringStroke = remember(ringWidth) { Stroke(ringWidth) }
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 32.dp, bottom = 32.dp)
                .size(GameConfig.DODGE_BUTTON_DIAMETER_DP.dp)
                .pointerInput(vm) {
                    awaitPointerEventScope {
                        while (true) {
                            val changes = awaitPointerEvent().changes
                            if (vm.phase != Phase.Playing) continue
                            for (i in changes.indices) {
                                val c = changes[i]
                                if (c.changedToDown()) {
                                    c.consume()
                                    vm.world.input.dodgeRequested = true
                                }
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                vm.frameTick // 다시 그리기 신호
                val progress = vm.world.player.dodgeReadyProgress
                val r = size.minDimension / 2f
                drawCircle(BACK, radius = r)
                drawCircle(if (progress >= 1f) READY else COOLING, radius = r - ringWidth)
                if (progress < 1f) {
                    val inset = ringWidth / 2f
                    drawArc(
                        RING,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - ringWidth, size.height - ringWidth),
                        style = ringStroke,
                    )
                }
            }
            Text("회피", color = Color.Black, fontSize = 18.sp)
        }
    }
}

private const val RING_WIDTH_DP = 5f
