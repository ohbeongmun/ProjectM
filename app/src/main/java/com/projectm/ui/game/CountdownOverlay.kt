package com.projectm.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.projectm.Logs
import com.projectm.config.GameConfig
import com.projectm.game.GameViewModel
import com.projectm.game.Phase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * 코루틴 ② 카운트다운 (명세서 5.1, 5.2). 화면 가운데 큰 숫자 3 → 2 → 1, 끝나면 Playing 으로.
 * GameScreen 은 phase 가 Countdown 일 때만 이 컴포저블을 넣는다. 그래서
 * - Countdown 이 되면 화면에 들어오며 코루틴이 시작되고
 * - 도중에 일시정지·뒤로 가기·화면 이탈로 빠지면 코루틴이 취소된다.
 */
@Composable
fun CountdownOverlay(vm: GameViewModel) {
    var number by remember { mutableIntStateOf(GameConfig.COUNTDOWN_FROM) }

    LaunchedEffect(Unit) {
        val id = vm.nextCountdownId()
        Logs.coro("[countdown#$id] start gameTime=${Logs.time(vm.world.time)}")
        try {
            for (n in GameConfig.COUNTDOWN_FROM downTo 1) {
                number = n
                delay(GameConfig.COUNTDOWN_STEP_MS)
            }
            Logs.coro("[countdown#$id] done")
            vm.setPhase(Phase.Playing, "countdown done")
        } catch (e: CancellationException) {
            Logs.coro("[countdown#$id] cancelled phase=${vm.phase}")
            throw e // 취소 예외는 반드시 다시 던진다
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$number", color = Color.White, fontSize = 96.sp)
    }
}
