package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.RandomXS128
import com.projectm.data.BossData
import com.projectm.data.EnemyData
import com.projectm.game.GameWorld
import com.projectm.patterns.Pattern

/**
 * 최종 보스 (명세서 8장).
 * 1. chaseTime 동안 추적만 한다 (1페이즈 2초, 2페이즈 1초)
 * 2. 직전과 다른 패턴 하나를 무작위로 실행한다 (패턴 중에는 추적 정지)
 * 3. 끝나면 1로
 * 체력이 hpRatio 이하가 되면 한 번 2페이즈로 바뀐다: 이동 속도 ×1.2, 2페이즈 패턴 수치, 0.5초 깜빡임.
 * 패턴 실행 중에 바뀌면 그 패턴은 끝까지 하고 다음 패턴부터 2페이즈 수치를 쓴다.
 * 넉백은 받지 않는다 (저항 1).
 */
class Boss(
    private val data: BossData,
    private val random: RandomXS128,
    bodyType: EnemyData.EnemyType,
) : Enemy() {

    // 페이즈마다 패턴 4종을 미리 만든다 (순서는 BossData.Kind)
    private val phase1Patterns = data.phase1.patterns.map { Pattern.create(it.spec, it.bulletLifetime, data.bulletRadius) }
    private val phase2Patterns = data.phase2.patterns.map { Pattern.create(it.spec, it.bulletLifetime, data.bulletRadius) }

    var isPhase2 = false
        private set
    private var current: Pattern? = null
    private var lastKind = -1
    private var chaseLeft = 0f
    private var flashLeft = 0f

    override val isElite: Boolean get() = false
    override val chaseLocked: Boolean get() = current != null
    override val currentContactDamage: Float get() = current?.contactDamage ?: contactDamage

    /** 체력 비율 0~1 (HUD 보스 체력 바) */
    val hpRatio: Float get() = if (maxHp <= 0f) 0f else (hp / maxHp).coerceIn(0f, 1f)

    init {
        // 공용 적 코드는 EnemyType 이 필요하다. 보스 능력치는 아래에서 덮어쓴다
        setup(bodyType, 0f, 0f, 0)
    }

    fun initBoss(x: Float, y: Float, serial: Int) {
        setup(type, x, y, serial)
        hp = data.hp
        maxHp = data.hp
        speed = data.speed
        contactDamage = data.contactDamage
        exp = 0
        radius = data.radius
        knockResist = 1f
        isPhase2 = false
        current = null
        lastKind = -1
        chaseLeft = data.phase1.chaseTime
        flashLeft = 0f
    }

    /** 적 이동 전에 부른다 */
    fun updateBoss(dt: Float, world: GameWorld) {
        if (!alive) {
            stopPattern()
            return
        }
        if (flashLeft > 0f) flashLeft -= dt

        // 2페이즈 전환 (한 번)
        if (!isPhase2 && hpRatio <= data.phase2HpRatio) {
            isPhase2 = true
            speed = data.speed * data.phase2SpeedMultiplier
            flashLeft = data.phase2FlashTime
        }

        val running = current
        if (running != null) {
            if (running.update(dt, this, world)) {
                current = null
                chaseLeft = if (isPhase2) data.phase2.chaseTime else data.phase1.chaseTime
            }
            return
        }
        chaseLeft -= dt
        if (chaseLeft > 0f) return

        // 직전과 다른 패턴 하나를 무작위로
        val patterns = if (isPhase2) phase2Patterns else phase1Patterns
        var kind = random.nextInt(patterns.size)
        if (patterns.size > 1 && kind == lastKind) kind = (kind + 1 + random.nextInt(patterns.size - 1)) % patterns.size
        lastKind = kind
        val next = patterns[kind]
        next.start(this, world)
        current = next
    }

    fun stopPattern() {
        current?.cancel()
        current = null
    }

    /** 적 아래에 그리는 예고 (돌진선·조준선) */
    fun drawTelegraph(shapes: ShapeRenderer) {
        current?.drawUnder(shapes)
    }

    /** 임시 그래픽: 지름 2u 진한 보라 원 + 굵은 흰 테두리 (명세서 8.2) */
    override fun draw(shapes: ShapeRenderer) {
        // 2페이즈 전환 순간 깜빡임
        val blinkHidden = flashLeft > 0f && ((flashLeft / BLINK_INTERVAL).toInt() % 2 == 1)
        if (blinkHidden) return
        shapes.color = Color.WHITE
        shapes.circle(position.x, position.y, data.drawRadius, 40)
        if (flashTimeLeft > 0f) {
            shapes.color = Color.WHITE
        } else {
            tmp.set(data.color).lerp(Color.WHITE, current?.glow ?: 0f)
            shapes.color = tmp
        }
        shapes.circle(position.x, position.y, data.drawRadius - BORDER_WIDTH, 40)
    }

    private companion object {
        const val BORDER_WIDTH = 0.12f
        const val BLINK_INTERVAL = 0.08f
        val tmp = Color()
    }
}
