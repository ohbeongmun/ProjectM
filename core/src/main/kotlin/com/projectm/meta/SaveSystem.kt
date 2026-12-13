package com.projectm.meta

import com.badlogic.gdx.Application
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.utils.JsonReader
import com.badlogic.gdx.utils.JsonValue
import com.badlogic.gdx.utils.JsonWriter
import com.projectm.data.UpgradeId

/**
 * save.json 읽기·쓰기 (명세서 10.3). 폰은 `Gdx.files.local("save.json")`.
 * PC 테스트 빌드는 작업 폴더가 assets/ 라서 사용자 폴더의 `.projectm/save.json` 을 쓴다 ([forThisPlatform]).
 * - 파일이 없거나 깨졌으면 기본값으로 새로 만든다
 * - 값이 이상하면(음수 소울, 최대를 넘는 단계 등) 그 항목만 바로잡는다
 * - 쓰는 도중 앱이 꺼져도 이전 파일이 깨지지 않게 임시 파일에 쓴 뒤 바꿔 넣는다
 */
class SaveSystem(private val maxUpgradeLevel: Int, private val file: FileHandle) {

    private val tempFile: FileHandle get() = file.sibling(file.name() + ".tmp")

    fun load(): SaveData {
        val data = SaveData()
        if (!file.exists()) {
            Gdx.app.log(TAG, "저장 파일 없음: 기본값으로 새로 만듦")
            save(data)
            return data
        }
        try {
            val root = JsonReader().parse(file)
            if (root == null || !root.isObject) throw IllegalStateException("최상위가 객체가 아님")
            read(root, data)
        } catch (e: Exception) {
            Gdx.app.error(TAG, "저장 파일이 깨짐: 기본값으로 새로 만듦 (${e.message})")
            val fresh = SaveData()
            save(fresh)
            return fresh
        }
        return data
    }

    fun save(data: SaveData) {
        try {
            val root = JsonValue(JsonValue.ValueType.`object`)
            root.addChild(KEY_VERSION, JsonValue(VERSION.toLong()))
            root.addChild(KEY_SOULS, JsonValue(data.souls.toLong()))
            val upgrades = JsonValue(JsonValue.ValueType.`object`)
            for (id in UpgradeId.entries) upgrades.addChild(id.name, JsonValue(data.upgradeLevel(id).toLong()))
            root.addChild(KEY_UPGRADES, upgrades)
            val s = data.settings
            val settings = JsonValue(JsonValue.ValueType.`object`)
            settings.addChild(KEY_BGM, JsonValue(s.bgmVolume.toDouble()))
            settings.addChild(KEY_SFX, JsonValue(s.sfxVolume.toDouble()))
            settings.addChild(KEY_VIBRATION, JsonValue(s.vibration))
            root.addChild(KEY_SETTINGS, settings)

            tempFile.writeString(root.prettyPrint(JsonWriter.OutputType.json, 0), false, Charsets.UTF_8.name())
            tempFile.moveTo(file)
        } catch (e: Exception) {
            // 저장 실패로 게임이 멈추지는 않게 한다
            Gdx.app.error(TAG, "저장 실패: ${e.message}")
        }
    }

    private fun read(root: JsonValue, data: SaveData) {
        data.souls = intOr(root, KEY_SOULS, 0)
        val upgrades = root.get(KEY_UPGRADES)
        if (upgrades != null && upgrades.isObject) {
            for (id in UpgradeId.entries) {
                data.upgradeLevels[id.ordinal] = intOr(upgrades, id.name, 0).coerceIn(0, maxUpgradeLevel)
            }
        }
        val settings = root.get(KEY_SETTINGS)
        if (settings != null && settings.isObject) {
            data.settings.bgmVolume = floatOr(settings, KEY_BGM, data.settings.bgmVolume)
            data.settings.sfxVolume = floatOr(settings, KEY_SFX, data.settings.sfxVolume)
            val v = settings.get(KEY_VIBRATION)
            if (v != null && v.isBoolean) data.settings.vibration = v.asBoolean()
        }
    }

    private fun intOr(parent: JsonValue, name: String, default: Int): Int {
        val v = parent.get(name)
        return if (v != null && v.isNumber) v.asInt() else default
    }

    private fun floatOr(parent: JsonValue, name: String, default: Float): Float {
        val v = parent.get(name)
        return if (v != null && v.isNumber) v.asFloat() else default
    }

    companion object {
        /** 저장 파일 위치. PC 는 assets/ 를 더럽히지 않도록 사용자 폴더에 둔다 */
        fun forThisPlatform(): FileHandle =
            if (Gdx.app.type == Application.ApplicationType.Desktop) Gdx.files.external(DESKTOP_PATH)
            else Gdx.files.local(FILE_NAME)

        private const val TAG = "SaveSystem"
        private const val FILE_NAME = "save.json"
        private const val DESKTOP_PATH = ".projectm/save.json"
        private const val VERSION = 1
        private const val KEY_VERSION = "version"
        private const val KEY_SOULS = "souls"
        private const val KEY_UPGRADES = "upgrades"
        private const val KEY_SETTINGS = "settings"
        private const val KEY_BGM = "bgmVolume"
        private const val KEY_SFX = "sfxVolume"
        private const val KEY_VIBRATION = "vibration"
    }
}
