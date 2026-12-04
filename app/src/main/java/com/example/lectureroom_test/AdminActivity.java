package com.example.lectureroom_test;

import android.app.Dialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

// 조교 전용 화면 - 예약 승인/거절, 당일 수락 내역 확인, 공지 작성. 조교 계정만 진입 가능
public class AdminActivity extends BaseActivity {

    ImageView ivBack;
    RecyclerView rvPending;
    TextView tvPendingEmpty;
    EditText etNoticeMessage;
    TextView btnPostNotice;

    LinearLayout rowSelectDate;
    TextView tvSelectedDate;
    RecyclerView rvApprovedToday;
    TextView tvApprovedEmpty;

    AdminPendingAdapter adapter;
    List<ReservationDetail> pending = new ArrayList<>();

    AdminPendingAdapter approvedAdapter;
    List<ReservationDetail> approvedList = new ArrayList<>();

    private String selectedDate = TimeUtils.todayDateKst();

    private final List<AppNotification> incomingNotifications = new ArrayList<>();
    private ListenerRegistration notificationListenerRegistration;

    private static final String[] REJECT_REASONS = {"외부 강의", "교수님 사용", "시설 관리", "기타"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!UserSession.getInstance().isAssistant()) {
            ToastUtils.show(this, "조교 계정으로 로그인해야 볼 수 있는 화면입니다.");
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);
        setupBottomNav(NavTab.USER);

        ivBack = findViewById(R.id.ivBack);
        rvPending = findViewById(R.id.rvPending);
        tvPendingEmpty = findViewById(R.id.tvPendingEmpty);
        etNoticeMessage = findViewById(R.id.etNoticeMessage);
        btnPostNotice = findViewById(R.id.btnPostNotice);

        rowSelectDate = findViewById(R.id.rowSelectDate);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        rvApprovedToday = findViewById(R.id.rvApprovedToday);
        tvApprovedEmpty = findViewById(R.id.tvApprovedEmpty);

        ivBack.setOnClickListener(v -> finish());

        setupPendingList();
        setupApprovedList();

        rowSelectDate.setOnClickListener(v -> showDatePickerDialog());

        btnPostNotice.setOnClickListener(v -> {
            String message = etNoticeMessage.getText().toString().trim();
            if (message.isEmpty()) return;

            NoticeRepository.getInstance().addNotice(new Notice(message, System.currentTimeMillis()));
            etNoticeMessage.setText("");
            ToastUtils.show(this, "공지사항이 등록됐습니다.");

            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        refreshPendingList();
        refreshApprovedList();
        ReservationRepository.getInstance().addOnReadyListener(() -> {
            refreshPendingList();
            refreshApprovedList();
        });

        listenForIncomingNotifications();
    }

    private void listenForIncomingNotifications() {
        String assistantId = UserSession.getInstance().getStudentId();
        if (assistantId == null) return;
        notificationListenerRegistration = NotificationRepository.getInstance()
                .listenForStudent(assistantId, list -> {
                    incomingNotifications.clear();
                    incomingNotifications.addAll(list);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        refreshPendingList();
        refreshApprovedList();
    }

    @Override
    protected void onPause() {
        super.onPause();

        List<String> unreadIds = new ArrayList<>();
        for (AppNotification n : incomingNotifications) {
            if (!n.isRead()) unreadIds.add(n.getId());
        }
        NotificationRepository.getInstance().markAsRead(unreadIds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notificationListenerRegistration != null) {
            notificationListenerRegistration.remove();
        }
    }

    private void setupPendingList() {
        rvPending.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminPendingAdapter(pending, new AdminPendingAdapter.OnDecision() {
            @Override
            public void onApprove(ReservationDetail reservation) {
                ReservationRepository.getInstance().updateStatus(
                        reservation.getId(), ReservationDetail.STATUS_APPROVED);
                refreshPendingList();
                refreshApprovedList();
            }

            @Override
            public void onReject(ReservationDetail reservation) {
                showRejectReasonDialog(reservation);
            }
        });
        rvPending.setAdapter(adapter);
    }

    private void refreshPendingList() {
        pending.clear();
        pending.addAll(ReservationRepository.getInstance().getPending());
        adapter.notifyDataSetChanged();
        tvPendingEmpty.setVisibility(pending.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showRejectReasonDialog(ReservationDetail reservation) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_reject_reason, null);

        TextView[] chips = {
                dialogView.findViewById(R.id.chipReasonExternal),
                dialogView.findViewById(R.id.chipReasonProfessor),
                dialogView.findViewById(R.id.chipReasonFacility),
                dialogView.findViewById(R.id.chipReasonOther)
        };
        TextView btnConfirm = dialogView.findViewById(R.id.btnRejectConfirm);
        TextView btnCancel = dialogView.findViewById(R.id.btnRejectCancel);

        int[] selectedIndex = {-1};

        for (int i = 0; i < chips.length; i++) {
            int index = i;
            chips[i].setOnClickListener(v -> {
                selectedIndex[0] = index;
                for (int j = 0; j < chips.length; j++) {
                    chips[j].setBackgroundResource(
                            j == index ? R.drawable.bg_chip_outline_selected_reject : R.drawable.bg_chip_default);
                }
            });
        }

        Dialog dialog = DialogUtils.buildDimmedDialog(this, dialogView);

        btnConfirm.setOnClickListener(v -> {
            if (selectedIndex[0] == -1) {
                ToastUtils.show(this, "거절 사유를 선택해주세요.");
                return;
            }
            String reason = REJECT_REASONS[selectedIndex[0]];
            ReservationRepository.getInstance().rejectReservation(reservation.getId(), reason);
            dialog.dismiss();
            refreshPendingList();
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void setupApprovedList() {
        rvApprovedToday.setLayoutManager(new LinearLayoutManager(this));

        approvedAdapter = new AdminPendingAdapter(approvedList, null, false);
        rvApprovedToday.setAdapter(approvedAdapter);
        updateSelectedDateText();
    }

    private void refreshApprovedList() {
        approvedList.clear();
        approvedList.addAll(ReservationRepository.getInstance().getApprovedByDate(selectedDate));
        approvedAdapter.notifyDataSetChanged();
        tvApprovedEmpty.setVisibility(approvedList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateSelectedDateText() {
        tvSelectedDate.setText(selectedDate.replace("-", "."));
    }

    private void showDatePickerDialog() {
        String[] parts = selectedDate.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]) - 1;
        int day = Integer.parseInt(parts[2]);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, pickedYear, pickedMonth, pickedDay) -> {
                    selectedDate = String.format(java.util.Locale.getDefault(),
                            "%04d-%02d-%02d", pickedYear, pickedMonth + 1, pickedDay);
                    updateSelectedDateText();
                    refreshApprovedList();
                },
                year, month, day
        );

        dialog.show();
    }

}
