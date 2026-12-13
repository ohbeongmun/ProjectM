package com.projectm.patterns

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.projectm.data.PatternSpec
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld
import com.projectm.telegraph.ChargeTelegraph
import com.projectm.telegraph.DashTelegraph

/**
 * 조준 연사 (명세서 7.3·8.3): chargeTime 동안 발광 + 플레이어를 따라 도는 얇은 조준선 →
 * 제자리에서 interval 간격으로 shots 발. 매 발 플레이어 현재 위치로 다시 조준한다.
 */
class StreamPattern(
    private val stream: PatternSpec.Stream,
    private val bulletLifetime: Float,
    private val bulletRadius: Float,
) : Pattern(stream) {

    private val charge = ChargeTelegraph()
    private val aimLine = DashTelegraph()
    private val dir = Vector2()
    private var chargeLeft = 0f
    private var shotsLeft = 0
    private var shotTimer = 0f

    override val glow: Float get() = charge.glow

    override fun start(owner: Enemy, world: GameWorld) {
        charge.start(stream.chargeTime)
        chargeLeft = stream.chargeTime
        directionTo(owner.position, world.player.position, dir)
        aimLine.showThin(owner.position.x, owner.position.y, dir.x, dir.y)
        shotsLeft = stream.shots
        shotTimer = 0f
    }

    override fun update(dt: Float, owner: Enemy, world: GameWorld): Boolean {
        if (chargeLeft > 0f) {
            chargeLeft -= dt
            charge.update(dt)
            directionTo(owner.position, world.player.position, dir)
            aimLine.aim(owner.position.x, owner.position.y, dir.x, dir.y)
            if (chargeLeft > 0f) return false
            charge.stop()
            aimLine.hide()
        }
        shotTimer -= dt
        while (shotTimer <= 0f && shotsLeft > 0) {
            directionTo(owner.position, world.player.position, dir)
            world.fireEnemyBullet(
                owner.position.x, owner.position.y, dir.x, dir.y,
                stream.bulletSpeed, bulletLifetime, stream.damage, bulletRadius,
            )
            shotsLeft--
            shotTimer += stream.interval
        }
        return shotsLeft <= 0
    }

    override fun cancel() {
        charge.stop()
        aimLine.hide()
    }

    override fun drawUnder(shapes: ShapeRenderer) = aimLine.draw(shapes)
}
