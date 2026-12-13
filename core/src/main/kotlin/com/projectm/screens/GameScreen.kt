package com.projectm.screens

import com.badlogic.gdx.Application
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.projectm.ProjectMGame
import com.projectm.audio.MusicId
import com.projectm.audio.SoundId
import com.projectm.data.BalanceData
import com.projectm.game.GameState
import com.projectm.game.GameWorld
import com.projectm.game.Rules
import com.projectm.progression.LevelUpChoice
import com.projectm.ui.ConfirmDialog
import com.projectm.ui.DebugStats
import com.projectm.ui.DodgeButton
import com.projectm.ui.Hud
import com.projectm.ui.Joystick
import com.projectm.ui.LevelUpPanel
import com.projectm.ui.Notice
import com.projectm.ui.PauseButton
import com.projectm.ui.PausePanel
import com.projectm.ui.RecipePanel
import com.projectm.ui.ResultPanel
import com.projectm.ui.SettingsPanel
import com.projectm.ui.TestTools
import kotlin.math.min

/**
 * 인게임 화면. 상태(GameState), 입력, 카메라, 그리기, UI 를 맡고
 * 게임 세계의 규칙은 [GameWorld] 가 맡는다.
 */
class GameScreen(
    private val game: ProjectMGame,
    character: BalanceData.Character,
) : ScreenAdapter(), BackHandler {

    private val balance = game.balance
    private val fonts = game.fonts
    private val texts = game.texts
    private val isDesktop = Gdx.app.type == Application.ApplicationType.Desktop

    // 게임 세계: 보이는 세로 길이를 고정하고 가로는 화면 비율에 따라 늘린다 (명세서 2장)
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(MIN_VIEW_WIDTH, balance.cameraViewHeight, camera)
    private val shapes = ShapeRenderer()

    private val world = GameWorld(game, character)
    private val rules = Rules()

    // UI: 화면 픽셀 좌표. 나중에 넣은 것이 위에 그려지고 터치도 먼저 받는다
    private val stage = Stage(ScreenViewport())
    private val joystick = Joystick(shapes, balance.controls)
    private val dodgeButton = DodgeButton(shapes, balance.controls) { dodgeRequested = true }
    private val hud = Hud(world, shapes, fonts)
    private val pauseButton = PauseButton(shapes) { if (state == GameState.Playing) pauseGame() }
    private val levelUpPanel = LevelUpPanel(
        shapes, fonts, texts, game.weaponData, game.passiveData, balance.levelUpFallback,
    ) { choice -> onLevelUpPicked(choice) }
    private val notice = Notice(
        fonts, texts, game.weaponData, game.passiveData, balance.chest.noticeTime, balance.chest.fallbackSouls,
    )
    private val pausePanel = PausePanel(
        shapes, fonts, texts, game.weaponData, game.passiveData, balance.slots,
        onResume = { resumeGame() },
        onRecipes = { recipePanel.show(world.inventory) },
        onSettings = { settingsPanel.show() },
        onQuit = { confirm.show(texts.quitRunConfirm) { quitRun() } },
        onTest = if (game.isDebugBuild) ({ testTools?.show() }) else null,
    )
    // 테스트 영역과 FPS 표시는 디버그 빌드에만 만든다 (명세서 11.4)
    private val devOptions = game.devOptions
    private val testTools: TestTools? =
        if (game.isDebugBuild) TestTools(shapes, fonts, texts, devOptions) { applyDevOptions() } else null
    private val debugStats: DebugStats? = if (game.isDebugBuild) DebugStats(world, fonts, texts) else null
    private val recipePanel = RecipePanel(shapes, fonts, texts, game.weaponData, game.passiveData)
    private val settingsPanel = SettingsPanel(
        shapes, fonts, texts, game.settings,
        onChanged = { game.audio.applyVolume() },
        onClosed = { game.save() },
    )
    private val confirm = ConfirmDialog(shapes, fonts, texts)
    private val resultPanel = ResultPanel(shapes, fonts, texts) { game.showMainMenu() }

    private var state = GameState.Playing
    private var dodgeRequested = false
    private val moveInput = Vector2()

    private val keyInput = object : InputAdapter() {
        override fun keyDown(keycode: Int): Boolean {
            when (keycode) {
                Input.Keys.BACK, Input.Keys.ESCAPE -> onBack()
                Input.Keys.SPACE -> if (isDesktop) dodgeRequested = true else return false
                // PC 개발 키 (9단계 테스트 영역 전까지 임시). 폰에서는 동작하지 않는다
                Input.Keys.T -> if (isDesktop) world.timer.skip(DEV_SKIP_SECONDS) else return false
                Input.Keys.I -> if (isDesktop) world.player.devInvincible = !world.player.devInvincible else return false
                Input.Keys.L -> if (isDesktop && state == GameState.Playing) world.devGrantLevel() else return false
                Input.Keys.B -> if (isDesktop && state == GameState.Playing) world.devSummonBoss() else return false
                else -> return false
            }
            return true
        }
    }

    init {
        stage.addActor(joystick)
        stage.addActor(dodgeButton)
        stage.addActor(hud)
        debugStats?.let { stage.addActor(it) }
        stage.addActor(pauseButton)
        stage.addActor(notice)
        stage.addActor(levelUpPanel)
        stage.addActor(pausePanel)
        testTools?.let { stage.addActor(it) }
        stage.addActor(recipePanel)
        stage.addActor(settingsPanel)
        stage.addActor(confirm)
        stage.addActor(resultPanel)
        // 보물상자는 게임을 멈추지 않고 알림만 띄운다 (명세서 5.5)
        world.onChestReward = { reward -> notice.show(reward) }
        applyDevOptions()
    }

    /** 테스트 영역 토글 반영 (릴리스 빌드에서는 항상 꺼짐) */
    private fun applyDevOptions() {
        val debug = game.isDebugBuild
        world.player.devInvincible = debug && devOptions.invincible
        debugStats?.isVisible = debug && devOptions.showStats
    }

    override fun show() {
        Gdx.graphics.setForegroundFPS(GAME_FPS)
        game.audio.playMusic(if (world.isBossFight) MusicId.Boss else MusicId.Stage)
        Gdx.input.inputProcessor = InputMultiplexer(keyInput, stage)
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        // 멈췄다 돌아왔을 때 순간이동하지 않도록 프레임 시간을 자른다
        val dt = min(delta, balance.maxFrameDelta)

        if (state == GameState.Playing) {
            readMoveInput()
            world.setView(camera)
            world.update(dt, moveInput, dodgeRequested)
            // 승패 판정은 프레임 끝에서 한 번 (명세서 3.2). 같은 프레임에 둘 다면 승리 우선 (Rules)
            rules.evaluate(victory = world.bossDefeated, defeat = world.player.isDead || world.bossTimeUp)
            if (rules.isDecided) showResult()
            else if (world.pendingLevelUps > 0) openLevelUp()
        }
        dodgeRequested = false
        dodgeButton.readyProgress = world.player.dodgeReadyProgress

        updateCamera()
        drawWorld()

        // UI는 일시정지 중에도 계속 움직인다
        stage.act(dt)
        stage.viewport.apply()
        stage.draw()
    }

    /** 조이스틱 방향. PC에서는 WASD가 눌려 있으면 그쪽을 쓴다 (개발 편의, 명세서 2장). */
    private fun readMoveInput() {
        moveInput.set(joystick.direction)
        if (!isDesktop) return
        var kx = 0f
        var ky = 0f
        if (Gdx.input.isKeyPressed(Input.Keys.A)) kx -= 1f
        if (Gdx.input.isKeyPressed(Input.Keys.D)) kx += 1f
        if (Gdx.input.isKeyPressed(Input.Keys.S)) ky -= 1f
        if (Gdx.input.isKeyPressed(Input.Keys.W)) ky += 1f
        if (kx != 0f || ky != 0f) moveInput.set(kx, ky).nor()
    }

    /** 카메라는 플레이어를 따라가되 맵 가장자리에서 멈춘다 (명세서 7.1). */
    private fun updateCamera() {
        val map = world.map
        camera.position.x = clampCamera(world.player.position.x, map.minX, map.maxX, viewport.worldWidth / 2f)
        camera.position.y = clampCamera(world.player.position.y, map.minY, map.maxY, viewport.worldHeight / 2f)
        camera.update()
    }

    private fun clampCamera(target: Float, min: Float, max: Float, halfView: Float): Float =
        if (max - min <= halfView * 2f) (min + max) / 2f else target.coerceIn(min + halfView, max - halfView)

    private fun drawWorld() {
        viewport.apply()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        world.draw(shapes, camera)
        shapes.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, false)
        stage.viewport.update(width, height, true)
        val w = width.toFloat()
        val h = height.toFloat()
        joystick.setBounds(0f, 0f, w / 2f, h) // 화면 왼쪽 절반 어디서나
        dodgeButton.layout(w)
        hud.setBounds(0f, 0f, w, h)
        pauseButton.layout(w, h, Hud.EXP_BAR_HEIGHT_DP)
        for (a in listOf(levelUpPanel, notice, pausePanel, recipePanel, settingsPanel, confirm, resultPanel)) {
            a.setBounds(0f, 0f, w, h)
        }
        testTools?.setBounds(0f, 0f, w, h)
        debugStats?.setBounds(0f, 0f, w, h)
        updateCamera()
    }

    /** 앱이 백그라운드로 갈 때 (명세서 3.3). 저장은 이어서 ProjectMGame.pause 가 한다. */
    override fun pause() {
        if (state == GameState.Playing) pauseGame()
    }

    /** 돌아와도 일시정지 창은 열린 채로 둔다 (명세서 3.3). */
    override fun resume() = Unit

    /**
     * 뒤로 가기 (명세서 3.3).
     * - 인게임: 일시정지 창 열기
     * - 일시정지: 위에 뜬 창(확인·설정·조합표)이 있으면 그것을 닫고, 없으면 일시정지 창 닫기
     * - 레벨업 패널: 무시
     * - 결과 화면: 메인 메뉴로 (임의 결정, "메인 메뉴로" 버튼과 같음)
     */
    override fun onBack() {
        when (state) {
            GameState.Playing -> pauseGame()
            GameState.Paused -> when {
                confirm.isVisible -> confirm.cancel()
                settingsPanel.isVisible -> settingsPanel.hide()
                recipePanel.isVisible -> recipePanel.hide()
                testTools?.isVisible == true -> testTools.hide()
                else -> resumeGame()
            }
            GameState.LevelUp -> Unit
            GameState.Result -> game.showMainMenu()
        }
    }

    /** 레벨업: 게임을 멈추고 카드 3장을 보여 준다 (명세서 6.2). */
    private fun openLevelUp() {
        state = GameState.LevelUp
        releaseControls()
        game.audio.play(SoundId.LevelUp)
        levelUpPanel.show(world.rollLevelUp())
    }

    private fun onLevelUpPicked(choice: LevelUpChoice) {
        if (state != GameState.LevelUp) return
        world.applyLevelUp(choice)
        if (world.pendingLevelUps > 0) {
            // 한 번에 여러 레벨이 올랐으면 바로 다음 카드
            levelUpPanel.show(world.rollLevelUp())
        } else {
            levelUpPanel.hide()
            state = GameState.Playing
        }
    }

    /** 일시정지 창은 Playing 에서만 열린다 (레벨업 패널이 떠 있으면 열리지 않음, 명세서 11.3) */
    private fun pauseGame() {
        if (state != GameState.Playing) return
        state = GameState.Paused
        releaseControls()
        pausePanel.show(world.inventory)
        testTools?.clearPending()
    }

    private fun resumeGame() {
        if (state != GameState.Paused) return
        state = GameState.Playing
        closePauseWindows()
        applyTestActions()
    }

    /** 테스트 영역에서 누른 버튼은 창을 닫고 재개할 때 적용한다 (명세서 11.4) */
    private fun applyTestActions() {
        val tools = testTools ?: return
        if (tools.pendingMinutes > 0) world.timer.skip(TestTools.SECONDS_PER_SKIP * tools.pendingMinutes)
        if (tools.pendingBoss) world.devSummonBoss()
        tools.clearPending()
    }

    /** 일시정지 창의 "나가기" → 확인 → 패배 처리 (명세서 3.2) */
    private fun quitRun() {
        if (state != GameState.Paused) return
        rules.evaluate(victory = false, defeat = true)
        showResult()
    }

    private fun closePauseWindows() {
        pausePanel.hide()
        recipePanel.hide()
        settingsPanel.hide()
        testTools?.hide()
        confirm.cancel()
    }

    private fun showResult() {
        state = GameState.Result
        releaseControls()
        closePauseWindows()
        levelUpPanel.hide()
        val victory = rules.outcome == Rules.Outcome.Victory
        // 화면이 열리는 순간 소울 지급과 저장을 끝낸다 (명세서 11.5). showResult 는 한 판에 한 번만 불린다
        game.finishRun(world.run.souls)
        game.audio.stopMusic()
        game.audio.play(if (victory) SoundId.Victory else SoundId.Defeat)
        resultPanel.show(
            victory = victory,
            seconds = world.timer.wholeSeconds,
            killCount = world.run.kills,
            soulCount = world.run.souls,
        )
    }

    private fun releaseControls() {
        stage.cancelTouchFocus()
        joystick.reset()
        pauseButton.resetPress()
        dodgeRequested = false
    }

    override fun dispose() {
        stage.dispose()
        shapes.dispose()
    }

    private companion object {
        /** 가로가 이보다 좁아질 일은 없다. 세로 길이를 고정하기 위한 최소값 */
        const val MIN_VIEW_WIDTH = 1f
        /** PC 개발 키 T: 시간 건너뛰기 (초) */
        const val DEV_SKIP_SECONDS = 60f
        /** 명세서 2장: 인게임 목표 60fps (메뉴는 30fps) */
        const val GAME_FPS = 60
    }
}
