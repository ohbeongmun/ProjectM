package com.projectm.meta

import com.projectm.data.UpgradeId

/**
 * 저장 내용 (명세서 10.3): 보유 소울, 영구 강화 6종 단계, 설정(볼륨·진동).
 * 앱이 켜져 있는 동안 하나만 있고, [SaveSystem] 이 파일과 주고받는다.
 */
class SaveData {
    /** 보유 소울 (0 이상) */
    var souls = 0
        set(value) {
            field = value.coerceAtLeast(0)
        }

    /** UpgradeId 순서. 0 = 안 삼 */
    val upgradeLevels = IntArray(UpgradeId.entries.size)

    val settings = Settings()

    fun upgradeLevel(id: UpgradeId): Int = upgradeLevels[id.ordinal]
}
