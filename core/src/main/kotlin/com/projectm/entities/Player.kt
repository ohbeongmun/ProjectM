package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.projectm.data.BalanceData
import com.projectm.map.TileMap
import com.projectm.progression.PlayerStats
import kotlin.math.max
import kotlin.math.min

/**
 * 플레이어 (명세서 4장). 이동, 회피, 맵 경계, 체력·피격 무적, 방향 화살표.
 * 이동 속도·방어력·최대 체력은 [PlayerStats] 에서 읽는다 (레벨업·영구 강화 반영).
 * 임시 그래픽: 지름 0.6u [bodyColor] 원 + 어두운 테두리 (암살자 흰색, 마법사 하늘색, 명세서 13장).
 */
class Player(balance: BalanceData, private val stats: PlayerStats, private val bodyColor: Color) {

    /** 중심 위치 (월드 좌표, u). 시작은 맵 중앙(원점). */
    val position = Vector2()

    /** 마지막 이동 방향 (단위 벡터). 회피와 조준형 무기 방향에 쓴다. 처음에는 오른쪽. */
    val lastMoveDir = Vector2(1f, 0f)

    val radius = balance.player.collisionRadius
    private val dodge = balance.dodge
    private val hit = balance.hit
    private val dodgeSpeed = if (dodge.duration > 0f) dodge.distance / dodge.duration else 0f

    val maxHp: Float get() = stats.maxHp
    var hp = stats.maxHp
        private set
    val isDead: Boolean get() = hp <= 0f

    /** 테스트 영역 무적 토글 (명세서 11.4). GameScreen 이 DevOptions 값을 넣는다 */
    var devInvincible = false

    private val dodgeDir = Vector2()
    private var dodgeTimeLeft = 0f
    private var invincibleTimeLeft = 0f
    private var hitBlinkTimeLeft = 0f
    private var dodgeCooldownLeft = 0f

    val isDodging: Boolean get() = dodgeTimeLeft > 0f
    val isInvincible: Boolean get() = invincibleTimeLeft > 0f || devInvincible

    /** 회피 준비 정도. 0 = 방금 사용, 1 = 사용 가능 */
    val dodgeReadyProgress: Float
        get() = if (dodge.cooldown <= 0f) 1f else (1f - dodgeCooldownLeft / dodge.cooldown).coerceIn(0f, 1f)

    /**
     * 회피를 시도한다. 방향은 지금 이동 입력, 입력이 없으면 마지막 이동 방향.
     * 쿨타임 중이거나 이미 회피 중이면 무시한다.
     */
    fun tryDodge(moveInput: Vector2): Boolean {
        if (dodgeCooldownLeft > 0f || isDodging) return false
        dodgeDir.set(if (moveInput.isZero) lastMoveDir else moveInput)
        dodgeTimeLeft = dodge.duration
        invincibleTimeLeft = max(invincibleTimeLeft, dodge.invincibleTime)
        dodgeCooldownLeft = dodge.cooldown
        return true
    }

    /**
     * 적에게 맞는다. 무적 중이면 무시하고 false.
     * 받는 피해 = 적 피해 − 방어력, 최소 1 (명세서 4.1). 맞으면 1초 무적 (4.4).
     */
    fun takeDamage(rawDamage: Float): Boolean {
        if (isInvincible || isDead) return false
        hp -= max(MIN_DAMAGE, rawDamage - stats.armor)
        invincibleTimeLeft = max(invincibleTimeLeft, hit.invincibleTime)
        hitBlinkTimeLeft = hit.invincibleTime
        return true
    }

    /** 체력 회복. 최대 체력을 넘지 않는다. */
    fun heal(amount: Float) {
        if (isDead || amount <= 0f) return
        hp = min(maxHp, hp + amount)
    }

    /** [moveInput]은 길이 0 또는 1. 항상 최고 속도로 움직인다 (명세서 4.2). */
    fun update(dt: Float, moveInput: Vector2, map: TileMap) {
        if (isDodging) {
            // 회피 중에는 이동 입력을 무시하고 등속으로 정확히 distance 만큼 이동
            val step = min(dt, dodgeTimeLeft)
            position.mulAdd(dodgeDir, dodgeSpeed * step)
            dodgeTimeLeft -= dt
        } else if (!moveInput.isZero) {
            position.mulAdd(moveInput, stats.moveSpeed * dt)
            lastMoveDir.set(moveInput)
        }
        if (invincibleTimeLeft > 0f) invincibleTimeLeft -= dt
        if (hitBlinkTimeLeft > 0f) hitBlinkTimeLeft -= dt
        if (dodgeCooldownLeft > 0f) dodgeCooldownLeft -= dt

        // 맵 경계를 넘지 못한다
        position.x = position.x.coerceIn(map.minX + radius, map.maxX - radius)
        position.y = position.y.coerceIn(map.minY + radius, map.maxY - radius)
    }

    /** 임시 그래픽. [shapes]는 Filled 모드로 begin 된 상태여야 한다. */
    fun draw(shapes: ShapeRenderer) {
        // 피격 무적 중 깜빡임 (명세서 4.4)
        val blinkHidden = hitBlinkTimeLeft > 0f && ((hitBlinkTimeLeft / BLINK_INTERVAL).toInt() % 2 == 1)
        if (!blinkHidden) {
            shapes.color = BODY_BORDER
            shapes.circle(position.x, position.y, BODY_RADIUS, 32)
            shapes.color = if (isDodging || (invincibleTimeLeft > 0f && hitBlinkTimeLeft <= 0f)) BODY_INVINCIBLE else bodyColor
            shapes.circle(position.x, position.y, BODY_RADIUS - BORDER_WIDTH, 32)
        }

        // 방향 화살표: 마지막 이동 방향을 항상 보여 준다 (단검·베기가 이 방향으로 나감)
        val dx = lastMoveDir.x
        val dy = lastMoveDir.y
        val tipX = position.x + dx * (ARROW_DIST + ARROW_LENGTH)
        val tipY = position.y + dy * (ARROW_DIST + ARROW_LENGTH)
        val baseX = position.x + dx * ARROW_DIST
        val baseY = position.y + dy * ARROW_DIST
        // 진행 방향에 수직인 벡터 (-dy, dx)
        shapes.color = ARROW
        shapes.triangle(
            tipX, tipY,
            baseX - dy * ARROW_HALF_WIDTH, baseY + dx * ARROW_HALF_WIDTH,
            baseX + dy * ARROW_HALF_WIDTH, baseY - dx * ARROW_HALF_WIDTH,
        )

        // 머리 위 체력 바: 폭 0.8u, 높이 0.08u, 그림 위쪽 끝(중심 + 0.5u)에서 0.15u 위 (명세서 4.4)
        val barX = position.x - HP_BAR_WIDTH / 2f
        val barY = position.y + BODY_RADIUS + HP_BAR_GAP
        shapes.color = BAR_BACK
        shapes.rect(barX, barY, HP_BAR_WIDTH, HP_BAR_HEIGHT)
        shapes.color = HP_FILL
        shapes.rect(barX, barY, HP_BAR_WIDTH * (hp / maxHp).coerceIn(0f, 1f), HP_BAR_HEIGHT)

        // 회피 쿨타임 게이지: 캐릭터 아래 작은 바 (명세서 4.3)
        val progress = dodgeReadyProgress
        if (progress < 1f) {
            val x = position.x - GAUGE_WIDTH / 2f
            val y = position.y - GAUGE_OFFSET_Y
            shapes.color = BAR_BACK
            shapes.rect(x, y, GAUGE_WIDTH, GAUGE_HEIGHT)
            shapes.color = GAUGE_FILL
            shapes.rect(x, y, GAUGE_WIDTH * progress, GAUGE_HEIGHT)
        }
    }

    private companion object {
        const val MIN_DAMAGE = 1f
        const val BLINK_INTERVAL = 0.1f

        const val HP_BAR_WIDTH = 0.8f
        const val HP_BAR_HEIGHT = 0.08f
        const val HP_BAR_GAP = 0.15f

        // 임시 그래픽 크기·색 (밸런스 수치가 아님)
        const val BODY_RADIUS = 0.3f
        const val BORDER_WIDTH = 0.05f
        const val GAUGE_WIDTH = 0.6f
        const val GAUGE_HEIGHT = 0.07f
        const val GAUGE_OFFSET_Y = 0.5f
        const val ARROW_DIST = 0.4f
        const val ARROW_LENGTH = 0.2f
        const val ARROW_HALF_WIDTH = 0.12f
        val BODY_BORDER: Color = Color.valueOf("2B2F36")
        val BODY_INVINCIBLE: Color = Color.valueOf("FFF3B0")
        val ARROW = Color(1f, 1f, 1f, 0.85f)
        val BAR_BACK = Color(0f, 0f, 0f, 0.6f)
        val HP_FILL: Color = Color.valueOf("E05555")
        val GAUGE_FILL: Color = Color.valueOf("BFE3FF")
    }
}
