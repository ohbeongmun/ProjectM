package com.projectm.patterns

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.projectm.data.PatternSpec
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld
import com.projectm.telegraph.DashTelegraph
import kotlin.math.min

/**
 * 돌진 (명세서 7.3·8.3): 예고 시간 동안 플레이어 쪽 예고선을 보이며 정지 →
 * 예고선 방향으로 length 만큼 speed 로 돌진. 돌진 중 접촉 피해 = damage.
 * 예고선 방향은 예고를 시작할 때 정하고 바꾸지 않는다.
 * repeat 회 연속 (보스 2페이즈 2회). 두 번째부터는 그때 플레이어 쪽으로 다시 조준하고 예고 시간은 repeatTelegraphTime.
 */
class DashPattern(private val dash: PatternSpec.Dash) : Pattern(dash) {

    private val telegraph = DashTelegraph()
    private val dir = Vector2()
    private var telegraphLeft = 0f
    private var distanceLeft = 0f
    private var dashing = false
    private var dashesLeft = 0

    override val contactDamage: Float? get() = if (dashing) dash.damage else null

    override fun start(owner: Enemy, world: GameWorld) {
        dashesLeft = dash.repeat
        beginTelegraph(owner, world, dash.telegraphTime)
    }

    private fun beginTelegraph(owner: Enemy, world: GameWorld, time: Float) {
        directionTo(owner.position, world.player.position, dir)
        telegraph.show(owner.position.x, owner.position.y, dir.x, dir.y, dash.length, dash.width)
        telegraphLeft = time
        dashing = false
    }

    override fun update(dt: Float, owner: Enemy, world: GameWorld): Boolean {
        if (!dashing) {
            telegraphLeft -= dt
            // 적끼리 밀려도 예고선이 주인을 따라가게
            telegraph.aim(owner.position.x, owner.position.y, dir.x, dir.y)
            if (telegraphLeft > 0f) return false
            telegraph.hide()
            dashing = true
            distanceLeft = dash.length
        }
        val step = min(dash.speed * dt, distanceLeft)
        owner.position.mulAdd(dir, step)
        owner.clampToMap(world.map)
        distanceLeft -= step
        if (distanceLeft > 0f) return false
        dashing = false
        dashesLeft--
        if (dashesLeft > 0) {
            beginTelegraph(owner, world, dash.repeatTelegraphTime)
            return false
        }
        return true
    }

    override fun cancel() {
        telegraph.hide()
        dashing = false
        dashesLeft = 0
    }

    override fun drawUnder(shapes: ShapeRenderer) = telegraph.draw(shapes)
}
