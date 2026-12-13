package com.projectm.weapons

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.utils.Array
import com.projectm.data.WeaponData
import com.projectm.data.WeaponId
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld
import kotlin.math.sqrt

/**
 * 베기 (명세서 5.2): 조준형.
 * 캐릭터 테두리(중심에서 조준 방향으로 offset)를 기준점으로 조준 방향 arcDeg 부채꼴, 반경 radius.
 * 한 번 휘두를 때 적마다 1회 명중. 그림은 effectTime 동안 캐릭터를 따라간다.
 * 넉백 방향은 플레이어 위치에서 적 쪽 (7.5). 진화 무기 [MoonSlash] 가 이어받는다.
 */
open class Slash(
    protected val data: WeaponData.Slash,
    initialLevel: Int = 1,
) : Weapon(WeaponId.Slash, initialLevel) {

    override val maxLevel: Int get() = data.levels.size

    /** 지금 레벨의 수치 */
    protected open fun params(): WeaponData.SlashLevel = data.levels[level - 1]
    /** 부채꼴 각도 */
    protected open val arcDeg: Float get() = data.arcDeg
    /** 기준점: 캐릭터 중심에서 조준 방향으로 이만큼 */
    protected open val offset: Float get() = data.offset

    private var cooldownLeft = 0f
    private val nearby = Array<Enemy>(false, 32)

    // 이펙트 (휘두를 때의 방향·반경을 기억하고, 위치는 캐릭터를 따라감)
    private var effectLeft = 0f
    private var effectAngle = 0f
    private var effectRadius = 0f

    override fun update(dt: Float, world: GameWorld) {
        if (effectLeft > 0f) effectLeft -= dt
        cooldownLeft -= dt
        if (cooldownLeft > 0f) return

        val stats = world.stats
        val lv = params()
        cooldownLeft = (cooldownLeft + lv.cooldown * stats.cooldownMultiplier).coerceAtLeast(0f)

        val player = world.player
        val aimX = player.lastMoveDir.x
        val aimY = player.lastMoveDir.y
        val radius = lv.radius * stats.areaMultiplier
        val anchorX = player.position.x + aimX * offset
        val anchorY = player.position.y + aimY * offset
        val minCos = MathUtils.cosDeg(arcDeg / 2f)
        val damage = lv.damage * stats.damageMultiplier

        world.queryEnemies(anchorX, anchorY, radius + world.maxEnemyRadius, nearby)
        for (i in 0 until nearby.size) {
            val e = nearby[i]
            if (!e.alive) continue
            val dx = e.position.x - anchorX
            val dy = e.position.y - anchorY
            val reach = radius + e.radius
            val d2 = dx * dx + dy * dy
            if (d2 > reach * reach) continue
            // 기준점에 거의 붙어 있으면 각도와 상관없이 맞음
            val d = sqrt(d2)
            if (arcDeg < FULL_CIRCLE && d > e.radius && (dx * aimX + dy * aimY) / d < minCos) continue

            var kx = e.position.x - player.position.x
            var ky = e.position.y - player.position.y
            val kd = sqrt(kx * kx + ky * ky)
            if (kd > 0.0001f) {
                kx /= kd
                ky /= kd
            } else {
                kx = aimX
                ky = aimY
            }
            world.hitEnemy(e, damage, kx, ky, data.knockback)
        }

        effectLeft = data.effectTime
        effectAngle = MathUtils.atan2(aimY, aimX) * MathUtils.radiansToDegrees
        effectRadius = radius
    }

    override fun drawOver(shapes: ShapeRenderer, world: GameWorld) {
        if (effectLeft <= 0f || data.effectTime <= 0f) return
        val player = world.player
        val ax = player.position.x + MathUtils.cosDeg(effectAngle) * offset
        val ay = player.position.y + MathUtils.sinDeg(effectAngle) * offset
        COLOR.a = MAX_ALPHA * (effectLeft / data.effectTime)
        shapes.color = COLOR
        if (arcDeg >= FULL_CIRCLE) {
            shapes.circle(ax, ay, effectRadius, 40)
        } else {
            shapes.arc(ax, ay, effectRadius, effectAngle - arcDeg / 2f, arcDeg, 24)
        }
    }

    private companion object {
        const val FULL_CIRCLE = 360f
        const val MAX_ALPHA = 0.55f
        val COLOR = Color(0.95f, 0.95f, 1f, MAX_ALPHA)
    }
}
