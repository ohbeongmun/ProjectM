package com.projectm

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.ScreenUtils
import com.projectm.data.BalanceData
import com.projectm.data.BossData
import com.projectm.data.CharacterId
import com.projectm.data.DataFile
import com.projectm.data.DataLoader
import com.projectm.data.EliteData
import com.projectm.data.EnemyData
import com.projectm.data.GameData
import com.projectm.data.MapData
import com.projectm.data.PassiveData
import com.projectm.data.SpawnData
import com.projectm.data.WeaponData
import com.projectm.audio.AudioManager
import com.projectm.audio.SoundId
import com.projectm.data.UpgradeData
import com.projectm.game.DevOptions
import com.projectm.meta.SaveData
import com.projectm.meta.SaveSystem
import com.projectm.meta.Settings
import com.projectm.meta.Upgrades
import com.projectm.screens.BackHandler
import com.projectm.screens.CharacterSelectScreen
import com.projectm.screens.GameScreen
import com.projectm.screens.MainMenuScreen
import com.projectm.ui.Fonts
import com.projectm.ui.PressListener
import com.projectm.ui.Texts

/**
 * 게임 진입점. 안드로이드(AndroidLauncher)와 PC(Lwjgl3Launcher)가 함께 쓴다.
 * 화면 흐름 (명세서 3장): 메인 메뉴 → 캐릭터 선택 → 게임(결과 패널) → 메인 메뉴.
 * 글꼴·문구·설정은 여기서 한 번 만들어 모든 화면이 함께 쓴다.
 *
 * [isDebugBuild]: 디버그 빌드면 true. 테스트 영역을 보인다 (명세서 11.4).
 * 안드로이드는 앱의 debuggable 표시로, PC 빌드는 항상 개발용이라 true.
 */
class ProjectMGame(val isDebugBuild: Boolean) : Game() {

    /** 테스트 영역 토글. 판이 바뀌어도 유지 (앱을 끄면 꺼짐) */
    val devOptions = DevOptions()

    /** assets/data/ 의 JSON 파일에서 읽은 원본 값. 게임 시작 시 한 번 읽는다. */
    lateinit var data: GameData
        private set
    lateinit var balance: BalanceData
        private set
    lateinit var mapData: MapData
        private set
    lateinit var enemyData: EnemyData
        private set
    lateinit var eliteData: EliteData
        private set
    lateinit var bossData: BossData
        private set
    lateinit var spawnData: SpawnData
        private set
    lateinit var weaponData: WeaponData
        private set
    lateinit var passiveData: PassiveData
        private set

    /** 화면 문구. 한글 글꼴이 있으면 한글 (명세서 11.1) */
    lateinit var texts: Texts
        private set
    lateinit var fonts: Fonts
        private set
    lateinit var upgradeData: UpgradeData
        private set

    // 메타 성장·저장 (명세서 10장)
    private lateinit var saveSystem: SaveSystem
    /** 보유 소울·강화 단계·설정. [save] 로 파일에 쓴다 */
    lateinit var saveData: SaveData
        private set
    lateinit var upgrades: Upgrades
        private set
    /** 볼륨·진동 설정 (저장 파일에 함께 들어 있음) */
    val settings: Settings get() = saveData.settings
    lateinit var audio: AudioManager
        private set

    override fun create() {
        data = DataLoader.loadAll()
        balance = BalanceData.from(data[DataFile.BALANCE])
        mapData = MapData.from(data[DataFile.MAP])
        enemyData = EnemyData.from(data[DataFile.ENEMIES])
        eliteData = EliteData.from(data[DataFile.ELITES], enemyData)
        bossData = BossData.from(data[DataFile.BOSS])
        spawnData = SpawnData.from(data[DataFile.SPAWN], enemyData, eliteData)
        weaponData = WeaponData.from(data[DataFile.WEAPONS])
        passiveData = PassiveData.from(data[DataFile.PASSIVES])
        upgradeData = UpgradeData.from(data[DataFile.UPGRADES])

        // 저장 파일: 없거나 깨졌으면 기본값으로 새로 만든다 (명세서 10.3)
        saveSystem = SaveSystem(upgradeData.maxLevel, SaveSystem.forThisPlatform())
        saveData = saveSystem.load()
        upgrades = Upgrades(upgradeData, saveData) { save() }
        audio = AudioManager(settings)
        PressListener.onAnyClick = { audio.play(SoundId.UiClick) }

        // 글꼴: assets/fonts/ 에 TTF·OTF 가 있으면 한글, 없으면 영어 임시 문구 (명세서 11.1)
        val fontFile = Fonts.findFontFile()
        texts = Texts(fontFile != null)
        texts.addDataChars(weaponData, passiveData, balance, upgradeData)
        fonts = Fonts(fontFile, texts.koreanChars)
        Gdx.app.log(TAG, if (fontFile != null) "글꼴: ${fontFile.name()} (한글)" else "글꼴 파일 없음: 영어 임시 문구")

        // 뒤로 가기는 앱이 직접 처리한다 (명세서 3.3)
        Gdx.input.setCatchKey(Input.Keys.BACK, true)

        setScreen(MainMenuScreen(this))
    }

    /** 지금 값을 save.json 에 쓴다. 시점: 판 종료, 강화 구매, 설정 변경, 앱 백그라운드 (명세서 10.3) */
    fun save() = saveSystem.save(saveData)

    /** 판이 끝날 때 한 번: 그 판의 소울을 보유 소울에 더하고 저장 (승리·패배·나가기 모두, 10.1) */
    fun finishRun(souls: Int) {
        saveData.souls += souls
        save()
    }

    fun showMainMenu() = switchTo { MainMenuScreen(this) }

    fun showCharacterSelect() = switchTo { CharacterSelectScreen(this) }

    /** [character] 로 새 판을 시작한다 */
    fun startRun(character: CharacterId) = switchTo { GameScreen(this, balance.character(character)) }

    /**
     * 화면을 바꾼다. 버튼 처리 중(이전 화면의 Stage 안)에 불리므로
     * 다음 프레임 앞에서 바꾸고, 이전 화면은 정리한다.
     */
    private fun switchTo(create: () -> Screen) {
        Gdx.app.postRunnable {
            val previous = screen
            setScreen(create())
            previous?.dispose()
        }
    }

    /** 안드로이드 뒤로 가기 제스처(AndroidLauncher)에서 렌더 스레드로 넘어온다. */
    fun handleBack() {
        (screen as? BackHandler)?.onBack()
    }

    override fun render() {
        // 매 프레임 새 객체를 만들지 않도록 미리 만든 색을 쓴다
        ScreenUtils.clear(BACKGROUND)
        super.render()
        audio.endFrame()
    }

    /** 앱이 백그라운드로 갈 때: 화면(일시정지 창 열기) 다음 저장 (명세서 3.3·10.3) */
    override fun pause() {
        super.pause()
        save()
    }

    override fun dispose() {
        screen?.dispose()
        audio.dispose()
        fonts.dispose()
    }

    private companion object {
        const val TAG = "ProjectM"
        /** 배경색: 어두운 녹회색 (명세서 7.6 기본 바닥 임시색과 같은 계열) */
        val BACKGROUND: Color = Color.valueOf("2E3A32")
    }
}
