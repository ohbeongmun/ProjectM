package com.projectm.patterns

import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.projectm.data.PatternSpec
import com.projectm.entities.Enemy
import com.projectm.game.GameWorld
import kotlin.math.sqrt

/**
 * 정예·보스 공용 공격 패턴 (명세서 7.3·8.3). 수치는 [PatternSpec] 으로 받는다.
 * 패턴 하나는 주인 하나가 갖고, [start] → 매 프레임 [update] (끝나면 true) 로 쓴다.
 * 패턴 중에는 주인이 추적을 멈춘다.
 */
abstract class Pattern(val spec: PatternSpec) {

    /** 주인 그림을 흰색 쪽으로 섞는 정도 (발광 예고) */
    open val glow: Float get() = 0f

    /** 돌진 중처럼 접촉 피해가 바뀌면 그 값, 아니면 null */
    open val contactDamage: Float? get() = null

    abstract fun start(owner: Enemy, world: GameWorld)

    /** 끝났으면 true */
    abstract fun update(dt: Float, owner: Enemy, world: GameWorld): Boolean

    /** 주인이 죽는 등으로 중간에 멈출 때 */
    open fun cancel() = Unit

    /** 적 아래에 그리는 예고 (돌진 예고선 등). [shapes]는 Filled 모드 */
    open fun drawUnder(shapes: ShapeRenderer) = Unit

    companion object {
        /** [from] 에서 [to] 쪽 단위 벡터를 [out] 에 넣는다. 겹쳐 있으면 오른쪽 */
        fun directionTo(from: Vector2, to: Vector2, out: Vector2): Vector2 {
            val dx = to.x - from.x
            val dy = to.y - from.y
            val d = sqrt(dx * dx + dy * dy)
            return if (d > 0.0001f) out.set(dx / d, dy / d) else out.set(1f, 0f)
        }

        fun create(spec: PatternSpec, bulletLifetime: Float, bulletRadius: Float): Pattern = when (spec) {
            is PatternSpec.Dash -> DashPattern(spec)
            is PatternSpec.Ground -> GroundPattern(spec)
            is PatternSpec.Stream -> StreamPattern(spec, bulletLifetime, bulletRadius)
            is PatternSpec.Barrage -> BarragePattern(spec, bulletLifetime, bulletRadius)
        }
    }
}
