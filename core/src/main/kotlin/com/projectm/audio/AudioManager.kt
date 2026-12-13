package com.projectm.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.utils.Disposable
import com.projectm.meta.Settings

/**
 * 소리 재생 자리 (명세서 12장). 효과음은 libGDX `Sound`, 배경음은 `Music`.
 * - 소리 파일이 없으면 아무 소리도 내지 않고 오류도 내지 않는다
 * - 같은 효과음이 한 프레임에 여러 번 요청되면 한 번만 재생한다 ([endFrame] 에서 초기화)
 * - 볼륨은 [settings] 를 따른다. 설정을 바꾸면 [applyVolume]
 * 파일 확장자는 ogg, wav, mp3 순서로 찾는다.
 */
class AudioManager(private val settings: Settings) : Disposable {

    private val sounds = arrayOfNulls<Sound>(SoundId.entries.size)
    private val playedThisFrame = BooleanArray(SoundId.entries.size)
    private val musics = arrayOfNulls<Music>(MusicId.entries.size)
    private var current: MusicId? = null

    init {
        var soundCount = 0
        for (id in SoundId.entries) {
            val f = find(SFX_DIR, id.fileName) ?: continue
            sounds[id.ordinal] = load(f) { Gdx.audio.newSound(it) }
            if (sounds[id.ordinal] != null) soundCount++
        }
        var musicCount = 0
        for (id in MusicId.entries) {
            val f = find(BGM_DIR, id.fileName) ?: continue
            musics[id.ordinal] = load(f) { Gdx.audio.newMusic(it) }?.also { it.isLooping = true }
            if (musics[id.ordinal] != null) musicCount++
        }
        Gdx.app.log(TAG, "효과음 $soundCount/${SoundId.entries.size}, 배경음 $musicCount/${MusicId.entries.size} 개 읽음")
    }

    /** 효과음 한 번. 이번 프레임에 이미 낸 소리면 무시 */
    fun play(id: SoundId) {
        if (playedThisFrame[id.ordinal]) return
        playedThisFrame[id.ordinal] = true
        val s = sounds[id.ordinal] ?: return
        if (settings.sfxVolume > 0f) s.play(settings.sfxVolume)
    }

    /** 배경음을 [id] 로 바꾼다 (반복 재생). 이미 그 곡이면 그대로 */
    fun playMusic(id: MusicId) {
        if (current == id) return
        stopMusic()
        current = id
        val m = musics[id.ordinal] ?: return
        m.volume = settings.bgmVolume
        m.play()
    }

    fun stopMusic() {
        val c = current ?: return
        musics[c.ordinal]?.stop()
        current = null
    }

    /** 설정의 배경음 볼륨을 지금 곡에 바로 반영 (효과음은 다음 재생부터) */
    fun applyVolume() {
        val c = current ?: return
        musics[c.ordinal]?.volume = settings.bgmVolume
    }

    /** 매 프레임 끝에 부른다 */
    fun endFrame() {
        java.util.Arrays.fill(playedThisFrame, false)
    }

    override fun dispose() {
        for (s in sounds) s?.dispose()
        for (m in musics) m?.dispose()
    }

    private fun find(dir: String, name: String): FileHandle? {
        for (ext in EXTENSIONS) {
            val f = Gdx.files.internal("$dir/$name.$ext")
            if (f.exists()) return f
        }
        return null
    }

    private fun <T> load(file: FileHandle, make: (FileHandle) -> T): T? = try {
        make(file)
    } catch (e: Exception) {
        // 파일이 깨졌어도 게임은 계속 (소리만 안 남)
        Gdx.app.error(TAG, "소리 파일을 읽지 못함: ${file.path()} (${e.message})")
        null
    }

    private companion object {
        const val TAG = "AudioManager"
        const val SFX_DIR = "audio/sfx"
        const val BGM_DIR = "audio/bgm"
        val EXTENSIONS = arrayOf("ogg", "wav", "mp3")
    }
}
