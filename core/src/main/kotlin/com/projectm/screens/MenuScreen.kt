package com.projectm.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.projectm.ProjectMGame
import com.projectm.audio.MusicId

/**
 * 메뉴 화면 공통: 화면 픽셀 좌표 Stage, 뒤로 가기(ESC·BACK), 30fps (명세서 2장).
 * 화면 크기가 바뀌면 [layout] 으로 다시 배치한다.
 */
abstract class MenuScreen(protected val game: ProjectMGame) : ScreenAdapter(), BackHandler {

    protected val shapes = ShapeRenderer()
    protected val stage = Stage(ScreenViewport())
    protected val fonts = game.fonts
    protected val texts = game.texts

    private val keyInput = object : InputAdapter() {
        override fun keyDown(keycode: Int): Boolean {
            if (keycode != Input.Keys.BACK && keycode != Input.Keys.ESCAPE) return false
            onBack()
            return true
        }
    }

    override fun show() {
        Gdx.graphics.setForegroundFPS(MENU_FPS)
        game.audio.playMusic(MusicId.Menu)
        Gdx.input.inputProcessor = InputMultiplexer(keyInput, stage)
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        stage.act(delta)
        stage.viewport.apply()
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
        layout(width.toFloat(), height.toFloat())
    }

    /** 화면 픽셀 크기 [w]×[h] 에 맞춰 배치. 노치 쪽(안전 영역 밖)에는 아무것도 두지 않는다 */
    protected abstract fun layout(w: Float, h: Float)

    override fun dispose() {
        stage.dispose()
        shapes.dispose()
    }

    protected companion object {
        const val MENU_FPS = 30
    }
}
