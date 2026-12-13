package com.projectm.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.projectm.data.EliteData
import com.projectm.game.GameWorld
import com.projectm.patterns.Pattern

/**
 * 정예 적 (명세서 7.3). 원본 일반 적 × 배율 능력치에 공격 패턴 하나.
 * 쿨타임이 끝나고 화면 안에 있을 때만 패턴을 쓰고, 패턴 중에는 추적을 멈춘다.
 * 한 판 최대 7마리라 Pool 을 쓰지 않는다.
 */
class Elite(
    val eliteType: EliteData.EliteType,
    private val pattern: Pattern,
) : Enemy() {

    private var cooldownLeft = 0f
    var patternRunning = false
        private set

    override val isElite: Boolean get() = true
    override val chaseLocked: Boolean get() = patternRunning
    override val currentContactDamage: Float get() = pattern.contactDamage ?: contactDamage

    fun initElite(x: Float, y: Float, serial: Int, radius: Float, knockResist: Float) {
        val base = eliteType.base
        setup(base, x, y, serial)
        hp = eliteType.hp
        maxHp = eliteType.hp
        speed = eliteType.speed
        contactDamage = eliteType.contactDamage
        exp = eliteType.exp
        this.radius = radius
        this.knockResist = knockResist
        // 나오자마자 쓰지 않고 쿨타임 한 번은 추적만 한다
        cooldownLeft = pattern.spec.cooldown
        patternRunning = false
    }

    /** 적 이동 전에 부른다. [onScreen]: 지금 화면 안에 있는지 */
    fun updatePattern(dt: Float, world: GameWorld, onScreen: Boolean) {
        if (!alive) {
            if (patternRunning) stopPattern()
            return
        }
        if (patternRunning) {
            if (pattern.update(dt, this, world)) {
                patternRunning = false
                cooldownLeft = pattern.spec.cooldown
            }
            return
        }
        cooldownLeft -= dt
        if (cooldownLeft <= 0f && onScreen) {
            pattern.start(this, world)
            patternRunning = true
        }
    }

    fun stopPattern() {
        pattern.cancel()
        patternRunning = false
    }

    /** 적 아래에 그리는 예고 (돌진선·조준선) */
    fun drawTelegraph(shapes: ShapeRenderer) {
        if (patternRunning) pattern.drawUnder(shapes)
    }

    /** 임시 그래픽: 원본 색 지름 1.5u 원 + 굵은 흰 테두리 (명세서 7.3) */
    override fun draw(shapes: ShapeRenderer) {
        shapes.color = BORDER
        shapes.circle(position.x, position.y, BODY_RADIUS_ELITE, 32)
        val glow = if (patternRunning) pattern.glow else 0f
        if (flashTimeLeft > 0f) {
            shapes.color = Color.WHITE
        } else {
            tmp.set(type.color).lerp(Color.WHITE, glow)
            shapes.color = tmp
        }
        shapes.circle(position.x, position.y, BODY_RADIUS_ELITE - BORDER_WIDTH, 32)
    }

    private companion object {
        const val BODY_RADIUS_ELITE = 0.75f
        const val BORDER_WIDTH = 0.1f
        val BORDER: Color = Color.WHITE
        val tmp = Color()
    }
}
