package com.projectm.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectm.Logs
import com.projectm.config.DevOptions
import com.projectm.config.ExperimentFlags
import com.projectm.config.LoopKey
import com.projectm.config.LoopMode
import com.projectm.game.GameViewModel
import com.projectm.ui.components.GameButton

/**
 * 테스트 패널 (명세서 14.4, 디버그 빌드 전용). 일시정지 창의 "테스트" 버튼으로 연다.
 * - 토글(판이 바뀌어도 유지): 무적, FPS·적 수 표시, logFrameStats
 * - 버튼(재개할 때부터 보인다): 시간 +1분, 보스 즉시 소환
 * - 실험 스위치(6장): 바꾸면 다음 판부터 적용하고 PM_EXP 로 기록
 * 레벨 +1·소울 +100·진행 초기화 버튼은 만들지 않는다 (18장).
 */
@Composable
fun TestPanel(vm: GameViewModel, onClose: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            // 뒤의 일시정지 창으로 터치가 가지 않게 막는다
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(PANEL_WIDTH_DP.dp)
                .background(Color(0xFF2A3140), RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("테스트 (디버그 빌드)", color = Color.White, fontSize = 20.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Section("토글")
                    ToggleRow("무적", DevOptions.invincible) { DevOptions.invincible = it }
                    ToggleRow("FPS·적 수 표시", DevOptions.showStats) { DevOptions.showStats = it }
                    ToggleRow("logFrameStats", ExperimentFlags.logFrameStats) {
                        ExperimentFlags.logFrameStats = it
                        Logs.exp("switch logFrameStats -> $it (applies now)")
                    }
                    Section("버튼")
                    GameButton("시간 +1분", Modifier.fillMaxWidth()) {
                        vm.world.devAddTime(ADD_TIME_SECONDS)
                        Logs.state("test: time +${ADD_TIME_SECONDS.toInt()}s gameTime=${Logs.time(vm.world.time)}")
                    }
                    GameButton("보스 즉시 소환", Modifier.fillMaxWidth()) {
                        vm.world.devSummonBoss()
                        Logs.state("test: summon boss")
                    }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Section("실험 스위치 (다음 판부터)")
                    SwitchRow("A loopMode", ExperimentFlags.loopMode.name) {
                        val next = if (ExperimentFlags.loopMode == LoopMode.FRAME_NANOS) LoopMode.DELAY16 else LoopMode.FRAME_NANOS
                        ExperimentFlags.loopMode = next
                        Logs.exp("switch loopMode -> $next (applies next run)")
                    }
                    SwitchRow("B loopKey", ExperimentFlags.loopKey.name) {
                        val next = if (ExperimentFlags.loopKey == LoopKey.NORMAL) LoopKey.FIXED else LoopKey.NORMAL
                        ExperimentFlags.loopKey = next
                        Logs.exp("switch loopKey -> $next (applies next run)")
                    }
                    SwitchRow("C resetDtOnStart", ExperimentFlags.resetDtOnStart.toString()) {
                        ExperimentFlags.resetDtOnStart = !ExperimentFlags.resetDtOnStart
                        Logs.exp("switch resetDtOnStart -> ${ExperimentFlags.resetDtOnStart} (applies next run)")
                    }
                    SwitchRow("D tickReadInComposition", ExperimentFlags.tickReadInComposition.toString()) {
                        ExperimentFlags.tickReadInComposition = !ExperimentFlags.tickReadInComposition
                        Logs.exp("switch tickReadInComposition -> ${ExperimentFlags.tickReadInComposition} (applies next run)")
                    }
                }
            }
            GameButton("닫기", Modifier.fillMaxWidth(), onClose)
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, color = Color(0xFF9AA5B1), fontSize = 14.sp)
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** 눌러서 값을 돌려 가며 바꾸는 줄: "이름 / 현재 값" 이 적힌 버튼 */
@Composable
private fun SwitchRow(label: String, value: String, onClick: () -> Unit) {
    GameButton("$label: $value", Modifier.fillMaxWidth(), onClick)
}

private const val PANEL_WIDTH_DP = 640f
private const val ADD_TIME_SECONDS = 60f
