package com.projectm.data

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.GdxRuntimeException
import com.badlogic.gdx.utils.JsonValue

/**
 * JSON 값을 꺼내는 도우미. 항목이 없거나 형식이 틀리면
 * "파일: 위치.항목 이유" (예: spawn.json: phases[2].enemy 항목이 없습니다) 오류를 내서
 * JSON 어디를 고쳐야 하는지 바로 알 수 있게 한다.
 */
class DataReader(private val fileName: String) {

    fun obj(parent: JsonValue, name: String): JsonValue {
        val value = require(parent, name)
        if (!value.isObject) fail(parent, name, "객체({ })여야 합니다")
        return value
    }

    fun array(parent: JsonValue, name: String): JsonValue {
        val value = require(parent, name)
        if (!value.isArray) fail(parent, name, "배열([ ])이어야 합니다")
        return value
    }

    fun float(parent: JsonValue, name: String): Float {
        val value = require(parent, name)
        if (!value.isNumber) fail(parent, name, "숫자여야 합니다")
        return value.asFloat()
    }

    fun int(parent: JsonValue, name: String): Int {
        val value = require(parent, name)
        if (!value.isNumber) fail(parent, name, "숫자여야 합니다")
        return value.asInt()
    }

    /** 없어도 되는 항목. 없으면 [default] */
    fun floatOr(parent: JsonValue, name: String, default: Float): Float =
        if (parent.has(name)) float(parent, name) else default

    /** 없어도 되는 항목. 없으면 [default] */
    fun intOr(parent: JsonValue, name: String, default: Int): Int =
        if (parent.has(name)) int(parent, name) else default

    fun string(parent: JsonValue, name: String): String {
        val value = require(parent, name)
        if (!value.isString) fail(parent, name, "문자열(\" \")이어야 합니다")
        return value.asString()
    }

    /** "RRGGBB" 또는 "RRGGBBAA" 형식의 색 */
    fun color(parent: JsonValue, name: String): Color = parseColor(parent, name, string(parent, name))

    /** 문자열 배열의 각 값을 색으로 */
    fun colors(parent: JsonValue, name: String): List<Color> =
        strings(parent, name).map { parseColor(parent, name, it) }

    fun strings(parent: JsonValue, name: String): List<String> {
        val arr = array(parent, name)
        return children(arr).map {
            if (!it.isString) fail(parent, name, "문자열 배열이어야 합니다")
            it.asString()
        }
    }

    /** 객체나 배열의 자식들 */
    fun children(value: JsonValue): List<JsonValue> {
        val result = ArrayList<JsonValue>(value.size)
        var child = value.child
        while (child != null) {
            result.add(child)
            child = child.next
        }
        return result
    }

    /** 데이터 사이의 연결이 틀렸을 때 (예: spawn.json 의 적 ID가 enemies.json 에 없음) */
    fun fail(parent: JsonValue, name: String, reason: String): Nothing =
        throw GdxRuntimeException("$fileName: ${pathOf(parent, name)} $reason")

    private fun require(parent: JsonValue, name: String): JsonValue =
        parent.get(name) ?: fail(parent, name, "항목이 없습니다")

    private fun parseColor(parent: JsonValue, name: String, text: String): Color =
        try {
            Color.valueOf(text)
        } catch (@Suppress("UNUSED_PARAMETER") e: RuntimeException) {
            fail(parent, name, "\"RRGGBB\" 형식 색이어야 합니다 (지금 값: $text)")
        }

    private fun pathOf(parent: JsonValue, name: String): String {
        val parts = ArrayList<String>()
        parts.add(name)
        var current: JsonValue? = parent
        while (current?.parent != null) {
            val owner = current.parent
            parts.add(current.name ?: "[${indexIn(owner, current)}]")
            current = owner
        }
        parts.reverse()
        return parts.joinToString(".").replace(".[", "[")
    }

    private fun indexIn(owner: JsonValue, value: JsonValue): Int {
        var index = 0
        var child = owner.child
        while (child != null && child !== value) {
            index++
            child = child.next
        }
        return index
    }
}
