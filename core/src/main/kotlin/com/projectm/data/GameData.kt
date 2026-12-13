package com.projectm.data

import com.badlogic.gdx.utils.JsonValue
import java.util.EnumMap

/**
 * 읽어 들인 데이터 파일 묶음.
 *
 * 지금은 파일마다 JSON 원본(JsonValue)을 그대로 들고 있다.
 * 각 단계에서 필요한 항목이 생기면 이 패키지에 데이터 클래스를 추가해 옮긴다.
 */
class GameData(private val values: EnumMap<DataFile, JsonValue>) {

    /** 해당 파일의 최상위 JSON 객체. 파일이 없거나 깨졌으면 빈 객체. */
    operator fun get(file: DataFile): JsonValue = values.getValue(file)
}
