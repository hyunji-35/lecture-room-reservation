package com.example.lectureroom_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

// 마이페이지 '지난 예약' 화면 - 조회만 가능, 수정/취소 불가
public class PastReservationsActivity extends BaseActivity {

    public static final String EXTRA_RESERVATION_ID = "extra_reservation_id";

    private static final int COLOR_DISABLED_GRAY = 0xFF9A9A9A;
    private static final int COLOR_VALID_WHITE = 0xFFFFFFFF;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_past_reservations);
        setupBottomNav(NavTab.USER);

        String reservationId = getIntent().getStringExtra(EXTRA_RESERVATION_ID);
        ReservationDetail detail = ReservationRepository.getInstance().getById(reservationId);

        findViewById(R.id.ivBack).setOnClickListener(v -> goToMyPage());

        if (detail == null) {
            goToMyPage();
            return;
        }

        bindReadOnlyData(detail);
        disableAllInteraction();
    }

    private void bindReadOnlyData(ReservationDetail detail) {

        List<TextView> roomChips = Arrays.asList(
                (TextView) findViewById(R.id.chipPC21),
                (TextView) findViewById(R.id.chipPC22),
                (TextView) findViewById(R.id.chipPC23),
                (TextView) findViewById(R.id.chipPC25),
                (TextView) findViewById(R.id.chipPC26),
                (TextView) findViewById(R.id.chipDXBigData)
        );
        for (TextView chip : roomChips) {
            boolean selected = chip.getText().toString().equals(detail.getRoom());

            if (selected) {
                chip.setBackgroundResource(R.drawable.bg_edittext_past);
                chip.setTextColor(COLOR_VALID_WHITE);
            }
        }

        String[] dateParts = detail.getDate().split("-");
        TextView tvDateYear = findViewById(R.id.tvDateYear);
        TextView tvDateMonth = findViewById(R.id.tvDateMonth);
        TextView tvDateDay = findViewById(R.id.tvDateDay);
        if (dateParts.length == 3) {
            tvDateYear.setText(dateParts[0]);
            tvDateMonth.setText(dateParts[1]);
            tvDateDay.setText(dateParts[2]);
        }
        tvDateYear.setTextColor(COLOR_DISABLED_GRAY);
        tvDateMonth.setTextColor(COLOR_DISABLED_GRAY);
        tvDateDay.setTextColor(COLOR_DISABLED_GRAY);

        EditText etStartHour = findViewById(R.id.etStartHour);
        EditText etStartMinute = findViewById(R.id.etStartMinute);
        EditText etEndHour = findViewById(R.id.etEndHour);
        EditText etEndMinute = findViewById(R.id.etEndMinute);
        etStartHour.setText(String.format(Locale.getDefault(), "%02d", detail.getStartHour()));
        etStartMinute.setText(String.format(Locale.getDefault(), "%02d", detail.getStartMinute()));
        etEndHour.setText(String.format(Locale.getDefault(), "%02d", detail.getEndHour()));
        etEndMinute.setText(String.format(Locale.getDefault(), "%02d", detail.getEndMinute()));
        for (EditText et : new EditText[]{etStartHour, etStartMinute, etEndHour, etEndMinute}) {
            et.setTextColor(COLOR_DISABLED_GRAY);
        }

        TextView tvHeadCount = findViewById(R.id.tvHeadCount);
        tvHeadCount.setText(String.valueOf(detail.getHeadCount()));
        tvHeadCount.setTextColor(COLOR_DISABLED_GRAY);

        LinearLayout studentList = findViewById(R.id.studentList);
        studentList.removeAllViews();
        for (ReservationDetail.Student student : detail.getStudents()) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_student_row, studentList, false);
            EditText etId = row.findViewById(R.id.etStudentIdRow);
            EditText etName = row.findViewById(R.id.etStudentNameRow);
            etId.setText(student.getStudentId());
            etName.setText(student.getName());
            etId.setTextColor(COLOR_DISABLED_GRAY);
            etName.setTextColor(COLOR_DISABLED_GRAY);
            studentList.addView(row);
        }

        EditText etReason = findViewById(R.id.etReason);
        etReason.setText(detail.getReason());
        etReason.setTextColor(COLOR_DISABLED_GRAY);

        ImageView ivShareToggle = findViewById(R.id.ivShareToggle);
        ivShareToggle.setImageResource(R.drawable.bg_share_gray);
        TextView tvShareHint = findViewById(R.id.tvShareHint);
        tvShareHint.setVisibility(detail.isShared() ? View.VISIBLE : View.GONE);
        tvShareHint.setAlpha(0.5f);
    }

    private void disableAllInteraction() {
        int[] chipIds = {R.id.chipPC21, R.id.chipPC22, R.id.chipPC23, R.id.chipPC25, R.id.chipPC26, R.id.chipDXBigData};
        for (int id : chipIds) {
            View chip = findViewById(id);
            chip.setClickable(false);
            chip.setOnClickListener(null);
        }

        int[] dateIds = {R.id.tvDateYear, R.id.tvDateMonth, R.id.tvDateDay, R.id.ivCalendarIcon};
        for (int id : dateIds) {
            View v = findViewById(id);
            v.setClickable(false);
            v.setOnClickListener(null);
        }

        int[] timeIds = {R.id.etStartHour, R.id.etStartMinute, R.id.etEndHour, R.id.etEndMinute, R.id.etReason};
        for (int id : timeIds) {
            EditText et = findViewById(id);
            et.setEnabled(false);
            et.setFocusable(false);
        }

        LinearLayout studentList = findViewById(R.id.studentList);
        for (int i = 0; i < studentList.getChildCount(); i++) {
            View row = studentList.getChildAt(i);
            EditText etId = row.findViewById(R.id.etStudentIdRow);
            EditText etName = row.findViewById(R.id.etStudentNameRow);
            etId.setEnabled(false);
            etId.setFocusable(false);
            etName.setEnabled(false);
            etName.setFocusable(false);
        }

        View btnHeadCountUp = findViewById(R.id.btnHeadCountUp);
        View btnHeadCountDown = findViewById(R.id.btnHeadCountDown);
        btnHeadCountUp.setClickable(false);
        btnHeadCountDown.setClickable(false);

        View ivShareToggle = findViewById(R.id.ivShareToggle);
        ivShareToggle.setClickable(false);
        ivShareToggle.setOnClickListener(null);

        View btnCancelReservation = findViewById(R.id.btnCancelReservation);
        View btnEditReservation = findViewById(R.id.btnEditReservation);
        btnCancelReservation.setClickable(false);
        btnEditReservation.setClickable(false);
        btnCancelReservation.setOnClickListener(null);
        btnEditReservation.setOnClickListener(null);
    }

    private void goToMyPage() {
        Intent intent = new Intent(this, MyPageActivity.class);
        startActivity(intent);
        finish();
    }
}
