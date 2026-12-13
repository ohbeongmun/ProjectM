package com.projectm.ui

import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener

/**
 * 버튼 누르기 처리: 누른 뒤 **버튼 안에서 손을 떼야** [onClick].
 * 누르는 순간이 아니라 뗄 때 처리해서, 같은 터치가 다음 화면의 다른 것을 누르지 않게 한다.
 * [enabled] 가 false 면 눌러도 아무 일 없음 (터치는 받아서 뒤로 새지 않게 한다).
 */
class PressListener(
    private val enabled: () -> Boolean,
    private val onClick: () -> Unit,
) : InputListener() {

    /** 지금 눌려 있고 손가락이 버튼 위에 있으면 true (그리기용) */
    var isPressed = false
        private set
    private var pointerDown = -1

    override fun touchDown(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int): Boolean {
        if (pointerDown >= 0) return false
        if (enabled()) {
            pointerDown = pointer
            isPressed = true
        }
        return true
    }

    override fun touchDragged(event: InputEvent, x: Float, y: Float, pointer: Int) {
        if (pointer != pointerDown) return
        isPressed = inside(event, x, y)
    }

    override fun touchUp(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int) {
        if (pointer != pointerDown) return
        val click = isPressed && inside(event, x, y) && enabled()
        pointerDown = -1
        isPressed = false
        if (click) {
            onAnyClick?.invoke()
            onClick()
        }
    }

    /** 화면이 바뀌거나 창이 닫힐 때 눌림 상태를 지운다 */
    fun reset() {
        pointerDown = -1
        isPressed = false
    }

    companion object {
        /** 모든 버튼이 눌릴 때 (클릭 효과음). ProjectMGame 이 정한다 */
        var onAnyClick: (() -> Unit)? = null
    }

    private fun inside(event: InputEvent, x: Float, y: Float): Boolean {
        val a = event.listenerActor ?: return false
        return x >= 0f && y >= 0f && x <= a.width && y <= a.height
    }
}
