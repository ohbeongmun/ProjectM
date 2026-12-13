package com.projectm.weapons

import com.projectm.data.WeaponData

/**
 * 폭풍 단검 (명세서 5.4): 단검 진화. 쿨타임 0.3초, 한 발 피해 12, 관통 3 (최대 4명), 3발.
 * 속도·수명·넉백·부채꼴 간격은 단검과 같다.
 */
class StormDagger(
    data: WeaponData.Dagger,
    private val evolved: WeaponData.StormDagger,
) : Dagger(data, data.levels.size) {

    override val isEvolved: Boolean get() = true

    override fun params(): WeaponData.DaggerLevel = evolved.level
}
