package com.projectm.patterns

import com.badlogic.gdx.math.MathUtils
import com.projectm.data.PatternSpec
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld
import kotlin.math.sqrt

/**
 * 낙하 장판 (명세서 7.3·8.3): 플레이어 위치 1곳 + 주변 scatter 안 무작위 (count − 1)곳에
 * 장판 예고를 깔고, 예고가 차오르면 폭발한다. 장판은 [GameWorld] 가 들고 있어서
 * 주인이 먼저 죽어도 예고대로 터진다. 주인은 예고·폭발이 끝날 때까지 정지.
 */
class GroundPattern(private val ground: PatternSpec.Ground) : Pattern(ground) {

    private var timeLeft = 0f

    override fun start(owner: Enemy, world: GameWorld) {
        val p = world.player.position
        for (i in 0 until ground.count) {
            var x = p.x
            var y = p.y
            if (i > 0) {
                // 원 안에 고르게 퍼지도록 반경에 제곱근
                val r = ground.scatter * sqrt(world.random.nextFloat())
                val a = world.random.nextFloat() * MathUtils.PI2
                x += MathUtils.cos(a) * r
                y += MathUtils.sin(a) * r
            }
            world.spawnGroundTelegraph(x, y, ground.radius, ground.telegraphTime, ground.activeTime, ground.damage)
        }
        timeLeft = ground.telegraphTime + ground.activeTime
    }

    override fun update(dt: Float, owner: Enemy, world: GameWorld): Boolean {
        timeLeft -= dt
        return timeLeft <= 0f
    }
}
