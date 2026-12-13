package com.projectm.data

import com.badlogic.gdx.utils.JsonValue

/** upgrades.json 에서 읽은 영구 강화 (명세서 10.2). */
class UpgradeData private constructor(
    private val infos: List<Info>,
    /** costs[n] = (n+1)단계 비용 */
    val costs: List<Int>,
) {
    class Info(
        val id: UpgradeId,
        val name: String,
        val nameEn: String,
        val perLevel: Float,
        /** true: 비율(0.05 = 5%), false: 그대로 더하는 값 */
        val percent: Boolean,
        /** true: 줄어드는 강화 (쿨타임) */
        val reduce: Boolean,
    )

    /** 최대 단계 = 비용 개수 */
    val maxLevel: Int get() = costs.size

    operator fun get(id: UpgradeId): Info = infos[id.ordinal]

    /** UpgradeId 순서 */
    fun all(): List<Info> = infos

    companion object {
        fun from(root: JsonValue): UpgradeData {
            val r = DataReader(DataFile.UPGRADES.fileName)
            val upgrades = r.obj(root, "upgrades")
            val infos = UpgradeId.entries.map { id ->
                val u = r.obj(upgrades, id.name)
                Info(
                    id = id,
                    name = r.string(u, "name"),
                    nameEn = r.string(u, "nameEn"),
                    perLevel = r.float(u, "perLevel"),
                    percent = bool(r, u, "percent"),
                    reduce = bool(r, u, "reduce"),
                )
            }
            val costsNode = r.array(root, "costs")
            val costs = r.children(costsNode).mapIndexed { i, c ->
                if (!c.isNumber || c.asInt() <= 0) r.fail(root, "costs", "${i + 1}번째 비용은 1 이상의 정수여야 합니다")
                c.asInt()
            }
            if (costs.isEmpty()) r.fail(root, "costs", "비용이 하나 이상 있어야 합니다")
            return UpgradeData(infos, costs)
        }

        private fun bool(r: DataReader, parent: JsonValue, name: String): Boolean {
            val v = parent.get(name) ?: r.fail(parent, name, "항목이 없습니다")
            if (!v.isBoolean) r.fail(parent, name, "true 또는 false 여야 합니다")
            return v.asBoolean()
        }
    }
}
