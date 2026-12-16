package com.projectm.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.projectm.Logs
import com.projectm.config.DevOptions
import com.projectm.config.ExperimentFlags
import com.projectm.config.LoopKey
import com.projectm.config.LoopMode
import com.projectm.game.progression.LevelUpChoice

/**
 * 한 판의 상태를 들고 있는 ViewModel (명세서 4.2). 화면 구성이 바뀌어 액티비티가 다시 만들어져도 판이 유지된다.
 * 게임 세계([world])는 Compose 상태가 아닌 일반 객체이고, 화면에는 아래 Compose 상태로만 알린다.
 * - [phase]: 패널 표시 여부와 게임 루프 LaunchedEffect 의 키
 * - [frameTick]: 루프가 매 프레임 1 올린다. GameCanvas 의 그리기 람다 안에서만 읽는다
 * - HUD 값: 값이 바뀔 때만 고친다
 *
 * game/ 패키지에서 Compose 런타임·안드로이드 로그를 쓰는 유일한 클래스다 (로직과 화면을 잇는 자리).
 */
class GameViewModel : ViewModel() {

    lateinit var world: World
        private set

    /** 판 번호. 새 판마다 1 증가. 게임 루프 LaunchedEffect 의 키 */
    var runId = 0
        private set

    /** 마지막으로 시작한 판의 runToken (ProjectMApp). 같은 값이면 새 판을 만들지 않는다 */
    private var startedToken = -1

    var phase by mutableStateOf(Phase.Countdown)
        private set

    var frameTick by mutableLongStateOf(0L)
        private set

    /** 결과 (Result 단계에서만 의미 있음) */
    var resultVictory by mutableStateOf(false)
        private set

    // ---- 실험 스위치 사본 (명세서 6장). 판 시작 때 ExperimentFlags 에서 복사하고 그 판 동안 바뀌지 않는다 ----
    var loopMode = LoopMode.FRAME_NANOS
        private set
    var loopKey = LoopKey.NORMAL
        private set
    var resetDtOnStart = true
        private set
    var tickReadInComposition = false
        private set

    /** 마지막으로 처리한 프레임 시각(ns). resetDtOnStart = false 실험에서 새 루프가 이어 쓴다 */
    var lastFrameNanos = -1L

    /** 화면 왼쪽 위 FPS·적 수 표시 문구 (테스트 패널 토글, 1초마다 갱신) */
    var debugStats by mutableStateOf("")
        private set

    /** 한 프레임 통계를 받아 표시 문구를 고친다. 1초에 한 번만 불린다 */
    fun updateDebugStats(stats: FrameStats) {
        debugStats = if (DevOptions.showStats) {
            String.format(java.util.Locale.US, "FPS %.0f  적 %d", stats.fps, world.enemies.size)
        } else {
            ""
        }
    }

    /** 레벨업 패널의 카드. LevelUp 단계에서만 의미 있음 */
    var levelUpCards by mutableStateOf<List<LevelUpChoice>>(emptyList())
        private set

    /** 화면 위 알림 (상자 보상). null 이면 숨김. [noticeSeq] 는 알림이 새로 올 때마다 바뀌는 번호 (코루틴 ③ 의 키) */
    var notice by mutableStateOf<LevelUpChoice?>(null)
        private set
    var noticeSeq by mutableIntStateOf(0)
        private set

    /** 처치 수 (Result 단계에서 표시) */
    var resultKills by mutableIntStateOf(0)
        private set

    // ---- HUD (값이 바뀔 때만 갱신) ----
    var hudSeconds by mutableIntStateOf(0)
        private set
    var hudLevel by mutableIntStateOf(1)
        private set
    /** 보스가 살아 있는 동안 true. 보스 체력 바·남은 시간을 보여 준다 */
    var hudBossActive by mutableStateOf(false)
        private set
    var hudBossSeconds by mutableIntStateOf(0)
        private set
    /** 보스 체력 비율 0~1. HUD 는 그리기 람다 안에서만 읽는다 */
    var hudBossRatio by mutableFloatStateOf(1f)
        private set
    /** 경험치 바 진행도 0~1. HUD 는 그리기 람다 안에서만 읽는다 */
    var hudExpProgress by mutableFloatStateOf(0f)
        private set

    // ---- 코루틴 번호 (로그용). 재구성과 관계없이 이어지도록 여기 둔다 ----
    private var loopSeq = 0
    private var countdownSeq = 0
    private var noticeLogSeq = 0

    fun nextLoopId(): Int = ++loopSeq

    fun nextCountdownId(): Int = ++countdownSeq

    fun nextNoticeId(): Int = ++noticeLogSeq

    /** 알림을 보여 준다. 이미 알림이 있으면 바로 새 것으로 바뀌고 이전 코루틴 ③ 은 취소된다 */
    private fun showNotice(reward: LevelUpChoice) {
        notice = reward
        noticeSeq++
    }

    /** 코루틴 ③ 이 2초 뒤 부른다. 그 사이 새 알림이 왔으면([seq] 가 다르면) 지우지 않는다 */
    fun clearNotice(seq: Int) {
        if (seq == noticeSeq) notice = null
    }

    /**
     * 캐릭터를 고를 때마다 바뀌는 [runToken] 으로 새 판을 시작한다.
     * 같은 토큰이면(재구성·구성 변경) 아무것도 하지 않아 판이 유지된다. 지금 판 번호를 돌려준다.
     */
    fun startRunIfNew(runToken: Int, character: CharacterId): Int {
        if (runToken == startedToken) return runId
        startedToken = runToken
        world = World(character)
        loopMode = ExperimentFlags.loopMode
        loopKey = ExperimentFlags.loopKey
        resetDtOnStart = ExperimentFlags.resetDtOnStart
        tickReadInComposition = ExperimentFlags.tickReadInComposition
        lastFrameNanos = -1L
        Logs.exp(
            "experiment loopMode=$loopMode loopKey=$loopKey " +
                "resetDtOnStart=$resetDtOnStart tickReadInComposition=$tickReadInComposition",
        )
        world.chestListener = World.ChestListener { reward -> showNotice(reward) }
        notice = null
        runId++
        frameTick = 0L
        hudSeconds = 0
        hudLevel = 1
        hudExpProgress = 0f
        hudBossActive = false
        hudBossSeconds = 0
        hudBossRatio = 1f
        resultVictory = false
        resultKills = 0
        Logs.state("run start run=$runId character=$character")
        // 판 시작 직후는 카운트다운 (명세서 3.1)
        phase = Phase.Countdown
        Logs.state("phase -> Countdown (reason=run start)")
        return runId
    }

    /** 단계 전환은 여기서만 한다 (명세서 3.1). 결과가 정해진 뒤에는 바꾸지 않는다 */
    fun setPhase(next: Phase, reason: String) {
        val current = phase
        if (current == next || current == Phase.Result) return
        phase = next
        Logs.state("phase $current -> $next (reason=$reason)")
    }

    /** 일시정지: Playing·Countdown 에서만 (명세서 3.1) */
    fun pause(reason: String) {
        if (phase == Phase.Playing || phase == Phase.Countdown) setPhase(Phase.Paused, reason)
    }

    /** 일시정지 창에서 계속하기 → 카운트다운부터 (명세서 3.1) */
    fun resume(reason: String) {
        if (phase == Phase.Paused) setPhase(Phase.Countdown, reason)
    }

    /** 일시정지 창의 "나가기" → 패배 (명세서 3.2) */
    fun quitRun() {
        if (phase != Phase.Paused) return
        world.rules.forceDefeat()
        showResult("quit")
    }

    private fun showResult(reason: String) {
        resultVictory = world.rules.outcome == Rules.Outcome.Victory
        resultKills = world.kills
        setPhase(Phase.Result, reason)
    }

    /**
     * 게임 루프가 한 프레임마다 부른다: 세계 업데이트 → frameTick 증가 → HUD 갱신 → 단계 전환.
     * 단계 전환은 Playing 일 때만 한다. 루프가 취소되기 직전 한 프레임이 더 돌아도 전환이 겹치지 않게.
     */
    fun step(dt: Float) {
        world.player.devInvincible = DevOptions.invincible
        world.update(dt)
        frameTick++
        val seconds = world.time.toInt()
        if (seconds != hudSeconds) hudSeconds = seconds
        val exp = world.experience
        if (exp.level != hudLevel) hudLevel = exp.level
        if (exp.progress != hudExpProgress) hudExpProgress = exp.progress
        val boss = world.boss
        val bossActive = boss != null && boss.alive
        if (bossActive != hudBossActive) hudBossActive = bossActive
        if (boss != null && bossActive) {
            val left = kotlin.math.ceil(world.bossTimeLeft).toInt()
            if (left != hudBossSeconds) hudBossSeconds = left
            if (boss.hpRatio != hudBossRatio) hudBossRatio = boss.hpRatio
        }
        if (phase == Phase.Playing) {
            if (world.rules.isDecided) {
                showResult(
                    when {
                        world.rules.outcome == Rules.Outcome.Victory -> "boss defeated"
                        world.player.isDead -> "player dead"
                        else -> "boss time up"
                    },
                )
            } else if (world.pendingLevelUps > 0) {
                // 레벨업: 게임을 멈추고(루프 취소) 카드 3장을 보여 준다 (3.1)
                levelUpCards = world.rollLevelUp()
                setPhase(Phase.LevelUp, "level up lv=${world.experience.level}")
            }
        }
    }

    /**
     * 레벨업 카드를 고른다. 대기 중인 레벨업이 더 있으면 카드를 새로 뽑아 패널을 이어 보여 주고,
     * 없으면 Playing 으로 돌아가 게임 루프가 새 코루틴으로 다시 시작한다.
     */
    fun pickLevelUpCard(index: Int) {
        if (phase != Phase.LevelUp) return
        val card = levelUpCards.getOrNull(index) ?: return
        world.applyLevelUp(card)
        Logs.state("level-up pick kind=${card.kind} weapon=${card.weapon} pending=${world.pendingLevelUps}")
        if (world.pendingLevelUps > 0) {
            levelUpCards = world.rollLevelUp()
        } else {
            setPhase(Phase.Playing, "level-up picked")
        }
    }

    override fun onCleared() {
        Logs.state("GameViewModel cleared")
    }
}
