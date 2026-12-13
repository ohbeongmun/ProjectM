# REPORT_NOTES — 보고서 근거 (명세서 v3 19.1)

에이전트가 관리하는 사실 기록이다. 실행 결과(로그·수치·캡처)는 적지 않는다. 실행 결과는 사용자가 직접 캡처한다.
줄 번호는 코드 동결(`report-freeze`, 17장 C5) 기준으로 채운다.

## 커밋 목록
| 해시 | 날짜 | 내용 |
| --- | --- | --- |
| 363bc6c | 2026-12-13 | libGDX판 최종 상태 (태그 `libgdx-final`). git 저장소가 없던 상태에서 만든 첫 커밋이라 libGDX판 1~9단계가 한 커밋에 들어 있음 |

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

## 버그 기록
| 증상 | 원인 | 해결 | 커밋 |
| --- | --- | --- | --- |
| (libGDX판, 커밋 이력 이전) 첫 실행에서 ClassCastException 으로 종료 | `GameWorld.sortEnemiesForDraw` 에서 libGDX `Array.items` 를 `Enemy[]` 로 썼으나 실제 타입은 `Object[]` | `get`/`set` 으로 접근 | 해시 없음 (git 저장소가 없던 때 수정, `CHANGES.md` 6단계에 기록) |

## 임의 결정
- C0: 명세서 v3는 사용자가 이미 `docs/ProjectM_AndroidSpec.md` 에 넣어 두었다. 루트로 옮기지 않고 그 위치를 그대로 쓴다
