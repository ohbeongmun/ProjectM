package com.projectm.data

import com.badlogic.gdx.utils.JsonValue

/** spawn.json 에서 읽은 구간별 생성 규칙 (명세서 7.4). */
class SpawnData private constructor(
    /** 화면 경계에서 몇 u 바깥에 생성하는지 */
    val spawnMargin: Float,
    val phases: List<Phase>,
    /** 정예 등장 시각 순서대로 (명세서 7.3) */
    val elites: List<EliteSpawn>,
) {
    class EliteSpawn(val time: Float, val elite: EliteData.EliteType)

    class Phase(
        val start: Float,
        val end: Float,
        val enemy: EnemyData.EnemyType,
        val maxAlive: Int,
        val interval: Float,
        val count: Int,
    )

    /** [time]초에 해당하는 구간. 없으면(마지막 구간 이후) null */
    fun phaseAt(time: Float): Phase? {
        for (i in phases.indices) {
            val p = phases[i]
            if (time >= p.start && time < p.end) return p
        }
        return null
    }

    companion object {
        fun from(root: JsonValue, enemies: EnemyData, eliteData: EliteData): SpawnData {
            val r = DataReader(DataFile.SPAWN.fileName)
            val phases = r.children(r.array(root, "phases")).map { p ->
                val enemyId = r.string(p, "enemy")
                val enemy = enemies[enemyId] ?: r.fail(p, "enemy", "'$enemyId' 가 enemies.json 에 없습니다")
                val interval = r.float(p, "interval")
                if (interval <= 0f) r.fail(p, "interval", "0보다 커야 합니다")
                Phase(
                    start = r.float(p, "start"),
                    end = r.float(p, "end"),
                    enemy = enemy,
                    maxAlive = r.int(p, "maxAlive"),
                    interval = interval,
                    count = r.int(p, "count"),
                )
            }
            val elites = r.children(r.array(root, "elites")).map { e ->
                val id = r.string(e, "elite")
                EliteSpawn(
                    time = r.float(e, "time"),
                    elite = eliteData[id] ?: r.fail(e, "elite", "'$id' 가 elites.json 에 없습니다"),
                )
            }.sortedBy { it.time }
            return SpawnData(r.float(root, "spawnMargin"), phases, elites)
        }
    }
}
