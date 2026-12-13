package com.projectm.data

import com.badlogic.gdx.utils.JsonValue

/**
 * 공격 패턴 수치 (명세서 7.3·8.3). 정예와 보스가 같은 패턴 코드(patterns/)에 수치만 다르게 준다.
 * 시간은 초, 길이는 u, 속도는 u/초, 각도는 도(°).
 */
sealed class PatternSpec(val cooldown: Float, val damage: Float) {

    /**
     * 돌진: 예고선을 보이며 정지 → 예고선 방향으로 돌진. 돌진 중 접촉 피해 = damage.
     * repeat 회 연속 (보스 2페이즈). 두 번째부터 예고 시간은 repeatTelegraphTime.
     */
    class Dash(
        cooldown: Float, damage: Float,
        val telegraphTime: Float,
        val length: Float,
        val width: Float,
        val speed: Float,
        val repeat: Int,
        val repeatTelegraphTime: Float,
    ) : PatternSpec(cooldown, damage)

    /** 낙하 장판: 플레이어 위치 1곳 + 주변 scatter 안 무작위 (count − 1)곳 */
    class Ground(
        cooldown: Float, damage: Float,
        val telegraphTime: Float,
        val radius: Float,
        val count: Int,
        val scatter: Float,
        val activeTime: Float,
    ) : PatternSpec(cooldown, damage)

    /** 조준 연사: 발광 + 얇은 조준선 → 제자리에서 interval 간격 shots 발, 매 발 다시 조준 */
    class Stream(
        cooldown: Float, damage: Float,
        val chargeTime: Float,
        val shots: Int,
        val interval: Float,
        val bulletSpeed: Float,
    ) : PatternSpec(cooldown, damage)

    /** 원형 탄막: 발광 → directions 방향 탄을 waveInterval 간격 waves 회, 회차마다 rotateDeg 회전 */
    class Barrage(
        cooldown: Float, damage: Float,
        val chargeTime: Float,
        val directions: Int,
        val waves: Int,
        val waveInterval: Float,
        val rotateDeg: Float,
        val bulletSpeed: Float,
    ) : PatternSpec(cooldown, damage)

    companion object {
        /**
         * [p] 의 "pattern" 값(dash·ground·stream·barrage)에 맞는 수치를 읽는다.
         * 보스는 패턴 사이를 추적 시간으로 정해서 cooldown 이 없다 ([needsCooldown] = false).
         */
        fun read(r: DataReader, p: JsonValue, needsCooldown: Boolean = true): PatternSpec {
            val cooldown = if (needsCooldown) r.float(p, "cooldown") else 0f
            val damage = r.float(p, "damage")
            return when (val kind = r.string(p, "pattern")) {
                "dash" -> Dash(
                    cooldown, damage,
                    telegraphTime = r.float(p, "telegraphTime"),
                    length = r.float(p, "length"),
                    width = r.float(p, "width"),
                    speed = r.float(p, "speed"),
                    repeat = r.intOr(p, "repeat", 1).coerceAtLeast(1),
                    repeatTelegraphTime = r.floatOr(p, "repeatTelegraphTime", r.float(p, "telegraphTime")),
                )
                "ground" -> Ground(
                    cooldown, damage,
                    telegraphTime = r.float(p, "telegraphTime"),
                    radius = r.float(p, "radius"),
                    count = r.int(p, "count"),
                    scatter = r.float(p, "scatter"),
                    activeTime = r.float(p, "activeTime"),
                )
                "stream" -> Stream(
                    cooldown, damage,
                    chargeTime = r.float(p, "chargeTime"),
                    shots = r.int(p, "shots"),
                    interval = r.float(p, "interval"),
                    bulletSpeed = r.float(p, "bulletSpeed"),
                )
                "barrage" -> Barrage(
                    cooldown, damage,
                    chargeTime = r.float(p, "chargeTime"),
                    directions = r.int(p, "directions"),
                    waves = r.int(p, "waves"),
                    waveInterval = r.float(p, "waveInterval"),
                    rotateDeg = r.float(p, "rotateDeg"),
                    bulletSpeed = r.float(p, "bulletSpeed"),
                )
                else -> r.fail(p, "pattern", "'$kind' 는 쓸 수 없습니다 (dash, ground, stream, barrage)")
            }
        }
    }
}
