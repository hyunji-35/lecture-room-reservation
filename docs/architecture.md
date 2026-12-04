# 시스템 구조

별도 서버 없이 Android 앱이 Cloud Firestore에 직접 읽고 쓰는 구조입니다. 하나의 앱 안에서 로그인한 역할(학생 / 조교)에 따라 화면이 나뉘고, 예약·알림·공유글·공지는 Firestore 실시간 리스너로 모든 화면에 즉시 반영됩니다.

## 구성 요소

| 구성 요소 | 역할 | 사용 기술 |
|---|---|---|
| 학생 화면 | 강의실 상태·시간표 조회, 예약 신청·수정·취소, 강의실 공유, 알림·공지 확인 | Activity, RecyclerView, ViewPager2 |
| 조교 화면 (조교 모드) | 승인 대기 예약 승인·거절, 날짜별 승인 내역 확인, 공지 등록, 학생 요청 알림 확인 | `AdminActivity` |
| Repository 계층 | Firestore 접근과 로컬 캐시 관리, 화면 간 데이터 공유 | 싱글톤 Repository + `addSnapshotListener` |
| Cloud Firestore | 명부·예약·알림·공지·공유글 저장 및 실시간 전달 | 컬렉션 6개 |
| Firebase Authentication | 명부 확인을 통과한 사용자의 로그인 세션(uid) 유지 | 이메일/비밀번호 계정 |
| 시스템 알림 | 새 알림을 기기 알림으로 표시 | `NotificationPushWatcher`, `NotificationHelper` |

## 계층 구조

```mermaid
flowchart TB
    subgraph UI["화면 (Activity · Adapter)"]
        A1["MainActivity<br/>강의실 상태 · 공지 · 공유"]
        A2["ReserveActivity / StatusActivity<br/>예약 · 예약 현황"]
        A3["MyPage / Current / PastReservations<br/>내 예약"]
        A4["ShareActivity<br/>강의실 공유"]
        A5["AdminActivity<br/>조교 모드"]
    end
    subgraph REPO["Repository (싱글톤, 로컬 캐시)"]
        R1["ReservationRepository"]
        R2["NotificationRepository"]
        R3["SharePostRepository"]
        R4["NoticeRepository"]
        R5["Student / AssistantDirectoryRepository"]
        R6["TimetableRepository (앱 내 시간표 데이터)"]
    end
    UI --> REPO
    REPO <--> FS[("Cloud Firestore")]
    H["RoomStatusHelper"] --> R1
    H --> R6
    UI --> H
```

- 화면은 Firestore를 직접 다루지 않고 Repository를 통해서만 데이터를 읽고 씁니다.
- `ReservationRepository`, `SharePostRepository`, `NoticeRepository`는 생성될 때 컬렉션에 실시간 리스너를 붙이고 결과를 메모리 목록으로 들고 있습니다. 여러 화면이 같은 인스턴스를 참조하므로 마이페이지·예약 현황·강의실 공유가 항상 같은 데이터를 봅니다.
- 처음 데이터가 도착하기 전에 화면이 열리는 경우를 위해 `addOnReadyListener`로 준비 완료 시점을 알려 줍니다.
- 쓰기는 로컬 목록을 먼저 바꾸고 Firestore에 반영합니다. 실패하면 로그를 남기고, 리스너가 서버 상태로 목록을 다시 맞춥니다.
- 시간표는 Firestore가 아니라 앱 안의 데이터(`TimetableRepository`)로 관리합니다.

## 로그인 흐름

```mermaid
sequenceDiagram
    participant U as 사용자
    participant L as LoginActivity
    participant FS as Firestore (명부)
    participant AU as Firebase Auth

    U->>L: 학번(또는 조교번호) + 비밀번호 입력
    L->>FS: students/{학번} 조회
    alt 학생 명부에 없음
        L->>FS: assistants/{번호} 조회
    end
    L->>L: 명부 비밀번호와 비교, 역할 결정
    L->>AU: 계정 생성 시도 (학번@lectureroom.app, 조교는 ta- 접두사)
    alt 이미 계정이 있음
        L->>AU: 같은 계정으로 로그인
    end
    AU-->>L: uid
    L->>L: UserSession에 이름·학번·역할·uid 저장, 알림 감시 시작
```

- Firebase Authentication은 비교가 끝난 뒤 **로그인 세션을 만드는 용도**로 사용합니다. 비밀번호 비교 자체는 앱에서 이루어지며, 이 구조의 한계는 [troubleshooting.md](troubleshooting.md) CASE 3에 정리했습니다.
- 로그아웃하면 Auth 세션 종료, `UserSession` 초기화, 알림 감시 중지, 기억된 로그인 정보 삭제를 함께 처리합니다.

## 예약 · 승인 흐름

```mermaid
sequenceDiagram
    participant S as 학생 앱
    participant FS as Firestore
    participant T as 조교 앱

    S->>S: 수업 시간 겹침(RoomStatusHelper) · 예약 겹침(hasTimeConflict) 검사
    S->>FS: reservations 문서 저장 (status = PENDING)
    S->>FS: notifications 저장 (studentId = ALL_ASSISTANTS)
    FS-->>T: 리스너로 대기 예약 · 방송 알림 수신
    alt 승인
        T->>FS: status = APPROVED
        T->>FS: 학생에게 결과 알림
    else 거절 (사유 선택)
        T->>FS: 학생에게 사유 포함 알림
        T->>FS: 연결된 공유글 삭제, 예약 문서 삭제
    end
    FS-->>S: 리스너로 상태 변경 · 알림 수신 → 시스템 알림
```

- 대기 중인 예약도 겹침 검사에 포함해, 승인 전에 같은 시간대로 신청이 몰리지 않게 했습니다.
- 조교가 직접 등록한 예약은 바로 `APPROVED`로 저장합니다.
- 거절된 예약은 삭제해 해당 시간대를 다시 예약할 수 있게 합니다.

## 알림 구조

| 상황 | 수신자(`studentId`) | 생성 위치 |
|---|---|---|
| 학생이 예약 신청·수정·취소 | `ALL_ASSISTANTS` (방송) | `ReservationRepository.notifyAssistantsOfStudentAction` |
| 조교가 승인 | 예약자 학번 | `ReservationRepository.updateStatus` |
| 조교가 거절 | 예약자 학번 | `ReservationRepository.rejectReservation` |

- 학생은 `studentId == 내 학번`인 알림을, 조교는 `whereIn(studentId, [내 번호, ALL_ASSISTANTS])`로 방송 알림까지 함께 구독합니다.
- `NotificationPushWatcher`가 로그인 동안 알림 리스너를 유지하고, 읽지 않았고 아직 띄우지 않은 알림만 기기 시스템 알림으로 표시합니다. 이미 띄운 알림 id는 기록해 중복 표시를 막습니다.
- 조교 모드에서는 읽지 않은 학생 요청 알림이 있으면 빨간 점으로 표시하고, 알림을 확인하면 일괄로 읽음 처리합니다.

## 강의실 상태 판정

`RoomStatusHelper`가 아래 순서로 강의실 상태를 정합니다.

1. 시간표상 현재 수업이 있으면 **수업 중**
2. 승인된 예약이 현재 시각을 포함하면 **사용 중**
3. 둘 다 아니면 **비어 있음**

- 교시 사이 쉬는 시간이 15분 이내이면 다음 교시까지 수업 중으로 이어서 처리해, 상태가 잠깐씩 바뀌는 문제를 막았습니다.
- 같은 판정 로직(`isInClassAt`)으로 수업 시간과 겹치는 예약 신청을 차단합니다.
