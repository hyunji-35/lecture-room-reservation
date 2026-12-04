<div align="center">

# 강의실 예약 앱 (Lecture Room Reservation)

**빅데이터과 강의실 예약·승인·공유 Android 앱**

과사무실에 가지 않고도 강의실 예약·수정·취소, 실시간 강의실 상태 확인, 강의실 공유까지 할 수 있도록 만들었습니다.<br>
기획, Figma 디자인부터 Android 구현, Firestore 데이터 설계까지 1인으로 진행했습니다.

![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Cloud Firestore](https://img.shields.io/badge/Cloud_Firestore-FFCA28?logo=firebase&logoColor=black)
![Firebase Auth](https://img.shields.io/badge/Firebase_Auth-FFCA28?logo=firebase&logoColor=black)
![Figma](https://img.shields.io/badge/Figma-F24E1E?logo=figma&logoColor=white)

[노션 포트폴리오](https://app.notion.com/p/Lecture-Room-Reservation-151787685e5b825eb82581f50ef88887?source=copy_link) · [Figma 디자인](https://www.figma.com/design/SemJK6nPJpQKQjTZ51xoho/%EA%B0%95%EC%9D%98%EC%8B%A4-%EC%98%88%EC%95%BD-%EC%95%B1?node-id=197-3553&t=mon81cCiBcXvbO9v-1)

<br>

| 메인 화면 · 실시간 강의실 상태 | 조교 모드 · 승인 대기 예약 |
|:---:|:---:|
| <img src="assets/main-home.png" width="260" alt="메인 홈 화면"> | <img src="assets/assistant-mode.png" width="260" alt="조교 모드 화면"> |

</div>

---

## 프로젝트 소개

강의실을 예약하려면 학과 사무실을 직접 방문해 조교님께 요청해야 했고, 시간을 바꿀 때도 같은 과정을 반복해야 했습니다. 강의실이 지금 비어 있는지, 이미 예약되어 있는지도 미리 알 수 없었습니다. 이 불편을 직접 겪으며 기획했습니다.

| 구분 | 내용 |
|---|---|
| 기간 | 2026.07 \~ 2026.09 (디자인 07.13 \~ 07.24 / 개발 08.01 \~ 09.01) |
| 유형 | 개인 프로젝트 (1인) |
| 담당 | 기획, UI/UX 디자인, Android 개발, Firestore 데이터 설계 |
| 대상 | 빅데이터과 학생 (확장 시 정보문화관에서 수업을 듣는 모든 학생) |

| 구분 | 기존 방식 | 강의실 예약 앱 |
|---|---|---|
| 예약 절차 | 과사 방문 → 조교 대면 → 수기 작성 | 앱에서 신청, 조교 승인 시 확정 |
| 시간 정정 | 다시 과사 방문 | 당일 예약은 앱에서 바로 수정·취소 |
| 예약 현황 | 직접 가야만 확인 가능 | 강의실·날짜별로 실시간 확인 |
| 사용 가능 여부 | 공지가 없어 파악 어려움 | 공지사항 + 강의실별 실시간 상태 |
| 시간표 확인 | 별도 문의 필요 | 강의실별 시간표 바로 조회 |

**개발 목표**

- 과사 방문 없이 강의실 예약·수정·취소를 앱 안에서 처리
- 시간표와 예약 데이터를 기반으로 강의실의 현재 상태를 실시간 표시
- 기존 오프라인 절차(조교 확인 후 확정)를 앱에서도 유지하는 승인 흐름 구현
- 여럿이 함께 쓸 사람을 모을 수 있는 강의실 공유 기능 제공

---

## 핵심 성과

| 항목 | 내용 |
|---|---|
| 오프라인 절차 앱 전환 | 과사 방문 → 앱 신청 + 조교 승인 + 결과 알림 |
| 조교 승인 기반 예약 상태 | 대기(`PENDING`) / 승인(`APPROVED`), 거절 시 사유 알림 후 삭제 |
| 실시간 동기화 | Firestore 리스너로 예약·알림·공유 데이터를 여러 화면에 즉시 반영 |
| 데이터 모델 | Firestore 컬렉션 6개로 학생·조교·예약·알림·공지·공유글 관리 |
| 규모 | Activity 13개, Java 약 5,800줄, 강의실 6개(PC21 / PC22 / PC23 / PC25 / PC26 / DX-BigData) |

디자인 단계에는 학생 화면만 있었고 "예약 신청 = 예약 완료"였습니다. 개발하면서 실제 학과 절차를 반영하기 위해 **조교 모드와 승인 상태(PENDING / APPROVED)를 새로 설계**했고, 이 상태 하나가 화면 몇 개가 아니라 데이터 모델 전체에 영향을 준다는 것을 확인했습니다.

---

## 내가 맡은 일

1인 프로젝트로 전 과정을 직접 수행했습니다.

| 단계 | 수행 내용 | 결과물 |
|---|---|---|
| 기획 · 디자인 | 사용자 니즈 도출, 사이트맵·플로우 설계, Figma 화면과 컴포넌트 구성 | 핵심 플로우 4개, Figma 프로토타입 |
| 데이터 설계 | 컬렉션·필드 설계, 역할별 읽기/쓰기 범위 정의, 예약-공유글 연결 구조 | 6개 컬렉션 데이터 모델 |
| Android 개발 | 화면 구현, Repository 패턴 적용, 임시 데이터 → Firestore 이전 | Activity 13개, Java 약 5,800줄 |
| 서비스 로직 | 역할 기반 로그인, 조교 승인 흐름, 강의실 상태 판별, 알림 구조 | 승인 워크플로우, 방송 알림 구조 |
| 테스트 · 개선 | 실제 기기 테스트, 문제 원인 추적, 동시성·권한 한계 분석 | 알림 구조 재설계, 개선 과제 2건 정의 |

---

## 시스템 구조

별도 서버 없이 하나의 Android 앱이 로그인한 역할(학생 / 조교)에 따라 화면을 나누고, Cloud Firestore를 통해 예약·알림 데이터를 실시간으로 주고받는 구조입니다.

```mermaid
flowchart LR
    ST["학생 화면<br/>예약 신청·수정·취소<br/>강의실 공유"] -->|"예약 쓰기 + 조교 방송 알림"| DB[("Cloud Firestore<br/>reservations · notifications<br/>sharePosts · notices")]
    TA["조교 화면<br/>승인·거절 · 공지 등록"] -->|"status 변경·삭제 + 학생 알림"| DB
    DB -->|"실시간 리스너"| R["Repository<br/>(로컬 캐시)"]
    R --> UI["각 화면 즉시 갱신"]
    DB -->|"새 알림 감지"| N["기기 시스템 알림"]
    AUTH["Firebase Authentication"] -.->|"로그인 세션(uid)"| ST
    AUTH -.-> TA
```

**설계 포인트**

- **화면 / 데이터 분리**: Repository 패턴으로 Activity·Adapter와 Firestore 접근 로직을 분리
- **단일 데이터 기준**: Firestore 실시간 리스너 결과를 Repository(싱글톤)가 들고 있고, 마이페이지·예약 현황·강의실 공유가 같은 데이터를 참조
- **역할 구분**: 학생·조교 명부를 별도 컬렉션으로 관리하고, 로그인 시 어느 명부에서 확인되었는지로 역할 결정
- **방송 알림**: 조교 전원 대상 알림은 수신자에 `ALL_ASSISTANTS` 상수를 넣은 문서 하나로 표현 (보안 규칙을 완화하지 않고 해결)
- **로그인 세션**: 명부 확인을 통과하면 학번 기반 계정으로 Firebase Authentication 세션을 만들어 로그인 상태(uid) 유지

자세한 내용은 [docs/architecture.md](docs/architecture.md)를 참고해 주세요.

---

## 데이터 모델

| Collection | 역할 | 쓰는 주체 | 읽는 주체 |
|---|---|---|---|
| `students` / `assistants` | 학생·조교 명부 (문서 id = 학번·조교번호) | 사전 등록 | 로그인 시 조회 |
| `reservations` | 강의실, 날짜, 시간, 인원, 사유, 공유 여부, 승인 상태, 예약자 | 학생(신청·수정·취소), 조교(승인·거절) | 학생·조교 |
| `notifications` | 승인/거절 결과, 예약 신청·수정·취소 알림 | 학생 행동 → 조교, 조교 처리 → 학생 | 수신자 본인 |
| `notices` | 공지사항 | 조교 | 전체 |
| `sharePosts` | 강의실 공유 게시글 | 예약자 | 전체 |

```mermaid
stateDiagram-v2
    state "삭제" as DELETED
    [*] --> PENDING: 학생 예약 신청
    [*] --> APPROVED: 조교가 직접 등록
    PENDING --> APPROVED: 조교 승인 (학생에게 결과 알림)
    PENDING --> DELETED: 조교 거절 (사유 알림 후 삭제, 연결된 공유글도 삭제)
    APPROVED --> DELETED: 학생 취소 (당일 예약만 가능)
```

- 예약 현황 화면에는 승인된 예약만, 마이페이지에는 대기 중 예약까지 보여 줍니다.
- 대기 중인 예약도 겹침 검사에 포함해, 승인 전에 같은 시간대로 신청이 몰리지 않게 했습니다.
- 공유를 선택한 예약은 `sharePostId`로 공유글과 연결되어, 예약이 거절·취소되면 공유글도 함께 삭제됩니다.

필드 단위 설명은 [docs/data-model.md](docs/data-model.md)에 있습니다.

---

## 주요 기능

| 기능 | 내용 |
|---|---|
| 실시간 강의실 상태 | 메인 화면에서 6개 강의실의 '수업 중 / 사용 중 / 비어있음' 표시. '시간표상 수업 → 승인된 예약 → 비어 있음' 순서로 판정하고, 교시 사이 쉬는 시간(15분 이내)은 수업 중으로 이어서 처리 |
| 강의실 시간표 · 예약 현황 | 강의실별 시간표를 좌우 스와이프로 조회, 강의실·날짜를 고르면 시간대별 승인된 예약 표시 |
| 예약 및 조교 승인 | 날짜·시간·인원·학번·사유·공유 여부 입력. 수업 시간이나 대기·승인 예약과 겹치면 신청 불가. 조교가 승인/거절(외부 강의 / 교수님 사용 / 시설 관리 / 기타) |
| 예약 수정 · 취소 | 당일 예약만 수정·취소 가능, 지난 예약은 읽기 전용 |
| 강의실 공유 | 공유 글 작성(제목·강의실·날짜·시간·목적·최대 인원·카테고리), 다른 학생이 인원 버튼으로 참여, 태그(자유 / 회의 / 소통 / 공부) |
| 알림 · 공지 | 새 알림을 기기 시스템 알림으로 표시(이미 띄운 알림은 중복 표시 안 함), 조교 모드에 처리하지 않은 요청을 빨간 점으로 표시, 조교가 등록한 공지를 학생 메인에 반영 |

<details>
<summary><b>앱 화면 더 보기</b></summary>
<br>

| 강의실 시간표 | 예약 확인 팝업 | 강의실 공유 글 작성 | 알림 목록 |
|:---:|:---:|:---:|:---:|
| <img src="assets/room-timetable.png" width="180" alt="강의실 시간표"> | <img src="assets/reserve-confirm.png" width="180" alt="예약 확인 팝업"> | <img src="assets/share-write.png" width="180" alt="강의실 공유 글 작성"> | <img src="assets/notifications.png" width="180" alt="알림 목록"> |

</details>

---

## 문제 해결

| 문제 | 원인 | 해결 / 개선 방안 | 결과 |
|---|---|---|---|
| 학생이 예약해도 조교에게 알림이 가지 않음 | 조교마다 알림 문서를 만들려면 조교 명부가 필요한데, 학생 계정은 보안 규칙상 `assistants` 전체를 읽을 수 없음 | 수신자에 `ALL_ASSISTANTS` 상수를 넣은 방송 알림 문서 하나만 생성, 조교는 `whereIn`으로 "내 번호 + 방송 상수"를 함께 구독 | 보안 규칙을 완화하지 않고 조교 전원에게 알림 전달 |
| (한계 분석) 동시에 같은 시간대를 신청하면 중복 예약 가능 | 겹침 검사(`hasTimeConflict`)가 앱의 로컬 예약 목록으로만 수행되고, 저장은 트랜잭션 없이 `set()`으로 실행 | Firestore 트랜잭션으로 "조회 → 겹침 검사 → 저장"을 묶거나, 결정적 id의 시간 칸 문서로 DB 차원에서 중복 차단 | 개선 방안 정의 (미적용) |
| (한계 분석) 권한 검증이 앱 안에서 이루어짐 | 서버 없이 Firestore에 직접 읽고 쓰는 구조라 비밀번호 비교·승인 권한 확인이 앱 코드에 있음 | Authentication만으로 인증, 보안 규칙으로 `status` 변경을 조교로 제한하거나 Cloud Functions로 이전, Custom Claims로 역할 부여 | 개선 방안 정의 (미적용) |

자세한 과정은 [docs/troubleshooting.md](docs/troubleshooting.md)를 참고해 주세요.

---

## 한계와 향후 계획

**한계**

- 겹침 검사와 저장이 하나의 원자적 작업이 아니어서, 거의 동시에 들어온 신청은 중복 예약이 될 수 있음 (공유 참여 인원 `currentCount`도 같은 이유)
- 비밀번호 비교와 승인 권한 확인이 앱 안에서 이루어지고, 명부 비밀번호는 데모 목적상 평문으로 저장
- 모든 예약을 한 번에 실시간으로 받아오는 구조라, 데이터가 늘면 비용과 개인정보 노출 범위가 커짐
- 거절된 예약을 삭제하므로 거절 이력과 사유를 나중에 조회할 수 없음
- 방송 알림은 문서가 하나라서 읽음 표시(`read`)를 조교 전원이 공유함

**향후 계획**

- 데이터 정합성: 트랜잭션 또는 시간 칸 문서로 중복 예약 차단, 거절 예약을 `REJECTED` 상태로 남겨 이력·통계에 활용
- 보안 강화: 비밀번호는 Firebase Authentication에만 맡기고 명부의 평문 비밀번호 제거, 보안 규칙과 Cloud Functions로 승인 권한을 서버 쪽에서 검증
- 조회 범위: 화면별로 필요한 범위(강의실·날짜, 본인 예약)만 쿼리하고 자주 쓰는 조건에 복합 인덱스 적용
- 알림: 조교별 읽음 상태가 필요하면 `readBy` 배열이나 조교별 하위 문서로 분리
- 확장: 학생 대상 수요조사 후 실제 배포, 강의실 목록과 시간표를 설정 데이터로 분리해 정보문화관 전체로 확장

---

## 기술 스택

| 구분 | 기술 |
|---|---|
| 언어 | Java |
| 개발 환경 | Android Studio, Figma |
| 데이터베이스 | Cloud Firestore (실시간 리스너) |
| 인증 | Firebase Authentication (로그인 세션 유지) |
| UI | RecyclerView, ViewPager2, Material Components |
| 최소 / 대상 SDK | minSdk 24 / targetSdk 34 |

---

## 저장소 구조

```text
lecture-room-reservation/
├─ README.md
├─ docs/                      # 구조·데이터 모델·문제 해결 문서
├─ assets/                    # README에 쓰는 앱 화면 이미지
├─ app/
│  ├─ google-services.json.example
│  └─ src/main/java/com/example/lectureroom_test/
│     ├─ *Activity.java       # 화면 (Activity 13개 + BaseActivity)
│     ├─ *Repository.java     # Firestore 접근 (예약·알림·공지·공유글·명부, 시간표)
│     ├─ *Adapter.java        # RecyclerView / ViewPager2 어댑터
│     ├─ RoomStatusHelper.java       # 강의실 상태 판정
│     ├─ NotificationPushWatcher.java # 새 알림 감지 → 시스템 알림
│     └─ UserSession.java     # 로그인한 사용자 정보
├─ gradle/ · build.gradle.kts · settings.gradle.kts
└─ gradlew · gradlew.bat
```

주요 파일

| 파일 | 역할 |
|---|---|
| `ReservationRepository.java` | 예약 실시간 동기화, 겹침 검사, 신청·수정·취소, 승인·거절, 공유글 연결 |
| `NotificationRepository.java` | 수신자별 알림 구독(조교는 방송 알림 포함), 알림 생성·읽음 처리 |
| `SharePostRepository.java` | 강의실 공유글 실시간 동기화, 참여 인원 반영 |
| `LoginActivity.java` | 명부 확인 → 역할 결정 → Firebase Authentication 세션 연결 |
| `AdminActivity.java` | 조교 모드: 승인 대기 예약 처리, 공지 등록 |
| `RoomStatusHelper.java` | 시간표·승인 예약 기준 강의실 상태 판정, 수업 시간 겹침 확인 |

---

## 실행 방법

> Firebase 설정 파일(`google-services.json`)과 실제 명부 데이터는 보안상 저장소에 포함하지 않았습니다. 직접 실행하려면 본인의 Firebase 프로젝트가 필요합니다.

1. **사전 준비**: Android Studio, Android 기기 또는 에뮬레이터 (Android 7.0 / API 24 이상)
2. **Firebase 설정**
   - Firebase 콘솔에서 프로젝트를 만들고 Android 앱을 등록 (패키지 이름 `com.example.lectureroom_test`)
   - 내려받은 `google-services.json`을 `app/` 폴더에 배치 (`app/google-services.json.example` 참고)
   - **Cloud Firestore** 데이터베이스 생성
   - **Authentication → 로그인 방법 → 이메일/비밀번호** 사용 설정
3. **명부 데이터 등록** (Firestore 콘솔에서 직접 추가, 예시 값 사용)
   - `students` 컬렉션: 문서 id = 학번(예: `0000000`), 필드 `name`, `password`
   - `assistants` 컬렉션: 문서 id = 조교번호, 필드 `name`, `password`
   - 비밀번호는 Firebase Authentication 규칙상 **6자 이상**이어야 로그인 세션이 만들어집니다.
4. **보안 규칙**: 저장소에는 포함하지 않았습니다. 테스트할 때는 콘솔의 테스트 모드를 쓰고, 테스트가 끝나면 반드시 규칙을 다시 잠가 주세요.
5. **실행**: Android Studio에서 프로젝트를 열고 Gradle 동기화 후 `app` 실행
   - 학생 번호로 로그인 → 학생 화면, 조교 번호로 로그인 → 조교 모드
   - Android 13 이상에서는 시스템 알림을 보려면 알림 권한을 허용해 주세요.

---

## 문서

| 문서 | 내용 |
|---|---|
| [architecture.md](docs/architecture.md) | 시스템 구조, Repository 구조, 로그인·승인·알림 흐름, 강의실 상태 판정 |
| [data-model.md](docs/data-model.md) | Firestore 컬렉션별 필드, 읽기/쓰기 주체, 예약 상태 흐름 |
| [troubleshooting.md](docs/troubleshooting.md) | 문제 해결 사례 1건과 한계 분석 2건 |

---

## 개발자와 라이선스

- 1인 개인 프로젝트 (기획·디자인·개발)
- 강의실 시간표 데이터는 2026학년도 2학기 기준입니다.
- 저장소의 코드와 문서는 포트폴리오 열람용입니다. 재사용이 필요하면 아래로 문의해 주세요.
- 문의: hjlee1604@naver.com
