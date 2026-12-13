package com.projectm.data

import com.badlogic.gdx.utils.JsonValue

/** elites.json 에서 읽은 정예 적 (명세서 7.3). 능력치는 원본 일반 적 × 배율. */
class EliteData private constructor(
    private val types: Map<String, EliteType>,
    val radius: Float,
    val bulletLifetime: Float,
    val bulletRadius: Float,
) {
    class EliteType(
        val id: String,
        val name: String,
        val base: EnemyData.EnemyType,
        val hp: Float,
        val speed: Float,
        val contactDamage: Float,
        val exp: Int,
        val pattern: PatternSpec,
    )

    operator fun get(id: String): EliteType? = types[id]

    companion object {
        fun from(root: JsonValue, enemies: EnemyData): EliteData {
            val r = DataReader(DataFile.ELITES.fileName)
            val m = r.obj(root, "multipliers")
            val hpMul = r.float(m, "hp")
            val speedMul = r.float(m, "speed")
            val contactMul = r.float(m, "contactDamage")
            val expMul = r.float(m, "exp")
            val bullet = r.obj(root, "bullet")

            val types = LinkedHashMap<String, EliteType>()
            for (e in r.children(r.obj(root, "elites"))) {
                if (e.name.startsWith("_")) continue
                val baseId = r.string(e, "base")
                val base = enemies[baseId] ?: r.fail(e, "base", "'$baseId' 가 enemies.json 에 없습니다")
                types[e.name] = EliteType(
                    id = e.name,
                    name = r.string(e, "name"),
                    base = base,
                    hp = base.hp * hpMul,
                    speed = base.speed * speedMul,
                    contactDamage = base.contactDamage * contactMul,
                    exp = Math.round(base.exp * expMul),
                    pattern = PatternSpec.read(r, e),
                )
            }
            return EliteData(
                types = types,
                radius = r.float(root, "radius"),
                bulletLifetime = r.float(bullet, "lifetime"),
                bulletRadius = r.float(bullet, "radius"),
            )
        }
    }
}
