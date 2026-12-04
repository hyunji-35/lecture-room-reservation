# 데이터 모델

화면이 아니라 데이터를 기준으로 서비스를 정의하고, 누가 어떤 데이터를 읽고 쓰는지 정리했습니다. 5개 영역(명부·예약·알림·공지·공유) 6개 컬렉션으로 구성됩니다.

## 컬렉션 요약

| Collection | 역할 | 쓰는 주체 | 읽는 주체 |
|---|---|---|---|
| `students` | 학생 명부 (문서 id = 학번) | 사전 등록 | 로그인 시 조회 |
| `assistants` | 조교 명부 (문서 id = 조교번호) | 사전 등록 | 로그인 시 조회 |
| `reservations` | 강의실 예약 | 학생(신청·수정·취소), 조교(승인·거절) | 학생·조교 |
| `notifications` | 승인/거절 결과, 예약 신청·수정·취소 알림 | 학생 행동 → 조교, 조교 처리 → 학생 | 수신자 본인 |
| `notices` | 공지사항 | 조교 | 전체 |
| `sharePosts` | 강의실 공유 게시글 | 예약자 | 전체 |

## 필드

### `students` / `assistants`

| 필드 | 타입 | 설명 |
|---|---|---|
| (문서 id) | string | 학번 또는 조교번호 |
| `name` | string | 이름 |
| `password` | string | 로그인 비밀번호 (데모 목적상 평문, [한계](troubleshooting.md#case-3-권한-검증이-앱-안에서-이루어지는-문제-한계-분석) 참고) |

### `reservations`

| 필드 | 타입 | 설명 |
|---|---|---|
| `room` | string | 강의실 (PC21 / PC22 / PC23 / PC25 / PC26 / DX-BigData) |
| `date` | string | 예약 날짜 (`yyyy-MM-dd`) |
| `startHour`, `startMinute` | number | 시작 시각 |
| `endHour`, `endMinute` | number | 종료 시각 |
| `headCount` | number | 인원 수 |
| `students` | array of map | 함께 사용하는 학생 목록 (`studentId`, `name`) |
| `reason` | string | 사용 사유 |
| `shared` | boolean | 강의실 공유 여부 |
| `sharePostId` | string / null | 연결된 공유글 id |
| `status` | string | `PENDING`(대기) / `APPROVED`(승인) |
| `ownerId` | string | 예약자 학번 |
| `rejectReason` | string | 거절 사유 필드 |
| `past` | boolean | 지난 예약 여부 |

### `notifications`

| 필드 | 타입 | 설명 |
|---|---|---|
| `studentId` | string | 수신자 학번 또는 조교 전원 대상 상수 `ALL_ASSISTANTS` |
| `message` | string | 알림 내용 |
| `timestamp` | number | 생성 시각 (ms) |
| `read` | boolean | 읽음 여부 |

### `notices`

| 필드 | 타입 | 설명 |
|---|---|---|
| `message` | string | 공지 내용 |
| `timestamp` | number | 등록 시각 (ms) |

### `sharePosts`

| 필드 | 타입 | 설명 |
|---|---|---|
| `author` | string | 작성자 표시 이름 |
| `room`, `date`, `time` | string | 공유할 강의실과 시간 |
| `title`, `purpose` | string | 제목, 사용 목적 |
| `tags` | array | 카테고리 태그 (자유 / 회의 / 소통 / 공부) |
| `currentCount`, `maxCount` | number | 현재 참여 인원, 최대 인원 |
| `createdAt` | number | 작성 시각 |

## 예약 상태 흐름

```mermaid
stateDiagram-v2
    state "삭제" as DELETED
    [*] --> PENDING: 학생 예약 신청
    [*] --> APPROVED: 조교가 직접 등록
    PENDING --> APPROVED: 조교 승인 (학생에게 결과 알림)
    PENDING --> DELETED: 조교 거절 (사유 알림 후 삭제, 연결된 공유글도 삭제)
    APPROVED --> DELETED: 학생 취소 (당일 예약만 가능)
```

## 설계 포인트

- **상태 기반 예약 모델**: 예약 하나에 `status`(PENDING / APPROVED)를 두고, 화면마다 보여 줄 범위를 상태로 구분했습니다. 예약 현황 화면은 승인된 예약만, 마이페이지는 대기 중 예약까지 보여 줍니다.
- **겹침 검사 범위**: 대기 중 예약도 겹침 검사에 포함해 승인 전에 같은 시간대로 신청이 몰리지 않게 했습니다.
- **예약과 공유글 연결**: 공유를 선택한 예약은 `sharePostId`로 공유글과 연결해, 예약이 거절·취소되거나 공유를 해제하면 연결된 공유글도 함께 삭제합니다.
- **알림 수신자 설계**: 알림 문서의 `studentId` 하나로 수신자를 구분하고, 조교 전원 대상은 `ALL_ASSISTANTS` 상수로 표현했습니다. ([troubleshooting.md](troubleshooting.md) CASE 1)
- **역할 구분**: 학생·조교 명부를 별도 컬렉션으로 분리하고, 로그인 시 어느 명부에서 확인되었는지로 역할을 결정합니다.

## 개선 방향

- 거절된 예약을 삭제하지 않고 `REJECTED` 상태로 남겨, 거절 이력과 사유를 조회·통계에 활용
- 모든 예약을 한 번에 실시간으로 받아오는 대신, 화면별로 필요한 범위(강의실·날짜, 본인 예약)만 쿼리하고 자주 쓰는 조건에 복합 인덱스 적용
- 방송 알림의 읽음 상태를 조교별로 관리해야 하면 `readBy` 배열이나 조교별 하위 문서로 분리
