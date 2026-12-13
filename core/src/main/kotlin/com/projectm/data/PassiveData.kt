package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.JsonValue
import java.util.EnumMap

/** passives.json 에서 읽은 패시브 스킬 (명세서 5.3). */
class PassiveData private constructor(private val infos: EnumMap<PassiveId, Info>) {

    /** 패시브가 올리는 능력치 종류. JSON 값은 attack·projectileSpeed·area·cooldown */
    enum class Stat(val key: String) {
        Attack("attack"),
        ProjectileSpeed("projectileSpeed"),
        Area("area"),
        Cooldown("cooldown"),
    }

    class Info(
        val id: PassiveId,
        val name: String,
        val nameEn: String,
        /** 일시정지 창 슬롯 색 (명세서 11.3) */
        val color: Color,
        val stat: Stat,
        /** 레벨당 수치 (0.10 = 10%). 쿨타임은 줄어드는 양 */
        val perLevel: Float,
        val maxLevel: Int,
        val pairWeapon: WeaponId,
        val desc: String,
        val descEn: String,
    )

    operator fun get(id: PassiveId): Info = infos.getValue(id)

    /** PassiveId 순서 */
    fun all(): Collection<Info> = infos.values

    companion object {
        fun from(root: JsonValue): PassiveData {
            val r = DataReader(DataFile.PASSIVES.fileName)
            val passives = r.obj(root, "passives")
            val infos = EnumMap<PassiveId, Info>(PassiveId::class.java)
            for (id in PassiveId.entries) {
                val p = r.obj(passives, id.name)
                val statKey = r.string(p, "stat")
                val pair = r.string(p, "pairWeapon")
                infos[id] = Info(
                    id = id,
                    name = r.string(p, "name"),
                    nameEn = r.string(p, "nameEn"),
                    color = r.color(p, "color"),
                    stat = Stat.entries.firstOrNull { it.key == statKey }
                        ?: r.fail(p, "stat", "'$statKey' 는 쓸 수 없습니다 (${Stat.entries.joinToString { it.key }})"),
                    perLevel = r.float(p, "perLevel"),
                    maxLevel = r.int(p, "maxLevel"),
                    pairWeapon = WeaponId.entries.firstOrNull { it.name == pair }
                        ?: r.fail(p, "pairWeapon", "'$pair' 는 무기 이름이 아닙니다 (${WeaponId.entries.joinToString()})"),
                    desc = r.string(p, "desc"),
                    descEn = r.string(p, "descEn"),
                )
            }
            return PassiveData(infos)
        }
    }
}
