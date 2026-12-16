# Project M 변경 기록

새 세션은 이 파일과 `docs/ProjectM_AndroidSpec.md`(명세서)를 먼저 읽는다.
단계가 끝날 때마다 맨 아래에 추가한다.

---

## 1단계 — 프로젝트 생성 (2026-12-12)

### 생성 방법
- gdx-liftoff는 GUI 프로그램이라 Claude Code가 조작할 수 없어서, **gdx-liftoff 1.14.2.5 템플릿과 같은 구조를 직접 작성**했다.
- 안드로이드 스튜디오 "New Project" 기본 앱(`app` 모듈, Compose 템플릿)을 지우고 libGDX 구조로 바꿨다.

### 버전
| 항목 | 버전 | 위치 |
| --- | --- | --- |
| libGDX | 1.14.2 | `gradle.properties` |
| Kotlin | 2.5.0 | `gradle.properties` |
| Android Gradle Plugin | 9.5.3 | `gradle.properties` |
| Gradle | 9.9.4 | `gradle/wrapper/gradle-wrapper.properties` |
| LWJGL3 | 3.4.3 | `gradle.properties` |
| JDK (실행) | 25 (안드로이드 스튜디오 내장 JBR) | `gradle/gradle-daemon-jvm.properties` |
| 코드 대상 | Java 17 | `build.gradle`, `android/build.gradle` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 26 | `android/build.gradle` |

### 모듈 구조
- `core/`: 게임 공통 코드 (gdx, gdx-freetype)
- `android/`: 안드로이드 실행 모듈. AGP 9 내장 Kotlin을 쓴다 (kotlin-android 플러그인을 붙이지 않음)
- `lwjgl3/`: PC 실행 모듈
- `assets/`: 두 플랫폼 공용 에셋. android는 `sourceSets.main.assets`, lwjgl3는 resources와 실행 폴더(workingDir)로 연결
- `docs/`: 명세서 문서

### 만든 파일
- 루트: `settings.gradle`, `build.gradle`, `gradle.properties`(교체), `.gitignore`(교체), `CHANGES.md`, `.run/PC 실행 (lwjgl3).run.xml`
- `core/build.gradle`
- `core/src/main/kotlin/com/projectm/ProjectMGame.kt`: 데이터를 읽고 배경색(#2E3A32 어두운 녹회색)만 칠한다
- `core/src/main/kotlin/com/projectm/data/DataFile.kt`, `GameData.kt`, `DataLoader.kt`: JSON 9개 로더
- `core/src/main/kotlin/com/projectm/` 빈 패키지 11개 (`.gitkeep`): screens, game, entities, weapons, patterns, telegraph, progression, meta, map, ui, audio
- `android/build.gradle`, `android/src/main/AndroidManifest.xml`
- `android/src/main/kotlin/com/projectm/android/AndroidLauncher.kt`
- `android/src/main/res/values/strings.xml`, `styles.xml`, `mipmap-anydpi/ic_launcher.xml`, `drawable/ic_launcher_foreground.xml` (임시 아이콘)
- `lwjgl3/build.gradle`, `lwjgl3/src/main/kotlin/com/projectm/lwjgl3/Lwjgl3Launcher.kt`
- `assets/data/`: balance, weapons, passives, enemies, elites, boss, spawn, upgrades, map (`.json`, 항목 이름만 있는 빈 틀)
- `assets/` 빈 폴더 (`.gitkeep`): art/Player, art/Mob, art/Elite, art/Boss, art/Background, atlas, fonts, audio/bgm, audio/sfx

### 지운 파일
- `app/` 전체 (MainActivity, ui/theme, 예제 테스트, 리소스, build.gradle.kts 등)
- `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`

### 안드로이드 설정
- 패키지·applicationId `com.projectm`, 런처 `com.projectm.android.AndroidLauncher`
- 가로 고정 `sensorLandscape`, 몰입 모드 `useImmersiveMode`, 화면 꺼짐 방지 `useWakelock`
- 권한: VIBRATE, WAKE_LOCK
- 네이티브(.so): `copyAndroidNatives` 작업이 빌드 때 `android/libs/<ABI>/`로 풀어 둔다 (저장소에 넣지 않음)

### 데이터 로더
- `DataLoader.loadAll()`이 게임 시작 시 9개 파일을 읽어 `ProjectMGame.data`(`GameData`)에 둔다
- 파일이 없거나 JSON이 깨져도 앱을 멈추지 않고 로그를 남긴 뒤 빈 객체로 둔다
- 지금은 파일별 원본 `JsonValue`만 들고 있다. 각 단계에서 필요한 항목이 생기면 `data/` 패키지에 데이터 클래스를 추가한다
- 각 JSON의 `_note`는 설명용이다. 코드에서 읽지 않는다

### 확인 결과
- 안드로이드 스튜디오 Gradle 동기화 성공
- `:android:assembleDebug` 성공 (APK 7.4MB, 4개 ABI의 libgdx·libgdx-freetype과 JSON 9개 포함)
- `:lwjgl3:run` 실행 시 로그 "데이터 파일 9개 중 9개 읽음"
- 실제 폰 실행은 사용자가 확인한다

### 임의 결정
- compileSdk·targetSdk를 37로 했다 (liftoff 기본값은 36이지만, 설치된 SDK 플랫폼이 37뿐)
- AGP를 9.5.3으로 했다 (liftoff 기본값은 9.3.3. 이 PC에 이미 받아져 있고 API 37을 지원)
- Gradle 구성 캐시(`org.gradle.configuration-cache`)를 껐다. libGDX 네이티브 복사 작업과 맞지 않는다
- 화면 꺼짐 방지를 앱 전체에 켰다. 인게임 중에만 켜는 처리가 필요하면 나중 단계에서 바꾼다
- `renderUnderCutout = true`: 노치 영역까지 배경을 그린다. 버튼·글자를 안전 영역 안에 두는 처리는 7단계에서 한다
- 릴리스 빌드의 R8 축소는 껐다. 11단계에서 libGDX keep 규칙과 함께 켠다
- PC 창 크기는 1280×720, vsync를 켜고 60fps로 제한했다
- 명세서 위치는 프로젝트 루트가 아니라 `docs/`다 (사용자 요청)

### 주의 사항
- Android 16(API 36) 이상은 태블릿 같은 큰 화면(최소 너비 600dp 이상)에서 가로 고정을 무시한다. 폰에서는 영향이 없다
- Kotlin 주석 안에 `/*`를 쓰면 중첩 주석으로 인식되어 컴파일 오류가 난다. 경로를 적을 때 `*.json` 같은 표기를 피한다
- 터미널에서 `gradlew`를 직접 쓰려면 JAVA_HOME이 필요하다: `C:\Program Files\Android\Android Studio\jbr`. 안드로이드 스튜디오 안에서 실행할 때는 필요 없다

---

## 2단계 — 기반 (2026-12-12)

### 만든 파일 (core/src/main/kotlin/com/projectm/)
- `data/DataReader.kt`: JSON 값 꺼내기 도우미. 항목이 없거나 형식이 틀리면 `balance.json: dodge.cooldown 항목이 없습니다`처럼 파일과 위치를 담은 오류를 낸다
- `data/BalanceData.kt`: balance.json 의 player·controls·dodge·camera·map·time
- `data/MapData.kt`: map.json 전체
- `map/TileMap.kt`, `map/MapBuilder.kt`, `map/MapRenderer.kt`: 임시 타일맵 (7.6)
- `entities/Player.kt`: 이동, 회피(무적·쿨타임), 맵 경계, 캐릭터 아래 회피 게이지
- `game/GameState.kt`: Playing, LevelUp, Chest, Paused, Result (2단계는 Playing·Paused만 씁)
- `screens/GameScreen.kt`, `screens/BackHandler.kt`
- `ui/UiScale.kt`(dp 변환), `ui/Joystick.kt`, `ui/DodgeButton.kt`, `ui/PausePanel.kt`(임시판)

### 바꾼 파일
- `ProjectMGame.kt`: balance·map 데이터 읽기, 뒤로 가기 잡기, GameScreen 열기
- `android/.../AndroidLauncher.kt`: 안드로이드 13 이상 뒤로 가기 제스처 콜백
- `android/src/main/AndroidManifest.xml`: `android:enableOnBackInvokedCallback="true"`
- `assets/data/balance.json`: player(4.1 전체), controls, dodge, camera, map, time 값 추가
- `assets/data/map.json`: 타일 임시 색, 흙길·장식 규칙 값 추가
- 빈 패키지 표시용 `.gitkeep` 삭제 시도: map, entities, game, ui, screens (터미널 응답이 없어 삭제 여부 미확인. 남아 있어도 빌드에는 영향 없음)

### 구조
- 게임 세계: `OrthographicCamera` + `ExtendViewport(1, 11.25)`. 세로 11.25u 고정, 가로는 화면 비율대로. 카메라는 맵 가장자리에서 멈춘다
- 그리기: 2단계는 모두 `ShapeRenderer` 임시 도형 (맵은 보이는 칸만)
- UI: Scene2D `Stage` + `ScreenViewport` (화면 픽셀). 액터가 터치를 받고 자기 draw 에서 ShapeRenderer 로 그린다
- 입력 순서: 키(뒤로 가기·ESC·스페이스) → Stage. 멀티터치는 Stage가 손가락(pointer)별로 나눔다
- 뒤로 가기: 안드로이드 12 이하는 BACK 키, 13 이상은 OnBackInvokedCallback, PC는 ESC. 모두 `BackHandler.onBack()` 으로 모인다
- 프레임 시간은 `balance.json time.maxFrameDelta`(1/30초)로 자른다

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행(`:lwjgl3:run`)은 IDE 터미널이 응답하지 않아 Claude Code가 확인하지 못했다
- 실제 조작(터치·멀티터치·카메라)은 사용자가 PC와 폰에서 확인한다

### 임의 결정
- 일시정지 창은 임시판: 화면을 어둡게 덮고 영문 "PAUSED", 아무 곳이나 탭하면 닫힌다. 정식 창(슬롯·능력치·버튼)은 7단계
- PC에서 ESC를 뒤로 가기로 쓴다 (명세서에는 WASD·스페이스만 있음)
- PC에서는 1dp = 1px 로 고정한다 (모니터마다 density 값이 달라서)
- 안드로이드 13 이상에서는 뒤로 가기가 앱을 직접 닫지 않는다. 메인 메뉴의 종료 확인 창은 7단계
- 회피 버튼 여백 24dp, 테두리 4dp, 임시 화살표 아이콘. 플레이어 임시 원 반경 0.4u (충돌 반경은 0.3u). 모두 그림용 값이라 코드에 둔다
- 흙길은 가장자리 한 줄에 두지 않고, 장식도 가장자리에는 두지 않는다 (경계 표시를 또렷하게)
- 회피 버튼은 오른쪽·아래 안전 영역 안으로 미리 들여 놓았다

### 주의 사항
- balance.json 과 map.json 에서 읽는 항목이 빠지거나 형식이 틀리면 시작 시 오류로 멈추고, 로그(logcat·PC 콘솔)에 파일과 위치가 나온다. 잘못된 값으로 조용히 진행하지 않게 하려는 것이다
- JSON의 `_note`는 설명용이다. 코드에서 읽지 않는다

---

## 3단계 — 적과 전투 기초 (2026-12-12)

### 만든 파일 (core/src/main/kotlin/com/projectm/)
- `data/EnemyData.kt`(enemies.json), `data/SpawnData.kt`(spawn.json), `data/WeaponData.kt`(weapons.json, 단검만)
- `entities/Enemy.kt`: 추적 이동, 넉백(0.15초 추적 정지), 피격 흰색 0.1초, Pool 재사용
- `entities/Projectile.kt`: 단검 투사체, 같은 적 1회 명중, 최대 명중 수, Pool 재사용
- `game/GameWorld.kt`: 한 판의 게임 세계 (맵·플레이어·적·투사체·무기·생성·충돌)
- `game/SpatialGrid.kt`: 1u 격자. 적끼리 밀어내기, 투사체 명중, 접촉 피해가 모두 주변 칸만 검사
- `game/Spawner.kt`: 7.4 생성 (아래 구조 참고)
- `game/GameTimer.kt`, `game/RunState.kt`(처치 수), `game/Rules.kt`(승패 판정)
- `weapons/Weapon.kt`(무기 공통), `weapons/Dagger.kt`
- `ui/Hud.kt`(임시: 생존 시간), `ui/ResultPanel.kt`(임시 결과 화면)

### 바꾼 파일
- `assets/data/enemies.json`: 일반 적 A~D (7.2 수치, 13.1 그림 이름, 임시 색 2종)
- `assets/data/spawn.json`: 구간 4개, spawnMargin 1u
- `assets/data/weapons.json`: 단검 Lv1~5
- `assets/data/balance.json`: hit(무적 1초, 진동 40ms), knockback(0.15초, 일반 저항 0), enemies.separationRate
- `data/DataReader.kt`: 배열·문자열 읽기, 오류 위치에 배열 번호 표시 (예: `spawn.json: phases[2].enemy`)
- `data/BalanceData.kt`, `entities/Player.kt`(체력, 피격 무적·깜빡임, 머리 위 체력 바), `screens/GameScreen.kt`, `ProjectMGame.kt`(데이터 추가, `startRun()`)
- `lwjgl3/build.gradle`: Java 24 이상에서 LWJGL Unsafe 경고 끄기

### 구조
- 프레임 순서 (`GameWorld.update`): 플레이어 → 생성 → 적 이동 → 격자 다시 채우기 → 적끼리 밀어내기 → 무기 발사 → 투사체 명중 → 죽은 적 제거 → 접촉 피해. 그 뒤 GameScreen 이 승패를 한 번 판정
- 생성 위치: 화면을 사방 1u 넓힌 사각형의 네 변 중 **맵 안에 있는 구간만** 길이 비례로 골라 무작위 지점. 맵 밖 지점을 끌어당기지 않는다
- 생성 수 = min(구간 생성 수, 최대 수 − 살아 있는 일반 적). 새 구간이 시작되면 바로 한 번 생성. 8:00 이후 구간이 없으면 생성 종료
- 단검 각도: 마지막 이동 방향 기준, 여러 발이면 가운데를 기준으로 10° 간격
- 넉백: 거리 × (1 − 저항)을 0.15초 동안 나눠 밀린다 (순간이동 대신)
- 피격 무적과 회피 무적은 하나의 무적 시간을 함께 쓴다 (긴 쪽이 남음)
- 결과가 정해지면 임시 결과 화면 → 탭하면 `ProjectMGame.startRun()`으로 새 판 (메인 메뉴는 7단계)

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행 약 25초 동안 오류 없음 (데이터 9/9 읽음)
- 실제 조작과 완료 기준은 사용자가 확인한다

### 임의 결정
- PC 개발 키 (9단계 테스트 영역 전까지): **T = 시간 +1분, I = 무적 켜기/끄기**. 폰에서는 동작하지 않는다. 무적이 켜지면 화면 왼쪽 위에 노란 글자로 표시
- 임시 HUD로 생존 시간(mm:ss)만 위쪽 가운데에 표시 (2분마다 적 교체를 확인하려고)
- 임시 결과 화면: 영문 "DEFEAT", 시간, 처치 수. 탭하면 새 판
- 적끼리 밀어내는 세기 `balance.json enemies.separationRate` = 12 (명세서에 없는 값)
- 단검 투사체 충돌 반경 `weapons.json Dagger.hitRadius` = 0.15u (명세서에 없는 값)
- 적 피격 흰색 깜빡임(13.2)을 미리 넣었다. 단검이 맞는지 확인하기 쉽게
- 임시 그래픽: 적 원 반경 0.35u, 단검은 길이 0.44u 막대, 체력 바 빨간색

### 주의 사항
- 적 ID(A~D)를 바꾸면 spawn.json 의 `enemy` 도 같이 바꿔야 한다. 없는 ID면 시작 시 `spawn.json: phases[n].enemy 'X' 가 enemies.json 에 없습니다` 오류
- 진동 끄기 설정은 8단계. 지금은 항상 진동한다
- 경험치 젬·드롭은 아직 없다 (4·5단계)

---

## 4단계 — 성장 (2026-12-12)

### 만든 파일 (core/src/main/kotlin/com/projectm/)
- `data/WeaponId.kt`, `data/PassiveId.kt`, `data/PassiveData.kt`(passives.json)
- `progression/Experience.kt`(레벨·경험치), `PlayerStats.kt`(4.1 합산), `Inventory.kt`(슬롯 6칸), `LevelUpChoice.kt`, `LevelUp.kt`(카드 뽑기)
- `weapons/Slash.kt`, `weapons/Aura.kt`, `weapons/HomingOrb.kt`
- `entities/Pickup.kt`(경험치 젬, Pool 재사용)
- `ui/LevelUpPanel.kt`(임시판 레벨업 카드 3장)

### 바꾼 파일
- `assets/data/balance.json`: experience, levelUpWeights, levelUpFallback, pickups, limits 추가
- `assets/data/weapons.json`: 무기 4종 전체. `assets/data/passives.json`: 패시브 4종 전체 (영문 임시 이름·설명 nameEn/descEn 포함)
- `data/BalanceData.kt`, `data/WeaponData.kt`, `ProjectMGame.kt`(passiveData)
- `entities/Projectile.kt`(Style Blade/Orb, 유도), `entities/Player.kt`(PlayerStats 사용, heal, 방향 화살표)
- `weapons/Weapon.kt`, `weapons/Dagger.kt`(능력치 배율 반영)
- `game/GameWorld.kt`(젬·레벨업·무기 목록), `game/RunState.kt`(souls), `ui/Hud.kt`(경험치 바·Lv), `screens/GameScreen.kt`(LevelUp 상태)

### 구조
- 능력치는 `PlayerStats.recalculate(inventory)`로 레벨업 때마다 다시 계산한다. 무기는 매 프레임 stats 배율을 읽는다
- 적이 죽으면 그 적의 경험치 전부를 젬 1개로 떨군다. 획득 범위에 들어오면 끌려오고, 맵 위 젬이 maxGems를 넘으면 가장 오래된 젬끼리 합친다
- 한 번에 여러 레벨이 오르면 `pendingLevelUps` 횟수만큼 패널을 연달아 띄운다. 레벨업 중 뒤로 가기는 무시
- 카드 뽑기: 가진 것 올리기 1장을 먼저 넣고 나머지는 가중치(levelUpWeights)로 중복 없이 뽑는다. 슬롯 6칸이 다 차면 새 무기·패시브는 후보에서 빠진다. 후보가 모자라면 회복/소울 카드
- 그리기 순서: 맵 → 드롭 → 무기 바닥 효과(오라) → 적 → 플레이어 → 투사체 → 베기 효과

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행은 IDE 터미널이 응답하지 않아 Claude Code가 확인하지 못했다

### 임의 결정
- 한글 글꼴이 없어서 카드 글자는 영문 임시 글자를 쓴다 (한글 이름·설명은 JSON에 저장, 7단계에서 교체)
- 오라 피해 간격에도 쿨타임 배율을 적용
- 베기 범위 +20%는 기본값 1.2에 더하는 방식 (1.2/1.2/1.44/1.44/1.68)
- 투사체 판정 반경: 단검 0.15u, 구슬 0.18u
- 레벨업 패널은 열린 뒤 0.25초 동안 터치를 무시하고, 누른 카드에서 손을 떼야 고른다
- 카드 순서는 섞는다. 화면 안 적보다 구슬이 많으면 가까운 적을 다시 노린다. 화면 안에 적이 없으면 구슬은 발사하지 않는다
- 끌려오는 중인 젬은 합치지 않는다
- PC 개발 키 L = 레벨 +1
- 방향 화살표: 캐릭터 중심에서 0.5u 앞 흰 삼각형

### 주의 사항
- 진화는 5단계. 지금은 카드에 짝 힌트만 표시한다
- 소울 카드는 RunState.souls에만 더한다. 보유 소울 저장은 8단계

---

## 5단계 — 정예·드롭·진화 (2026-12-12)

### 만든 파일 (core/src/main/kotlin/com/projectm/)
- `data/PatternSpec.kt`(패턴 수치 4종, 보스도 6단계에서 쓴다), `data/EliteData.kt`(elites.json)
- `patterns/Pattern.kt`, `DashPattern.kt`, `GroundPattern.kt`, `StreamPattern.kt`, `BarragePattern.kt`
- `telegraph/DashTelegraph.kt`, `GroundTelegraph.kt`(장판 예고와 폭발 판정), `ChargeTelegraph.kt`
- `entities/Elite.kt`, `entities/EnemyBullet.kt`, `entities/Burst.kt`(유성 구슬 폭발 그림)
- `weapons/StormDagger.kt`, `MoonSlash.kt`, `Sanctuary.kt`, `MeteorOrb.kt`
- `progression/Chest.kt`(상자 보상), `ui/ChestPanel.kt`(임시판)

### 바꾼 파일
- `assets/data/balance.json`: knockback.resistElite, drops, chest 추가
- `assets/data/elites.json`: 정예 배율, 반경, 탄 공통 값, 정예 A~D 패턴 수치
- `assets/data/spawn.json`: 정예 등장 시각 7개
- `assets/data/weapons.json`: evolutions 4종
- `data/BalanceData.kt`, `data/SpawnData.kt`, `data/WeaponData.kt`, `ProjectMGame.kt`(eliteData)
- `entities/Enemy.kt`: 정예가 이어받도록 open, 능력치를 생성 때 저장, 넉백 저항을 적이 반영, 감속(성역), 패턴 중 추적 정지
- `entities/Pickup.kt`(소울·회복·상자), `entities/Projectile.kt`(폭발)
- `weapons/Weapon.kt`, `Dagger.kt`, `Slash.kt`, `Aura.kt`, `HomingOrb.kt`: 진화 무기가 수치만 바꿔 이어받도록 open
- `progression/Inventory.kt`(진화), `LevelUp.kt`(진화 확정 1칸), `LevelUpChoice.kt`(Evolve)
- `game/Spawner.kt`(정예 일정), `game/GameWorld.kt`, `ui/LevelUpPanel.kt`(진화 카드), `screens/GameScreen.kt`(Chest 상태)

### 구조
- 정예는 Enemy 를 이어받아 같은 목록·격자·무기 판정을 쓴다. 한 판 7마리라 Pool 없이 새로 만든다. 일반 적 최대 수에는 세지 않는다
- 정예: 쿨타임이 끝나고 화면 안에 있을 때만 패턴 시작. 패턴 중 추적 정지. 나오자마자 쓰지 않고 쿨타임 한 번은 추적만 한다
- 패턴(patterns/)은 PatternSpec 수치만 받아 동작한다. 보스는 6단계에서 같은 코드에 다른 수치를 준다
- 장판과 적 탄은 GameWorld 가 Pool 로 들고 있다. 주인이 먼저 죽어도 이미 깔린 장판·탄은 그대로 남는다
- 패턴 피해는 Player.takeDamage 를 써서 피격 후 1초 무적과 회피 무적을 그대로 따른다. 무적 중 적 탄은 통과한다
- 진화 무기는 원래 무기의 id·칸을 그대로 쓰고 Lv5로 시작해 더 오르지 않는다
- 레벨업과 상자가 같이 쌓이면 레벨업을 먼저, 그다음 상자를 하나씩 연다
- 상자 보상은 열 때 바로 적용하고, 패널은 연출과 결과만 보여 준다

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공

### 임의 결정
- 정예 탄 반경 0.12u (`elites.json bullet.radius`, 명세서에 없는 값)
- 참월의 쿨타임 1.5초·반경 1.68u는 Lv5 베기 값. 성역·유성 구슬의 피해·간격도 Lv5 값 (명세서에 없음)
- 유성 구슬 폭발에는 넉백이 없고, 직접 맞은 적은 폭발 피해를 또 받지 않는다. 폭발 반경에 범위 배율 적용
- 원형 탄막 첫 회차 기준 각도 = 플레이어 방향. 돌진 방향은 예고를 시작할 때 정하고 바꾸지 않는다
- 장판은 플레이어 충돌 원과 겹치면 맞는다. 판정 0.1초 안에 한 번만
- 보물상자는 끌려오지 않고 직접 닿아야 획득 (명세서의 끌림 대상에 상자가 없음)
- 정예 드롭은 상자·소울·회복을 0.35u씩 떨어뜨려 놓는다
- 정예 임시 그래픽: 원본 기본색 지름 1.5u 원 + 노란 테두리
- 정예가 패턴을 처음 쓰기 전에 쿨타임 한 번은 추적만 한다
- 상자 패널은 영문 임시 글자, 확인 버튼 160×56dp

### 주의 사항
- 일반 적 소울 드롭률은 아직 사용자가 정하지 않은 값이다 (기본 0.05, 후보 0.03). `balance.json drops.normalSoulChance`
- `elites.json` 의 base(원본 적)와 `spawn.json` 의 elite ID가 틀리면 시작 시 위치를 담은 오류가 난다

---

## 기획서 간소화판 반영 — 4·5단계 수정 (2026-12-12)

사용자가 명세서를 간소화판으로 바꿔서(그림 없이 도형으로 끝까지 만듦) 4·5단계 결과를 새 명세서에 맞게 고쳤다.

### 바뀐 명세서 내용과 코드 반영
| 명세서 | 반영 |
| --- | --- |
| 7.6 바닥: 단색 + 2u 격자 + 가장자리 1u 어두운 띠 | `map.json` 을 floor·grid·edge 로 다시 씀. `MapData`·`MapRenderer` 다시 작성, `MapBuilder` 는 크기만 만듦, `TileMap` 은 범위만 가짐. 타일·흙길·장식 코드 삭제 |
| 7.2 일반 적 색 변형 없음 | `enemies.json` 의 `art`·`tempColors` 를 `color` 하나로. `Enemy.variant`·`EnemyData.VARIANTS`·생성 때 무작위 변형 삭제 |
| 2.2·7.3 정예 그림 없음, 흰 테두리 | `elites.json` 의 `art` 삭제, 정예 테두리 흰색 |
| 5.5 보물상자는 멈추지 않음, 즉시 적용 + 2초 알림 | `ChestPanel` 삭제, `ui/Notice.kt` 추가. `GameState.Chest`·`pendingChests` 삭제. 상자에 닿는 순간 `GameWorld` 가 보상 적용 후 `onChestReward` 로 알림. `balance.json chest.openTime` → `noticeTime`(2.0) |
| 13장 임시 그래픽 | 플레이어 지름 0.6u 흰 원 + 어두운 테두리, 일반 적 지름 0.6u, 단검 흰 막대, 유도 구슬·폭발 하늘색(폭발은 퍼짐), 오라·성역 반투명 노란 원, 적 탄 지름 0.2u 분홍 + 흰 테두리(`elites.json bullet.radius` 0.12→0.1), 소울 보라 마름모, 회복 흰 십자, 상자 노란 사각형 |
| 13장 겹침 순서 | 적을 y가 큰 순서로 그려 아래쪽 적이 앞에 보임 (`GameWorld.sortEnemiesForDraw`, 삽입 정렬, 새 객체 없음) |
| 11.2 HUD에 디버그 표시 금지 | HUD의 `DEV: invincible` 글자 삭제. PC 개발 키 I(무적)는 유지하지만 화면 표시는 없음 |
| 2.1·3.1 폴더·상태 | GameState 는 Playing·LevelUp·Paused·Result |

### 그대로 둔 것
- 5.4 진화·6.2 레벨업·7.3 정예 패턴·9장 예고 표시는 바뀐 내용이 없어 그대로
- 보물상자는 끌려오지 않고 직접 닿아야 획득 (명세서 6.1 의 끌림 대상에 상자가 없음)

### 임의 결정
- 상자 알림이 연달아 오면 이전 것을 새 것으로 바꾼다 (쌓지 않음)
- 상자 알림 글자는 영문 임시 ("Evolved! Storm Dagger", "Dagger Lv 4", "Souls +10"), 한글은 7단계
- 격자선 두께 0.04u, 격자 색·경계 색은 명세서에 없어 어두운 녹회색 계열로 정함 (`map.json`)
- 플레이어 회피·무적 중 몸 색은 연노랑 (흰색 몸과 구분)

### 주의 사항
- 기존 4단계 기록이 이 파일 끝에 한 번 더 붙어 있던 것을 지웠다 (시간 초과로 보인 쓰기 명령이 실제로는 실행되어 중복됨). 터미널이 "시간 초과"라고 해도 명령이 실행됐을 수 있다
- 이전 5단계 기록의 "정예 노란 테두리", "탄 반경 0.12u", "상자 패널" 내용은 이 섹션으로 대체되었다

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행은 터미널이 응답하지 않아 로그를 확인하지 못했다

## 6단계 — 최종 보스 (2026-12-13)

### 파일
- 추가: `assets/data/boss.json`, `data/BossData.kt`, `entities/Boss.kt`
- 수정: `balance.json`(`bossTiming` appearTime 480·timeLimit 180), `BalanceData`, `DataReader`(`floatOr`·`intOr`), `PatternSpec`(돌진 `repeat`·`repeatTelegraphTime`, 쿨타임 선택), `DashPattern`(연속 돌진), `Spawner`(`bossSpawnPoint`), `ProjectMGame`(`bossData`), `GameWorld`, `GameScreen`, `Rules`, `Hud`, `Notice`

### 구조 변경
- 보스는 `Enemy` 를 상속한 `Boss` 한 개를 판 시작 때 만들어 두고 등장 때 초기화해 `enemies` 에 넣는다 (무기·충돌 판정을 그대로 씀). 풀에 반납하지 않는다
- 보스 패턴 4개는 공용 패턴(`patterns/`)을 그대로 쓰고, 1·2페이즈 패턴 묶음을 따로 만들어 둔다. 패턴 하나가 끝나면 추격 시간 뒤 직전과 다른 패턴을 무작위로 고른다
- 2페이즈: HP 50% 이하가 되면 한 번 전환 (속도 ×1.2, 0.5초 깜빡임, 패턴 수치 강화)
- 보스 등장(`GameWorld.startBossFight`): 생성 중지, 일반 적·정예 전부 제거(드롭 없음), 경험치 젬·소울·회복 아이템 전부 끌어옴, 화면 위 바깥(맵 밖이면 7.4 규칙)에 보스 생성
- 승패: 승리 = 보스 처치(`bossDefeated`), 패배 = 체력 0 또는 등장 후 180초(`bossTimeUp`). 같은 프레임이면 승리 우선 (`Rules`)
- HUD: 보스전 중에만 생존 시간 아래 보스 HP 바(화면 폭 40%, 10dp)와 남은 시간 mm:ss. 글자는 초가 바뀔 때만 새로 만든다

### 임의 결정
- 2페이즈 패턴 수치는 `boss.json phase2` 에 전부 따로 적음 (배율 대신)
- 전환 순간 진행 중인 패턴은 1페이즈 값으로 끝까지 진행
- 보스 등장 때 보물상자는 끌어오지 않음 (명세서 6.1 끌림 대상이 아님), 이미 날아오는 정예 탄·장판 예고는 그대로 둠
- 보스는 경험치 젬을 떨어뜨리지 않고 소울 50만 지급
- 제한 시간은 실제 등장 시각부터 `timer.elapsed` 로 잼 (T 키로 시간 건너뛰기 가능)
- PC 개발 키 B: 보스 즉시 소환 (Playing 중, 폰에서는 동작 안 함)
- 상자 알림 위치를 62dp → 104dp 로 내림 (보스 바와 겹치지 않게)
- 보스 몸 판정은 `Enemy` 구조를 쓰려고 마지막 구간 일반 적 종류를 자리표시로 넘김 (색·크기는 `boss.json` 값 사용)

### 주의 사항
- 적 탄 풀 초기 크기 128 (보스 탄막 최대 동시 수 이상)
- 무기 판정 범위의 적 반경 최댓값에 보스 반경 포함

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- 첫 PC 실행에서 간소화판 수정 때 넣은 `GameWorld.sortEnemiesForDraw` 가 `ClassCastException` 으로 죽었다 (`enemies.items` 는 실제로 `Object[]`). `get`/`set` 으로 고침
- 고친 뒤 PC 실행: 데이터 9개 중 9개 읽음, 예외 없이 정상 종료. 패턴·승패는 직접 플레이로 확인 필요
- 주의: libGDX `Array.items` 는 타입 없이 만든 Array 에서 쓰지 말 것

## 7단계 — 화면과 UI (2026-12-13)

### 파일
- 추가 (screens): `MenuScreen`(메뉴 공통, 30fps), `MainMenuScreen`, `CharacterSelectScreen`
- 추가 (ui): `Fonts`, `Texts`, `UiShapes`, `PressListener`, `UiButton`, `TextLabel`, `Backdrop`, `Panel`, `ConfirmDialog`, `VolumeSlider`, `SettingsPanel`, `CharacterCard`, `PauseButton`, `SlotsView`, `RecipePanel`
- 추가: `data/CharacterId.kt`, `meta/Settings.kt`
- 다시 작성: `ui/PausePanel.kt`, `ui/ResultPanel.kt`, `screens/GameScreen.kt`
- 수정: `ProjectMGame`(화면 흐름·글꼴·문구·설정), `GameWorld`(캐릭터·진동 설정), `Player`(몸 색), `Hud`·`Notice`·`LevelUpPanel`(공용 글꼴·문구), `BalanceData`(characters), `WeaponData`·`PassiveData`(color, `all()`)
- 데이터: `balance.json` 에 `characters`(이름·시작 무기·몸 색), `weapons.json`·`passives.json` 에 슬롯 색 `color`

### 구조 변경
- 화면 흐름: 메인 메뉴 → 캐릭터 선택 → 게임(결과 패널) → 메인 메뉴. 화면 전환은 `ProjectMGame.switchTo` 가 다음 프레임 앞(`postRunnable`)에서 하고 이전 화면을 정리한다 (버튼 처리 중 Stage 를 없애지 않기 위해)
- 글꼴 (11.1): `assets/fonts/` 의 첫 TTF·OTF(이름순)를 FreeType 으로 읽는다. 문구·데이터에 쓴 한글 글자만 미리 만든다. 없으면 libGDX 기본 글꼴 + 영어 임시 문구
- 모든 문구는 `Texts` 한 곳에 한글·영어 쌍으로 둔다. 글꼴은 `ProjectMGame` 이 하나만 만들고 모든 화면이 함께 쓴다 (각 UI 가 `BitmapFont` 를 따로 만들던 것을 없앰다)
- 창은 `Panel`(어두운 바탕 + 가운데 상자, 터치가 뒤로 새지 않음)을 상속. 버튼은 손을 뗄 때 눌림 처리(`PressListener`), 높이 최소 48dp
- 일시정지 창(11.3): 보유 장비 6칸 + 계속하기·조합표·설정·나가기. 나가기는 확인 창 후 패배 처리. 일시정지 버튼은 오른쪽 위(경험치 바 아래)
- 결과 화면(11.5): 승리/패배, 시간, 처치 수, 획득 소울, "메인 메뉴로"
- 뒤로 가기(3.3): 메인 메뉴 = 종료 확인 창(열린 창이 있으면 그것부터 닫음), 캐릭터 선택 = 메인 메뉴로, 인게임 = 일시정지 / 일시정지 중 = 위에 뜬 창부터 닫고 마지막엔 재개 / 레벨업 = 무시
- 프레임: 메뉴 30fps, 인게임 60fps (`setForegroundFPS`)
- 설정 값(볼륨·진동)은 `ProjectMGame.settings` 에 둔다. 진동 끄기는 바로 적용됨. 볼륨은 값만 있고 소리 연결·저장은 8단계

### 임의 결정
- 캐릭터 정보(이름·시작 무기·몸 색)는 명세서 2.2 표에 따로 자리가 없어 `balance.json characters` 에 둠. 마법사 몸 색은 하늘색 8FD8FF (유도 구슬과 구분)
- 일시정지 창 슬롯의 색 사각형 색은 `weapons.json`·`passives.json` 의 `color` 로 정함
- 슬롯 순서는 무기 먼저, 그 뒤 패시브 (각자 얻은 순서). 진화 무기는 진화 이름과 "진화" 표시
- 조합표 강조: 둘 다 보유 노랑, 하나만 흰색, 없음 회색, 이미 진화 분홍
- 결과 화면에서 뒤로 가기 = "메인 메뉴로"
- 메인 메뉴 "영구 강화" 버튼은 8단계 전까지 어둡게 표시되고 눌리지 않음
- 캐릭터 선택 화면에 "뒤로" 버튼(왼쪽 아래) 추가
- 글꼴 크기: 기본 영문 글꼴 1배(15dp)를 기준 1.0 으로 두고, 한글 글꼴은 최대 3배 크기(24~72px)로 만들어 줄여 그린다. 본문은 1.0 이상

### 주의 사항
- 한글 글꼴은 아직 없다. 사용자가 `assets/fonts/` 에 TTF 를 넣으면 코드 수정 없이 한글로 바뀐다. 글꼴 파일이 여러 개면 이름순 첫 번째
- 문구를 추가할 때는 반드시 `Texts.t(한글, 영어)` 로 넣을 것. 그래야 그 글자가 글꼴에 들어간다 (안 넣으면 빈칸으로 보임)
- 공용 글꼴의 색·크기를 바꾼 UI 는 그리기 전에 직접 다시 정할 것 (`fonts.scale(...)`, 색은 GlyphLayout 에 지정)
- `PausePanel` 의 "설정" 버튼은 메인 메뉴와 같은 `SettingsPanel` 을 쓴다

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행: 글꼴 없음(영어) 예외 없음. 한글 경로는 윈도우 맑은 고딕을 잠깐 `assets/fonts/` 에 복사해 실행 → 글꼴 읽기·글자 만들기 예외 없음 확인 후 바로 삭제 (저장소에 남지 않음, 재배포 불가 글꼴)
- 화면 클릭 흐름은 터미널에서 확인할 수 없어 사용자가 직접 확인 필요

## 8단계 — 메타 성장·저장·사운드 자리 (2026-12-13)

### 파일
- 추가: `data/UpgradeId.kt`, `data/UpgradeData.kt`, `meta/SaveData.kt`, `meta/SaveSystem.kt`, `meta/Upgrades.kt`, `meta/UpgradeBonuses.kt`, `audio/AudioManager.kt`, `audio/SoundId.kt`, `audio/MusicId.kt`, `ui/UpgradePanel.kt`, `ui/CardBox.kt`
- 수정: `ProjectMGame`(저장·강화·소리, `save()`·`finishRun()`·`pause()`), `PlayerStats`(영구 강화 반영), `GameWorld`(강화 보너스·효과음 자리), `GameScreen`(소울 지급·배경음·효과음), `MainMenuScreen`(영구 강화 패널), `MenuScreen`(메뉴 배경음), `SettingsPanel`(닫을 때 저장), `PressListener`(버튼 효과음), `Texts`(강화 문구)
- 데이터: `upgrades.json` 채움 (명세서 10.2 값 그대로: 공격력 5%, 최대 체력 10, 방어력 1, 이동 속도 5%, 쿨타임 3%, 획득 범위 20%, 비용 30·60·120)

### 구조 변경
- 저장 (10.3): 보유 소울, 강화 6종 단계, 배경음·효과음 볼륨, 진동. 시점: 판 종료(결과 화면이 열리는 순간), 강화 구매, 설정 창 닫기, 앱 백그라운드(`ProjectMGame.pause`)
- 파일이 없거나 깨졌으면 기본값으로 새로 만든다. 이상한 값(음수 소울, 최대를 넘는 단계, 0~1 밖 볼륨)은 그 항목만 바로잡는다. 쓸 때는 임시 파일에 쓴 뒤 바꿔 넣는다
- 설정 값은 저장 데이터 안(`SaveData.settings`)으로 옮김. `ProjectMGame.settings` 는 그것을 가리킨다
- 영구 강화 (10.2): 메인 메뉴 "영구 강화" → 패널 (카드 6장: 이름, 단계 n/3, 효과 지금 → 다음, 구매 버튼에 다음 비용). 소울 부족·최대 단계면 버튼 비활성. 사면 바로 저장
- 강화 효과는 판 시작 때 `Upgrades.bonuses()` 로 고정되어 `PlayerStats` 에 들어간다: 공격력·쿨타임은 패시브와 더해지고(4.1), 최대 체력·방어력은 더하고, 이동 속도·획득 범위는 기본값에 곱한다
- 소울 지급 (10.1): 승리·패배·나가기 모두 결과 화면이 열리는 순간 `ProjectMGame.finishRun` 으로 더하고 저장
- 소리 (12장): `AudioManager` 가 시작 때 `assets/audio/sfx`·`bgm` 에서 파일을 찾아 읽는다 (ogg→wav→mp3). 없으면 조용히 넘어간다. 같은 효과음은 한 프레임에 한 번만. 볼륨은 설정을 따르고, 슬라이더를 움직이면 배경음에 바로 반영
- 효과음 자리: 버튼, 강화 구매, 피격, 회피, 적 처치, 경험치·소울·회복 획득, 상자, 레벨업, 진화, 보스 등장, 승리, 패배. 배경음 자리: 메뉴, 스테이지, 보스(등장 때 바뀜), 결과 화면에서 멈춤
- 진동 설정은 7단계부터 적용 중이고, 이제 저장됨

### 임의 결정
- 사운드 문서(`ProjectM_SoundSpec.md`)가 아직 없어 사운드 ID·파일 이름은 임시 (`SoundId`·`MusicId`). 문서를 받으면 그 이름으로 바꾼다
- PC 테스트 빌드는 저장 파일을 사용자 폴더 `~/.projectm/save.json` 에 둔다. 실행 작업 폴더가 `assets/` 라서 `local("save.json")` 이면 assets 에 생겨 APK 에 들어갈 수 있기 때문. 폰은 명세서대로 `local("save.json")`
- 설정은 슬라이더를 끌 때마다가 아니라 설정 창을 닫을 때 저장 (앱이 백그라운드로 가도 저장됨)
- 강화 카드의 효과는 "지금 누적 → 다음 단계 누적"으로 표시 (예: "+5% -> +10%")
- 이동 속도·획득 범위 강화는 기본값에 곱함 (명세서 "+5%", "+20%" 표현을 기본값 대비로 해석)
- 결과 화면에서 배경음을 멈추고 승리/패배 효과음

### 주의 사항
- 저장 파일에는 비밀번호·키 같은 것이 없다. 버전 1 (`version`)
- 소리 파일은 앱을 켤 때 한 번만 찾는다. 파일을 넣은 뒤에는 앱을 다시 켜야 한다
- 효과음을 추가할 때는 `SoundId` 에 넣고 `audio.play(...)` 로 부른다

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행은 터미널이 Gradle 실행 명령마다 시간 초과로 응답하지 않아 확인하지 못했다 (저장 파일 생성·재실행 유지 미확인)
- (9단계 때 추가 확인) PC 실행 후 `~/.projectm/save.json` 이 기본값(소울 0, 강화 모두 0, 볼륨 1.0, 진동 켜짐)으로 생김을 확인

## 9단계 — 테스트 영역과 성능 측정, 축소 (2026-12-13)

### 명세서 변경 (사용자 요청)
- 11.4: 테스트 영역 버튼을 4개로 축소 (무적 토글, FPS·적 수 표시 토글, 시간 +1분, 보스 즉시 소환). 레벨 +1, 소울 +100, 진행 초기화는 만들지 않음
- 15장 9단계: 성능은 측정만. 최적화는 사용자 승인 때만. 60fps가 안 나올 때만 원인·조정안 보고
- 15장 10단계: 디버그 APK만 만들고 설치 방법 안내. 릴리스 빌드·서명은 하지 않음

### 파일
- 추가: `game/DevOptions.kt`(토글 값), `ui/TestTools.kt`(테스트 창), `ui/DebugStats.kt`(FPS·적 수 표시)
- 수정: `ProjectMGame`(생성자 `isDebugBuild`, `devOptions`), `AndroidLauncher`(앱의 debuggable 표시로 디버그 빌드 판별, 게임 객체를 onCreate 에서 생성), `Lwjgl3Launcher`(PC 는 항상 디버그), `PausePanel`("테스트" 버튼), `GameScreen`(테스트 창·표시 연결, 재개 때 적용, 뒤로 가기), `GameWorld`(`enemyBulletCount`), `Texts`(테스트 문구), 주석 정리(`Player`, `GameTimer`)
- 명세서: `docs/ProjectM_AndroidSpec.md` 11.4, 15장 9·10단계
- Gradle·IDE 설정 파일은 바꾸지 않음 (BuildConfig 대신 앱 정보의 debuggable 표시를 읽음)

### 동작
- 일시정지 창 화면 오른쪽 아래 "테스트" 버튼 (디버그 빌드에만). 이 버튼이 있으면 일시정지 창 폭을 조금 줄여 겹치지 않게 함
- 토글은 누르면 바로 반영되고 판이 바뀌어도 유지 (앱을 끄면 꺼짐, 저장하지 않음)
- "시간 +1분"은 누른 횟수만큼, "보스 즉시 소환"은 한 번. 둘 다 계속하기로 재개할 때 적용. 나가기로 끝내면 버려짐
- FPS 표시: 화면 왼쪽 위 경험치 바 아래 "FPS 60   적 80   탄 96". HUD 와는 따로 두고, 값이 바뀔 때만 글자를 다시 채움 (새 문자열 없음)

### 임의 결정
- FPS 표시에 적 탄 수도 넣음 (보스 원형 탄막 측정용)
- PC 개발 키(T 시간, I 무적, L 레벨, B 보스)는 지우지 않고 남김. PC 에서만 동작
- "보스 즉시 소환"은 여러 번 눌러도 한 번만 적용 (보스는 한 마리)

### 성능
- 최적화 작업은 하지 않음 (사용자 승인 때만)
- 코드 점검만 함: 게임 루프에서 매 프레임 객체를 만드는 곳은 찾지 못함 (적·투사체·탄·장판·드롭은 Pool, 목록은 재사용)
- FPS 측정은 사용자가 폰에서 해야 함 (이 환경에서는 창을 조작할 수 없음)

### 확인 결과
- `:lwjgl3:classes`, `:android:assembleDebug`, `:android:lintDebug` 성공
- PC 실행: 예외 없이 시작 (화면 조작은 못 함)
- 디버그 APK: `android/build/outputs/apk/debug/android-debug.apk` (7.7 MB)

## C0 — Compose판 이전 준비 (2026-12-13, 명세서 v3)

- 명세서 v3는 사용자가 `docs/ProjectM_AndroidSpec.md` 에 넣어 둠. 전체를 읽음
- 이 폴더는 git 저장소가 아니었음. 사용자 요청으로 `git init` 후 libGDX판 전체를 첫 커밋(363bc6c)으로 올리고 `libgdx-final` 태그. 원격 저장소는 아직 없음 (사용자가 만듦)
- 추가: `REPORT_NOTES.md` (19.1 양식, 실행 결과 없이 틀과 사실만)
- 코드·Gradle 파일 변경 없음

## C1 — Compose 골격과 요건 확보 (2026-12-13)

### 커밋
- b024cc1 app 모듈 골격 / 53c92f9 게임 루프 ① / 50e8def 조이스틱 / 1aeb05a 카운트다운 ② / 15542c8 일시정지·결과·뒤로 가기 / 1ca46a2 생명주기

### 파일 (app/src/main/java/com/projectm/)
- `MainActivity`, `ProjectMApp`(screen·캐릭터·runToken, rememberSaveable), `Logs`(PM_CORO·PM_STATE·PM_EXP)
- `config/GameConfig`
- `game/`: `GameViewModel`, `World`, `Camera`, `Vec2`, `Phase`, `CharacterId`
- `ui/screens/`: `MainMenuScreen`, `CharacterSelectScreen`, `GameScreen`(루프 ①, 생명주기, BackHandler)
- `ui/game/`: `GameCanvas`, `TouchLayer`, `Joystick`, `Hud`, `CountdownOverlay`(②), `PausePanel`, `ResultPanel`
- `ui/components/`: `GameButton`, `ConfirmOverlay`
- Gradle: `settings.gradle`(app 포함), 루트 `build.gradle`(Compose 컴파일러 플러그인, app 을 JVM 설정에서 제외), `app/build.gradle`
- `res/` 에는 `values/strings.xml`(앱 이름)만. `res/layout/` 없음

### 의존성 (명세서 2.1 허용 목록)
- Compose BOM 2026.09.00 (Compose 1.12.1), activity-compose 1.13.0, lifecycle-viewmodel-compose·lifecycle-runtime-compose 2.11.1, material3, ui-tooling(디버그)
- 최신 BOM(Compose 1.13.x)은 compileSdk 37.1 이 필요해 빌드 실패 → 37.0 으로 되는 버전 사용

### 확인 결과
- `:app:assembleDebug`, `:app:lintDebug` 성공
- 에뮬레이터 실행·Logcat 확인은 아직 하지 않음 (사용자가 실행)

## C2 — 핵심 게임 이식 (2026-12-13 ~ 12-17)

### 커밋
- a529306 일반 적·스폰 / bcdd7a7 플레이어 체력·피격·회피·패배 / bdba623 단검·유도 구슬 / 5dbabb7 경험치 젬·회복·HUD 바 / 23b9c98 레벨업 패널

### 파일 (app/src/main/java/com/projectm/)
- `game/`: `SimplePool`, `SpatialGrid`, `Spawner`, `Rules`, `World`(적·투사체·드롭·충돌·승패), `GameViewModel`(레벨업·결과 전환)
- `game/entities/`: `Enemy`, `Player`, `Projectile`, `Pickup`
- `game/weapons/`: `WeaponId`, `Weapon`, `Dagger`, `HomingOrb`
- `game/progression/`: `PlayerStats`, `Experience`, `Inventory`, `LevelUp`, `LevelUpChoice`
- `ui/game/`: `DodgeButton`, `LevelUpPanel`, `GameCanvas`(적·드롭·투사체·플레이어), `Hud`(경험치 바·Lv), `ResultPanel`(처치 수)
- `ui/UiTexts`, `config/GameConfig`(C2 수치 전부, libGDX JSON 값 그대로)

### 동작 요약
- 시작 무기: 암살자 = 단검, 마법사 = 유도 구슬
- 체력 0 → `Rules` 패배 → Result. 레벨업 → LevelUp 단계(루프 취소) → 카드 선택 → Playing(루프 새로 시작)
- 패시브·진화·정예·보스·소울·상자·저장·알림은 C3 이후. libGDX 모듈 삭제는 C4

### 확인 결과
- 매 커밋마다 `:app:assembleDebug`, `:app:lintDebug` 성공
- 실행·Logcat 확인은 아직 하지 않음 (사용자가 실행)

## C3 — 나머지 규칙 (2026-12-17, 일정 축소 적용)

### 커밋
- 38ff69e 패시브 4종 / e45d4f0 정예 / 041678a 보물상자·알림 코루틴 ③ / df59ff5 베기·오라 / ee8b293 최종 보스

### 만든 것
- 패시브 4종(힘·질풍·확장·가속)과 `PlayerStats.recalculate(inventory)` 합산, 레벨업 카드에 패시브 추가
- 정예 A~D 7마리: 체력 15배·속도 0.8배·접촉 피해 2배·경험치 10배, 충돌 반경 0.5, 넉백 저항 0.5. 죽으면 경험치·회복·상자
- 보물상자(직접 닿아야 획득, 게임 멈추지 않음)와 알림 코루틴 ③ `NoticeBanner` (`delay(2000)`, start/done/cancelled 로그)
- 베기(부채꼴 90°)·오라(주변 원 틱 피해)
- 최종 보스: 480초 등장, 돌진·원형 탄막·조준 연사, 체력 절반에서 2페이즈, 등장 후 180초 제한, 보스 HUD, 처치 = 승리 / 시간 초과 = 패배

### 일정 축소로 뺀 것 (17장 순서, 명세서 18장에 기록)
- 진화 무기 4종·상자 진화 보상, 정예 패턴·예고 표시, 보스 낙하 장판 패턴

### 새 파일 (app/src/main/java/com/projectm/)
- `game/entities/`: `Boss`, `EnemyBullet` / `game/weapons/`: `Slash`, `Aura` / `game/progression/`: `PassiveId`, `Chest`
- `ui/game/`: `NoticeBanner`

### 확인 결과
- 매 커밋마다 `:app:assembleDebug`, `:app:lintDebug` 성공
- 실행·Logcat 확인은 하지 않음 (사용자가 실행). 보스는 8분 지점에 나오므로 테스트 패널(C4)이 있어야 빠르게 확인 가능

## C4 — 테스트 패널·실험 스위치·정리 (2026-12-17)

### 커밋
- 6c4a2de 실험 스위치·프레임 통계 / 2a5d828 테스트 패널 / 151bcfb libGDX 삭제

### 만든 것
- `config/ExperimentFlags.kt`: 실험 A `loopMode`, B `loopKey`, C `resetDtOnStart`, D `tickReadInComposition`, `logFrameStats`, 그리고 `DevOptions`(무적, FPS·적 수 표시). 기본값은 모두 정상
- 스위치는 판 시작 때 `GameViewModel` 이 복사하고 `PM_EXP` 로 한 번 기록. `GameLoop` 가 값에 따라 루프 방식·키·이전 프레임 시각을 바꿈
- `game/FrameStats.kt`: 1초마다 fps·dtAvg·dtMax (`logFrameStats` 가 켜졌을 때 `PM_EXP`)
- `ui/game/TestPanel.kt`: 일시정지 창의 "테스트" 버튼(디버그 빌드만). 토글, 시간 +1분, 보스 즉시 소환, 스위치 A~D
- libGDX 모듈 `core`·`android`·`lwjgl3`, `assets/`, `.run/` 삭제. `settings.gradle` 은 `app` 만 포함. `res/layout/` 없음

### 확인 결과
- Gradle 동기화, `:app:assembleDebug`, `:app:lintDebug` 성공. 디버그 APK: `app/build/outputs/apk/debug/app-debug.apk`
- 설치·실행·Logcat 확인은 하지 않음 (사용자가 실행)
