package com.projectm.weapons

import com.projectm.data.WeaponData

/**
 * 참월 (명세서 5.4): 베기 진화. 캐릭터 중심 360° 원형 베기, 피해 40.
 * 기준점이 캐릭터 중심이라 offset 0. 넉백·이펙트 시간은 베기와 같다.
 */
class MoonSlash(
    data: WeaponData.Slash,
    private val evolved: WeaponData.MoonSlash,
) : Slash(data, data.levels.size) {

    override val isEvolved: Boolean get() = true

    override fun params(): WeaponData.SlashLevel = evolved.level
    override val arcDeg: Float get() = 360f
    override val offset: Float get() = 0f
}
