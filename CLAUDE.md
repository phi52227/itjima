# CLAUDE.md — 잊지마 프로젝트 세션 가이드

이 프로젝트는 개발자 본인(비개발자, 1인) 전용 안드로이드 리마인더 앱 "잊지마"입니다. 이 파일은 새 세션에서 이어서 작업할 AI가 바로 참고하도록 정리한 것입니다.

## 0. 먼저 할 일

이 프로젝트는 문서 5개(+ mockup)가 서로 체인으로 연결되어 있고, 그 관리 규칙이 `.claude/skills/itjima-doc-conventions/SKILL.md`에 정리돼 있습니다. **문서(`prd.md`/`tech.md`/`task.md`/`시나리오완성.md`)를 조금이라도 고치는 작업이면 먼저 이 스킬을 로드하세요.** 특히 다음 원칙만은 꼭 기억할 것:

- 문서끼리 내용이 어긋나면 "왜(`시나리오완성.md`) < 무엇을(`prd.md`) < 어떻게(`tech.md`)" 순으로 더 구체적인 문서가 이깁니다.
- 한 문서에서 화면 이름·필드 이름·정책 문구를 바꾸면, 그 표현이 등장하는 다른 문서도 Grep으로 찾아 같이 고쳐야 합니다. (이 프로젝트에서 실제로 여러 번 누락됐던 실수입니다.)
- "검토해줘"와 "반영해줘"는 다른 요청입니다. 명시적으로 반영/적용/수정을 요청받았을 때만 파일을 고칩니다.

이 저장소는 **git 저장소가 아닙니다.** 커밋 이력으로 과거 변경 이유를 추적할 수 없으므로, 설계 이유는 전부 문서(`시나리오완성.md`/`tech.md`)에만 남아 있습니다.

## 1. 기술 스택

| 영역 | 선택 | 비고 |
|---|---|---|
| 언어 | Kotlin | 최초 계획은 React Native였으나 범위가 안드로이드 단일 기기로 좁혀지며 네이티브로 전환 (`tech.md` 1.2) |
| UI | Jetpack Compose (Material 3), 단일 Activity + Navigation Compose | 화면 4개: `home`, `edit/{todoId}`, `permission?context=`, `alert/{todoId}` |
| 아키텍처 | MVVM + Repository, 수동 DI (`ItjimaApplication`에서 조립) | Hilt 미사용 — 화면 4개짜리 앱에 애노테이션 처리 단계를 늘릴 이유가 없음 |
| 로컬 DB | Room (`TodoEntity`/`TodoDao`/`AppDatabase`) | |
| 앱 설정 | DataStore Preferences (`SettingsStore`) | 온보딩 노출 여부 + 알람 ID 카운터 |
| 정시 알림 | `AlarmManager.setExactAndAllowWhileIdle` + `BroadcastReceiver` | WorkManager 미사용 — 실행 시각을 OS가 조정해 "정확히 몇 시" 보장이 안 됨 |
| 알람 권한 | `USE_EXACT_ALARM` (설치 시 자동 부여, 런타임 요청 불필요) | 알림 권한(`POST_NOTIFICATIONS`)만 런타임 요청 |
| 테스트 | JUnit — `ReminderPlanner`(시간 계산 순수 함수)만 단위 테스트 대상 | UI·DB·알림 표시는 실기기 확인으로 대체 |
| minSdk/targetSdk/compileSdk | 36 (Android 16) 고정 | 본인 기기 전용이라 하위 버전 호환 불필요. 버전 분기 코드(`Build.VERSION.SDK_INT`)를 없애기 위한 의도적 선택 |
| 서버/인증 | 없음 | 전부 기기 로컬 처리 |

패키지명: `com.itjima.reminder` · 앱 이름: 잊지마

## 2. 폴더 구조

```
app/src/main/java/com/itjima/reminder/
├─ ItjimaApplication.kt          // 수동 DI 컨테이너, 알림 채널 생성
├─ MainActivity.kt               // 단일 Activity + Compose NavHost, 딥링크(todoId extra) 처리
│
├─ data/
│   ├─ TodoEntity.kt             // Room @Entity — prd.md 6장과 필드 1:1 대응
│   ├─ TodoDao.kt                // Room @Dao — 정렬 쿼리 포함 (prd.md 5.10)
│   ├─ Converters.kt             // List<Int> ↔ String TypeConverter (scheduledAlarmIds)
│   ├─ AppDatabase.kt
│   ├─ TodoRepository.kt         // ★ DB + 알람 예약/취소 + 알림 트레이 닫기를 함께 처리하는 단일 진입점
│   └─ SettingsStore.kt          // DataStore: hasSeenPermissionOnboarding, alarmIdCounter
│
├─ reminder/
│   ├─ ReminderPlanner.kt        // ★ 순수 함수. 시간 계산 전담 (단위 테스트 대상, 안드로이드 API 참조 금지)
│   ├─ ReminderSlot.kt           // 계산 결과 데이터 클래스
│   ├─ ReminderMessages.kt       // 알림 문구 풀 + 랜덤 선택 (prd.md 5.9)
│   ├─ AlarmScheduler.kt         // AlarmManager 예약/취소 래퍼, alarmId 발급
│   ├─ AlarmReceiver.kt          // 알람 발동 → 미완료 여부 재확인 → 알림 표시
│   ├─ ActionReceiver.kt         // 알림의 "완료"/"10분 스누즈" 버튼 처리
│   ├─ BootReceiver.kt           // 재부팅 시 전체 알람 재예약 (exported="true", 플랫폼 제약)
│   └─ NotificationHelper.kt     // 채널 생성, 알림 빌드
│
└─ ui/
    ├─ theme/                    // Material 3 테마, 다크모드(isSystemInDarkTheme 분기)
    ├─ home/                     // HomeScreen, HomeViewModel — 목록·정렬·완료 섹션·권한 배너
    ├─ edit/                     // EditScreen, EditViewModel — 제목·마감 시각만 다룸, 스누즈 UI 없음
    ├─ permission/                // PermissionScreen — onboarding/settings 두 컨텍스트 재사용
    └─ alert/                    // AlertScreen, AlertViewModel — 알림 본문 탭 시 진입, 완료+스누즈 5개

app/src/test/java/com/itjima/reminder/
└─ reminder/ReminderPlannerTest.kt   // ★ 유일한 단위 테스트 대상
```

## 3. 반드시 지켜야 할 규칙 (`tech.md` 기준 요약)

- **UI(Compose)는 Repository를 직접 호출하지 않는다.** 항상 ViewModel을 거친다.
- **알람 예약/취소는 반드시 `TodoRepository`를 통해서만 한다.** 화면/ViewModel이 `AlarmScheduler`를 직접 부르면 "DB는 저장됐는데 알람은 안 잡힘" 같은 불일치가 생긴다.
- **시간 계산은 전부 `ReminderPlanner`에만 둔다.** 다른 곳에서 직접 계산하지 않는다. `now`를 인자로 받고 내부에서 `LocalDateTime.now()`를 호출하지 않아야 단위 테스트가 가능하다.
- **시각은 전부 epoch millis(Long)로 저장**하고, 계산할 때만 기기 로컬 시간대(`ZoneId.systemDefault()`) 기준 `java.time`으로 변환한다. UTC 변환을 섞지 않는다.
- `remindersAnchoredAt`은 **`TodoRepository.save()`가 호출될 때만** 갱신한다. `setDone`/`delete`/`snooze`는 절대 건드리지 않는다.
- 알람 식별자(`alarmId`)는 `SettingsStore.alarmIdCounter`로 발급한다. `todoId`에서 계산해 만들지 않는다 (스누즈 무제한이라 충돌 위험).
- 완료/삭제/수정/스누즈 **네 경우 모두** `scheduledAlarmIds`를 갱신해 예약을 취소·재예약해야 하고, 동시에 **`NotificationManagerCompat.cancel()`로 이미 떠 있는 알림도 닫아야** 한다 (`TodoRepository`의 `setDone`/`delete`/`snooze`에 이미 구현돼 있음 — 새 진입점을 추가할 때도 이 관례를 지킬 것).
- 알림 본문 탭의 딥링크 목적지는 **`alert/{todoId}`**다. `edit/{todoId}`로 잘못 연결하면 스누즈 UI가 없는 화면이 열린다.
- Manifest에서 `BootReceiver`만 `exported="true"`다 (`BOOT_COMPLETED`가 시스템 전용 보호된 브로드캐스트라 그렇다). `AlarmReceiver`/`ActionReceiver`는 `false`가 맞다.
- 의도적으로 안 쓰는 것: Hilt, WorkManager, Firebase/FCM, `Build.VERSION.SDK_INT` 분기 코드 (`tech.md` 1.3 참고, 이유가 표로 정리돼 있음).

## 4. 작업 중 자주 발생했던 실수와 해결 방법 (`tech.md` 11장 기반)

우선순위 순으로, 이 프로젝트에서 실제로 버그가 날 가능성이 높은 지점입니다. 알람/알림 관련 코드를 건드릴 때 반드시 다시 확인하세요.

1. **`goAsync()` 누락** — Receiver에서 `onReceive()`는 메인 스레드에서 실행되고 약 10초 안에 끝나야 한다. DB 작업이 필요한 Receiver는 반드시 `goAsync()`로 `pendingResult`를 받고, 코루틴 `finally`에서 `pendingResult.finish()`를 호출해야 한다. 빠뜨리면 작업 도중 프로세스가 종료돼 완료 처리나 알람 취소가 "가끔 안 됨" 증상으로 유실된다.
2. **알람 취소 누락** — 완료/수정/삭제/스누즈 네 경우 모두 `scheduledAlarmIds`를 갱신해야 한다. 하나라도 빠지면 이미 처리한 할 일의 알림이 유령처럼 울린다.
3. **`PendingIntent` 재생성 규칙** — 취소하려면 예약 때와 동일한 requestCode + 동일한 Intent 구성이어야 한다. `todoId`는 Intent extra가 아니라 **requestCode로 구분**한다 (extra가 달라도 `filterEquals` 기준이 같으면 동일 취급되기 때문).
4. **알람 발동 시점의 상태 재확인** — `AlarmReceiver`가 알림을 띄우기 전 해당 할 일이 아직 미완료인지 DB로 다시 확인한다. 취소가 한 박자 늦는 레이스 컨디션에 대한 안전장치다.
5. **재부팅 후 재예약 검증은 실기기로만 가능** — 단위 테스트로 검증할 수 없다. 폰을 실제로 재부팅해 확인해야 한다.
6. **alert 화면과 edit 화면 혼동** — 알림 본문 클릭은 반드시 `alert/{todoId}`로 연결해야 한다.
7. **재부팅 시 마감 없는 할 일의 기준 시점** — `BootReceiver`가 `now`(재부팅 시각)를 기준으로 재계산하면 원래 스케줄이 사라지고 재부팅마다 알림이 무한 반복될 수 있다. 반드시 `remindersAnchoredAt` 기준으로 계산한 뒤 미래 슬롯만 재예약해야 한다. 스누즈(`snoozedUntil`)도 별도로 재예약해야 한다.
8. **알람 취소 ≠ 알림 닫기** — `AlarmScheduler.cancel()`(아직 안 울린 예약 취소)과 `NotificationManagerCompat.cancel()`(이미 떠 있는 알림 닫기)은 별개다. 앱 안에서 처리하는 경로(`TodoRepository`)도 후자를 직접 호출해야, 앱에서 완료 처리해도 알림 트레이에 알림이 남는 문제를 막을 수 있다.
9. **compileSdk 고정으로 인한 라이브러리 버전 제약** — `androidx.core:core-ktx` 등 일부 라이브러리의 최신 버전이 `compileSdk 37` 이상을 요구하기 시작했다. 이 프로젝트는 `compileSdk=36`을 고정하므로, Android Studio가 업그레이드를 제안해도 compileSdk를 올리지 않는 한 수락하지 않는다.

## 5. 빌드·설치·테스트

- 빌드: `./gradlew assembleDebug`
- 단위 테스트(`ReminderPlannerTest`): `./gradlew testDebugUnitTest`
- 설치: Android Studio에서 폰을 USB로 연결(USB 디버깅 활성화) 후 **Run**. Play Store 등록, 서명 키, 릴리스 빌드 전부 불필요 — 디버그 빌드로 충분.
- 재부팅 관련 동작, 배터리 최적화 지연, 몇 시간 뒤 알림처럼 **세션 안에서 확인 불가능한 항목**은 `task.md` 최상단 "실기기 검증 체크리스트"(V1~V9)에 정리돼 있다. 코드만 보고 "확인했다"고 판단하지 말 것.

## 6. 현재 진행 상태 (2026-08-28 기준)

- `task.md` 마스터 체크리스트 Phase 1~7 전부 구현 완료.
- 실기기 검증 V1~V8 완료, **V9(배터리 최적화 예외를 끈 상태로 몇 시간 방치 시 지연 확인)만 아직 미완료** — 사용자가 의도적으로 보류한 항목이다. 다음 세션에서 먼저 처리할 필요는 없고, 사용자가 직접 언급할 때만 다룬다.
- MVP 범위 밖으로 명시적으로 제외된 항목(반복 할 일, 카테고리/중요도, 방해금지 시간대 사용자 설정, 홈 화면 위젯, 백업/내보내기)은 `prd.md` 3.2에 사유와 함께 정리돼 있다. 새 기능 요청이 들어오면 먼저 이 표를 확인해, "제외됐던 기능을 다시 넣는 것"인지 판단할 것.
