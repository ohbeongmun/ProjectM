package com.projectm.game

/**
 * 직접 만든 간단한 객체 풀 (libGDX Pool 대신, 명세서 1장 4번). 적·탄·드롭을 재사용한다.
 * [obtain] 은 남은 것이 있으면 꺼내고 없을 때만 [factory] 로 만든다. [free] 로 돌려준다.
 * 처음 [prefill] 개를 미리 만들어 두어 게임 중에는 거의 새로 만들지 않는다.
 */
class SimplePool<T>(prefill: Int, private val factory: () -> T) {

    private val free = ArrayList<T>(prefill)

    init {
        repeat(prefill) { free.add(factory()) }
    }

    fun obtain(): T = if (free.isEmpty()) factory() else free.removeAt(free.size - 1)

    fun free(item: T) {
        free.add(item)
    }
}
