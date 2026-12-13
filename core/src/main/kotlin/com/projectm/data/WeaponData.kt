package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.JsonValue
import java.util.EnumMap

/** weapons.json 에서 읽은 무기 수치 (명세서 5.2). levels[0] = Lv1. */
class WeaponData private constructor(
    private val infos: EnumMap<WeaponId, Info>,
    val dagger: Dagger,
    val slash: Slash,
    val aura: Aura,
    val homingOrb: HomingOrb,
    val stormDagger: StormDagger,
    val moonSlash: MoonSlash,
    val sanctuary: Sanctuary,
    val meteorOrb: MeteorOrb,
) {
    /** 카드 표시용 공통 정보 */
    class Info(
        val id: WeaponId,
        val name: String,
        val nameEn: String,
        /** 일시정지 창 슬롯 색 (명세서 11.3) */
        val color: Color,
        val pairPassive: PassiveId,
        /** levelDesc[n] = Lv(n+1)로 올릴 때 문구. [0]은 무기 설명 */
        val levelDesc: List<String>,
        val levelDescEn: List<String>,
        /** 진화 무기 (명세서 5.4) */
        val evolution: Evolution,
    ) {
        val maxLevel: Int get() = levelDesc.size
    }

    /** 진화 무기 카드 표시용 */
    class Evolution(val id: String, val name: String, val nameEn: String, val desc: String, val descEn: String)

    // 진화 무기 수치. 적지 않은 값은 원래 무기 값을 쓴다
    class StormDagger(val level: DaggerLevel)
    class MoonSlash(val level: SlashLevel)
    class Sanctuary(val damage: Float, val tick: Float, val radiusMultiplier: Float, val slow: Float)
    class MeteorOrb(val level: OrbLevel, val explosionRadius: Float, val explosionRatio: Float)

    class Dagger(
        val knockback: Float,
        val projectileSpeed: Float,
        val lifetime: Float,
        val hitRadius: Float,
        val spreadDeg: Float,
        val levels: List<DaggerLevel>,
    )

    /** pierce: 관통 수. 최대 명중 수 = pierce + 1 */
    class DaggerLevel(val damage: Float, val cooldown: Float, val count: Int, val pierce: Int)

    class Slash(
        val knockback: Float,
        val offset: Float,
        val arcDeg: Float,
        val effectTime: Float,
        val levels: List<SlashLevel>,
    )

    class SlashLevel(val damage: Float, val cooldown: Float, val radius: Float)

    class Aura(val knockback: Float, val levels: List<AuraLevel>)

    class AuraLevel(val damage: Float, val tick: Float, val radius: Float)

    class HomingOrb(
        val knockback: Float,
        val projectileSpeed: Float,
        val turnRateDeg: Float,
        val lifetime: Float,
        val hitRadius: Float,
        val levels: List<OrbLevel>,
    )

    class OrbLevel(val damage: Float, val cooldown: Float, val count: Int)

    fun info(id: WeaponId): Info = infos.getValue(id)

    /** WeaponId 순서 */
    fun all(): Collection<Info> = infos.values

    companion object {
        const val MAX_LEVEL = 5

        fun from(root: JsonValue): WeaponData {
            val r = DataReader(DataFile.WEAPONS.fileName)
            val weapons = r.obj(root, "weapons")
            val infos = EnumMap<WeaponId, Info>(WeaponId::class.java)
            val levelsOf = EnumMap<WeaponId, List<JsonValue>>(WeaponId::class.java)
            val evolutions = r.obj(root, "evolutions")
            val evoOf = EnumMap<WeaponId, JsonValue>(WeaponId::class.java)
            for (id in WeaponId.entries) {
                val w = r.obj(weapons, id.name)
                val levels = r.children(r.array(w, "levels"))
                if (levels.size != MAX_LEVEL) r.fail(w, "levels", "Lv1~Lv$MAX_LEVEL ${MAX_LEVEL}개여야 합니다")
                levelsOf[id] = levels
                val pair = r.string(w, "pairPassive")
                val evoId = r.string(w, "evolution")
                val evo = r.obj(evolutions, evoId)
                evoOf[id] = evo
                infos[id] = Info(
                    id = id,
                    name = r.string(w, "name"),
                    nameEn = r.string(w, "nameEn"),
                    color = r.color(w, "color"),
                    pairPassive = PassiveId.entries.firstOrNull { it.name == pair }
                        ?: r.fail(w, "pairPassive", "'$pair' 는 패시브 이름이 아닙니다 (${PassiveId.entries.joinToString()})"),
                    levelDesc = levels.map { r.string(it, "desc") },
                    levelDescEn = levels.map { r.string(it, "descEn") },
                    evolution = Evolution(
                        id = evoId,
                        name = r.string(evo, "name"),
                        nameEn = r.string(evo, "nameEn"),
                        desc = r.string(evo, "desc"),
                        descEn = r.string(evo, "descEn"),
                    ),
                )
            }

            val d = r.obj(weapons, WeaponId.Dagger.name)
            val s = r.obj(weapons, WeaponId.Slash.name)
            val a = r.obj(weapons, WeaponId.Aura.name)
            val o = r.obj(weapons, WeaponId.HomingOrb.name)
            val sd = evoOf.getValue(WeaponId.Dagger)
            val ms = evoOf.getValue(WeaponId.Slash)
            val sa = evoOf.getValue(WeaponId.Aura)
            val mo = evoOf.getValue(WeaponId.HomingOrb)
            return WeaponData(
                infos = infos,
                dagger = Dagger(
                    knockback = r.float(d, "knockback"),
                    projectileSpeed = r.float(d, "projectileSpeed"),
                    lifetime = r.float(d, "lifetime"),
                    hitRadius = r.float(d, "hitRadius"),
                    spreadDeg = r.float(d, "spreadDeg"),
                    levels = levelsOf.getValue(WeaponId.Dagger).map {
                        DaggerLevel(r.float(it, "damage"), r.float(it, "cooldown"), r.int(it, "count"), r.int(it, "pierce"))
                    },
                ),
                slash = Slash(
                    knockback = r.float(s, "knockback"),
                    offset = r.float(s, "offset"),
                    arcDeg = r.float(s, "arcDeg"),
                    effectTime = r.float(s, "effectTime"),
                    levels = levelsOf.getValue(WeaponId.Slash).map {
                        SlashLevel(r.float(it, "damage"), r.float(it, "cooldown"), r.float(it, "radius"))
                    },
                ),
                aura = Aura(
                    knockback = r.float(a, "knockback"),
                    levels = levelsOf.getValue(WeaponId.Aura).map {
                        AuraLevel(r.float(it, "damage"), r.float(it, "tick"), r.float(it, "radius"))
                    },
                ),
                homingOrb = HomingOrb(
                    knockback = r.float(o, "knockback"),
                    projectileSpeed = r.float(o, "projectileSpeed"),
                    turnRateDeg = r.float(o, "turnRateDeg"),
                    lifetime = r.float(o, "lifetime"),
                    hitRadius = r.float(o, "hitRadius"),
                    levels = levelsOf.getValue(WeaponId.HomingOrb).map {
                        OrbLevel(r.float(it, "damage"), r.float(it, "cooldown"), r.int(it, "count"))
                    },
                ),
                stormDagger = StormDagger(
                    DaggerLevel(r.float(sd, "damage"), r.float(sd, "cooldown"), r.int(sd, "count"), r.int(sd, "pierce")),
                ),
                moonSlash = MoonSlash(
                    SlashLevel(r.float(ms, "damage"), r.float(ms, "cooldown"), r.float(ms, "radius")),
                ),
                sanctuary = Sanctuary(
                    damage = r.float(sa, "damage"),
                    tick = r.float(sa, "tick"),
                    radiusMultiplier = r.float(sa, "radiusMultiplier"),
                    slow = r.float(sa, "slow"),
                ),
                meteorOrb = MeteorOrb(
                    OrbLevel(r.float(mo, "damage"), r.float(mo, "cooldown"), r.int(mo, "count")),
                    explosionRadius = r.float(mo, "explosionRadius"),
                    explosionRatio = r.float(mo, "explosionRatio"),
                ),
            )
        }
    }
}
