# 잊지마 — 기술 문서 (tech.md)

> `prd.md`에 정의된 기능을 실제로 구현하기 위한 기술 문서입니다.
> 1장은 기술 선택의 배경(왜 이 스택인가), 2장부터는 개발 착수 가이드(어떻게 만드는가)입니다.
> 이 프로젝트는 **AI가 코드를 100% 작성**하므로, 구조와 규약을 미리 못박아 매번 다른 구조로 만들어지는 것을 방지하는 것이 이 문서의 목적입니다.

---

## 1. 기술 선택 배경

### 1.1 최종 스택

| 영역 | 선택 |
|---|---|
| 언어 | Kotlin |
| UI | Jetpack Compose (Material 3) |
| 아키텍처 | MVVM + Repository, 수동 DI |
| 로컬 DB | Room |
| 앱 설정 저장 | DataStore (Preferences) |
| 알람 예약 | `AlarmManager` (`setExactAndAllowWhileIdle`) |
| 알림 표시 | `NotificationManagerCompat` + `BroadcastReceiver` |
| 테스트 | JUnit (시간 계산 로직 한정) |
| 최소 SDK | Android 16 (API 36) — 본인 기기 전용 |

### 1.2 왜 React Native가 아니라 Kotlin 네이티브인가

초기 시나리오에서는 "폰 앱 + PC 웹"을 함께 만들 계획이었기 때문에 React Native가 후보였습니다. 그러나 최종 범위가 **안드로이드 단일 기기 전용**으로 좁혀지면서 크로스플랫폼의 이점이 완전히 사라졌고, 다음 이유로 Kotlin 네이티브를 선택했습니다.

- **에러 발생 지점이 줄어듦**: 이 앱의 핵심은 "앱이 완전히 꺼진 상태에서의 정확한 알람"입니다. React Native에서 쓰려던 `notifee`도 결국 내부적으로는 안드로이드의 `AlarmManager`/`NotificationManager`를 감싼 래퍼입니다. Kotlin으로 가면 그 래퍼 레이어가 사라지고 OS API를 직접 호출하므로, 프레임워크와 OS 사이에서 발생하는 문제(네이티브 링킹, 브리지 이슈)가 원천적으로 없습니다.
- **실제로 사라진 복잡도의 예**: RN에서는 알림 버튼 클릭을 `onForegroundEvent`(앱 실행 중)와 `onBackgroundEvent`(앱 종료) **두 곳에 따로 등록**해야 했습니다. 네이티브에서는 `BroadcastReceiver` 하나가 앱 프로세스와 무관하게 동작하므로 이 이중 등록 자체가 필요 없습니다.
- **유지보수 종속성이 적음**: Expo SDK 업그레이드에 맞춰 네이티브 모듈 버전을 계속 맞춰줄 필요가 없습니다. Google 공식 스택이라 문서와 예제도 안정적입니다.
- **AI 코드 정확도**: Kotlin/Compose/Room/AlarmManager는 Android 공식 문서와 코드랩 기반의 학습 데이터가 풍부해, 생성되는 코드의 패턴이 일관적입니다.

### 1.3 의도적으로 쓰지 않는 것

| 항목 | 이유 |
|---|---|
| Hilt(의존성 주입 라이브러리) | 화면 4개짜리 앱에 애노테이션 처리 단계를 추가할 이유가 없음. `Application` 클래스에서 수동으로 객체를 만들어 넘기는 방식이 코드가 짧고 오류도 적음 |
| WorkManager | 정확한 시각에 울려야 하므로 부적합. WorkManager는 실행 시점을 OS가 조정하므로 "정확히 7시" 보장이 안 됨 |
| Firebase / FCM | 서버가 없고 기기 로컬 알람만 사용 |
| 버전 분기 코드 | minSdk를 Android 16으로 고정해 `Build.VERSION.SDK_INT` 분기를 없앰 (1.4 참고) |

### 1.4 minSdk = 36 (Android 16)으로 고정한 이유

본인 기기에서만 쓰는 앱이므로 하위 버전 호환이 필요 없습니다. 최신 버전으로 고정하면 알림 권한·정확한 알람 권한처럼 **안드로이드 버전별로 동작이 다른 부분의 분기 코드가 전부 사라져** 코드가 단순해지고 AI가 실수할 여지도 줄어듭니다.

> 나중에 기기를 바꾸거나 다른 기기에서 돌려야 하면 `build.gradle.kts`의 `minSdk` 값 한 줄만 낮추면 됩니다. 다만 그때는 버전 분기 코드가 몇 군데 필요해집니다.

---

## 2. 개발 환경

- **Android Studio** (최신 안정 버전) — SDK Platform 36 설치 필요
- **JDK 17 이상** (Android Studio 내장 JDK 사용 권장)
- **실기기**: 본인 안드로이드 16 폰, USB 디버깅 활성화 (설정 → 개발자 옵션 → USB 디버깅)
- 에뮬레이터를 쓸 경우 **Android 16 시스템 이미지**만 사용 가능

### 2.1 주요 의존성

버전은 고정하지 않고 Android Studio가 제안하는 **최신 안정 버전**을 사용합니다 (Version Catalog `libs.versions.toml` 활용).

```
androidx.core:core-ktx
androidx.lifecycle:lifecycle-runtime-ktx
androidx.lifecycle:lifecycle-viewmodel-compose
androidx.activity:activity-compose
androidx.compose:compose-bom            // BOM으로 Compose 버전 일괄 관리
androidx.compose.material3:material3
androidx.navigation:navigation-compose
androidx.room:room-runtime
androidx.room:room-ktx
androidx.room:room-compiler             // KSP
androidx.datastore:datastore-preferences
junit:junit                             // 테스트
```

Room 컴파일러는 **KSP**로 설정합니다 (kapt보다 빠르고 최신 권장 방식).

### 2.2 실제 설치 시 확인된 버전 제약 (2026년 8월 기준)

- **AGP 9.0부터 Kotlin이 AGP에 내장**되어, `org.jetbrains.kotlin.android` 플러그인은 더 이상 선언하지 않습니다. 다만 Jetpack Compose를 쓰려면 `org.jetbrains.kotlin.plugin.compose` 플러그인은 별도로 계속 필요합니다.
- `androidx.core:core-ktx`, `androidx.lifecycle:*`, `androidx.activity:activity-compose`의 최신 버전들은 AAR 메타데이터에 `compileSdk 37` 이상을 요구하기 시작했습니다. 이 프로젝트는 `compileSdk=36`을 고정하기로 했으므로(1.4 참고), 위 라이브러리들은 "최신"이 아니라 **compileSdk 36과 호환되는 마지막 버전**을 사용합니다. Android Studio가 업그레이드를 제안하더라도 compileSdk를 37로 올리지 않는 한 수락하지 않습니다.

---

## 3. 프로젝트 구조

패키지: `com.itjima.reminder`

```
app/src/main/java/com/itjima/reminder/
├─ ItjimaApplication.kt          // 수동 DI 컨테이너, 알림 채널 생성
├─ MainActivity.kt               // 단일 Activity + Compose NavHost
│
├─ data/
│   ├─ TodoEntity.kt             // Room @Entity
│   ├─ TodoDao.kt                // Room @Dao
│   ├─ Converters.kt             // List<Int> ↔ String TypeConverter
│   ├─ AppDatabase.kt            // Room @Database
│   ├─ TodoRepository.kt         // DB + 알람 예약 + 표시 중인 알림 닫기를 함께 처리하는 단일 진입점
│   └─ SettingsStore.kt          // DataStore (온보딩 노출 여부, 알람 ID 카운터)
│
├─ reminder/
│   ├─ ReminderPlanner.kt        // ★ 순수 함수. 시간 계산 전담 (단위 테스트 대상)
│   ├─ ReminderSlot.kt           // 계산 결과 데이터 클래스
│   ├─ ReminderMessages.kt       // 알림 문구 풀 + 랜덤 선택
│   ├─ AlarmScheduler.kt         // AlarmManager 예약/취소 래퍼
│   ├─ AlarmReceiver.kt          // 알람 발동 → 알림 표시
│   ├─ ActionReceiver.kt         // 알림의 완료/스누즈 버튼 처리
│   ├─ BootReceiver.kt           // 재부팅 시 전체 알람 재예약
│   └─ NotificationHelper.kt     // 채널 생성, 알림 빌드
│
└─ ui/
    ├─ theme/                    // Material 3 테마, 다크모드 대응
    ├─ home/                     // HomeScreen.kt, HomeViewModel.kt
    ├─ edit/                     // EditScreen.kt, EditViewModel.kt — 제목·마감 시각만 다룸, 스누즈 UI 없음
    ├─ permission/                // PermissionScreen.kt — 온보딩(최초 실행)·설정(재방문) 두 컨텍스트에서 재사용
    └─ alert/                    // AlertScreen.kt, AlertViewModel.kt — 알림 본문 탭 시 진입 (완료 + 스누즈 5개)

app/src/test/java/com/itjima/reminder/
└─ reminder/ReminderPlannerTest.kt   // ★ 단위 테스트
```

### 3.1 계층 규칙

- **UI(Compose)는 Repository를 직접 호출하지 않습니다.** 항상 ViewModel을 거칩니다.
- **알람 예약/취소는 반드시 `TodoRepository`를 통해서만 합니다.** 화면이나 ViewModel이 `AlarmScheduler`를 직접 부르면 "DB는 저장됐는데 알람은 안 잡힘" 같은 불일치가 생기므로, 저장과 알람 예약을 항상 한 곳에서 묶어 처리합니다.
- **시간 계산은 전부 `ReminderPlanner`에만 둡니다.** 다른 곳에서 시각을 직접 계산하지 않습니다. 테스트 가능한 지점을 한 군데로 모으기 위함입니다.

---

## 4. 데이터 계층

### 4.1 TodoEntity

`prd.md` 6장의 데이터 모델을 Room 엔티티로 옮긴 것입니다.

```kotlin
@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueAt: Long?,               // epoch millis, 없으면 null
    val isDone: Boolean = false,
    val scheduledAlarmIds: List<Int> = emptyList(),  // TypeConverter로 저장
    val snoozedUntil: Long?= null,  // epoch millis, 표시 전용
    val remindersAnchoredAt: Long,  // epoch millis, save()가 리마인드 슬롯을 계산한 기준 시점
    val createdAt: Long,
    val updatedAt: Long,
)
```

- 시각은 전부 **epoch millis(Long)**로 저장하고, 계산할 때만 `java.time`으로 변환합니다. (minSdk 36이라 `java.time`을 별도 설정 없이 바로 쓸 수 있습니다.)
- `scheduledAlarmIds`는 `Converters`에서 콤마 구분 문자열로 직렬화합니다.
- `remindersAnchoredAt`은 **`TodoRepository.save()`가 호출될 때만** 그 시점의 `now`로 갱신됩니다 (`setDone`/`delete`/`snooze`는 절대 건드리지 않습니다). 마감 없는 할 일의 30분/1시간/3시간 슬롯은 이 값을 기준으로 계산되므로, 최초 등록이든 나중에 수정했든 "마지막으로 스케줄이 다시 계산된 시점"을 정확히 담습니다. 재부팅 복구(5.1의 [기기 재부팅], 11장 #8)에서 이 값을 사용합니다.

### 4.2 정렬 쿼리

`prd.md` 4.1/5.10의 정렬 규칙을 SQL로 처리합니다.

```sql
SELECT * FROM todos WHERE isDone = 0
ORDER BY
  CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END,  -- 마감 있는 항목 먼저
  dueAt ASC,                                   -- 마감 임박순
  createdAt ASC                                -- 마감 없는 항목은 오래된 순
```

완료 항목은 별도 쿼리(`isDone = 1`)로 가져와 하단 접힌 섹션에 표시합니다.

DAO는 `Flow<List<TodoEntity>>`를 반환해, 데이터가 바뀌면 화면이 자동 갱신되게 합니다.

### 4.3 SettingsStore (DataStore)

- `hasSeenPermissionOnboarding: Boolean` — 권한 안내 화면을 이미 봤는지
- `alarmIdCounter: Int` — 알람 식별자 발급용 카운터 (5.2 참고)

---

## 5. 알람 · 알림 계층 (이 프로젝트의 핵심)

### 5.1 전체 흐름

```
[할 일 저장]
   → TodoRepository.save()
       → ReminderPlanner.plan(now, dueAt)  ← 순수 계산, 알람 시각 목록 반환
       → AlarmScheduler.schedule(...)      ← 시각마다 AlarmManager 예약
       → 발급된 alarmId 목록을 TodoEntity에 저장
       → remindersAnchoredAt = now로 갱신  ← save()에서만 갱신 (4.1 참고)

[예약 시각 도달]
   → AlarmReceiver.onReceive()             ← 앱이 꺼져 있어도 OS가 호출
       → 해당 할 일이 아직 미완료인지 DB 확인
       → NotificationHelper로 알림 표시 (완료/10분 스누즈 버튼 포함)

[알림의 버튼 클릭]
   → ActionReceiver.onReceive()            ← 앱이 꺼져 있어도 동작
       → "완료": DB 갱신 + 남은 알람 전부 취소 + 알림 닫기
       → "스누즈": 10분 뒤 알람 추가 예약 + snoozedUntil 갱신 + 알림 닫기

[알림 본문 클릭]
   → MainActivity 실행 (todoId를 Intent extra로 전달)
       → alert/{todoId} 화면(AlertScreen)으로 이동 — edit 화면이 아님
       → "완료"를 누르면 홈으로, 스누즈(5분/10분/30분/1시간/내일 아침) 중 하나를 누르면
         AlertViewModel → TodoRepository를 통해 알람이 추가 예약되고 홈으로 이동

[기기 재부팅]
   → BootReceiver.onReceive()
       → 미완료 할 일 전체를 조회
       → 마감 있는 할 일: plan(now, dueAt)으로 재계산 (dueAt 기준 절대 시각이라 now는 사전 알림 포함 여부에만 영향)
       → 마감 없는 할 일: plan(remindersAnchoredAt, null)으로 재계산 후 now보다 미래인 슬롯만 재예약
         (now를 기준으로 계산하면 원래 스케줄이 사라지고 재부팅마다 새 시퀀스가 시작됨 — 11장 #8)
       → snoozedUntil이 있고 아직 안 지났으면 scheduleOne()으로 스누즈 알람도 별도 재예약 (11장 #8)
```

> 위 흐름은 알림의 액션 버튼(`ActionReceiver`)을 통한 경로입니다. **홈 화면 체크박스, 수정 화면의 삭제 버튼, AlertScreen의 완료 버튼처럼 앱 안에서 직접 완료·삭제·스누즈를 처리하는 경로**도 똑같이 표시 중인 알림을 닫아야 합니다. 이 로직은 `ActionReceiver`가 아니라 `TodoRepository`의 `setDone`/`delete`/`snooze`에 두어, 어느 경로로 들어오든 한 곳에서 처리되게 합니다 (11장 #9).

### 5.2 알람 식별자(alarmId) 발급 규칙

`AlarmManager`는 알람을 `PendingIntent`의 **requestCode(Int)**로 식별합니다. 취소하려면 예약할 때와 같은 requestCode로 `PendingIntent`를 다시 만들어야 하므로, 이 값을 반드시 DB에 저장해야 합니다.

- **발급 방식**: `SettingsStore`의 `alarmIdCounter`를 1씩 증가시키며 발급합니다. 할 일 id에서 계산해 만드는 방식(예: `todoId * 10 + 순번`)은 스누즈가 무제한이라 충돌 위험이 있으므로 쓰지 않습니다.
- **취소 방식**: `scheduledAlarmIds`의 각 값으로 `PendingIntent`를 재생성해 `alarmManager.cancel()` 후 `pendingIntent.cancel()`을 호출합니다.
- **재부팅 시**: 기존 알람은 OS에서 이미 사라졌으므로 취소할 필요가 없습니다. 새 id를 발급해 다시 예약하고, `scheduledAlarmIds`를 새 목록으로 교체합니다.

```kotlin
PendingIntent.getBroadcast(
    context, alarmId, intent,
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)
```

### 5.3 알람 예약 API

```kotlin
alarmManager.setExactAndAllowWhileIdle(
    AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent
)
```

`setExactAndAllowWhileIdle`은 절전(Doze) 상태에서도 동작하는 정확한 알람입니다. `setExact`는 Doze 중 지연될 수 있으므로 쓰지 않습니다.

### 5.4 BroadcastReceiver 작성 시 필수 주의사항

`onReceive()`는 **메인 스레드에서 실행되고 약 10초 안에 끝나야** 합니다. 이 프로젝트의 Receiver들은 전부 DB 접근(코루틴)이 필요하므로, 반드시 아래 패턴을 사용합니다.

```kotlin
override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            // DB 조회/갱신, 알람 재예약 등
        } finally {
            pendingResult.finish()   // 반드시 호출
        }
    }
}
```

`goAsync()` 없이 코루틴만 띄우면 작업 도중 프로세스가 종료되어 **DB 갱신이 유실될 수 있습니다.** 이 앱에서 가장 흔히 발생할 수 있는 버그 유형이므로 특히 주의합니다.

### 5.5 알림 채널

앱 최초 실행 시(`ItjimaApplication.onCreate`) 1회 생성합니다.

```kotlin
NotificationChannel(
    "todo-reminders", "할 일 리마인더", NotificationManager.IMPORTANCE_HIGH
).apply {
    enableVibration(true)
    // 소리는 기본값 사용
}
```

> 채널은 한 번 만들어지면 앱을 재설치하기 전까지 설정이 바뀌지 않습니다. 개발 중 중요도·소리 설정을 바꿔야 하면 앱을 삭제 후 재설치해야 합니다.

### 5.6 알림 구성

- 채널: `todo-reminders`
- 제목/본문: `ReminderMessages`에서 랜덤 선택한 문구 (`prd.md` 5.9)
- 액션 버튼 2개: **"완료"**, **"10분 스누즈"** → 각각 `ActionReceiver`로 향하는 `PendingIntent`
- 본문 탭: `MainActivity`로 향하는 `PendingIntent` + `todoId` extra (**alert 화면** 딥링크 — edit 화면이 아님)
- `setAutoCancel(true)` — 탭하면 알림이 자동으로 닫히게

---

## 6. 리마인드 로직 (`ReminderPlanner`)

`prd.md` 5.2~5.5, 5.7을 구현하는 **순수 함수 모음**입니다. 안드로이드 API를 전혀 참조하지 않아야 하며(그래야 단위 테스트가 가능), `now`를 인자로 받아 절대 `LocalDateTime.now()`를 내부에서 호출하지 않습니다.

### 6.1 인터페이스

```kotlin
enum class ReminderKind { PRE, CHECK }   // 문구 풀 선택용 (prd 5.9)

data class ReminderSlot(val triggerAt: LocalDateTime, val kind: ReminderKind)

object ReminderPlanner {
    /** 할 일 저장/수정 시 예약할 알람 시각 전체를 계산 */
    fun plan(now: LocalDateTime, dueAt: LocalDateTime?): List<ReminderSlot>

    /** "돌아오는 아침 9시" — 현재 이후 가장 먼저 오는 9시 (prd 5.4) */
    fun nextMorningNine(from: LocalDateTime): LocalDateTime

    /** 스누즈 "내일 아침" — 항상 다음 날 9시 (prd 5.7, 위와 다른 계산) */
    fun tomorrowMorningNine(from: LocalDateTime): LocalDateTime

    /** 방해금지 시간대(23:00~07:00)에 걸리면 07:00으로 미룸 (prd 5.5) */
    fun shiftOutOfQuietHours(at: LocalDateTime): LocalDateTime
}
```

### 6.2 `plan()`의 규칙

**마감 시각이 있는 경우** (`dueAt != null`) — 방해금지 시간대를 **적용하지 않음**
| 슬롯 | 조건 | kind |
|---|---|---|
| `dueAt - 1시간` | 지금부터 1시간 이상 남았을 때만 | PRE |
| `dueAt - 30분` | 지금부터 30분 이상 남았을 때만 | PRE |
| `dueAt` | 항상 | CHECK |
| `dueAt + 30분` | 항상 | CHECK |
| `nextMorningNine(dueAt + 30분)` | 항상 | CHECK |

**마감 시각이 없는 경우** (`dueAt == null`) — 30분/1시간/3시간에만 방해금지 시간대 **적용**
| 슬롯 | 처리 | kind |
|---|---|---|
| `now + 30분` | `shiftOutOfQuietHours()` 적용 | CHECK |
| `now + 1시간` | `shiftOutOfQuietHours()` 적용 | CHECK |
| `now + 3시간` | `shiftOutOfQuietHours()` 적용 | CHECK |
| `nextMorningNine(now + 3시간)` | 그대로 (이미 9시라 무관) | CHECK |

마지막에 **같은 시각으로 겹치는 슬롯을 하나로 병합**합니다 (`prd.md` 5.3). 방해금지 시간대 때문에 여러 개가 07:00으로 몰리는 경우를 처리하기 위함입니다.

```kotlin
slots.distinctBy { it.triggerAt }
```

### 6.3 `shiftOutOfQuietHours()`의 규칙

- 23:00 ~ 23:59 → **다음 날** 07:00
- 00:00 ~ 06:59 → **같은 날** 07:00
- 그 외 → 그대로 반환

### 6.4 스누즈 계산

- 5분 / 10분 / 30분 / 1시간 → `now.plusMinutes(...)`, **방해금지 시간대 적용하지 않음**
- 내일 아침 → `tomorrowMorningNine(now)` — 현재 시각과 무관하게 항상 다음 날 09:00

---

## 7. 단위 테스트

`ReminderPlanner`만 테스트합니다. UI·알림 표시·DB는 테스트 대상에서 제외합니다(실기기 확인으로 대체).

**테스트 이유**: "저장 후 3시간 뒤"나 "돌아오는 아침 9시" 같은 규칙은 실기기에서 확인하려면 몇 시간을 기다리거나 폰 시계를 바꿔야 합니다. 순수 함수로 분리해두면 `now`를 원하는 값으로 넣어 1초 만에 검증할 수 있습니다.

### 7.1 반드시 포함할 테스트 케이스

**마감 있는 경우**
- 마감까지 3시간 남음 → 슬롯 5개 (1시간 전 / 30분 전 / 마감 / +30분 / 다음 9시)
- 마감까지 45분 남음 → "1시간 전" 슬롯 제외, 4개
- 마감까지 10분 남음 → 사전 알림 2개 모두 제외, 3개
- 마감이 23:00 → +30분(23:30)이 방해금지 시간대여도 **밀리지 않고 그대로** 예약되는지

**마감 없는 경우**
- 14:00 저장 → 14:30 / 15:00 / 17:00 / 다음날 09:00
- 23:50 저장 → 30분·1시간·3시간이 전부 07:00으로 밀리고, **병합되어 1개**만 남는지
- 06:30 저장 → 07:00(30분 후) / 07:30 / 09:30 — 30분 후만 밀리고 나머지는 그대로인지

**"돌아오는 아침 9시"**
- 23:00 → 다음 날 09:00
- 01:00 → 같은 날 09:00
- 09:00 정각 → 다음 날 09:00 (경계값)

**스누즈 "내일 아침"**
- 07:30에 호출 → 같은 날 09:00이 아니라 **다음 날** 09:00

---

## 8. 권한 설정

### 8.1 AndroidManifest.xml

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.USE_EXACT_ALARM" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

Receiver 등록도 함께 필요합니다. `BootReceiver`만 `exported="true"`인 이유는, `BOOT_COMPLETED`가 **시스템 프로세스가 보내는 브로드캐스트**라 `false`면 아예 전달되지 않기 때문입니다 (시스템만 보낼 수 있는 보호된 브로드캐스트라 노출해도 보안 위험은 없습니다). `AlarmReceiver`/`ActionReceiver`는 우리 앱이 만든 `PendingIntent`로만 호출되므로 `false`가 맞습니다.

```xml
<receiver android:name=".reminder.AlarmReceiver" android:exported="false" />
<receiver android:name=".reminder.ActionReceiver" android:exported="false" />
<receiver android:name=".reminder.BootReceiver" android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
    </intent-filter>
</receiver>
```

### 8.2 `USE_EXACT_ALARM`을 쓰는 이유 — PRD와의 차이점

안드로이드에서 정확한 알람을 쓰는 방법은 두 가지입니다.

| 권한 | 동작 |
|---|---|
| `SCHEDULE_EXACT_ALARM` | 사용자가 시스템 설정에서 직접 허용해야 함. 앱에서 `canScheduleExactAlarms()`로 확인 후 설정 화면으로 유도하는 코드가 필요 |
| `USE_EXACT_ALARM` | **설치 시 자동 부여**, 별도 요청 불필요. 알람·리마인더가 앱의 핵심 기능인 경우에 허용되는 권한 |

이 앱은 리마인더가 핵심 기능이고 Play Store에 올리지 않으므로 **`USE_EXACT_ALARM`을 사용**합니다. 권한 요청 흐름과 분기 코드가 통째로 사라져 구현이 단순해집니다.

> 따라서 4.3 화면에서 **런타임으로 요청하는 권한은 알림 권한(POST_NOTIFICATIONS) 하나뿐**이고, 여기에 **배터리 최적화 예외 안내**(권한이 아닌 안내)를 함께 두는 구성이 됩니다. `prd.md` 4.3/8.3도 이 기준으로 작성되어 있습니다.

### 8.3 배터리 최적화 예외

제조사 절전 기능으로 알람이 지연되는 것을 막기 위해, 온보딩에서 아래 인텐트로 시스템 설정을 안내합니다. (권한이 아니라 안내이므로 거부해도 앱은 정상 동작합니다.)

```kotlin
Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
```

---

## 9. UI 계층

- **단일 Activity + Compose Navigation**으로 4개 라우트를 구성합니다 (`prd.md` 4장).
  - `home` — 할 일 목록. 우측 상단 아이콘을 누르면 `permission?context=settings`로 이동
  - `edit/{todoId}` — 추가(`todoId = 0`)와 수정을 겸용. 제목·마감 시각만 다루며 **스누즈 UI는 없음**
  - `permission?context={onboarding|settings}` — 최초 실행 시 자동으로 `onboarding` 컨텍스트로 진입하고, 홈 화면 설정 아이콘/알림 배너에서는 `settings` 컨텍스트로 재진입. `context` 값에 따라 "나중에 하기" 버튼 노출 여부와 알림 권한 상태 문구("허용해주세요" ↔ "허용됨")만 다르고, 같은 `PermissionScreen` 컴포저블을 재사용
  - `alert/{todoId}` — 알림 **본문**을 탭했을 때만 진입 (버튼 클릭은 진입하지 않음). 완료 버튼 + 스누즈 5개 옵션(5분/10분/30분/1시간/내일 아침) 노출. 여기서의 완료/스누즈는 `ActionReceiver`가 아니라 일반 화면처럼 `AlertViewModel → TodoRepository`를 거쳐 처리됨
- **다크모드**: Material 3의 `dynamicDarkColorScheme`/`darkColorScheme`를 `isSystemInDarkTheme()`로 분기해 시스템 설정을 따라갑니다. 별도 토글은 만들지 않습니다.
- **딥링크 처리**: `MainActivity.onNewIntent`와 `onCreate` **양쪽 모두**에서 `todoId` extra를 확인해야 합니다. 앱이 이미 떠 있을 때와 꺼져 있을 때 들어오는 경로가 다르기 때문입니다. 알림 본문 클릭의 목적지는 `edit/{todoId}`가 아니라 **`alert/{todoId}`**입니다.
- **상태 관리**: ViewModel에서 `StateFlow`로 화면 상태를 노출하고, Compose에서 `collectAsStateWithLifecycle()`로 구독합니다.

---

## 10. 빌드 및 설치

1. Android Studio에서 프로젝트 열기
2. 폰을 USB로 연결 (USB 디버깅 켠 상태, "이 컴퓨터를 신뢰" 허용)
3. 상단 기기 목록에서 본인 폰 선택 후 **Run** (`Shift+F10`)
4. 이후 코드 수정 시 같은 방식으로 재설치

Play Store 등록, 서명 키 생성, 릴리스 빌드 모두 불필요합니다. 디버그 빌드로 충분합니다.

---

## 11. 구현 시 특히 조심할 부분

우선순위 순으로, 이 프로젝트에서 실제로 버그가 날 가능성이 높은 지점입니다.

1. **`goAsync()` 누락** (5.4) — Receiver에서 DB 작업이 중간에 끊겨 완료 처리나 알람 취소가 유실됩니다. 증상이 "가끔 안 됨"이라 발견하기 어렵습니다.
2. **알람 취소 누락** — 완료/수정/삭제/스누즈 **네 경우 모두** `scheduledAlarmIds`를 갱신해야 합니다. 하나라도 빠지면 이미 처리한 할 일의 알림이 유령처럼 울립니다.
3. **PendingIntent 플래그** — 취소하려면 예약 때와 **동일한 requestCode + 동일한 Intent 구성**이어야 합니다. Intent의 extra가 달라도 `filterEquals` 기준이 같으면 동일 취급되므로, todoId는 extra가 아니라 **requestCode로 구분**되도록 설계된 현재 방식을 지킵니다.
4. **알람 발동 시점의 상태 재확인** — `AlarmReceiver`에서 알림을 띄우기 전에 **해당 할 일이 아직 미완료인지 DB로 다시 확인**합니다. 취소가 한 박자 늦는 경우에 대한 안전장치입니다.
5. **재부팅 후 재예약** (5.1) — 실기기에서 폰을 실제로 재부팅해 알림이 그대로 오는지 반드시 확인합니다. 이 부분은 단위 테스트로 검증할 수 없습니다.
6. **시간대(TimeZone)** — 전부 기기 로컬 시간대 기준으로 처리하며, UTC 변환을 섞지 않습니다.
7. **alert 화면과 edit 화면 혼동** — 알림 본문 클릭은 반드시 `alert/{todoId}`로 연결해야 합니다. 실수로 `edit/{todoId}`로 연결하면 스누즈 UI가 없는 화면이 열려 5.6/5.7 요구사항을 놓치게 됩니다.
8. **재부팅 시 마감 없는 할 일의 기준 시점** — `BootReceiver`가 마감 없는 할 일을 재계산할 때 `now`(재부팅 시각)를 기준으로 쓰면, 원래 등록·수정 시점 기준 스케줄이 사라지고 재부팅 시점부터 새 시퀀스가 다시 시작되어 재부팅마다 알림이 무한히 반복될 수 있습니다. 반드시 `remindersAnchoredAt`(4.1 참고, `save()`에서만 갱신) 기준으로 계산한 뒤 미래 슬롯만 재예약해야 합니다. 스누즈(`snoozedUntil`)도 `plan()` 결과에 포함되지 않으므로 별도로 재예약해야 재부팅 전에 걸어둔 스누즈가 유실되지 않습니다.
9. **알람 취소와 알림 닫기는 별개** — `AlarmScheduler.cancel()`은 아직 안 울린 예약을 지우는 것이고, `NotificationManagerCompat.cancel()`은 이미 화면에 떠 있는 알림을 닫는 것입니다. `ActionReceiver`(알림 버튼)뿐 아니라 `TodoRepository`의 `setDone`/`delete`/`snooze`(앱 안에서 처리하는 경로)도 후자를 직접 호출해야, 앱에서 완료 처리해도 알림 트레이에 알림이 그대로 남는 문제를 막을 수 있습니다.

---

## 12. 참고 문서

- `prd.md` — 기능 명세 (무엇을 만드는가)
- `시나리오완성.md` — 기획 배경과 의사결정 이력 (왜 이렇게 정했는가). 단, 기술 스택 부분은 React Native 기준으로 작성되어 있으므로 **이 문서(tech.md)가 우선**합니다.
