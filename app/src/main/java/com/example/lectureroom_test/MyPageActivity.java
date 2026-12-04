package com.example.lectureroom_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.widget.NestedScrollView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyPageActivity extends BaseActivity {

    private static final int MAX_VISIBLE_ROWS = 4;

    private static final int ROW_HEIGHT_DP = 45;

    private TextView tvMyName, tvMyStudentId;
    private NestedScrollView reservationScrollView;
    private LinearLayout reservationRowContainer;
    private TextView tvNoReservations;

    private NestedScrollView pendingScrollView;
    private LinearLayout pendingRowContainer;
    private TextView tvNoPendingReservations;

    private View dotAdminModeNew;
    private ListenerRegistration adminNotificationListenerRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mypage);
        setupBottomNav(NavTab.USER);

        initViews();
        bindProfile();

        findViewById(R.id.tvLogout).setOnClickListener(v -> logout());

        View tvAdminMode = findViewById(R.id.tvAdminMode);
        dotAdminModeNew = findViewById(R.id.dotAdminModeNew);
        boolean isAssistant = UserSession.getInstance().isAssistant();
        tvAdminMode.setVisibility(isAssistant ? View.VISIBLE : View.GONE);
        findViewById(R.id.dividerAdminMode).setVisibility(isAssistant ? View.VISIBLE : View.GONE);
        tvAdminMode.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivity.class)));

        findViewById(R.id.pendingSection).setVisibility(isAssistant ? View.GONE : View.VISIBLE);

        if (isAssistant) {
            listenForUnreadAdminNotifications();
        }
    }

    private void listenForUnreadAdminNotifications() {
        String assistantId = UserSession.getInstance().getStudentId();
        if (assistantId == null) return;
        adminNotificationListenerRegistration = NotificationRepository.getInstance()
                .listenForStudent(assistantId, list -> {
                    boolean hasUnread = false;
                    for (AppNotification n : list) {
                        if (!n.isRead()) {
                            hasUnread = true;
                            break;
                        }
                    }
                    dotAdminModeNew.setVisibility(hasUnread ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adminNotificationListenerRegistration != null) {
            adminNotificationListenerRegistration.remove();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!UserSession.getInstance().isAssistant()) {
            refreshPendingReservationRows();
        }
        refreshReservationRows();
    }

    private void initViews() {
        tvMyName = findViewById(R.id.tvMyName);
        tvMyStudentId = findViewById(R.id.tvMyStudentId);
        reservationScrollView = findViewById(R.id.reservationScrollView);
        reservationRowContainer = findViewById(R.id.reservationRowContainer);
        tvNoReservations = findViewById(R.id.tvNoReservations);

        pendingScrollView = findViewById(R.id.pendingScrollView);
        pendingRowContainer = findViewById(R.id.pendingRowContainer);
        tvNoPendingReservations = findViewById(R.id.tvNoPendingReservations);
    }

    private void refreshPendingReservationRows() {
        pendingRowContainer.removeAllViews();

        List<ReservationDetail> pending = ReservationRepository.getInstance().getMinePending();

        if (pending.isEmpty()) {
            tvNoPendingReservations.setVisibility(View.VISIBLE);
            applyListHeight(pendingScrollView, 0);
            return;
        }
        tvNoPendingReservations.setVisibility(View.GONE);
        applyListHeight(pendingScrollView, pending.size());

        LayoutInflater inflater = LayoutInflater.from(this);
        for (ReservationDetail detail : pending) {
            View row = inflater.inflate(R.layout.item_mypage_reservation_row, pendingRowContainer, false);

            TextView tvRoom = row.findViewById(R.id.tvRoom);
            TextView tvDateTime = row.findViewById(R.id.tvDateTime);
            ImageView ivArrow = row.findViewById(R.id.ivArrow);

            String displayRoom = "DX-BigData".equals(detail.getRoom()) ? "DX" : detail.getRoom();
            tvRoom.setText(displayRoom);
            tvDateTime.setText(detail.getDate() + " " + detail.getTimeText());

            ivArrow.setColorFilter(getColor(R.color.brand_blue));
            tvRoom.setBackgroundResource(R.drawable.bg_room_border);
            tvRoom.setTextColor(getColor(R.color.black));
            tvDateTime.setTextColor(getColor(R.color.black));

            row.setOnClickListener(v -> openReservationDetail(detail.getId()));

            pendingRowContainer.addView(row);
        }
    }

    private void bindProfile() {

        tvMyName.setText(UserSession.getInstance().getName());
        tvMyStudentId.setText(UserSession.getInstance().getStudentId());
    }

    private void refreshReservationRows() {
        reservationRowContainer.removeAllViews();

        String todayDate = TimeUtils.todayDateKst();

        List<ReservationDetail> all = ReservationRepository.getInstance().getMine();
        List<ReservationDetail> currentList = new ArrayList<>();
        List<ReservationDetail> pastList = new ArrayList<>();
        for (ReservationDetail r : all) {
            if (isPastByKstDate(r, todayDate)) pastList.add(r);
            else currentList.add(r);
        }

        Collections.sort(currentList, this::compareByDateTimeDesc);
        Collections.sort(pastList, this::compareByDateTimeDesc);

        List<ReservationDetail> ordered = new ArrayList<>();
        ordered.addAll(currentList);
        ordered.addAll(pastList);

        if (ordered.isEmpty()) {
            tvNoReservations.setVisibility(View.VISIBLE);
            applyReservationListHeight(0);
            return;
        }
        tvNoReservations.setVisibility(View.GONE);
        applyReservationListHeight(ordered.size());

        LayoutInflater inflater = LayoutInflater.from(this);
        for (ReservationDetail detail : ordered) {
            View row = inflater.inflate(R.layout.item_mypage_reservation_row, reservationRowContainer, false);

            TextView tvRoom = row.findViewById(R.id.tvRoom);
            TextView tvDateTime = row.findViewById(R.id.tvDateTime);
            ImageView ivArrow = row.findViewById(R.id.ivArrow);

            String displayRoom = "DX-BigData".equals(detail.getRoom()) ? "DX" : detail.getRoom();
            tvRoom.setText(displayRoom);
            tvDateTime.setText(detail.getDate() + " " + detail.getTimeText());

            boolean isPast = isPastByKstDate(detail, todayDate);

            ivArrow.setColorFilter(!isPast ? getColor(R.color.brand_blue) : 0xFFC9C9C9);

            if (isPast) {
                tvRoom.setBackgroundResource(R.drawable.bg_room_border_past);
                tvRoom.setTextColor(0xFF9A9A9A);
                tvDateTime.setTextColor(0xFF9A9A9A);
            } else {
                tvRoom.setBackgroundResource(R.drawable.bg_room_border);
                tvRoom.setTextColor(getColor(R.color.black));
                tvDateTime.setTextColor(getColor(R.color.black));
            }

            row.setOnClickListener(v -> {
                if (isPast) {
                    openPastReservationDetail(detail.getId());
                } else {
                    openReservationDetail(detail.getId());
                }
            });

            reservationRowContainer.addView(row);
        }
    }

    private boolean isPastByKstDate(ReservationDetail detail, String todayDateKst) {
        String date = detail.getDate();
        if (date == null) return detail.isPast();
        return date.compareTo(todayDateKst) < 0;
    }

    private int compareByDateTimeDesc(ReservationDetail a, ReservationDetail b) {
        String dateA = a.getDate() != null ? a.getDate() : "";
        String dateB = b.getDate() != null ? b.getDate() : "";
        int dateCmp = dateB.compareTo(dateA);
        if (dateCmp != 0) return dateCmp;

        int minutesA = a.getStartHour() * 60 + a.getStartMinute();
        int minutesB = b.getStartHour() * 60 + b.getStartMinute();
        return Integer.compare(minutesB, minutesA);
    }

    private void applyReservationListHeight(int count) {
        applyListHeight(reservationScrollView, count);
    }

    private void applyListHeight(NestedScrollView scrollView, int count) {

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) scrollView.getLayoutParams();

        if (count > MAX_VISIBLE_ROWS) {
            float density = getResources().getDisplayMetrics().density;
            params.height = Math.round(ROW_HEIGHT_DP * MAX_VISIBLE_ROWS * density);
        } else {
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        }
        scrollView.setLayoutParams(params);
    }

    private void openReservationDetail(String reservationId) {
        Intent intent = new Intent(this, CurrentReservationsActivity.class);
        intent.putExtra(CurrentReservationsActivity.EXTRA_RESERVATION_ID, reservationId);
        startActivity(intent);
        finish();
    }

    private void openPastReservationDetail(String reservationId) {
        Intent intent = new Intent(this, PastReservationsActivity.class);
        intent.putExtra(PastReservationsActivity.EXTRA_RESERVATION_ID, reservationId);
        startActivity(intent);
        finish();
    }

    private void logout() {
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
        UserSession.getInstance().clear();
        NotificationPushWatcher.stop();

        getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE).edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}