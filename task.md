# 잊지마 — 개발 태스크 (task.md)

> `prd.md`(무엇을 만드는가)와 `tech.md`(어떻게 만드는가)를 바탕으로 만든 **개발 진행 문서**입니다.
> 각 Task는 새로운 대화 세션에서 AI가 이 문서만 읽고도 바로 코딩을 시작할 수 있도록 작성했습니다.
>
> **사용법**
> 1. 아래 마스터 체크리스트에서 다음에 할 Task 번호를 고릅니다.
> 2. AI에게 "task.md의 3.1을 구현해줘"처럼 번호로 지시합니다.
> 3. 완료 조건(DoD)을 통과하면 마스터 체크리스트의 체크박스를 채웁니다.
> 4. 실기기 검증 항목(V1~V9)은 세션 안에서 확인할 수 없으므로, 폰에 설치한 뒤 따로 확인하고 체크합니다.
>
> **참고 문서**: `prd.md` · `tech.md` · `mockup/index.html`(화면 15종 목업)

---

## 마스터 체크리스트

- [x] **Phase 1. 프로젝트 초기 설정**
  - [x] 1.1 Android Studio 프로젝트 생성 및 Gradle·의존성 설정
  - [x] 1.2 Manifest 권한·Receiver 등록, Application 클래스, 알림 채널 생성

- [x] **Phase 2. 데이터 계층**
  - [x] 2.1 Room 구성 (TodoEntity / TodoDao / Converters / AppDatabase)
  - [x] 2.2 DataStore 기반 SettingsStore 구현

- [x] **Phase 3. 리마인드 계산 로직 (최고 위험 구간)**
  - [x] 3.1 ReminderPlanner 구현 + 단위 테스트 작성
  - [x] 3.2 ReminderMessages (알림 문구 풀 + 랜덤 선택) 구현

- [x] **Phase 4. 알람·알림 인프라와 Repository**
  - [x] 4.1 AlarmScheduler 구현 (AlarmManager 예약·취소, alarmId 발급)
  - [x] 4.2 NotificationHelper + AlarmReceiver 구현 (알람 발동 → 알림 표시)
  - [x] 4.3 TodoRepository 구현 (DB + 알람을 함께 처리하는 단일 진입점)

- [x] **Phase 5. UI 기반과 권한 처리**
  - [x] 5.1 Material 3 테마·다크모드, MainActivity, NavHost 4개 라우트 골격
  - [x] 5.2 PermissionScreen 구현 (온보딩/설정 두 컨텍스트) + 권한 요청·상태 관찰

- [x] **Phase 6. 할 일 화면**
  - [x] 6.1 홈 화면 (HomeScreen + HomeViewModel)
  - [x] 6.2 추가·수정 화면 (EditScreen + EditViewModel + 날짜/시간 피커)

- [ ] **Phase 7. 알림 상호작용과 최종 검증**
  - [x] 7.1 ActionReceiver 구현 (알림의 완료 / 10분 스누즈 버튼)
  - [x] 7.2 AlertScreen 구현 (알림 본문 탭 딥링크 + 스누즈 5개 옵션)
  - [x] 7.3 BootReceiver 구현 + 전체 실기기 시나리오 검증

---

## 실기기 검증 체크리스트

> 세션 안에서는 확인이 불가능한 항목입니다. 폰에 설치한 뒤 직접 확인하고 체크하세요.
> 괄호 안은 관련 Task 번호입니다.

- [x] **V1** (4.2) 마감 시각을 지금부터 2분 뒤로 설정한 할 일을 저장 → 2분 뒤 알림이 실제로 뜨는가
- [x] **V2** (4.2) 위 상태에서 **앱을 완전히 종료**(최근 앱에서 스와이프 제거)한 뒤에도 알림이 뜨는가
- [x] **V3** (7.1) 알림의 **"완료"** 버튼을 앱이 꺼진 상태에서 눌렀을 때, 앱을 열어보면 완료 처리되어 있고 남은 알림이 오지 않는가
- [x] **V4** (7.1) 알림의 **"10분 스누즈"** 버튼을 누른 뒤, 홈 화면에 "다시 알림: {시각}"이 표시되고 10분 뒤 실제로 다시 울리는가
- [x] **V5** (7.2) 알림 **본문**을 탭했을 때 리마인드 확인 화면이 열리는가 — **앱이 꺼진 상태**와 **앱이 이미 떠 있는 상태** 양쪽 모두
- [x] **V6** (7.3) 알람을 예약해둔 상태에서 **폰을 실제로 재부팅** → 재부팅 후에도 알림이 예정된 시각에 오는가
- [x] **V7** (3.1/4.1) 폰 시계를 밤 11시 50분으로 바꾸고 마감 없는 할 일 저장 → 알림이 새벽에 울리지 않고 **오전 7시에 1개만** 오는가 (방해금지 + 병합)
- [x] **V8** (4.1) 폰 시계를 밤 10시 50분으로 바꾸고 마감을 밤 11시로 설정 → 마감 30분 뒤(23:30)에 **방해금지를 무시하고** 알림이 오는가
- [ ] **V9** (5.2/7.3) 배터리 최적화 예외를 **끈 상태**로 몇 시간 방치했을 때 알림이 지연되는지, 예외를 **켠 상태**와 비교

---

---

# Task 상세 명세

## Phase 1. 프로젝트 초기 설정

### 1.1 Android Studio 프로젝트 생성 및 Gradle·의존성 설정

**목표**
빈 Compose 프로젝트가 생성되고, `tech.md` 2.1의 모든 의존성이 추가된 상태에서 빌드가 성공합니다.

**대상 파일/경로**
- `settings.gradle.kts`
- `build.gradle.kts` (프로젝트 루트)
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`

**세부 구현 내용**
- Android Studio에서 **Empty Activity (Compose)** 템플릿으로 프로젝트 생성
- 패키지명(applicationId): `com.itjima.reminder`, 앱 이름: `잊지마`
- SDK 설정: `compileSdk = 36`, `minSdk = 36`, `targetSdk = 36` (`tech.md` 1.4 — 버전 분기 코드를 없애기 위한 의도적 선택)
- JDK 17 기준으로 `compileOptions` / `kotlinOptions` 설정
- **KSP 플러그인** 추가 (Room 컴파일러용, kapt 아님)
- Version Catalog(`libs.versions.toml`)에 아래 의존성 등록 후 `app/build.gradle.kts`에서 참조.
  버전은 고정하지 말고 Android Studio가 제안하는 **최신 안정 버전** 사용:
  ```
  androidx.core:core-ktx
  androidx.lifecycle:lifecycle-runtime-ktx
  androidx.lifecycle:lifecycle-viewmodel-compose
  androidx.lifecycle:lifecycle-runtime-compose      // collectAsStateWithLifecycle
  androidx.activity:activity-compose
  androidx.compose:compose-bom                       // BOM으로 Compose 버전 일괄 관리
  androidx.compose.material3:material3
  androidx.compose.material:material-icons-extended
  androidx.navigation:navigation-compose
  androidx.room:room-runtime
  androidx.room:room-ktx
  androidx.room:room-compiler                        // KSP
  androidx.datastore:datastore-preferences
  junit:junit                                        // 단위 테스트
  ```
- **Hilt는 추가하지 않습니다** (`tech.md` 1.3 — 화면 4개짜리 앱에 애노테이션 처리 단계를 늘리지 않음). DI는 Application 클래스에서 수동으로 처리합니다.
- **WorkManager도 추가하지 않습니다** (실행 시각을 OS가 조정해 "정확히 몇 시" 보장이 안 됨).

**완료 조건 (DoD)**
- `./gradlew assembleDebug` 빌드 성공
- 에뮬레이터 또는 실기기에서 기본 화면("Hello Android" 등)이 뜸
- `libs.versions.toml`에 위 의존성이 모두 등록되어 있고, `app/build.gradle.kts`가 그것을 참조함
- `minSdk`가 36으로 설정되어 있음

**의존성**: 없음 (시작 Task)

---

### 1.2 Manifest 권한·Receiver 등록, Application 클래스, 알림 채널 생성

**목표**
알림에 필요한 권한과 3개의 BroadcastReceiver가 Manifest에 등록되고, 앱 시작 시 알림 채널이 1회 생성됩니다. 이후 Task에서 채워 넣을 패키지 구조도 함께 만듭니다.

**대상 파일/경로**
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/itjima/reminder/ItjimaApplication.kt`
- `app/src/main/java/com/itjima/reminder/reminder/NotificationHelper.kt` (채널 생성 부분만 우선 작성)
- 빈 패키지 디렉터리: `data/`, `reminder/`, `ui/theme/`, `ui/home/`, `ui/edit/`, `ui/permission/`, `ui/alert/`

**세부 구현 내용**
- **권한 선언** (`tech.md` 8.1):
  ```xml
  <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
  <uses-permission android:name="android.permission.USE_EXACT_ALARM" />
  <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
  ```
  `SCHEDULE_EXACT_ALARM`은 쓰지 않습니다. `USE_EXACT_ALARM`은 설치 시 자동 부여되므로 런타임 요청 코드가 필요 없습니다 (`tech.md` 8.2).
- **Receiver 등록**:
  ```xml
  <receiver android:name=".reminder.AlarmReceiver"  android:exported="false" />
  <receiver android:name=".reminder.ActionReceiver" android:exported="false" />
  <receiver android:name=".reminder.BootReceiver"   android:exported="true">
      <intent-filter>
          <action android:name="android.intent.action.BOOT_COMPLETED" />
      </intent-filter>
  </receiver>
  ```
  `BootReceiver`만 `exported="true"`인 이유는, `BOOT_COMPLETED`가 **시스템 프로세스가 보내는 브로드캐스트**라 `false`면 전달되지 않기 때문입니다 (시스템만 보낼 수 있는 보호된 브로드캐스트라 노출해도 보안 위험은 없습니다). `AlarmReceiver`/`ActionReceiver`는 우리 앱이 만든 PendingIntent로만 호출되므로 `false`가 맞습니다 (`tech.md` 8.1).
- `<application android:name=".ItjimaApplication" ...>` 지정
- **`ItjimaApplication`** 작성:
  - `onCreate()`에서 `NotificationHelper.createChannel(this)` 호출
  - 이후 Task에서 쓸 **수동 DI 컨테이너** 자리를 마련해둡니다 (`lateinit var database`, `repository` 등을 나중에 채울 수 있도록 골격만)
- **알림 채널 생성** (`tech.md` 5.5):
  ```kotlin
  NotificationChannel(
      "todo-reminders", "할 일 리마인더", NotificationManager.IMPORTANCE_HIGH
  ).apply { enableVibration(true) }   // 소리는 기본값 사용
  ```
  채널 ID는 상수로 빼둡니다 (`const val CHANNEL_ID = "todo-reminders"`).

**완료 조건 (DoD)**
- 빌드 성공, 앱 실행 시 크래시 없음
- 폰 설정 → 앱 → 잊지마 → 알림에서 **"할 일 리마인더"** 채널이 보임
- `tech.md` 3장의 패키지 구조와 동일한 디렉터리가 만들어져 있음

> 참고: 알림 채널은 한 번 만들어지면 앱을 재설치하기 전까지 설정이 바뀌지 않습니다. 개발 중 중요도·소리를 바꾸려면 앱을 삭제 후 재설치해야 합니다.

**의존성**: 1.1

---

## Phase 2. 데이터 계층

### 2.1 Room 구성 (TodoEntity / TodoDao / Converters / AppDatabase)

**목표**
할 일 데이터를 저장·조회할 수 있고, `prd.md` 5.10의 정렬 규칙이 SQL 쿼리 수준에서 동작합니다.

**대상 파일/경로**
- `data/TodoEntity.kt`
- `data/TodoDao.kt`
- `data/Converters.kt`
- `data/AppDatabase.kt`
- `ItjimaApplication.kt` (DB 인스턴스 생성 추가)

**세부 구현 내용**
- **`TodoEntity`** (`tech.md` 4.1, `prd.md` 6장):
  ```kotlin
  @Entity(tableName = "todos")
  data class TodoEntity(
      @PrimaryKey(autoGenerate = true) val id: Long = 0,
      val title: String,
      val dueAt: Long?,                                // epoch millis, 없으면 null
      val isDone: Boolean = false,
      val scheduledAlarmIds: List<Int> = emptyList(),  // Converters로 직렬화
      val snoozedUntil: Long? = null,                  // epoch millis, 표시 전용
      val remindersAnchoredAt: Long,                   // epoch millis, save()가 리마인드 슬롯을 계산한 기준 시점
      val createdAt: Long,
      val updatedAt: Long,
  )
  ```
  `remindersAnchoredAt`은 **`save()`가 호출될 때만** 그 시점의 `now`로 갱신됩니다 (`setDone`/`delete`/`snooze`는 절대 건드리지 않음). 마감 없는 할 일의 30분/1시간/3시간 슬롯은 이 값을 기준으로 계산되므로, 최초 등록이든 나중에 수정했든 **"마지막으로 스케줄이 다시 계산된 시점"**을 정확히 담습니다. 재부팅 복구(7.3)에서 이 값을 사용합니다.
- **`Converters`**: `List<Int>` ↔ `String`(콤마 구분). 빈 리스트는 빈 문자열로 저장하고, 역변환 시 빈 문자열이면 `emptyList()`를 돌려주도록 처리합니다(`"".split(",")`가 `[""]`가 되는 함정 주의).
- **`TodoDao`**: 모든 조회는 `Flow<List<TodoEntity>>`를 반환해 데이터 변경 시 화면이 자동 갱신되게 합니다.
  - 미완료 목록 (`tech.md` 4.2):
    ```sql
    SELECT * FROM todos WHERE isDone = 0
    ORDER BY
      CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END,  -- 마감 있는 항목 먼저
      dueAt ASC,                                   -- 마감 임박순
      createdAt ASC                                -- 마감 없는 항목은 오래된 순
    ```
  - 완료 목록: `SELECT * FROM todos WHERE isDone = 1 ORDER BY updatedAt DESC`
  - `suspend fun getById(id: Long): TodoEntity?` — Receiver에서 단건 조회용 (Flow 아님)
  - `suspend fun getAllActive(): List<TodoEntity>` — BootReceiver에서 재예약용 (Flow 아님)
  - `insert`(반환값 `Long` = 새 id) / `update` / `delete`
- **`AppDatabase`**: `@Database(entities = [TodoEntity::class], version = 1)`, `@TypeConverters(Converters::class)`. MVP라 마이그레이션은 작성하지 않고 `fallbackToDestructiveMigration()`을 사용합니다(개발 중 스키마가 바뀌면 데이터가 지워지지만, 백업 기능이 범위 밖이라 수용).
- `ItjimaApplication`에서 DB 인스턴스를 싱글턴으로 생성해 보관합니다.

**완료 조건 (DoD)**
- 빌드 성공, KSP가 Room 코드를 정상 생성함
- 임시 코드나 Android Studio의 **App Inspection → Database Inspector**로 할 일 2~3건을 넣고 정렬 쿼리 결과를 확인:
  마감 있는 항목이 마감 임박순으로 먼저 오고, 마감 없는 항목이 등록 오래된 순으로 뒤에 옴
- `scheduledAlarmIds`에 `[1, 2, 3]`을 넣고 저장 → 다시 읽었을 때 `[1, 2, 3]`으로 복원됨
- `scheduledAlarmIds`가 빈 리스트일 때 저장 → 다시 읽었을 때 `[]`(크기 0)로 복원됨

**의존성**: 1.1

---

### 2.2 DataStore 기반 SettingsStore 구현

**목표**
온보딩 노출 여부와 알람 ID 카운터를 앱 재실행 후에도 유지되게 저장합니다.

**대상 파일/경로**
- `data/SettingsStore.kt`
- `ItjimaApplication.kt` (인스턴스 생성 추가)

**세부 구현 내용**
- DataStore Preferences 사용 (`tech.md` 4.3)
- 저장 항목 두 가지:
  - `hasSeenPermissionOnboarding: Boolean` — 권한 안내 화면(4.3)을 이미 봤는지. 최초 실행 1회만 자동 노출하기 위함
  - `alarmIdCounter: Int` — 알람 식별자 발급용 카운터
- 제공할 API:
  - `val hasSeenOnboarding: Flow<Boolean>`
  - `suspend fun setSeenOnboarding()`
  - `suspend fun nextAlarmId(): Int` — 카운터를 **원자적으로 +1** 하고 그 값을 반환. `edit { }` 블록 안에서 읽고 쓰는 방식으로 구현해 동시 호출 시 같은 값이 두 번 나오지 않게 합니다.
- 카운터 시작값은 1 (0은 쓰지 않습니다 — PendingIntent requestCode의 기본값과 헷갈리지 않기 위해)

**완료 조건 (DoD)**
- `nextAlarmId()`를 연속 5회 호출하면 서로 다른 5개의 값이 나옴
- 앱을 완전히 종료했다 다시 실행해도 카운터가 1로 초기화되지 않고 이어짐
- `setSeenOnboarding()` 호출 후 앱 재실행 시 `hasSeenOnboarding`이 `true`로 유지됨

**의존성**: 1.1

---

## Phase 3. 리마인드 계산 로직 (최고 위험 구간)

> 이 Phase는 안드로이드 API를 전혀 쓰지 않는 **순수 Kotlin**이라 UI·DB와 완전히 독립적입니다.
> `prd.md` 10장이 지목한 "구현 난이도가 가장 높은 부분"이므로 다른 것보다 먼저, 단위 테스트까지 끝냅니다.

### 3.1 ReminderPlanner 구현 + 단위 테스트 작성

**목표**
"언제 알림을 울릴지"를 계산하는 규칙이 전부 구현되고, `tech.md` 7.1의 테스트 케이스가 모두 통과합니다.

**대상 파일/경로**
- `reminder/ReminderSlot.kt`
- `reminder/ReminderPlanner.kt`
- `app/src/test/java/com/itjima/reminder/reminder/ReminderPlannerTest.kt`

**세부 구현 내용**
- **절대 지킬 것**: 이 파일들은 **안드로이드 API를 import하지 않습니다.** `java.time`만 사용합니다. 내부에서 `LocalDateTime.now()`를 호출하지 말고 **`now`를 인자로 받습니다.** (그래야 단위 테스트가 가능합니다.)
- 시간대는 전부 **기기 로컬 시간대** 기준으로 처리하고 UTC 변환을 섞지 않습니다 (`tech.md` 11장 #6).
- **인터페이스** (`tech.md` 6.1):
  ```kotlin
  enum class ReminderKind { PRE, CHECK }   // 알림 문구 풀 선택용 (prd 5.9)

  data class ReminderSlot(val triggerAt: LocalDateTime, val kind: ReminderKind)

  object ReminderPlanner {
      fun plan(now: LocalDateTime, dueAt: LocalDateTime?): List<ReminderSlot>
      fun nextMorningNine(from: LocalDateTime): LocalDateTime
      fun tomorrowMorningNine(from: LocalDateTime): LocalDateTime
      fun shiftOutOfQuietHours(at: LocalDateTime): LocalDateTime
      fun snoozeAt(now: LocalDateTime, option: SnoozeOption): LocalDateTime
  }

  enum class SnoozeOption { MIN_5, MIN_10, MIN_30, HOUR_1, TOMORROW_MORNING }
  ```
- **`plan()` — 마감 시각이 있는 경우** (`dueAt != null`). 방해금지 시간대를 **적용하지 않습니다**:

  | 슬롯 | 조건 | kind |
  |---|---|---|
  | `dueAt - 1시간` | 지금부터 1시간 이상 남았을 때만 | PRE |
  | `dueAt - 30분` | 지금부터 30분 이상 남았을 때만 | PRE |
  | `dueAt` | 항상 | CHECK |
  | `dueAt + 30분` | 항상 | CHECK |
  | `nextMorningNine(dueAt + 30분)` | 항상 | CHECK |

- **`plan()` — 마감 시각이 없는 경우** (`dueAt == null`). 30분/1시간/3시간에만 방해금지를 **적용합니다**:

  | 슬롯 | 처리 | kind |
  |---|---|---|
  | `now + 30분` | `shiftOutOfQuietHours()` 적용 | CHECK |
  | `now + 1시간` | `shiftOutOfQuietHours()` 적용 | CHECK |
  | `now + 3시간` | `shiftOutOfQuietHours()` 적용 | CHECK |
  | `nextMorningNine(now + 3시간)` | 그대로 (이미 9시라 무관) | CHECK |

- 마지막에 **같은 시각으로 겹치는 슬롯을 하나로 병합**합니다 — `slots.distinctBy { it.triggerAt }` (`prd.md` 5.3). 방해금지 시간대 때문에 여러 개가 07:00으로 몰리는 경우를 처리하기 위함입니다.
- **`shiftOutOfQuietHours()`** (`tech.md` 6.3): 방해금지 시간대는 **23:00 ~ 07:00** 고정.
  - 23:00 ~ 23:59 → **다음 날** 07:00
  - 00:00 ~ 06:59 → **같은 날** 07:00
  - 그 외 → 그대로 반환
- **`nextMorningNine()`** (`prd.md` 5.4): 현재 시점 **이후** 가장 먼저 오는 오전 9시. 09:00 정각에 호출되면 다음 날 09:00.
- **`tomorrowMorningNine()`** (`prd.md` 5.7): 위와 **다른 계산**. 현재 시각과 무관하게 **항상 다음 날 09:00**. (아침 7시 반에 호출해도 오늘 9시가 아니라 내일 9시)
- **`snoozeAt()`** (`tech.md` 6.4): 5분/10분/30분/1시간은 `now.plusMinutes(...)`, 내일 아침은 `tomorrowMorningNine(now)`. **모두 방해금지를 적용하지 않습니다** — 사용자가 그 순간 능동적으로 정한 시각이기 때문입니다.

**완료 조건 (DoD)**
`ReminderPlannerTest`에 아래 케이스를 모두 작성하고 통과시킵니다 (`tech.md` 7.1).

*마감 있는 경우*
- 마감까지 3시간 남음 → 슬롯 **5개** (1시간 전 / 30분 전 / 마감 / +30분 / 다음 9시)
- 마감까지 45분 남음 → "1시간 전" 슬롯 제외, **4개**
- 마감까지 10분 남음 → 사전 알림 2개 모두 제외, **3개**
- 마감이 23:00 → +30분(23:30)이 방해금지 시간대여도 **밀리지 않고 23:30 그대로** 예약

*마감 없는 경우*
- 14:00 저장 → 14:30 / 15:00 / 17:00 / 다음날 09:00
- 23:50 저장 → 30분·1시간·3시간이 전부 07:00으로 밀리고 **병합되어 1개**만 남음 (최종 슬롯은 07:00 + 다음날 09:00, 총 2개)
- 06:30 저장 → 07:00(30분 후) / 07:30 / 09:30 — 30분 후만 밀리고 나머지는 그대로

*"돌아오는 아침 9시"*
- 23:00 → 다음 날 09:00
- 01:00 → 같은 날 09:00
- 09:00 정각 → 다음 날 09:00 (경계값)

*스누즈*
- `tomorrowMorningNine`을 07:30에 호출 → 같은 날 09:00이 아니라 **다음 날** 09:00
- `snoozeAt(23:55, MIN_10)` → 다음 날 00:05 (방해금지 적용 안 됨)

*추가 검증*
- `ReminderPlanner.kt` / `ReminderSlot.kt`에 `android.*` import가 하나도 없음
- `./gradlew testDebugUnitTest` 전체 통과

**관련 실기기 검증**: V7

**의존성**: 1.1

---

### 3.2 ReminderMessages (알림 문구 풀 + 랜덤 선택) 구현

**목표**
알림에 쓸 문구를 `ReminderKind`에 따라 골라주는 함수가 동작합니다.

**대상 파일/경로**
- `reminder/ReminderMessages.kt`

**세부 구현 내용**
- `prd.md` 5.9의 두 문구 풀을 그대로 구현하고, `{제목}` 자리에 할 일 제목을 치환합니다.
- **① 사전 알림용** (`ReminderKind.PRE` — 마감 1시간 전 / 30분 전)
  - "{제목} 해야 할 시간이 다가와요"
  - "곧 {제목} 할 시간이에요"
  - "{제목}, 잊지 않으셨죠?"
- **② 정시/확인 알림용** (`ReminderKind.CHECK` — 마감 시각 / 마감 후 30분 / 돌아오는 9시 / 마감 없는 경우 전체)
  - "{제목} 했나요?"
  - "{제목}, 아직이죠?"
  - "{제목}, 지금 할 시간이에요!"
  - "잊지 않으셨죠? {제목}"
- API: `fun pick(kind: ReminderKind, title: String): String` — 해당 풀에서 무작위로 하나 골라 치환해 반환
- 이 함수도 안드로이드 API를 쓰지 않으므로 필요하면 테스트 가능합니다. 문자열 리소스(`strings.xml`) 대신 Kotlin 상수 배열로 둡니다 (문구 교체가 잦을 것이라 코드에 두는 편이 다루기 쉽습니다).

**완료 조건 (DoD)**
- `pick(PRE, "설거지")`가 사전 알림 풀 3개 중 하나를 반환하고, 결과에 "설거지"가 포함됨
- `pick(CHECK, "설거지")`가 확인 알림 풀 4개 중 하나를 반환함
- 같은 인자로 여러 번 호출했을 때 항상 같은 값만 나오지는 않음(랜덤이 실제로 동작)

**의존성**: 3.1 (`ReminderKind` 정의 필요)

---

## Phase 4. 알람·알림 인프라와 Repository

### 4.1 AlarmScheduler 구현 (AlarmManager 예약·취소, alarmId 발급)

**목표**
`ReminderSlot` 목록을 받아 실제 `AlarmManager` 알람으로 예약하고, 저장된 식별자로 다시 취소할 수 있습니다.

**대상 파일/경로**
- `reminder/AlarmScheduler.kt`
- `ItjimaApplication.kt` (인스턴스 생성 추가)

**세부 구현 내용**
- **예약 API** (`tech.md` 5.3):
  ```kotlin
  alarmManager.setExactAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent
  )
  ```
  `setExact`는 Doze 중 지연될 수 있으므로 쓰지 않습니다.
- **PendingIntent 생성** (`tech.md` 5.2):
  ```kotlin
  PendingIntent.getBroadcast(
      context, alarmId, intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
  )
  ```
  - `intent`는 `AlarmReceiver`를 명시적으로 지정하고, extra로 `todoId`(Long)와 `kind`(String)를 담습니다.
  - **알람의 고유성은 `alarmId`(requestCode)로만 구분됩니다** (`tech.md` 11장 #3). `filterEquals`는 extra를 보지 않으므로, 취소할 때는 같은 `alarmId` + 같은 컴포넌트/액션으로 Intent를 재구성하면 됩니다.
- **alarmId 발급**: `SettingsStore.nextAlarmId()`를 사용해 1씩 증가하는 값을 받습니다. `todoId * 10 + 순번` 같은 계산 방식은 **쓰지 않습니다** — 스누즈가 무제한이라 충돌 위험이 있습니다.
- 제공할 API:
  - `suspend fun schedule(todoId: Long, slots: List<ReminderSlot>): List<Int>` — 각 슬롯을 예약하고 발급된 alarmId 목록 반환
  - `suspend fun scheduleOne(todoId: Long, at: LocalDateTime, kind: ReminderKind): Int` — 스누즈용 단건 예약
  - `fun cancel(alarmIds: List<Int>)` — 각 id로 PendingIntent를 재생성해 `alarmManager.cancel(pi)` 후 `pi.cancel()` 호출
- `LocalDateTime` → epoch millis 변환은 여기서 수행합니다 (`ZoneId.systemDefault()` 기준). `ReminderPlanner`는 안드로이드를 모르므로 변환 책임은 이 클래스가 집니다.
- **이미 지난 시각의 슬롯은 예약하지 않고 건너뜁니다** (계산 결과가 과거일 수 있는 경계 상황 방어).

**완료 조건 (DoD)**
- 빌드 성공
- 1분 뒤 시각으로 `schedule()` 호출 → `adb shell dumpsys alarm | grep itjima`에 알람이 등록되어 있음
- 같은 alarmId로 `cancel()` 호출 → 위 dumpsys 목록에서 사라짐
- 반환된 alarmId 목록의 길이가 입력 슬롯 개수와 같음(과거 시각 제외분 반영)

**관련 실기기 검증**: V8

**의존성**: 2.2, 3.1

---

### 4.2 NotificationHelper + AlarmReceiver 구현 (알람 발동 → 알림 표시)

**목표**
예약한 시각이 되면 알림이 실제로 뜨고, 알림에 "완료"/"10분 스누즈" 버튼과 본문 탭 딥링크가 붙습니다.

**대상 파일/경로**
- `reminder/NotificationHelper.kt` (1.2에서 만든 채널 생성 부분에 이어서 작성)
- `reminder/AlarmReceiver.kt`

**세부 구현 내용**
- **`AlarmReceiver.onReceive()`** — `tech.md` 5.4의 패턴을 **반드시** 지킵니다:
  ```kotlin
  override fun onReceive(context: Context, intent: Intent) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
          try {
              // DB 조회 → 알림 표시
          } finally {
              pendingResult.finish()
          }
      }
  }
  ```
  `goAsync()` 없이 코루틴만 띄우면 프로세스가 먼저 종료되어 동작이 유실됩니다. 이 앱에서 가장 흔한 버그 유형입니다 (`tech.md` 11장 #1).
- **상태 재확인** (`tech.md` 11장 #4): 알림을 띄우기 **전에** `TodoDao.getById(todoId)`로 다시 조회해서
  - 할 일이 삭제됐거나 (`null`)
  - 이미 완료 상태(`isDone == true`)이면
  → **알림을 띄우지 않고 종료합니다.** 취소가 한 박자 늦는 경우에 대한 안전장치입니다.
- **`NotificationHelper.show()`** (`tech.md` 5.6):
  - 채널: `todo-reminders`
  - 제목: `ReminderMessages.pick(kind, todo.title)`
  - 알림 ID: **`todoId.toInt()`** — 한 할 일에 대해 알림이 하나만 보이게 하여, 새 알림이 이전 알림을 대체하도록 합니다. 이 ID 규칙은 4.3(완료/삭제/스누즈)과 7.1(알림 액션 버튼)에서 알림을 닫을 때도 동일하게 사용됩니다
  - 액션 버튼 2개: **"완료"**, **"10분 스누즈"** → 각각 `ActionReceiver`로 향하는 `PendingIntent` (`ACTION_DONE` / `ACTION_SNOOZE`, extra에 `todoId`). requestCode는 서로 겹치지 않게 구성합니다 (예: `todoId.toInt() * 2`, `* 2 + 1`)
  - 본문 탭: `MainActivity`로 향하는 `PendingIntent` + `todoId` extra → **`alert/{todoId}` 화면 딥링크** (`edit` 화면이 아닙니다 — `tech.md` 11장 #7)
  - `setAutoCancel(true)`, `setSmallIcon(...)`, `setCategory(NotificationCompat.CATEGORY_REMINDER)`
  - `NotificationManagerCompat.notify()` 사용합니다. 알림 권한이 없으면 예외가 나므로 `SecurityException`을 감싸 처리합니다.
- 목업 `mockup/index.html`의 **"잠금화면 알림"**, **"알림 트레이"** 화면과 문구·버튼 구성을 맞춥니다.

**완료 조건 (DoD)**
- 빌드 성공
- 1~2분 뒤로 알람을 예약한 뒤 앱을 켜둔 채로 대기 → 알림이 뜨고, 제목이 `prd.md` 5.9의 문구 중 하나임
- 알림에 "완료", "10분 스누즈" 버튼 두 개가 보임
- 완료 상태로 바꾼 할 일의 알람이 발동해도 **알림이 뜨지 않음** (상태 재확인 동작 확인)
- `AlarmReceiver.onReceive`에 `goAsync()`와 `pendingResult.finish()`가 모두 있음

**관련 실기기 검증**: V1, V2

**의존성**: 2.1, 3.2, 4.1

---

### 4.3 TodoRepository 구현 (DB + 알람을 함께 처리하는 단일 진입점)

**목표**
할 일의 저장·수정·완료·삭제·스누즈가 **DB 갱신과 알람 예약/취소를 항상 함께** 수행합니다.

**대상 파일/경로**
- `data/TodoRepository.kt`
- `ItjimaApplication.kt` (인스턴스 생성 추가)

**세부 구현 내용**
- **계층 규칙** (`tech.md` 3.1): 화면이나 ViewModel이 `AlarmScheduler`를 **직접 호출하지 않습니다.** 알람 예약/취소는 반드시 이 클래스를 거칩니다. 그래야 "DB는 저장됐는데 알람은 안 잡힘" 같은 불일치가 생기지 않습니다.
- **의존성 추가**: `TodoRepository`는 DB(`TodoDao`)와 `AlarmScheduler` 외에 **`Context`(또는 `NotificationManagerCompat`)**도 필요합니다. 완료/삭제/스누즈 시 **아직 예약되지 않은 미래 알람을 취소**하는 것과 별개로, **이미 화면에 떠 있는 알림을 닫는 것**은 다른 API(`NotificationManagerCompat.cancel()`)이기 때문입니다.
- 제공할 API와 각각의 동작 (`prd.md` 5.8):

  | 함수 | 동작 |
  |---|---|
  | `observeActive(): Flow<List<TodoEntity>>` | 미완료 목록 (정렬 쿼리) |
  | `observeDone(): Flow<List<TodoEntity>>` | 완료 목록 |
  | `suspend fun getById(id: Long): TodoEntity?` | 단건 조회 |
  | `suspend fun save(id: Long, title: String, dueAt: Long?)` | 신규 저장 또는 수정 |
  | `suspend fun setDone(id: Long, done: Boolean)` | 완료 처리 / 완료 취소 |
  | `suspend fun delete(id: Long)` | 삭제 |
  | `suspend fun snooze(id: Long, option: SnoozeOption)` | 스누즈 |

- **`save()`**:
  - 기존 항목이면 `scheduledAlarmIds`를 **전부 취소**한 뒤,
  - `ReminderPlanner.plan(now, dueAt)` 재계산 → `AlarmScheduler.schedule()` 재예약 → 새 id 목록 저장
  - `snoozedUntil`은 **null로 초기화**, **`remindersAnchoredAt = now`로 갱신**, `updatedAt` 갱신
  - > ⚠️ `remindersAnchoredAt`을 갱신하는 곳은 **오직 `save()`뿐**입니다. `setDone`/`delete`/`snooze`에서 실수로 이 값을 건드리면 7.3의 재부팅 복구 로직이 잘못된 기준 시점으로 슬롯을 재계산하게 됩니다.
- **`setDone(id, true)`**: `scheduledAlarmIds` **전부 취소** + 목록 비우기 + `snoozedUntil = null` + `NotificationManagerCompat.from(context).cancel(id.toInt())`로 표시 중인 알림 닫기
- **`setDone(id, false)`** (완료 취소/Reopen): **상태값만 변경합니다.** 과거 시점의 알림을 자동으로 재예약하지 **않습니다.** 다시 리마인드가 필요하면 사용자가 수정 화면에서 마감 시각을 재설정해야 합니다 (`prd.md` 5.8).
- **`delete()`**: `scheduledAlarmIds` **전부 취소** + `NotificationManagerCompat.from(context).cancel(id.toInt())`로 표시 중인 알림 닫기 후 DB에서 영구 삭제
- **`snooze()`** (`prd.md` 5.7):
  - `ReminderPlanner.snoozeAt(now, option)`으로 시각 계산 (방해금지 적용 안 함)
  - `AlarmScheduler.scheduleOne(...)`으로 **1건 추가 예약**
  - **기존에 예약된 후속 알림은 취소하지 않습니다.** 스누즈 알림만 별도로 추가되는 방식입니다.
  - 새로 발급된 alarmId를 `scheduledAlarmIds`에 **추가**합니다 (완료/수정/삭제 시 함께 취소되도록)
  - `snoozedUntil`에 계산된 시각(epoch millis) 저장
  - `NotificationManagerCompat.from(context).cancel(id.toInt())`로 **지금 응답 중인 알림**을 닫습니다 (예: AlertScreen에서 스누즈를 선택한 경우)
- > ⚠️ `tech.md` 11장 #2: **완료 / 수정 / 삭제 / 스누즈 네 경우 모두** `scheduledAlarmIds`를 정확히 갱신해야 합니다. 하나라도 빠지면 이미 처리한 할 일의 알림이 유령처럼 울립니다.
- > ⚠️ **알람 취소 ≠ 알림 닫기**: `AlarmScheduler.cancel()`은 아직 안 울린 **미래 예약**을 지우는 것이고, `NotificationManagerCompat.cancel()`은 **이미 화면에 떠 있는 알림**을 닫는 것입니다. 7.1(알림의 액션 버튼)에서는 이미 후자를 처리하지만, **홈 화면 체크박스·수정 화면 삭제·AlertScreen 완료 버튼처럼 앱 안에서 처리하는 경로**는 이 Repository가 직접 닫아주지 않으면 트레이에 알림이 그대로 남습니다.

**완료 조건 (DoD)**
- 빌드 성공
- 임시 테스트 코드 또는 Database Inspector로 다음을 확인:
  - 마감 없는 할 일 저장 → `scheduledAlarmIds`에 **4개**의 id가 들어감
  - 마감이 3시간 뒤인 할 일 저장 → `scheduledAlarmIds`에 **5개**의 id가 들어감
  - 그 할 일을 완료 처리 → `scheduledAlarmIds`가 **빈 배열**이 되고 `dumpsys alarm`에서도 사라짐
  - 마감 시각을 수정 후 저장 → 기존 id가 사라지고 **새 id 목록**으로 교체됨
  - 스누즈 → `scheduledAlarmIds` 길이가 **1 증가**하고 `snoozedUntil`이 채워짐
  - 완료 취소 → `isDone`만 false가 되고 `scheduledAlarmIds`는 여전히 빈 배열(재예약 안 함)
  - 할 일 저장 시 `remindersAnchoredAt`이 저장 시각으로 채워지고, 이후 완료 처리·스누즈를 해도 이 값은 **바뀌지 않음**
- 삭제 → DB에서 사라지고 `dumpsys alarm`에도 남아 있지 않음
- 알림이 한 번 울려서 트레이에 떠 있는 상태에서 **앱을 열어** 홈 화면 체크박스로 완료 처리 → 트레이의 알림이 **즉시 닫힘**
- 같은 상황에서 수정 화면의 삭제 버튼으로 삭제 → 트레이의 알림이 **즉시 닫힘**
- 같은 상황에서 AlertScreen의 스누즈 옵션 선택 → 원래 떠 있던 알림이 닫히고, 선택한 시각에 새 알림이 예약됨

**의존성**: 2.1, 2.2, 3.1, 4.1, 4.2

---

## Phase 5. UI 기반과 권한 처리

### 5.1 Material 3 테마·다크모드, MainActivity, NavHost 4개 라우트 골격

**목표**
4개 화면으로 이동할 수 있는 네비게이션 골격이 서고, 시스템 다크모드를 따라갑니다.

**대상 파일/경로**
- `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt`
- `MainActivity.kt`

**세부 구현 내용**
- **테마** (`tech.md` 9장, `prd.md` 8.1): `isSystemInDarkTheme()`으로 `lightColorScheme`/`darkColorScheme`를 분기합니다. **앱 안에 다크모드 토글은 만들지 않습니다** — 시스템 설정만 따릅니다.
  - 색상은 `mockup/index.html` 상단의 CSS 토큰(인디고 계열 primary `#4E5AA8` / 다크 `#B7C4FF`)을 Material 3 컬러 스킴으로 옮겨옵니다.
- **`MainActivity`**: 단일 Activity + `setContent { }` + `NavHost`
- **4개 라우트** (`tech.md` 9장):

  | 라우트 | 설명 |
  |---|---|
  | `home` | 할 일 목록 (시작 화면) |
  | `edit/{todoId}` | 추가(`todoId = 0`)와 수정 겸용 |
  | `permission?context={onboarding\|settings}` | 최초 실행 온보딩 / 재방문 설정, 같은 컴포저블 재사용 |
  | `alert/{todoId}` | 알림 본문 탭 시 진입하는 리마인드 확인 화면 |

- **최초 실행 분기**: `SettingsStore.hasSeenOnboarding`이 `false`면 시작 라우트를 `permission?context=onboarding`으로, `true`면 `home`으로 합니다.
- **딥링크 처리** (`tech.md` 9장, 11장 #7): `onCreate`와 `onNewIntent` **양쪽 모두**에서 `todoId` extra를 확인해 `alert/{todoId}`로 이동시킵니다. 앱이 꺼져 있을 때(`onCreate`)와 이미 떠 있을 때(`onNewIntent`) 들어오는 경로가 다르기 때문입니다.
  `MainActivity`의 `launchMode`는 `singleTop`으로 설정합니다.
  **목적지는 `edit/{todoId}`가 아니라 `alert/{todoId}`입니다.**
- 이 Task에서는 각 화면을 **빈 컴포저블 스텁**으로 두고, 이동만 되게 합니다.

**완료 조건 (DoD)**
- 빌드 성공, 4개 라우트로 이동 가능(임시 버튼 등으로 확인)
- 시스템 다크모드를 켜고 끌 때 앱 배경/글자색이 따라 바뀜
- `MainActivity`에 `onNewIntent` 오버라이드가 있고, `onCreate`와 동일한 extra 처리 로직을 탐

**의존성**: 2.2

---

### 5.2 PermissionScreen 구현 (온보딩/설정 두 컨텍스트) + 권한 요청·상태 관찰

**목표**
알림 권한을 요청하고 배터리 최적화 예외를 안내하는 화면이 완성되며, 최초 실행/재방문 두 맥락에서 재사용됩니다.

**대상 파일/경로**
- `ui/permission/PermissionScreen.kt`
- `ui/permission/PermissionViewModel.kt`
- `ui/permission/PermissionUtils.kt` (권한 상태 확인 헬퍼)

**세부 구현 내용**
- **하나의 컴포저블을 `context` 파라미터로 재사용합니다** (`tech.md` 9장, `prd.md` 4.3):

  | | `onboarding` (최초 실행) | `settings` (재방문) |
  |---|---|---|
  | 상단 제목 | "알림을 켜주세요" + 환영 문구 | "권한 · 배터리 설정" |
  | "나중에 하기" 버튼 | **있음** | **없음** |
  | 알림 권한 상태 문구 | "필수" | 이미 허용됐으면 "허용됨" |
  | 닫기 | 홈으로 이동 + `setSeenOnboarding()` 호출 | 뒤로 가기(홈 복귀) |

- **알림 권한 요청**: `POST_NOTIFICATIONS`를 `rememberLauncherForActivityResult(RequestPermission())`로 요청합니다. `USE_EXACT_ALARM`은 설치 시 자동 부여되므로 **요청 코드를 만들지 않습니다** (`tech.md` 8.2). `minSdk 36`이라 `Build.VERSION.SDK_INT` 분기도 필요 없습니다.
- **배터리 최적화 예외 안내** (`tech.md` 8.3): `Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)`로 시스템 설정을 엽니다. 권한이 아니라 **안내**이므로 하지 않아도 앱은 정상 동작합니다.
- **권한 상태 관찰**: `NotificationManagerCompat.from(context).areNotificationsEnabled()`로 확인하는 헬퍼를 만듭니다. 시스템 설정에서 껐다 켜고 돌아올 수 있으므로 `ON_RESUME` 시점에 다시 확인해 상태를 갱신합니다. (6.1의 홈 배너가 이 값을 사용합니다.)
- **거부해도 앱은 계속 쓸 수 있습니다** (`prd.md` 8.3). 홈으로 진행을 막지 않습니다.
- 목업 `mockup/index.html`의 **"알림 권한 안내 (최초 실행)"**, **"권한 · 배터리 설정 (재방문)"** 화면과 대조합니다.

**완료 조건 (DoD)**
- 앱을 처음 설치하고 실행 → 온보딩 컨텍스트로 자동 진입, "나중에 하기" 버튼이 보임
- "나중에 하기" 또는 "허용하기" 후 홈으로 이동하고, 앱을 재실행하면 **온보딩이 다시 뜨지 않음**
- 홈에서 설정 아이콘으로 진입 시 `settings` 컨텍스트로 열리고, "나중에 하기" 버튼이 **없음**
- 알림 권한을 시스템 설정에서 껐다가 앱으로 돌아오면 권한 상태 표시가 갱신됨
- 두 화면 모두 목업과 레이아웃이 일치함

**관련 실기기 검증**: V9

**의존성**: 5.1

---

## Phase 6. 할 일 화면

### 6.1 홈 화면 (HomeScreen + HomeViewModel)

**목표**
할 일 목록이 정렬 규칙대로 표시되고, 완료 처리·화면 이동이 모두 동작합니다.

**대상 파일/경로**
- `ui/home/HomeScreen.kt`
- `ui/home/HomeViewModel.kt`

**세부 구현 내용**
- **상태 관리** (`tech.md` 9장): ViewModel에서 `StateFlow`로 노출, Compose에서 `collectAsStateWithLifecycle()`로 구독. Repository는 ViewModel을 통해서만 접근합니다.
- **목록 구성** (`prd.md` 4.1, 5.10):
  - 미완료 항목: 마감 있는 것(마감 임박순) → 마감 없는 것(등록 오래된순). **정렬은 이미 DAO 쿼리가 처리하므로 Compose에서 다시 정렬하지 않습니다.**
  - 각 항목: 완료 체크박스, 제목, 마감 시각(있을 때만), 스누즈 칩
  - **마감이 임박했거나 지났더라도 색상으로 강조하지 않습니다.** "지금 급한 일" 강조는 MVP 제외 기능입니다 (`prd.md` 3.2).
- **스누즈 칩 표시** (`prd.md` 5.7): `snoozedUntil`이 **아직 지나지 않았을 때만** "다시 알림: {시각}" 표시. 시각이 지나면 별도 처리 없이 화면에서 자연히 사라집니다(저장값을 지우는 로직을 따로 만들지 않습니다).
  - 오늘 안이면 시각만: `다시 알림: 오후 3:10`
  - 오늘이 아니면 날짜 구분 포함: `다시 알림: 내일 오전 9:00`
- **완료 섹션**: 하단에 `완료됨 (N)` 헤더로 접힌 상태. 탭하면 펼쳐지고, 완료 항목은 취소선 처리. 펼침 상태는 화면 로컬 상태(`rememberSaveable`)로 관리합니다.
- **완료 체크박스**: `viewModel.setDone(id, checked)` 호출. 완료 취소도 같은 함수로 처리합니다.
- **빈 상태**: 미완료·완료 모두 없을 때 "아직 등록한 할 일이 없어요" + 안내 문구
- **알림 권한 배너** (`prd.md` 8.3): 권한이 꺼져 있으면 목록 상단에 상시 표시, 탭하면 `permission?context=settings`로 이동
- **상단 우측 설정 아이콘** → `permission?context=settings`
- **우측 하단 FAB** → `edit/0`
- **항목 탭** → `edit/{id}`
- 목업의 홈 화면 5종(**기본 / 빈 상태 / 알림 권한 배너 / 완료 섹션 펼침 / 스누즈 중**)과 대조합니다.

**완료 조건 (DoD)**
- 할 일 여러 개를 넣었을 때 정렬 순서가 목업 "기본" 화면과 동일함
- 전부 지웠을 때 빈 상태 문구가 보임
- 알림 권한을 끄면 배너가 뜨고, 켜면 사라짐
- 완료 체크 → 항목이 하단 완료 섹션으로 이동하고, 다시 체크 해제 → 미완료 목록으로 복귀
- `snoozedUntil`이 미래인 항목에만 스누즈 칩이 보이고, 오늘/오늘 아님 표기가 규칙대로 다름
- 설정 아이콘 · FAB · 항목 탭이 각각 올바른 화면으로 이동함
- 목업 5개 화면과 레이아웃이 일치함

**의존성**: 4.3, 5.2

---

### 6.2 추가·수정 화면 (EditScreen + EditViewModel + 날짜/시간 피커)

**목표**
할 일을 추가·수정·삭제할 수 있고, 마감 시각을 날짜+시간으로 지정하거나 비워둘 수 있습니다.

**대상 파일/경로**
- `ui/edit/EditScreen.kt`
- `ui/edit/EditViewModel.kt`

**세부 구현 내용**
- **추가/수정 겸용** (`prd.md` 4.2): 라우트 인자 `todoId`가 `0`이면 추가 모드, 그 외엔 수정 모드.
  - 추가 모드: 삭제 버튼 **없음**, 상단 제목 "할 일 추가"
  - 수정 모드: 삭제 버튼 **있음**, 상단 제목 "할 일 수정", 기존 값 미리 채움
- **제목 입력**: 필수, **공백만 입력 불가**, **최대 50자**, 글자수 카운터 표시. 키보드 완료(Done) 액션을 지정하되, 누르면 **키보드만 닫히고 자동 저장은 하지 않습니다.**
- **저장 버튼**: 제목이 비어있으면(공백만 입력된 경우 포함) **비활성화**됩니다.
- **마감 시각**: **선택 입력**. 비워두면 경과 기반 리마인드(`prd.md` 5.3)가 적용됩니다.
  - 없을 때: "마감 시각 추가" 아웃라인 버튼
  - 있을 때: 칩 형태로 표시 + X 버튼으로 제거 가능
  - 선택 플로우: **`DatePickerDialog` → `TimePickerDialog`** 순서 (Material 3 Compose 제공 컴포넌트 사용). 오늘이 아닌 며칠 뒤 날짜도 선택 가능해야 합니다.
- **유효성 검사** (`prd.md` 4.2): **현재 시각보다 과거인 마감 시각은 저장할 수 없습니다.**
  - 입력 필드를 에러 상태로 표시 + "지난 시각은 마감으로 정할 수 없어요"
  - 저장 시도 시 스낵바로 한 번 더 안내
- **저장** → `repository.save(...)` → 뒤로 이동. 알람 재계산·재예약은 Repository가 처리하므로 화면에서 `AlarmScheduler`를 직접 부르지 않습니다.
- **삭제** → **삭제 확인 다이얼로그**("이 할 일을 삭제할까요?")를 먼저 띄우고, 확인해야 `repository.delete(...)` → 뒤로 이동. 취소하면 아무 일도 일어나지 않습니다.
- **스누즈 UI는 이 화면에 두지 않습니다** (`prd.md` 4.2). "지금 울리고 있지 않은 알림을 미룬다"는 개념이 편집 화면에 상시 떠 있으면 어색하기 때문이며, 스누즈는 7.2의 리마인드 확인 화면에 있습니다.
- 목업의 **"할 일 추가" / "할 일 수정" / "마감 시각 선택 — 날짜" / "마감 시각 선택 — 시간" / "과거 시각 입력 에러"** 5개 화면과 대조합니다.

**완료 조건 (DoD)**
- FAB → 추가 화면, 제목만 입력하고 저장 → 홈 목록에 나타남
- 항목 탭 → 수정 화면에 기존 제목·마감 시각이 채워져 있음
- 마감 시각을 날짜+시간으로 지정 → 홈 목록에 해당 시각이 표시되고 정렬 위치가 바뀜
- 마감 시각을 X로 제거하고 저장 → 마감 없는 항목으로 바뀜
- 과거 시각 선택 후 저장 시도 → 저장되지 않고 에러 표시 + 스낵바
- 제목을 공백만 입력하고 저장 시도 → 저장되지 않음, **저장 버튼도 비활성화 상태**
- 51자 입력 시도 → 50자에서 더 입력되지 않음
- 제목 입력 중 키보드 완료(Done) 키 → 키보드만 닫히고 저장되지 않음
- 수정 화면에 스누즈 UI가 **없음**
- 삭제 버튼 → **확인 다이얼로그**가 뜸. 취소 → 아무 변화 없음. 삭제 확인 → 홈 목록에서 사라짐
- 목업 5개 화면과 레이아웃이 일치함

**의존성**: 4.3, 5.1

---

## Phase 7. 알림 상호작용과 최종 검증

### 7.1 ActionReceiver 구현 (알림의 완료 / 10분 스누즈 버튼)

**목표**
앱이 완전히 꺼져 있어도 알림의 버튼만으로 완료·스누즈가 처리됩니다.

**대상 파일/경로**
- `reminder/ActionReceiver.kt`

**세부 구현 내용**
- 4.2에서 알림에 붙인 두 개의 `PendingIntent`를 받아 처리합니다.
  - `ACTION_DONE` → `repository.setDone(todoId, true)` → 남은 알람 전부 취소
  - `ACTION_SNOOZE` → `repository.snooze(todoId, SnoozeOption.MIN_10)` → 10분 뒤 알람 1건 추가
  - 둘 다 처리 후 `NotificationManagerCompat.cancel(todoId.toInt())`로 표시된 알림을 닫습니다
- **알림 버튼의 스누즈는 10분 고정입니다** (`prd.md` 5.7). 다른 옵션은 7.2의 화면에서 제공합니다.
- **`goAsync()` 패턴 필수** (`tech.md` 5.4, 11장 #1). Receiver는 앱 프로세스가 없는 상태에서도 실행되므로, `ItjimaApplication`의 DI 컨테이너를 통해 Repository를 가져옵니다(`context.applicationContext as ItjimaApplication`).
  ```kotlin
  override fun onReceive(context: Context, intent: Intent) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
          try { /* ... */ } finally { pendingResult.finish() }
      }
  }
  ```
- 여기서의 완료/스누즈도 반드시 **`TodoRepository`를 거칩니다.** `AlarmScheduler`를 직접 부르면 `scheduledAlarmIds` 갱신이 누락됩니다 (`tech.md` 11장 #2).

**완료 조건 (DoD)**
- 빌드 성공
- 앱이 떠 있는 상태에서 알림의 "완료"를 누름 → 홈 목록이 즉시 갱신되어 완료 섹션으로 이동, 알림이 닫힘
- 앱이 떠 있는 상태에서 "10분 스누즈"를 누름 → 홈 목록에 "다시 알림: {10분 뒤}" 칩이 표시되고 `scheduledAlarmIds` 길이가 1 증가
- `ActionReceiver.onReceive`에 `goAsync()`와 `finally { pendingResult.finish() }`가 모두 있음

**관련 실기기 검증**: V3, V4

**의존성**: 4.2, 4.3

---

### 7.2 AlertScreen 구현 (알림 본문 탭 딥링크 + 스누즈 5개 옵션)

**목표**
알림 본문을 탭하면 그 리마인드 하나에 집중하는 전용 화면이 열리고, 완료와 5가지 스누즈를 모두 선택할 수 있습니다.

**대상 파일/경로**
- `ui/alert/AlertScreen.kt`
- `ui/alert/AlertViewModel.kt`

**세부 구현 내용**
- **진입 경로는 오직 알림 본문 탭뿐입니다** (`prd.md` 4.4). 홈 목록에서 항목을 탭하면 `edit`으로 가고, 이 화면으로는 오지 않습니다.
- > ⚠️ `tech.md` 11장 #7: 알림 본문 클릭을 실수로 `edit/{todoId}`에 연결하면 스누즈 UI가 없는 화면이 열려 `prd.md` 5.6/5.7 요구사항을 통째로 놓치게 됩니다. 반드시 **`alert/{todoId}`**로 연결합니다.
- **화면 구성** (일반적인 기상 알람 앱이 알람을 눌렀을 때 보여주는 패턴):
  - 할 일 제목 + 확인 문구
  - 마감 시각 정보(있으면) 또는 "마감 시각 없음"
  - **"완료했어요"** 큰 버튼 → `repository.setDone(id, true)` → 홈으로 이동
  - **스누즈 5개 옵션**: 5분 / 10분 / 30분 / 1시간 / 내일 아침 → `repository.snooze(id, option)` → 홈으로 이동
- 여기서의 완료/스누즈는 `ActionReceiver`가 아니라 **일반 화면처럼 `AlertViewModel → TodoRepository`를 거쳐** 처리합니다 (`tech.md` 9장).
- **이 화면에서 제목·마감 시각을 편집할 수 없습니다** (`prd.md` 4.4). 편집하려면 홈에서 해당 항목을 따로 찾아 들어가야 합니다 — "리마인드에 반응하는 것"과 "할 일을 편집하는 것"을 의도적으로 분리한 설계입니다. 수정 화면으로 가는 링크를 만들지 않습니다.
- 이미 완료됐거나 삭제된 할 일로 진입한 경우(알림이 늦게 눌린 경우) 홈으로 돌려보냅니다.
- 목업의 **"리마인드 확인 (알림을 눌렀을 때)"** 화면과 대조합니다.

**완료 조건 (DoD)**
- 알림 본문을 탭하면 `alert` 화면이 열림 (`edit` 화면이 아님)
- 스누즈 5개 옵션이 모두 보이고, "내일 아침"을 누르면 **다음 날 오전 9시**로 예약됨 (오늘 9시가 아님)
- "완료했어요"를 누르면 완료 처리되고 홈으로 이동, 남은 알람이 취소됨
- 편집 관련 UI(제목 입력, 마감 시각 변경, 삭제)가 **없음**
- 목업 화면과 레이아웃이 일치함

**관련 실기기 검증**: V5

**의존성**: 4.2, 4.3, 5.1

---

### 7.3 BootReceiver 구현 + 전체 실기기 시나리오 검증

**목표**
기기를 재부팅해도 예약된 알림이 유지되고, 앱 전체가 실사용 시나리오대로 동작합니다.

**대상 파일/경로**
- `reminder/BootReceiver.kt`

**세부 구현 내용**
- **재부팅 시 알람이 전부 초기화됩니다** (`prd.md` 8.2). `BOOT_COMPLETED`를 받아 전체 재예약해야 합니다.
- **`BootReceiver.onReceive()`**:
  - `intent.action == Intent.ACTION_BOOT_COMPLETED`인지 확인
  - `goAsync()` 패턴 사용 (`tech.md` 5.4) — 재예약은 DB 조회가 필요해 시간이 걸리므로 특히 중요합니다
  - `TodoDao.getAllActive()`로 **미완료 할 일 전체**를 조회
  - 각 할 일에 대해 **`dueAt` 유무에 따라 다르게** `ReminderPlanner.plan()`을 다시 계산해 재예약합니다:
    - **마감 있는 경우**: `plan(now, dueAt)`로 계산합니다. 슬롯이 전부 `dueAt` 기준 절대 시각이라 `now`는 사전 알림(1시간 전/30분 전) 포함 여부를 판단하는 데만 쓰이고, 실제 트리거 시각은 바뀌지 않습니다.
    - **마감 없는 경우**: **`plan(now, dueAt)`을 그대로 쓰면 안 됩니다.** 슬롯 자체가 `now + 30분/1시간/3시간`이라, 재부팅 시각을 `now`로 넣으면 원래 등록·수정 시점 기준 스케줄이 사라지고 재부팅 시점부터 새 시퀀스가 다시 시작되어 재부팅마다 알림이 무한히 반복될 수 있습니다. 반드시 **`plan(todo.remindersAnchoredAt, null)`**로 계산한 뒤, 그 결과 중 **현재 시각(`now`)보다 미래인 슬롯만 필터링**해서 재예약합니다.
  - **기존 alarmId는 취소하지 않습니다** — OS에서 이미 사라졌기 때문입니다. 새 id를 발급받아 `scheduledAlarmIds`를 **새 목록으로 교체**합니다 (`tech.md` 5.2). `remindersAnchoredAt`은 **건드리지 않습니다** — save()가 아니므로 그대로 유지합니다.
  - 이미 지난 시각의 슬롯은 건너뜁니다(재부팅이 늦어 일부 알림 시각이 지났을 수 있습니다)
  - **스누즈 복구**: 각 할 일의 `snoozedUntil`이 `null`이 아니고 **현재 시각보다 미래**(`snoozedUntil > now`)이면, `AlarmScheduler.scheduleOne(...)`으로 그 시각에 스누즈 알람을 **추가로** 재예약하고 발급된 id를 `scheduledAlarmIds`에 포함시킵니다. 재부팅 시 `plan()` 기반 슬롯만 재예약하면 재부팅 전에 걸어둔 스누즈가 조용히 사라집니다.
- Manifest 등록 시 `android:exported="true"`여야 시스템 브로드캐스트를 받을 수 있습니다 (1.2 참고).

**완료 조건 (DoD)**
- 빌드 성공
- `BootReceiver.onReceive`에 `goAsync()`와 `finally { pendingResult.finish() }`가 있음
- `adb shell am broadcast -a android.intent.action.BOOT_COMPLETED -p com.itjima.reminder`로 강제 발송 시,
  Database Inspector에서 미완료 할 일들의 `scheduledAlarmIds`가 **새 값으로 교체**되어 있음
- 위 실행 후 `adb shell dumpsys alarm | grep itjima`에 알람이 다시 등록되어 있음
- 재부팅 전 스누즈를 걸어둔 할 일의 `snoozedUntil`이 유지되어 있고, 그 시각에 맞춰 알람이 재등록되어 있음
- 마감 없는 할 일을 등록하고 일부 슬롯(예: 30분 후)이 이미 지난 뒤에 재부팅 → `remindersAnchoredAt`(등록 시각) 기준으로 계산된 슬롯 중 **아직 안 지난 것만** 재예약되고, `remindersAnchoredAt` 값 자체는 재부팅 전후로 **바뀌지 않음**

**실기기 최종 검증 (V1~V9 전체)**
이 Task가 끝나면 실기기에 설치해 문서 상단의 **실기기 검증 체크리스트 V1~V9를 모두 확인합니다.**
특히 아래 두 가지는 단위 테스트로 절대 검증할 수 없으므로 반드시 실기기에서 확인합니다:
- **V6 재부팅 후 재예약** — 폰을 실제로 껐다 켜서 확인 (`tech.md` 11장 #5)
- **V7 방해금지 + 병합** — 폰 시계를 밤 11시 50분으로 바꿔서 확인

**관련 실기기 검증**: V6, 그리고 V1~V9 전체

**의존성**: 4.3, 6.1, 6.2, 7.1, 7.2

---

## 부록: tech.md 11장 "조심할 부분" ↔ Task 매핑

문서가 두 벌로 갈라지지 않도록, `tech.md` 11장의 위험 지점이 어느 Task에 반영되어 있는지 정리합니다.

| # | 위험 지점 | 반영된 Task |
|---|---|---|
| 1 | `goAsync()` 누락 | 4.2, 7.1, 7.3 |
| 2 | 알람 취소 누락 (완료/수정/삭제/스누즈) | 4.3 |
| 3 | PendingIntent 플래그·requestCode 규칙 | 4.1 |
| 4 | 알람 발동 시점의 상태 재확인 | 4.2 |
| 5 | 재부팅 후 재예약 | 7.3 (V6) |
| 6 | 시간대(TimeZone) 일관성 | 3.1, 4.1 |
| 7 | alert 화면과 edit 화면 혼동 | 5.1, 7.2 |
