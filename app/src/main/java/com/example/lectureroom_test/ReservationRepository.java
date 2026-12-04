package com.example.lectureroom_test;

import android.util.Log;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Firestore(reservations 컬렉션) 기반, 로컬 캐시를 함께 유지하는 저장소
public class ReservationRepository {

    private static final String TAG = "ReservationRepository";
    private static final String COLLECTION = "reservations";

    private static ReservationRepository instance;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference reservationsRef = db.collection(COLLECTION);
    private final List<ReservationDetail> reservations = new ArrayList<>();

    private boolean ready = false;
    private final List<OnReadyListener> readyListeners = new ArrayList<>();

    public interface OnReadyListener {
        void onReady();
    }

    private ReservationRepository() {
        listenForChanges();
    }

    public static synchronized ReservationRepository getInstance() {
        if (instance == null) {
            instance = new ReservationRepository();
        }
        return instance;
    }

    public boolean isReady() {
        return ready;
    }

    public void addOnReadyListener(OnReadyListener listener) {
        if (ready) {
            listener.onReady();
        } else {
            readyListeners.add(listener);
        }
    }

    private void listenForChanges() {
        reservationsRef.addSnapshotListener((QuerySnapshot snapshot, FirebaseFirestoreException error) -> {
            if (error != null) {
                Log.e(TAG, "예약 데이터 동기화 실패", error);
                return;
            }
            if (snapshot == null) return;

            if (snapshot.isEmpty() && !ready) {

                markReady();
                return;
            }

            Map<String, ReservationDetail> previousById = new HashMap<>();
            for (ReservationDetail r : reservations) {
                previousById.put(r.getId(), r);
            }

            reservations.clear();
            Set<String> currentIds = new HashSet<>();
            for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                ReservationDetail detail = ReservationDetail.fromSnapshot(doc);
                reservations.add(detail);
                currentIds.add(detail.getId());
            }

            for (Map.Entry<String, ReservationDetail> entry : previousById.entrySet()) {
                if (currentIds.contains(entry.getKey())) continue;
                String sharePostId = entry.getValue().getSharePostId();
                if (sharePostId != null) {
                    SharePostRepository.getInstance().removeById(sharePostId);
                }
            }

            markReady();
        });
    }

    private void markReady() {
        if (ready) return;
        ready = true;
        for (OnReadyListener l : readyListeners) {
            l.onReady();
        }
        readyListeners.clear();
    }

    public List<ReservationDetail> getAll() {
        return reservations;
    }

    public List<ReservationDetail> getMine() {
        String myStudentId = UserSession.getInstance().getStudentId();
        List<ReservationDetail> list = new ArrayList<>();
        if (myStudentId == null) return list;
        for (ReservationDetail r : reservations) {
            if (!ReservationDetail.STATUS_APPROVED.equals(r.getStatus())) continue;
            if (myStudentId.equals(r.getOwnerId())) {
                list.add(r);
            }
        }
        return list;
    }

    public List<ReservationDetail> getMinePending() {
        String myStudentId = UserSession.getInstance().getStudentId();
        List<ReservationDetail> list = new ArrayList<>();
        if (myStudentId == null) return list;
        for (ReservationDetail r : reservations) {
            if (r.isPast()) continue;
            if (!ReservationDetail.STATUS_PENDING.equals(r.getStatus())) continue;
            if (myStudentId.equals(r.getOwnerId())) {
                list.add(r);
            }
        }
        return list;
    }

    public boolean hasTimeConflict(String room, String date, int startHour, int startMinute,
                                   int endHour, int endMinute, String excludeId) {
        int newStart = startHour * 60 + startMinute;
        int newEnd = endHour * 60 + endMinute;

        for (ReservationDetail r : reservations) {
            if (r.isPast()) continue;
            if (excludeId != null && excludeId.equals(r.getId())) continue;
            if (!r.getRoom().equals(room) || !r.getDate().equals(date)) continue;

            int existStart = r.getStartHour() * 60 + r.getStartMinute();
            int existEnd = r.getEndHour() * 60 + r.getEndMinute();

            if (newStart < existEnd && existStart < newEnd) {
                return true;
            }
        }
        return false;
    }

    private static String displayRoomName(String room) {
        return "DX-BigData".equals(room) ? "DX" : room;
    }

    private void notifyAssistantsOfStudentAction(ReservationDetail detail, String actionLabel) {
        if (UserSession.getInstance().isAssistant()) return;

        String message = UserSession.getInstance().getName() + "(" + UserSession.getInstance().getStudentId() + ") 님이 "
                + displayRoomName(detail.getRoom()) + "실 예약을 " + actionLabel + "했습니다.";

        NotificationRepository.getInstance().addNotification(
                new AppNotification(AppNotification.BROADCAST_ASSISTANTS_ID, message, System.currentTimeMillis()));
    }

    public void updateStatus(String reservationId, String newStatus) {
        ReservationDetail target = getById(reservationId);
        if (target == null) return;

        target.setStatus(newStatus);
        reservationsRef.document(reservationId).update("status", newStatus)
                .addOnFailureListener(e -> Log.e(TAG, "예약 상태 변경 실패: " + reservationId, e));

        boolean approved = ReservationDetail.STATUS_APPROVED.equals(newStatus);
        String dottedDate = target.getDate() != null ? target.getDate().replace("-", ".") : "";
        String message = dottedDate + " " + displayRoomName(target.getRoom()) + "실 강의실 예약이 "
                + (approved ? "수락됐습니다." : "거절됐습니다.");

        if (target.getOwnerId() != null) {
            long now = System.currentTimeMillis();
            NotificationRepository.getInstance().addNotification(
                    new AppNotification(target.getOwnerId(), message, now));
        }
    }

    public void rejectReservation(String reservationId, String reasonCategory) {
        ReservationDetail target = getById(reservationId);
        if (target == null) return;

        if (target.getSharePostId() != null) {
            SharePostRepository.getInstance().removeById(target.getSharePostId());
        }

        String dottedDate = target.getDate() != null ? target.getDate().replace("-", ".") : "";

        boolean hasReason = reasonCategory != null && !reasonCategory.isEmpty() && !"기타".equals(reasonCategory);
        String reasonPrefix = hasReason ? reasonCategory + "로 인해 " : "";
        String message = dottedDate + " " + displayRoomName(target.getRoom()) + "실 강의실 예약이 " + reasonPrefix + "거절됐습니다.";

        if (target.getOwnerId() != null) {
            long now = System.currentTimeMillis();
            NotificationRepository.getInstance().addNotification(
                    new AppNotification(target.getOwnerId(), message, now));
        }

        reservations.removeIf(r -> r.getId().equals(reservationId));
        reservationsRef.document(reservationId).delete()
                .addOnFailureListener(e -> Log.e(TAG, "예약 거절(삭제) 처리 실패: " + reservationId, e));
    }

    public List<ReservationDetail> getPending() {
        List<ReservationDetail> list = new ArrayList<>();
        for (ReservationDetail r : reservations) {
            if (!r.isPast() && ReservationDetail.STATUS_PENDING.equals(r.getStatus())) {
                list.add(r);
            }
        }
        return list;
    }

    public List<ReservationDetail> getApprovedByDate(String date) {
        List<ReservationDetail> list = new ArrayList<>();
        if (date == null) return list;
        for (ReservationDetail r : reservations) {
            if (date.equals(r.getDate()) && ReservationDetail.STATUS_APPROVED.equals(r.getStatus())) {
                list.add(r);
            }
        }
        Collections.sort(list, (a, b) -> {
            int startA = a.getStartHour() * 60 + a.getStartMinute();
            int startB = b.getStartHour() * 60 + b.getStartMinute();
            return Integer.compare(startA, startB);
        });
        return list;
    }

    public ReservationDetail getById(String id) {
        if (id == null) return null;
        for (ReservationDetail r : reservations) {
            if (id.equals(r.getId())) return r;
        }
        return null;
    }

    public void linkSharePost(String reservationId, String sharePostId) {
        if (reservationId == null) return;
        reservationsRef.document(reservationId).update("sharePostId", sharePostId)
                .addOnFailureListener(e -> Log.e(TAG, "sharePostId 연결 실패: " + reservationId, e));
    }

    public ReservationDetail findPendingShareReservation() {
        String myStudentId = UserSession.getInstance().getStudentId();
        for (ReservationDetail r : reservations) {
            if (!r.isPast() && r.isShared() && r.getSharePostId() == null
                    && ReservationDetail.STATUS_APPROVED.equals(r.getStatus())
                    && myStudentId != null && myStudentId.equals(r.getOwnerId())) {
                return r;
            }
        }
        return null;
    }

    public ReservationDetail findPendingShareReservationForRoom(String room) {
        String myStudentId = UserSession.getInstance().getStudentId();
        ReservationDetail fallback = null;
        for (ReservationDetail r : reservations) {
            if (!r.isPast() && r.isShared() && r.getSharePostId() == null
                    && ReservationDetail.STATUS_APPROVED.equals(r.getStatus())
                    && myStudentId != null && myStudentId.equals(r.getOwnerId())) {
                if (fallback == null) fallback = r;
                if (room != null && room.equals(r.getRoom())) return r;
            }
        }
        return fallback;
    }

    public void clearSharePostId(String sharePostId) {
        if (sharePostId == null) return;
        for (ReservationDetail r : reservations) {
            if (sharePostId.equals(r.getSharePostId())) {
                r.setSharePostId(null);
                reservationsRef.document(r.getId()).update("sharePostId", (Object) null)
                        .addOnFailureListener(e -> Log.e(TAG, "sharePostId 초기화 실패: " + r.getId(), e));
                return;
            }
        }
    }

    public void addReservation(ReservationDetail detail) {

        if (UserSession.getInstance().isAssistant()) {
            detail.setStatus(ReservationDetail.STATUS_APPROVED);
        }

        syncSharePost(detail);
        reservations.add(0, detail);

        DocumentReference ref = reservationsRef.document(detail.getId());
        ref.set(detail.toMap())
                .addOnFailureListener(e -> Log.e(TAG, "예약 등록 실패: " + detail.getId(), e));

        notifyAssistantsOfStudentAction(detail, "신청");
    }

    public List<Reservation> toReservationList() {
        List<Reservation> list = new ArrayList<>();
        for (ReservationDetail r : reservations) {
            if (ReservationDetail.STATUS_REJECTED.equals(r.getStatus())) continue;
            list.add(r.toReservation());
        }
        return list;
    }

    public void updateReservation(ReservationDetail updated) {
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getId().equals(updated.getId())) {
                syncSharePost(updated);
                reservations.set(i, updated);

                reservationsRef.document(updated.getId()).set(updated.toMap())
                        .addOnFailureListener(e -> Log.e(TAG, "예약 수정 실패: " + updated.getId(), e));

                notifyAssistantsOfStudentAction(updated, "수정");
                return;
            }
        }
    }

    public void removeReservation(String id) {
        ReservationDetail target = getById(id);
        if (target != null && target.getSharePostId() != null) {
            SharePostRepository.getInstance().removeById(target.getSharePostId());
        }
        reservations.removeIf(r -> r.getId().equals(id));

        reservationsRef.document(id).delete()
                .addOnFailureListener(e -> Log.e(TAG, "예약 삭제 실패: " + id, e));

        if (target != null) {
            notifyAssistantsOfStudentAction(target, "취소");
        }
    }

    private void syncSharePost(ReservationDetail updated) {
        if (!updated.isShared()) {
            if (updated.getSharePostId() != null) {
                SharePostRepository.getInstance().removeById(updated.getSharePostId());
                updated.setSharePostId(null);
            }
            return;
        }

        if (updated.getSharePostId() == null) {
            return;
        }

        MainSharePost existing = SharePostRepository.getInstance().getById(updated.getSharePostId());
        if (existing == null) return;

        String dottedDate = updated.getDate().replace("-", ".");
        String time = updated.getTimeText().replace("~", " ~ ");

        MainSharePost refreshed = new MainSharePost(
                existing.getAuthor(), updated.getRoom(), dottedDate, time,
                existing.getPurpose(), existing.getTitle(), existing.getTags(),
                existing.getCurrentCount(), existing.getMaxCount());

        refreshed.setCreatedAt(existing.getCreatedAt());

        SharePostRepository.getInstance().replacePost(updated.getSharePostId(), refreshed);
    }
}