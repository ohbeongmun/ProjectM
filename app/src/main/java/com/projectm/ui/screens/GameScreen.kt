package com.projectm.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projectm.BuildConfig
import com.projectm.Logs
import com.projectm.config.ExperimentFlags
import com.projectm.config.GameConfig
import com.projectm.config.LoopKey
import com.projectm.config.LoopMode
import com.projectm.game.FrameStats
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
import com.projectm.ui.game.TestPanel
import com.projectm.ui.game.ResultPanel
import com.projectm.ui.game.TouchLayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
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

    // 실험 D: 켜면 GameScreen 본문이 frameTick 을 읽어, 루프가 tick 을 올릴 때마다 재구성된다 (정상은 Canvas 그리기 람다 안에서만 읽음)
    if (vm.tickReadInComposition && vm.frameTick < 0L) Logs.state("never")

    GameLoop(vm, runId)
    PauseOnBackground(vm)
    VibrateOnHit(vm, runId)

    // "나가기" 확인 창. 뒤로 가기가 먼저 닫아야 해서 여기 둔다 (화면 전용 상태)
    var confirmQuit by remember { mutableStateOf(false) }
    // 테스트 패널 (디버그 빌드 전용, 14.4)
    var showTest by remember { mutableStateOf(false) }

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
            Phase.Paused -> when {
                showTest -> showTest = false
                confirmQuit -> confirmQuit = false
                else -> vm.resume("back")
            }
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
        // FPS·적 수 (테스트 패널 토글). 왼쪽 위 작게, 1초마다 바뀐다
        if (vm.debugStats.isNotEmpty()) {
            Text(
                vm.debugStats,
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = DEBUG_STATS_TOP_DP.dp, start = 12.dp),
            )
        }
        when (vm.phase) {
            Phase.Countdown -> CountdownOverlay(vm)
            Phase.Paused -> Box(Modifier.fillMaxSize()) {
                PausePanel(
                confirmQuit = confirmQuit,
                onResume = { vm.resume("resume button") },
                onQuitPressed = { confirmQuit = true },
                onQuitConfirmed = {
                    confirmQuit = false
                    vm.quitRun()
                },
                onQuitCancelled = { confirmQuit = false },
                    onTest = if (BuildConfig.DEBUG) ({ showTest = true }) else null,
                )
                // 테스트 패널은 일시정지 창 위에만 뜬다 (디버그 빌드)
                if (BuildConfig.DEBUG && showTest) TestPanel(vm, onClose = { showTest = false })
            }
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
 *
 * 실험 스위치(명세서 6장, 판 시작 때 정해져 그 판 동안 고정):
 * - A loopMode: FRAME_NANOS(정상) / DELAY16 (delay(16) + System.nanoTime())
 * - B loopKey: NORMAL(정상) / FIXED (LaunchedEffect(Unit) 계열의 고정 키, 단계 확인 없음)
 * - C resetDtOnStart: false 면 새 루프가 이전 루프의 마지막 프레임 시각을 이어 쓴다
 */
@Composable
private fun GameLoop(vm: GameViewModel, runId: Int) {
    val fixed = vm.loopKey == LoopKey.FIXED
    val running = vm.phase == Phase.Playing
    LaunchedEffect(if (fixed) FIXED_KEY else running, runId) {
        if (!fixed && !running) return@LaunchedEffect
        val id = vm.nextLoopId()
        // 새 루프는 이전 프레임 시각을 버린다 (재개 직후 한꺼번에 시간이 흐르지 않게, 2장). 실험 C 에서만 이어 쓴다
        var last = if (vm.resetDtOnStart) -1L else vm.lastFrameNanos
        var frames = 0
        val stats = FrameStats()
        Logs.coro("[loop#$id] start run=$runId gameTime=${Logs.time(vm.world.time)}")
        // 매 프레임 람다를 새로 만들지 않도록 한 번만 만든다
        val onFrame: (Long) -> Unit = { now ->
            val rawDt = if (last < 0L) 0f else (now - last) / NANOS_PER_SECOND
            last = now
            vm.lastFrameNanos = now
            vm.step(min(rawDt, GameConfig.MAX_FRAME_DT))
            frames++
            // 1초마다 fps·dt 통계 (logFrameStats 가 켜져 있을 때만 로그)
            if (stats.add(rawDt)) {
                if (ExperimentFlags.logFrameStats) {
                    Logs.exp(
                        String.format(
                            java.util.Locale.US, "loop#%d fps=%.1f dtAvg=%.2fms dtMax=%.2fms",
                            id, stats.fps, stats.dtAvgMs, stats.dtMaxMs,
                        ),
                    )
                }
                vm.updateDebugStats(stats)
            }
        }
        try {
            if (vm.loopMode == LoopMode.FRAME_NANOS) {
                while (true) withFrameNanos(onFrame)
            } else {
                while (true) {
                    delay(DELAY_LOOP_MS)
                    onFrame(System.nanoTime())
                }
            }
        } catch (e: CancellationException) {
            Logs.coro("[loop#$id] cancelled phase=${vm.phase} frames=$frames gameTime=${Logs.time(vm.world.time)}")
            throw e // 취소 예외는 반드시 다시 던진다
        } finally {
            Logs.coro("[loop#$id] end")
        }
    }
}

private const val NANOS_PER_SECOND = 1_000_000_000f

/** FPS·적 수 표시의 위쪽 간격 (dp). 경험치 바·Lv 아래 */
private const val DEBUG_STATS_TOP_DP = 44f

/** 실험 B(FIXED) 에서 단계와 무관하게 쓰는 고정 키 */
private const val FIXED_KEY = "fixed"

/** 실험 A(DELAY16) 의 루프 간격 (ms) */
private const val DELAY_LOOP_MS = 16L
