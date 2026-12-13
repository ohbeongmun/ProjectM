package com.projectm.audio

/**
 * 배경음 ID (명세서 12장). [fileName] 은 `assets/audio/bgm/` 안의 파일 이름(확장자 제외).
 * 임시 이름이다. 사운드 문서(ProjectM_SoundSpec.md)를 받으면 그 ID·파일 이름으로 바꾼다.
 */
enum class MusicId(val fileName: String) {
    Menu("bgm_menu"),
    Stage("bgm_stage"),
    Boss("bgm_boss"),
}
