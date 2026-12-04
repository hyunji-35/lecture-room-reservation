# 문제 해결 사례

## CASE 1. 학생이 예약해도 조교에게 알림이 가지 않는 문제

### 문제 상황

- 학생이 예약을 신청·수정·취소해도 조교 화면에 알림과 빨간 점이 표시되지 않음

### 원인 분석

- 학생 예약을 조교 전원에게 알리려면 조교 한 명 한 명에게 알림 문서를 만들어야 했음
- 그러나 학생 계정은 Firestore 보안 규칙상 조교 명부(`assistants`) 전체를 읽을 권한이 없어, 누구에게 보내야 할지 알 수 없었음

### 해결 방법

- 수신자(`studentId`)에 `ALL_ASSISTANTS` 상수를 넣은 방송 알림 문서 하나만 생성하도록 재설계
- 조교 계정은 `studentId`가 "내 번호" 또는 "방송 상수"인 알림을 함께 구독 (`whereIn` 쿼리)

```java
// NotificationRepository.listenForStudent
if (UserSession.getInstance().isAssistant()) {
    query = notificationsRef.whereIn("studentId",
            Arrays.asList(studentId, AppNotification.BROADCAST_ASSISTANTS_ID));
} else {
    query = notificationsRef.whereEqualTo("studentId", studentId);
}
```

### 개선 결과

- 조교 명부를 열람하지 않고도 조교 전원에게 알림 전달
- 보안 규칙을 완화하지 않고 데이터 구조를 바꿔 문제 해결

### 남은 과제

- 방송 알림은 문서가 하나라서 읽음 표시(`read`)도 조교 전원이 공유함. 조교별 읽음 상태가 필요하면 `readBy` 배열이나 조교별 하위 문서로 분리하는 방식 검토

---

## CASE 2. 동시에 같은 시간대를 신청하면 중복 예약이 생길 수 있는 문제 (한계 분석)

### 문제 상황

- 두 학생이 같은 강의실·같은 시간대를 거의 동시에 신청하면, 둘 다 겹침 검사를 통과해 중복 예약이 생길 수 있음
- 강의실 공유 참여 인원(`currentCount`)도 같은 이유로 동시에 참여하면 숫자가 어긋날 수 있음

### 원인 분석

- 겹침 검사를 앱이 가지고 있는 예약 목록(실시간 리스너로 받은 로컬 데이터)으로 수행하고, 검사와 저장이 하나의 원자적 작업으로 묶여 있지 않음
- A가 검사한 뒤 저장하기 전에 B의 예약이 들어오면, A의 로컬 데이터에는 아직 B가 없어서 충돌을 감지하지 못함
- 코드 확인 결과, 겹침 검사(`hasTimeConflict`)는 앱의 로컬 예약 목록만 확인하고, 저장은 트랜잭션 없이 `set()`으로 실행됨

```java
// ReservationRepository.hasTimeConflict: 로컬 목록(reservations)만 확인
for (ReservationDetail r : reservations) { ... }

// ReservationRepository.addReservation: 트랜잭션 없이 저장
reservationsRef.document(detail.getId()).set(detail.toMap());
```

### 개선 방안

- Firestore 트랜잭션으로 "같은 강의실·날짜의 예약 조회 → 겹침 검사 → 저장"을 하나로 묶어, 동시에 들어온 요청 중 하나만 성공하게 처리
- 또는 `강의실_날짜_시간칸` 같은 결정적 id로 시간 칸 문서를 만들어, 이미 있는 문서는 생성이 실패하도록 해 DB 차원에서 중복을 차단
- 공유 참여 인원은 `FieldValue.increment()`와 최대 인원 검사를 트랜잭션으로 처리

### 기대 효과

- 앱 화면 상태와 관계없이 DB 기준으로 중복 예약 0건 보장

---

## CASE 3. 권한 검증이 앱 안에서 이루어지는 문제 (한계 분석)

### 문제 상황

- 로그인 시 명부 문서에서 비밀번호를 가져와 앱 안에서 비교하고, 예약 승인도 앱 코드가 `status` 값을 바꾸는 방식으로 동작
- Firebase Authentication은 비교가 끝난 뒤 로그인 세션을 만드는 용도로만 사용

### 원인 분석

- 별도 서버 없이 Firestore에 직접 읽고 쓰는 구조라, 검증 로직이 앱에 있음
- 이 구조에서는 앱을 거치지 않고 DB에 직접 요청하면 ① 로그인 전 명부 조회 ② 학생이 자기 예약의 `status`를 `APPROVED`로 변경하는 요청을 막을 장치가 앱 코드뿐임
- 비밀번호도 데모 목적상 평문으로 저장

### 개선 방안

- 로그인: 명부에서 비밀번호를 내려받지 않고, Firebase Authentication 계정만으로 인증. 명부는 로그인한 본인 문서만 읽을 수 있게 보안 규칙 적용
- 승인 권한: 보안 규칙에서 `status` 필드는 조교 계정만 바꿀 수 있게 제한하거나, 승인 처리를 Cloud Functions(서버)로 옮겨 서버에서 권한 확인 후 변경
- 역할 정보: 앱이 정한 역할 값 대신 Authentication의 Custom Claims로 역할을 부여해 보안 규칙과 서버에서 신뢰할 수 있게 구성

### 기대 효과

- 앱을 조작하거나 우회해도 권한 밖의 데이터 변경이 불가능한 구조
