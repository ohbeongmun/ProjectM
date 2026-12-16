package com.projectm.game.entities

import com.projectm.config.GameConfig
import com.projectm.game.Vec2
import com.projectm.game.World
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 최종 보스 (명세서 8장). libGDX판의 Pattern 클래스 계층 대신 한 클래스 안의 상태 기계로 줄였다 (17장 일정 축소).
 * 1. chaseTime 동안 추적만 한다 (1페이즈 2초, 2페이즈 1초)
 * 2. 직전과 다른 패턴 하나를 무작위로 실행한다 (패턴 중에는 추적 정지)
 * 3. 끝나면 1로
 * 체력이 절반 이하가 되면 한 번 2페이즈로 바뀐다: 이동 속도 ×1.2, 2페이즈 패턴 수치, 0.5초 깜빡임.
 * 패턴 실행 중에 바뀌면 그 패턴은 끝까지 하고 다음 패턴부터 2페이즈 수치를 쓴다. 넉백은 받지 않는다 (저항 1).
 * 낙하 장판 패턴은 만들지 않았다.
 */
class Boss(private val random: Random) : Enemy() {

    private enum class Kind { Dash, Barrage, Stream }

    var isPhase2 = false
        private set

    private var current: Kind? = null
    private var lastKind = -1
    private var chaseLeft = 0f
    private var flashLeft = 0f

    // 돌진
    private val dir = Vec2()
    private var telegraphLeft = 0f
    private var dashing = false
    private var distanceLeft = 0f
    private var dashesLeft = 0

    // 원형 탄막·조준 연사 (공통으로 발광 시간을 쓴다)
    private var chargeLeft = 0f
    private var chargeTotal = 0f
    private var wavesLeft = 0
    private var waveTimer = 0f
    private var baseAngle = 0f
    private var shotsLeft = 0
    private var shotTimer = 0f

    private val phase: GameConfig.BossPhase get() = if (isPhase2) GameConfig.BOSS_PHASE2 else GameConfig.BOSS_PHASE1

    override val chaseLocked: Boolean get() = current != null
    override val currentContactDamage: Float
        get() = if (dashing) phase.dash.damage else contactDamage

    /** 체력 비율 0~1 (HUD 보스 체력 바) */
    val hpRatio: Float get() = if (maxHp <= 0f) 0f else (hp / maxHp).coerceIn(0f, 1f)

    /** 돌진 예고선을 그리는 중인지, 예고선 방향·길이·너비 (그리기용) */
    val showDashLine: Boolean get() = current == Kind.Dash && !dashing
    val dashDirX: Float get() = dir.x
    val dashDirY: Float get() = dir.y
    val dashLength: Float get() = phase.dash.length
    val dashWidth: Float get() = phase.dash.width

    /** 조준 연사 조준선을 그리는 중인지 (발광 중일 때만) */
    val showAimLine: Boolean get() = current == Kind.Stream && chargeLeft > 0f

    /** 발광 정도 0~1 (돌진 예고·발광 중 몸 색이 흰색으로 섞인다) */
    val glow: Float
        get() = if (chargeLeft > 0f && chargeTotal > 0f) 1f - chargeLeft / chargeTotal else 0f

    /** 2페이즈 전환 순간 깜빡이는 중 몸을 숨기는 프레임이면 true */
    val blinkHidden: Boolean
        get() = flashLeft > 0f && ((flashLeft / GameConfig.BOSS_BLINK_INTERVAL).toInt() % 2 == 1)

    fun initBoss(x: Float, y: Float, serial: Int) {
        init(GameConfig.BOSS, x, y, serial, knockResist = 1f)
        isPhase2 = false
        current = null
        dashing = false
        lastKind = -1
        chaseLeft = GameConfig.BOSS_PHASE1.chaseTime
        flashLeft = 0f
        chargeLeft = 0f
    }

    /** 적 이동 전에 부른다. 패턴을 진행하고, 끝나면 다음 패턴을 고른다 */
    fun updateBoss(dt: Float, world: World, halfMapW: Float, halfMapH: Float) {
        if (!alive) {
            current = null
            return
        }
        if (flashLeft > 0f) flashLeft -= dt

        // 2페이즈 전환 (한 번)
        if (!isPhase2 && hpRatio <= GameConfig.BOSS_PHASE2_HP_RATIO) {
            isPhase2 = true
            speed = GameConfig.BOSS.speed * GameConfig.BOSS_PHASE2_SPEED_MULT
            flashLeft = GameConfig.BOSS_PHASE2_FLASH_TIME
        }

        val running = current
        if (running != null) {
            val finished = when (running) {
                Kind.Dash -> updateDash(dt, world, halfMapW, halfMapH)
                Kind.Barrage -> updateBarrage(dt, world)
                Kind.Stream -> updateStream(dt, world)
            }
            if (finished) {
                current = null
                chaseLeft = phase.chaseTime
            }
            return
        }
        chaseLeft -= dt
        if (chaseLeft > 0f) return

        // 직전과 다른 패턴 하나를 무작위로
        val kinds = Kind.entries
        var kind = random.nextInt(kinds.size)
        if (kind == lastKind) kind = (kind + 1 + random.nextInt(kinds.size - 1)) % kinds.size
        lastKind = kind
        current = kinds[kind]
        when (kinds[kind]) {
            Kind.Dash -> startDash(world)
            Kind.Barrage -> startBarrage()
            Kind.Stream -> startStream(world)
        }
    }

    // ---- 돌진 ----
    private fun startDash(world: World) {
        dashesLeft = phase.dash.repeat
        beginTelegraph(world, phase.dash.telegraphTime)
    }

    private fun beginTelegraph(world: World, time: Float) {
        aimAtPlayer(world, dir)
        telegraphLeft = time
        dashing = false
    }

    private fun updateDash(dt: Float, world: World, halfMapW: Float, halfMapH: Float): Boolean {
        val dash = phase.dash
        if (!dashing) {
            telegraphLeft -= dt
            if (telegraphLeft > 0f) return false
            dashing = true
            distanceLeft = dash.length
        }
        val step = min(dash.speed * dt, distanceLeft)
        position.x += dir.x * step
        position.y += dir.y * step
        clampToMap(halfMapW, halfMapH)
        distanceLeft -= step
        if (distanceLeft > 0f) return false
        dashing = false
        dashesLeft--
        if (dashesLeft > 0) {
            beginTelegraph(world, dash.repeatTelegraphTime)
            return false
        }
        return true
    }

    // ---- 원형 탄막 ----
    private fun startBarrage() {
        val b = phase.barrage
        chargeTotal = b.chargeTime
        chargeLeft = b.chargeTime
        wavesLeft = b.waves
        waveTimer = 0f
    }

    private fun updateBarrage(dt: Float, world: World): Boolean {
        val b = phase.barrage
        if (chargeLeft > 0f) {
            chargeLeft -= dt
            if (chargeLeft > 0f) return false
            aimAtPlayer(world, dir)
            baseAngle = atan2(dir.y, dir.x)
        }
        waveTimer -= dt
        while (waveTimer <= 0f && wavesLeft > 0) {
            val wave = b.waves - wavesLeft
            val step = TWO_PI / b.directions.coerceAtLeast(1)
            val rotate = Math.toRadians(b.rotateDeg.toDouble()).toFloat()
            for (i in 0 until b.directions) {
                val angle = baseAngle + wave * rotate + i * step
                world.fireEnemyBullet(
                    position.x, position.y, cos(angle), sin(angle),
                    b.bulletSpeed, b.bulletLifetime, b.damage, GameConfig.BOSS_BULLET_RADIUS,
                )
            }
            wavesLeft--
            waveTimer += b.waveInterval
        }
        return wavesLeft <= 0
    }

    // ---- 조준 연사 ----
    private fun startStream(world: World) {
        val s = phase.stream
        chargeTotal = s.chargeTime
        chargeLeft = s.chargeTime
        shotsLeft = s.shots
        shotTimer = 0f
        aimAtPlayer(world, dir)
    }

    private fun updateStream(dt: Float, world: World): Boolean {
        val s = phase.stream
        if (chargeLeft > 0f) {
            chargeLeft -= dt
            aimAtPlayer(world, dir) // 발광 중 조준선이 플레이어를 따라 돈다
            if (chargeLeft > 0f) return false
        }
        shotTimer -= dt
        while (shotTimer <= 0f && shotsLeft > 0) {
            aimAtPlayer(world, dir)
            world.fireEnemyBullet(
                position.x, position.y, dir.x, dir.y,
                s.bulletSpeed, s.bulletLifetime, s.damage, GameConfig.BOSS_BULLET_RADIUS,
            )
            shotsLeft--
            shotTimer += s.interval
        }
        return shotsLeft <= 0
    }

    /** 플레이어 쪽 단위 벡터를 [out] 에 넣는다. 겹쳐 있으면 오른쪽 */
    private fun aimAtPlayer(world: World, out: Vec2) {
        val dx = world.player.position.x - position.x
        val dy = world.player.position.y - position.y
        val d = sqrt(dx * dx + dy * dy)
        if (d > 0.0001f) out.set(dx / d, dy / d) else out.set(1f, 0f)
    }

    private companion object {
        const val TWO_PI = 2f * Math.PI.toFloat()
    }
}
