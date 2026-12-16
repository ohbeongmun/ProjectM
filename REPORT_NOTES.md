# REPORT_NOTES — 보고서 근거 (명세서 v3 19.1)

에이전트가 관리하는 사실 기록이다. 실행 결과(로그·수치·캡처)는 적지 않는다. 실행 결과는 사용자가 직접 캡처한다.
줄 번호는 코드 동결(`report-freeze`, 17장 C5) 기준으로 채운다.

## 커밋 목록
| 해시 | 날짜 | 내용 |
| --- | --- | --- |
| 363bc6c | 2026-12-13 | libGDX판 최종 상태 (태그 `libgdx-final`). git 저장소가 없던 상태에서 만든 첫 커밋이라 libGDX판 1~9단계가 한 커밋에 들어 있음 |
| 4edbc1d | 2026-12-13 | C0: REPORT_NOTES.md 추가 |
| b024cc1 | 2026-12-13 | C1: app 모듈 골격 (MainActivity, ProjectMApp screen 상태, 메뉴·캐릭터 선택) |
| 53c92f9 | 2026-12-13 | C1: 게임 루프 코루틴 ① (GameViewModel, World, Camera, Vec2, GameCanvas, Hud) |
| 50e8def | 2026-12-13 | C1: 조이스틱 입력 (TouchLayer, Joystick) |
| 1aeb05a | 2026-12-13 | C1: 카운트다운 코루틴 ② (CountdownOverlay) |
| 15542c8 | 2026-12-13 | C1: 일시정지·결과 패널, BackHandler 규칙 |
| 1ca46a2 | 2026-12-13 | C1: 생명주기 관찰 (ON_PAUSE → Paused) |
| a529306 | 2026-12-13 | C2: 일반 적 A~D·스폰 (SimplePool, SpatialGrid, Spawner, Enemy) |
| bcdd7a7 | 2026-12-13 | C2: 플레이어 체력·피격·회피·진동, 패배 판정 (Player, Rules, DodgeButton) |
| bdba623 | 2026-12-17 | C2: 단검·유도 구슬 무기와 투사체 (Weapon, Projectile, Inventory) |
| 5dbabb7 | 2026-12-17 | C2: 경험치 젬·회복 드롭과 끌림, HUD 경험치 바 (Pickup, Experience) |
| 23b9c98 | 2026-12-17 | C2: 레벨업 패널과 카드 뽑기 (LevelUp, LevelUpPanel, LevelUp 단계) |
| bb8e4c8 | 2026-12-17 | C2: CHANGES·REPORT_NOTES 기록 |
| 38ff69e | 2026-12-17 | C3: 패시브 4종과 레벨업 카드 연결 (PassiveId, PlayerStats 합산) |
| e45d4f0 | 2026-12-17 | C3: 정예 A~D 7마리 (패턴 없이 큰 적으로만) |
| 041678a | 2026-12-17 | C3: 보물상자와 알림 코루틴 ③ (NoticeBanner, Chest) |
| df59ff5 | 2026-12-17 | C3: 베기·오라 무기 |
| ee8b293 | 2026-12-17 | C3: 최종 보스 (Boss, EnemyBullet, 보스 HUD, 승패 판정) |
| 6322bf8 | 2026-12-17 | C3: CHANGES·REPORT_NOTES 기록, 명세서 18장 갱신 |
| 6c4a2de | 2026-12-17 | C4: 실험 스위치 4종(ExperimentFlags)과 프레임 통계 로그(FrameStats) |
| 2a5d828 | 2026-12-17 | C4: 테스트 패널 (디버그 빌드 전용) |
| 151bcfb | 2026-12-17 | C4: libGDX 모듈·의존성 삭제 |

## 코루틴 (동결 기준)
| # | 이름 | 파일:줄 (시작) | 취소 처리 파일:줄 | 키 |
| --- | --- | --- | --- | --- |
| ① | 게임 루프 | (C5에서 채움) | | `running, runId` |
| ② | 카운트다운 | (C5에서 채움) | | |
| ③ | 알림 사라짐 | (C5에서 채움) | | |

## 상태 위치 (동결 기준)
| 상태 | 파일:줄 | 종류 |
| --- | --- | --- |

## 컴포저블 계층 (실제 코드 기준)
(C5에서 실제 코드 기준으로 채움)

## 고려했던 다른 방법
- 상태 배치 후보 1: 모든 게임 상태를 `GameScreen` 의 `remember` 에 두기 (ViewModel 없이). 명세서 4.2는 `GameViewModel` 에 둠
- 상태 배치 후보 2: HUD 값을 하나의 데이터 클래스로 묶어 `StateFlow` 로 내보내고 `collectAsStateWithLifecycle` 로 받기. 명세서 4.2는 값마다 별도 `mutableStateOf`
- 상태 배치 후보 3: `World` 전체를 Compose 상태(`mutableStateListOf` 등)로 두기. 명세서 4.2는 일반 Kotlin 객체 + `frameTick`
- 새 판 시작: `viewModel(key = "run$token")` 로 판마다 ViewModel 을 따로 만드는 방법도 있었으나, 이전 판 ViewModel 이 액티비티가 끝날 때까지 남는다. 하나의 ViewModel 에 `startRunIfNew(runToken)` 으로 판을 바꾸는 쪽으로 함
- 카운트다운 코루틴 위치: `GameScreen` 에서 `LaunchedEffect(phase)` 로 돌리는 방법 대신, Countdown 일 때만 화면에 들어오는 `CountdownOverlay` 안의 `LaunchedEffect(Unit)` 로 둠 (화면에서 빠지면 취소)
- 게임 루프 프레임 람다: `withFrameNanos { ... }` 를 매 반복 새로 쓰는 대신 `onFrame` 람다를 한 번 만들어 재사용 (매 프레임 객체 생성 금지 규칙)

- 단계 전환 위치: 사망·레벨업 전환은 `GameViewModel.step` 에서 `phase == Playing` 일 때만 한다. 루프가 취소되기 직전 한 프레임이 더 돌아도 전환이 겹치지 않게 하려는 것
- 회피 버튼 입력: `World.input.dodgeRequested` 플래그만 켜고 실제 회피는 게임 루프가 처리. 버튼 `pointerInput` 안에서 월드를 직접 고치지 않음 (조이스틱과 같은 방식)
- 피격 진동: `World` 가 안드로이드 API 를 모르도록 `HitListener` 콜백을 두고 `GameScreen` 의 `DisposableEffect` 가 `Vibrator` 를 연결
- 경험치 바: 진행도를 `() -> Float` 로 넘겨 `drawBehind` 안에서만 읽음 (값이 자주 바뀌어도 Hud 재구성 없이 다시 그리기만)
- 보스 패턴 구현: libGDX판의 `Pattern` 클래스 계층(`DashPattern` 등 + 예고 도형 클래스) 대신 `Boss` 한 클래스의 상태 기계(`Kind` enum + 패턴별 `update*` 함수)로 줄임. 수치는 `GameConfig` 의 `DashSpec`·`BarrageSpec`·`StreamSpec`·`BossPhase`
- 알림 코루틴 ③ 위치: `NoticeBanner` 를 `GameScreen` 에 항상 구성해 두어 일시정지·레벨업 중에도 2초 타이머가 흐름. 게임 단계와 묶으면 알림이 일시정지 동안 남아 있어 화면 알림은 게임 시간과 무관하다고 보았음
- 레벨업 카드 너비: `LocalConfiguration.screenWidthDp` 대신 `BoxWithConstraints.maxWidth` 사용 (lint 경고 회피, 25%)

## 버그 기록
| 증상 | 원인 | 해결 | 커밋 |
| --- | --- | --- | --- |
| (libGDX판, 커밋 이력 이전) 첫 실행에서 ClassCastException 으로 종료 | `GameWorld.sortEnemiesForDraw` 에서 libGDX `Array.items` 를 `Enemy[]` 로 썼으나 실제 타입은 `Object[]` | `get`/`set` 으로 접근 | 해시 없음 (git 저장소가 없던 때 수정, `CHANGES.md` 6단계에 기록) |

## 임의 결정
- C0: 명세서 v3는 사용자가 이미 `docs/ProjectM_AndroidSpec.md` 에 넣어 두었다. 루트로 옮기지 않고 그 위치를 그대로 쓴다
- C1: Compose BOM 은 2026.09.00 (Compose 1.12.1). 더 새 BOM(Compose 1.13.x)은 compileSdk 37.1 이 필요하고 설치된 SDK 는 37.0 이라 빌드가 실패했다
- C1: `applicationId` 는 libGDX판과 같은 `com.projectm` (설치하면 libGDX판을 덮어씀)
- C1: `GameViewModel` 은 명세서 2.2 폴더 구조대로 `game/` 에 두었고, Compose 런타임(`mutableStateOf`)·`Log` 를 쓰는 유일한 `game/` 클래스다. `World`·`Camera`·`Vec2`·`Phase` 는 순수 Kotlin
- C1: 로그 태그·함수는 `Logs.kt` 한 곳에 모음. 공용 버튼·확인 창은 `ui/components/` (명세서 2.2 에 없는 폴더)
- C1: 카메라는 `game/Camera.kt` 로 따로 둠 (명세서 2.2 목록에 없음). C2 의 스폰 위치 계산이 화면 범위를 써야 해서
- C1: 회피 버튼은 C1 범위(원 하나와 조이스틱 이동)에 없어 C2 로 미룸
- C2: 회피 버튼은 C1 에서 미뤘던 대로 C2 에 만듦. 위치는 오른쪽 아래, 가장자리에서 32dp (명세서에 위치 여백 수치 없음)
- C2: 피격 깜빡임 주기 0.1초, 회피 중 투명도 0.5, 투사체가 맵 밖 1u 나가면 소멸, 회복 아이템 드롭 위치 간격 0.2u — 명세서에 없어 정한 값 (GameConfig 가 아니라 해당 파일 상수. 밸런스 수치가 아니라 그리기·정리용이라 판단)
- C2: 레벨업 후보가 없을 때 카드는 "체력 회복" 한 장만 (libGDX판의 "소울" 카드는 소울이 C3 항목이라 뺌)
- C2: 레벨업 카드 글자(무기 이름·설명)는 `ui/UiTexts.kt` 에 둠 (명세서 2.2 폴더 목록에 없는 파일)
- C3: 일정 축소(17장)로 뺀 것 — 진화 무기 4종과 상자의 진화 보상(1번), 정예 패턴·예고(2번), 보스 낙하 장판 패턴(4번 일부). 명세서 18장에 행을 추가했음
- C3: 소울·영구 강화·저장은 18장 범위 밖이라 만들지 않음. libGDX판의 소울 상자 보상 대신 "모두 최대 레벨이면 체력 회복"(명세서 8.5)
- C3: 정예 충돌 반경 0.5, 그리기 반경 0.75, 흰 테두리 0.1 — libGDX 값 그대로. 정예는 일반 적 수(`normalAlive`)에 세지 않고, 죽으면 경험치·회복 아이템·상자 확정 드롭
- C3: 보스 등장 시 남아 있는 일반 적은 지우지 않음 (명세서에 지우라는 말이 없어 그대로 둠). 스폰은 480초에 끝남
- C3: 보스 탄은 수명이 남아도 맵 경계(±20u)에 닿으면 사라짐 (libGDX판과 같음)
- C4: 실험 스위치 값은 `ExperimentFlags`(Compose 상태 객체)에 두고, 판 시작 때 `GameViewModel` 이 사본을 만들어 그 판 동안 고정. 게임 로직은 이 객체를 직접 읽지 않음
- C4: 실험 C(`resetDtOnStart=false`)에서도 dt 상한(`MAX_FRAME_DT` 1/30초)은 그대로 적용됨. 명세서 6장에 상한을 끄라는 말이 없어 그렇게 만들었음
- C4: 실험 A(`DELAY16`)의 `dt` 는 `System.nanoTime()` 차이, 정상은 `withFrameNanos` 의 시각 차이. 둘 다 같은 `onFrame` 람다를 씀
- C4: 테스트 패널의 스위치는 눌러서 값을 돌려 가는 버튼 방식 (명세서에 형식 지정 없음). 토글은 `Switch`
- C4: `android/`, `core/`, `lwjgl3/`, `assets/`, `.run/` 삭제는 사용자 승인 후 진행. 되살릴 때는 태그 `libgdx-final`
- C1: 결과 패널은 C2 항목이지만, "나가기 → 패배 → 메인 메뉴"(화면 이탈 시나리오)에 필요해 간단한 형태(결과·시간)로 먼저 만듦
