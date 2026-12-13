package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.JsonValue

/** boss.json 에서 읽은 최종 보스 (명세서 8장). 패턴 수치는 정예와 같은 [PatternSpec]. */
class BossData private constructor(
    val hp: Float,
    val radius: Float,
    val drawRadius: Float,
    val color: Color,
    val speed: Float,
    val contactDamage: Float,
    val souls: Int,
    val bulletRadius: Float,
    val phase1: Phase,
    val phase2: Phase,
    /** 2페이즈로 바뀌는 체력 비율 (0.5 = 50%) */
    val phase2HpRatio: Float,
    val phase2SpeedMultiplier: Float,
    val phase2FlashTime: Float,
) {
    /** 패턴 4종. 순서는 [Kind] 와 같다 */
    enum class Kind(val key: String) { Dash("dash"), Barrage("barrage"), Ground("ground"), Stream("stream") }

    class PatternEntry(val spec: PatternSpec, val bulletLifetime: Float)

    class Phase(val chaseTime: Float, val patterns: List<PatternEntry>)

    companion object {
        fun from(root: JsonValue): BossData {
            val r = DataReader(DataFile.BOSS.fileName)
            val s = r.obj(root, "stats")
            val p1 = r.obj(root, "phase1")
            val p2 = r.obj(root, "phase2")
            return BossData(
                hp = r.float(s, "hp"),
                radius = r.float(s, "radius"),
                drawRadius = r.float(s, "drawRadius"),
                color = r.color(s, "color"),
                speed = r.float(s, "speed"),
                contactDamage = r.float(s, "contactDamage"),
                souls = r.int(s, "souls"),
                bulletRadius = r.float(s, "bulletRadius"),
                phase1 = readPhase(r, p1),
                phase2 = readPhase(r, p2),
                phase2HpRatio = r.float(p2, "hpRatio"),
                phase2SpeedMultiplier = r.float(p2, "speedMultiplier"),
                phase2FlashTime = r.float(p2, "flashTime"),
            )
        }

        private fun readPhase(r: DataReader, phase: JsonValue): Phase {
            val patterns = r.obj(phase, "patterns")
            val list = Kind.entries.map { kind ->
                val p = r.obj(patterns, kind.key)
                val spec = PatternSpec.read(r, p, needsCooldown = false)
                // 종류가 자리와 맞는지 확인 (dash 자리에 barrage 를 적는 실수 방지)
                val ok = when (kind) {
                    Kind.Dash -> spec is PatternSpec.Dash
                    Kind.Barrage -> spec is PatternSpec.Barrage
                    Kind.Ground -> spec is PatternSpec.Ground
                    Kind.Stream -> spec is PatternSpec.Stream
                }
                if (!ok) r.fail(p, "pattern", "'${kind.key}' 자리에는 pattern \"${kind.key}\" 를 적어야 합니다")
                PatternEntry(spec, r.floatOr(p, "bulletLifetime", 0f))
            }
            return Phase(r.float(phase, "chaseTime"), list)
        }
    }
}
