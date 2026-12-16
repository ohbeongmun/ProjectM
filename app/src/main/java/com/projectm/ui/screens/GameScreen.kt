package com.projectm.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projectm.Logs
import com.projectm.config.GameConfig
import com.projectm.game.CharacterId
import com.projectm.game.GameViewModel
import com.projectm.game.Phase
import com.projectm.game.World
import com.projectm.ui.game.DodgeButton
import com.projectm.ui.game.CountdownOverlay
import com.projectm.ui.game.GameCanvas
import com.projectm.ui.game.Hud
import com.projectm.ui.game.LevelUpPanel
import com.projectm.ui.game.NoticeBanner
import com.projectm.ui.game.PausePanel
import com.projectm.ui.game.ResultPanel
import com.projectm.ui.game.TouchLayer
import kotlinx.coroutines.CancellationException
import kotlin.math.min

/**
 * 인게임 화면 (명세서 4.1). [GameViewModel] 을 갖고, 게임 루프 코루틴 ①을 돌린다.
 * 게임 세계는 [Phase.Playing] 일 때만 움직인다.
 */
@Composable
fun GameScreen(character: CharacterId, runToken: Int, onExit: () -> Unit) {
    val vm: GameViewModel = viewModel()
    // 캐릭터를 새로 골랐을 때만 새 판. 재구성·구성 변경에서는 판을 유지한다
    val runId = remember(runToken) { vm.startRunIfNew(runToken, character) }

    DisposableEffect(Unit) {
        Logs.state("GameScreen enter")
        onDispose { Logs.state("GameScreen dispose") }
    }

    GameLoop(vm, runId)
    PauseOnBackground(vm)
    VibrateOnHit(vm, runId)

    // "나가기" 확인 창. 뒤로 가기가 먼저 닫아야 해서 여기 둔다 (화면 전용 상태)
    var confirmQuit by remember { mutableStateOf(false) }

    /*
     * 뒤로 가기 (명세서 3.3)
     * - Playing·Countdown: 일시정지
     * - Paused: 확인 창이 있으면 닫고, 없으면 계속하기(→ Countdown)
     * - LevelUp: 무시
     * - Result: 메인 메뉴
     */
    BackHandler {
        when (vm.phase) {
            Phase.Playing, Phase.Countdown -> vm.pause("back")
            Phase.Paused -> if (confirmQuit) confirmQuit = false else vm.resume("back")
            Phase.LevelUp -> Unit
            Phase.Result -> onExit()
        }
    }

    // 게임 화면에서만 화면 꺼짐 방지 (명세서 2장)
    Box(Modifier.fillMaxSize().keepScreenOn()) {
        GameCanvas(vm, Modifier.fillMaxSize())
        TouchLayer(vm, Modifier.fillMaxSize())
        Hud(
            seconds = vm.hudSeconds,
            level = vm.hudLevel,
            expProgress = { vm.hudExpProgress },
            bossActive = vm.hudBossActive,
            bossSeconds = vm.hudBossSeconds,
            bossRatio = { vm.hudBossRatio },
            onPause = { vm.pause("pause button") },
        )
        DodgeButton(vm)
        NoticeBanner(vm)
        when (vm.phase) {
            Phase.Countdown -> CountdownOverlay(vm)
            Phase.Paused -> PausePanel(
                confirmQuit = confirmQuit,
                onResume = { vm.resume("resume button") },
                onQuitPressed = { confirmQuit = true },
                onQuitConfirmed = {
                    confirmQuit = false
                    vm.quitRun()
                },
                onQuitCancelled = { confirmQuit = false },
            )
            Phase.Result -> ResultPanel(vm.resultVictory, vm.hudSeconds, vm.resultKills, onMainMenu = onExit)
            Phase.LevelUp -> LevelUpPanel(vm.levelUpCards, onPick = vm::pickLevelUpCard)
            Phase.Playing -> Unit
        }
    }
}

/**
 * 앱이 백그라운드로 가면(ON_PAUSE) Playing·Countdown 이면 Paused 로 (명세서 3.3).
 * 돌아와도 일시정지 창이 열린 채로 둔다. 관찰자 등록·해제도 로그로 남긴다.
 */
@Composable
private fun PauseOnBackground(vm: GameViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    Logs.state("lifecycle ON_PAUSE phase=${vm.phase}")
                    vm.pause("lifecycle ON_PAUSE")
                }
                Lifecycle.Event.ON_RESUME -> Logs.state("lifecycle ON_RESUME phase=${vm.phase}")
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        Logs.state("lifecycle observer added")
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            Logs.state("lifecycle observer removed")
        }
    }
}

/**
 * 플레이어가 맞으면 짧게 진동한다 (7.4). 판이 바뀌면 새 World 에 다시 건다.
 * 게임 로직(World)이 안드로이드 API 를 모르도록 콜백만 넘긴다.
 */
@Composable
private fun VibrateOnHit(vm: GameViewModel, runId: Int) {
    val context = LocalContext.current
    DisposableEffect(runId) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        val world = vm.world
        world.hitListener = World.HitListener {
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(GameConfig.HIT_VIBRATE_MS, VibrationEffect.DEFAULT_AMPLITUDE),
                )
            }
        }
        onDispose { world.hitListener = null }
    }
}

/**
 * 코루틴 ① 게임 루프 (명세서 5.1, 5.2).
 * 키는 (실행 여부, 판 번호). phase 가 Playing 이 아니게 되면 키가 바뀌어 이 코루틴이 취소된다.
 * 루프를 빠져나오는 별도 플래그는 쓰지 않는다 (취소 하나로 통일).
 */
@Composable
private fun GameLoop(vm: GameViewModel, runId: Int) {
    val running = vm.phase == Phase.Playing
    LaunchedEffect(running, runId) {
        if (!running) return@LaunchedEffect
        val id = vm.nextLoopId()
        // 새 루프는 이전 프레임 시각을 버린다 (재개 직후 한꺼번에 시간이 흐르지 않게, 2장)
        var last = -1L
        var frames = 0
        Logs.coro("[loop#$id] start run=$runId gameTime=${Logs.time(vm.world.time)}")
        // 매 프레임 람다를 새로 만들지 않도록 한 번만 만든다
        val onFrame: (Long) -> Unit = { now ->
            val dt = if (last < 0L) 0f else min((now - last) / NANOS_PER_SECOND, GameConfig.MAX_FRAME_DT)
            last = now
            vm.step(dt)
            frames++
        }
        try {
            while (true) withFrameNanos(onFrame)
        } catch (e: CancellationException) {
            Logs.coro("[loop#$id] cancelled phase=${vm.phase} frames=$frames gameTime=${Logs.time(vm.world.time)}")
            throw e // 취소 예외는 반드시 다시 던진다
        } finally {
            Logs.coro("[loop#$id] end")
        }
    }
}

private const val NANOS_PER_SECOND = 1_000_000_000f
