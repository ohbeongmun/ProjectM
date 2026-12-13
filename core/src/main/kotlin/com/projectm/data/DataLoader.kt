package com.projectm.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import com.badlogic.gdx.utils.JsonValue
import com.badlogic.gdx.utils.SerializationException
import java.util.EnumMap

/**
 * assets/data/ 의 JSON 파일 9개를 게임 시작 시 한 번 읽는다.
 *
 * 파일이 없거나 JSON 문법이 깨져도 앱을 멈추지 않는다.
 * 오류를 로그에 남기고 그 파일은 빈 객체로 둔다.
 */
object DataLoader {

    private const val TAG = "DataLoader"
    private const val DATA_DIR = "data/"

    fun loadAll(): GameData {
        val reader = JsonReader()
        val values = EnumMap<DataFile, JsonValue>(DataFile::class.java)
        var loaded = 0
        for (file in DataFile.entries) {
            val value = load(reader, file)
            if (value != null) {
                values[file] = value
                loaded++
            } else {
                values[file] = JsonValue(JsonValue.ValueType.`object`)
            }
        }
        Gdx.app.log(TAG, "데이터 파일 ${DataFile.entries.size}개 중 ${loaded}개 읽음")
        return GameData(values)
    }

    private fun load(reader: JsonReader, file: DataFile): JsonValue? {
        val handle = Gdx.files.internal(DATA_DIR + file.fileName)
        if (!handle.exists()) {
            Gdx.app.error(TAG, "파일 없음: ${handle.path()}")
            return null
        }
        return try {
            val value = reader.parse(handle)
            if (value == null || !value.isObject) {
                Gdx.app.error(TAG, "최상위가 JSON 객체가 아님: ${handle.path()}")
                null
            } else {
                value
            }
        } catch (e: SerializationException) {
            Gdx.app.error(TAG, "JSON 읽기 실패: ${handle.path()}", e)
            null
        }
    }
}
