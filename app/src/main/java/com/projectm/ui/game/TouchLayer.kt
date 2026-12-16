package com.projectm.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.projectm.config.GameConfig
import com.projectm.game.GameViewModel
import com.projectm.game.Phase
import kotlin.math.sqrt

/**
 * 게임 화면 전체를 덮는 입력 층 (명세서 13장). 포인터 ID 별로 처리한다.
 * - 화면 왼쪽 절반에서 처음 누른 손가락 = 조이스틱. 그 손가락이 떨어질 때까지 그 ID 만 따라간다
 * - 결과는 World.input 에 쓰기만 하고, 실제 이동은 게임 루프가 한다
 * - Playing 이 아닐 때 들어온 입력은 버리고 조이스틱도 숨긴다
 * 조이스틱 표시 위치는 화면 전용 상태라 ViewModel 이 아니라 여기(remember)에 둔다 (4.2).
 * 회피 버튼은 오른쪽 아래 [DodgeButton] 이 따로 받는다.
 */
@Composable
fun TouchLayer(vm: GameViewModel, modifier: Modifier = Modifier) {
    // 조이스틱 표시: 누른 곳(중심)과 손가락 위치. Unspecified = 숨김
    var origin by remember { mutableStateOf(Offset.Unspecified) }
    var knob by remember { mutableStateOf(Offset.Unspecified) }

    Box(
        modifier
            .fillMaxSize()
            .pointerInput(vm) {
                val radius = GameConfig.JOYSTICK_RADIUS_DP.dp.toPx()
                val deadZone = GameConfig.JOYSTICK_DEAD_ZONE_DP.dp.toPx()
                var joystickId = NO_POINTER

                fun release() {
                    joystickId = NO_POINTER
                    origin = Offset.Unspecified
                    knob = Offset.Unspecified
                    vm.world.input.move.setZero()
                }

                /** 손가락 위치로 방향을 정한다. 방향만 쓰고 거리는 표시용 (7.2) */
                fun track(position: Offset) {
                    val dx = position.x - origin.x
                    val dy = position.y - origin.y
                    val len = sqrt(dx * dx + dy * dy)
                    knob = if (len > radius) Offset(origin.x + dx / len * radius, origin.y + dy / len * radius) else position
                    val move = vm.world.input.move
                    // 화면은 아래가 +y, 세계는 위가 +y
                    if (len < deadZone) move.setZero() else move.set(dx / len, -dy / len)
                }

                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (vm.phase != Phase.Playing) {
                            if (joystickId != NO_POINTER) release()
                            continue
                        }
                        val changes = event.changes
                        for (i in changes.indices) {
                            val c = changes[i]
                            val id = c.id.value
                            if (c.changedToDown()) {
                                if (joystickId == NO_POINTER && c.position.x < size.width / 2f) {
                                    joystickId = id
                                    origin = c.position
                                    track(c.position)
                                }
                            } else if (id == joystickId) {
                                if (c.pressed) track(c.position) else release()
                            }
                        }
                    }
                }
            },
    ) {
        Joystick(originProvider = { origin }, knobProvider = { knob }, Modifier.fillMaxSize())
    }
}

private const val NO_POINTER = -1L
