package com.projectm.game.entities

import com.projectm.config.GameConfig
import com.projectm.game.CharacterId
import com.projectm.game.Vec2
import com.projectm.game.progression.PlayerStats
import kotlin.math.max
import kotlin.math.min

/**
 * 플레이어 (명세서 7장, libGDX판에서 옮김). 이동, 회피, 맵 경계, 체력·피격 무적.
 * 이동 속도·방어력·최대 체력은 [PlayerStats] 에서 읽는다. 그리기는 GameCanvas.
 */
class Player(val character: CharacterId, private val stats: PlayerStats) {

    /** 중심 위치 (u). 시작은 맵 가운데(원점) */
    val position = Vec2()

    /** 마지막 이동 방향 (단위 벡터). 회피와 조준형 무기 방향에 쓴다. 처음에는 오른쪽 */
    val lastMoveDir = Vec2(1f, 0f)

    val radius = GameConfig.PLAYER_RADIUS
    private val dodgeSpeed = GameConfig.DODGE_DISTANCE / GameConfig.DODGE_DURATION

    val maxHp: Float get() = stats.maxHp
    var hp = stats.maxHp
        private set
    val isDead: Boolean get() = hp <= 0f

    /** 테스트 패널 무적 토글 (명세서 14.4, C4) */
    var devInvincible = false

    private val dodgeDir = Vec2()
    private var dodgeTimeLeft = 0f
    private var invincibleTimeLeft = 0f
    /** 피격 후 깜빡이는 남은 시간 (그리기용) */
    var hitBlinkTimeLeft = 0f
        private set
    private var dodgeCooldownLeft = 0f

    val isDodging: Boolean get() = dodgeTimeLeft > 0f
    val isInvincible: Boolean get() = invincibleTimeLeft > 0f || devInvincible
    /** 회피 무적 중 (피격 깜빡임이 아닌 무적, 그리기용) */
    val isDodgeInvincible: Boolean get() = isDodging || (invincibleTimeLeft > 0f && hitBlinkTimeLeft <= 0f)

    /** 회피 준비 정도. 0 = 방금 사용, 1 = 사용 가능 */
    val dodgeReadyProgress: Float
        get() = (1f - dodgeCooldownLeft / GameConfig.DODGE_COOLDOWN).coerceIn(0f, 1f)

    /**
     * 회피를 시도한다 (7.3). 방향은 지금 이동 입력, 입력이 없으면 마지막 이동 방향.
     * 쿨타임 중이거나 이미 회피 중이면 무시한다.
     */
    fun tryDodge(moveInput: Vec2): Boolean {
        if (dodgeCooldownLeft > 0f || isDodging) return false
        dodgeDir.set(if (moveInput.isZero) lastMoveDir else moveInput)
        dodgeTimeLeft = GameConfig.DODGE_DURATION
        invincibleTimeLeft = max(invincibleTimeLeft, GameConfig.DODGE_INVINCIBLE_TIME)
        dodgeCooldownLeft = GameConfig.DODGE_COOLDOWN
        return true
    }

    /**
     * 맞는다. 무적 중이면 무시하고 false.
     * 받는 피해 = 적 피해 − 방어력, 최소 1 (7.1). 맞으면 1초 무적 (7.4).
     */
    fun takeDamage(rawDamage: Float): Boolean {
        if (isInvincible || isDead) return false
        hp -= max(GameConfig.MIN_DAMAGE_TAKEN, rawDamage - stats.armor)
        invincibleTimeLeft = max(invincibleTimeLeft, GameConfig.HIT_INVINCIBLE_TIME)
        hitBlinkTimeLeft = GameConfig.HIT_INVINCIBLE_TIME
        return true
    }

    /** 체력 회복. 최대 체력을 넘지 않는다 */
    fun heal(amount: Float) {
        if (isDead || amount <= 0f) return
        hp = min(maxHp, hp + amount)
    }

    /** [moveInput]은 길이 0 또는 1. 항상 최고 속도로 움직인다 (7.2). 회피 중에는 이동 입력을 무시 (7.3) */
    fun update(dt: Float, moveInput: Vec2, halfMapW: Float, halfMapH: Float) {
        if (isDodging) {
            // 등속으로 정확히 DODGE_DISTANCE 만큼 이동
            val step = min(dt, dodgeTimeLeft) * dodgeSpeed
            position.x += dodgeDir.x * step
            position.y += dodgeDir.y * step
            dodgeTimeLeft -= dt
        } else if (!moveInput.isZero) {
            val step = stats.moveSpeed * dt
            position.x += moveInput.x * step
            position.y += moveInput.y * step
            lastMoveDir.set(moveInput)
        }
        if (invincibleTimeLeft > 0f) invincibleTimeLeft -= dt
        if (hitBlinkTimeLeft > 0f) hitBlinkTimeLeft -= dt
        if (dodgeCooldownLeft > 0f) dodgeCooldownLeft -= dt

        // 맵 경계를 넘지 못한다
        position.x = position.x.coerceIn(-halfMapW + radius, halfMapW - radius)
        position.y = position.y.coerceIn(-halfMapH + radius, halfMapH - radius)
    }
}
