package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.JsonValue

/** enemies.json 에서 읽은 일반 적 A~D (명세서 7.2). */
class EnemyData private constructor(private val types: Map<String, EnemyType>) {

    /** 적 한 종류. 색은 임시 도형 색 한 가지 (구간마다 다름, 7.2). */
    class EnemyType(
        val id: String,
        val name: String,
        val hp: Float,
        val speed: Float,
        val contactDamage: Float,
        val exp: Int,
        val radius: Float,
        val color: Color,
    )

    /** 모든 적 중 가장 큰 충돌 반경. 격자 검색 범위를 정할 때 쓴다 */
    val maxRadius: Float = types.values.maxOfOrNull { it.radius } ?: 0f

    operator fun get(id: String): EnemyType? = types[id]

    companion object {
        fun from(root: JsonValue): EnemyData {
            val r = DataReader(DataFile.ENEMIES.fileName)
            val enemies = r.obj(root, "enemies")
            val types = LinkedHashMap<String, EnemyType>()
            for (e in r.children(enemies)) {
                if (e.name.startsWith("_")) continue
                types[e.name] = EnemyType(
                    id = e.name,
                    name = r.string(e, "name"),
                    hp = r.float(e, "hp"),
                    speed = r.float(e, "speed"),
                    contactDamage = r.float(e, "contactDamage"),
                    exp = r.int(e, "exp"),
                    radius = r.float(e, "radius"),
                    color = r.color(e, "color"),
                )
            }
            return EnemyData(types)
        }
    }
}
