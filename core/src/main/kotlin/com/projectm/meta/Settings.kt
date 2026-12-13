package com.projectm.meta

/**
 * 설정 값 (명세서 11.6): 배경음·효과음 볼륨, 진동 켜기/끄기.
 * 7단계에서는 앱이 켜져 있는 동안만 유지한다. 저장·불러오기와 볼륨 연결(AudioManager)은 8단계.
 */
class Settings {
    /** 0~1 */
    var bgmVolume = DEFAULT_VOLUME
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    /** 0~1 */
    var sfxVolume = DEFAULT_VOLUME
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    /** 피격 진동 (명세서 4.4) */
    var vibration = true

    private companion object {
        const val DEFAULT_VOLUME = 1f
    }
}
