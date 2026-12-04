package com.example.lectureroom_test;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.app.Dialog;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReserveActivity extends BaseActivity {

    ImageView ivBack;
    public static final String EXTRA_ROOM_NAME = "extra_room_name";

    private static final int COLOR_DEFAULT_GRAY = 0xFFC1C1C1;
    private static final int COLOR_VALID_BLACK = 0xFF000000;
    private static final int COLOR_VALID_WHITE = 0xFFFFFFFF;

    private HorizontalScrollView roomChipScrollView;
    private LinearLayout roomChipGroup;
    private TextView chipPC21, chipPC22, chipPC23, chipPC25, chipPC26, chipDXBigData;
    private List<TextView> roomChips = new ArrayList<>();
    private TextView selectedRoomChip = null;
    private String selectedRoomName = null;

    private TextView tvDateYear, tvDateMonth, tvDateDay;
    private ImageView ivCalendarIcon;
    private int selectedYear, selectedMonth, selectedDay;

    private EditText etStartHour, etStartMinute, etEndHour, etEndMinute;
    private TextView tvTimeConflictError;

    private TextView tvHeadCount;
    private ImageView btnHeadCountUp, btnHeadCountDown;

    private NestedScrollView cardScrollView;
    private LinearLayout studentList;
    private List<View> studentRows = new ArrayList<>();

    private static final int MIN_HEAD_COUNT = 1;
    private static final int MAX_HEAD_COUNT = 10;
    private int headCount = MIN_HEAD_COUNT;

    private EditText etReason;

    private ImageView ivShareToggle;
    private TextView tvShareHint;
    private boolean isShareEnabled = false;

    private TextView btnSubmitReservation;

    private boolean autoScrollTrackingStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserve);
        setupBottomNav(NavTab.ROOM);

        initViews();
        setupRoomChips();
        setupDatePicker();
        setupHeadCountStepper();
        setupShareToggle();
        setupSubmitButton();
        setupRealtimeValidation();

        addStudentRow();
        updateHeadCountText();

        setupAutoScrollOnGrowth();

        applyPreselectedRoomFromIntent();

        ivBack.setOnClickListener(v -> {

            Intent intent = new Intent(this, RoomTimetableActivity.class);
            String roomToReturn = selectedRoomName != null
                    ? selectedRoomName : getIntent().getStringExtra(EXTRA_ROOM_NAME);
            intent.putExtra(RoomTimetableActivity.EXTRA_ROOM_NAME, roomToReturn);
            startActivity(intent);
            finish();
        });

    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        roomChipScrollView = findViewById(R.id.roomChipScrollView);
        roomChipGroup = findViewById(R.id.roomChipGroup);
        chipPC21 = findViewById(R.id.chipPC21);
        chipPC22 = findViewById(R.id.chipPC22);
        chipPC23 = findViewById(R.id.chipPC23);
        chipPC25 = findViewById(R.id.chipPC25);
        chipPC26 = findViewById(R.id.chipPC26);
        chipDXBigData = findViewById(R.id.chipDXBigData);

        tvDateYear = findViewById(R.id.tvDateYear);
        tvDateMonth = findViewById(R.id.tvDateMonth);
        tvDateDay = findViewById(R.id.tvDateDay);
        ivCalendarIcon = findViewById(R.id.ivCalendarIcon);

        etStartHour = findViewById(R.id.etStartHour);
        etStartMinute = findViewById(R.id.etStartMinute);
        etEndHour = findViewById(R.id.etEndHour);
        etEndMinute = findViewById(R.id.etEndMinute);
        tvTimeConflictError = findViewById(R.id.tvTimeConflictError);

        tvHeadCount = findViewById(R.id.tvHeadCount);
        btnHeadCountUp = findViewById(R.id.btnHeadCountUp);
        btnHeadCountDown = findViewById(R.id.btnHeadCountDown);
        cardScrollView = findViewById(R.id.cardScrollView);
        studentList = findViewById(R.id.studentList);

        etReason = findViewById(R.id.etReason);

        ivShareToggle = findViewById(R.id.ivShareToggle);
        tvShareHint = findViewById(R.id.tvShareHint);

        btnSubmitReservation = findViewById(R.id.btnSubmitReservation);
    }

    private void setupRoomChips() {
        roomChips.add(chipPC21);
        roomChips.add(chipPC22);
        roomChips.add(chipPC23);
        roomChips.add(chipPC25);
        roomChips.add(chipPC26);
        roomChips.add(chipDXBigData);

        for (TextView chip : roomChips) {

            chip.setFocusable(false);
            chip.setFocusableInTouchMode(false);

            chip.setOnClickListener(v -> {
                if (chip == selectedRoomChip) {

                    deselectRoomChip();
                } else {
                    selectRoomChip(chip);
                }
            });
        }
    }

    private void applyPreselectedRoomFromIntent() {
        String presetRoomName = getIntent().getStringExtra(EXTRA_ROOM_NAME);
        if (TextUtils.isEmpty(presetRoomName)) return;

        String normalizedTarget = normalizeRoomName(presetRoomName);

        for (TextView chip : roomChips) {
            if (normalizeRoomName(chip.getText().toString()).equals(normalizedTarget)) {
                selectRoomChip(chip);

                boolean isDXBigData = normalizeRoomName("DX-BigData").equals(normalizedTarget);
                roomChipScrollView.post(() -> roomChipScrollView.fullScroll(
                        isDXBigData ? HorizontalScrollView.FOCUS_RIGHT : HorizontalScrollView.FOCUS_LEFT));
                break;
            }
        }
    }

    private String normalizeRoomName(String roomName) {
        if (roomName == null) return "";
        return roomName.endsWith("실") ? roomName.substring(0, roomName.length() - 1) : roomName;
    }

    private void selectRoomChip(TextView chip) {

        if (selectedRoomChip != null) {
            selectedRoomChip.setBackgroundResource(R.drawable.bg_chip_default);
            selectedRoomChip.setTextColor(COLOR_DEFAULT_GRAY);
        }

        chip.setBackgroundResource(R.drawable.bg_edittext_valid);
        chip.setTextColor(COLOR_VALID_WHITE);

        selectedRoomChip = chip;
        selectedRoomName = chip.getText().toString();

        roomChipGroup.setBackground(null);

        clearTimeConflictError();
    }

    private void deselectRoomChip() {
        if (selectedRoomChip == null) return;
        selectedRoomChip.setBackgroundResource(R.drawable.bg_chip_default);
        selectedRoomChip.setTextColor(COLOR_DEFAULT_GRAY);
        selectedRoomChip = null;
        selectedRoomName = null;
    }

    private void setupDatePicker() {
        View.OnClickListener openDatePicker = v -> showDatePickerDialog();
        tvDateYear.setOnClickListener(openDatePicker);
        tvDateMonth.setOnClickListener(openDatePicker);
        tvDateDay.setOnClickListener(openDatePicker);
        ivCalendarIcon.setOnClickListener(openDatePicker);
    }

    private void showDatePickerDialog() {
        java.util.Calendar calendar = TimeUtils.nowInKst();
        int year = selectedYear != 0 ? selectedYear : calendar.get(java.util.Calendar.YEAR);
        int month = selectedMonth != 0 ? selectedMonth - 1 : calendar.get(java.util.Calendar.MONTH);
        int day = selectedDay != 0 ? selectedDay : calendar.get(java.util.Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, pickedYear, pickedMonth, pickedDay) -> {
                    selectedYear = pickedYear;
                    selectedMonth = pickedMonth + 1;
                    selectedDay = pickedDay;
                    updateDateText();
                },
                year, month, day
        );

        dialog.getDatePicker().setMinDate(TimeUtils.todayMinDateMillisForPicker());
        dialog.show();
    }

    private void updateDateText() {
        tvDateYear.setText(String.valueOf(selectedYear));
        tvDateMonth.setText(String.format(Locale.getDefault(), "%02d", selectedMonth));
        tvDateDay.setText(String.format(Locale.getDefault(), "%02d", selectedDay));

        boolean hasDate = selectedYear != 0 && selectedMonth != 0 && selectedDay != 0;
        applyFieldStyle(tvDateYear, hasDate, COLOR_VALID_BLACK);
        applyFieldStyle(tvDateMonth, hasDate, COLOR_VALID_BLACK);
        applyFieldStyle(tvDateDay, hasDate, COLOR_VALID_BLACK);

        clearTimeConflictError();
    }

    private void setupHeadCountStepper() {
        btnHeadCountUp.setOnClickListener(v -> increaseHeadCount());
        btnHeadCountDown.setOnClickListener(v -> decreaseHeadCount());
    }

    private void increaseHeadCount() {
        if (headCount >= MAX_HEAD_COUNT) {
            return;
        }
        headCount++;
        updateHeadCountText();
        addStudentRow(true);
    }

    private void decreaseHeadCount() {
        if (headCount <= MIN_HEAD_COUNT) {
            return;
        }
        headCount--;
        updateHeadCountText();
        removeLastStudentRow();
    }

    private void updateHeadCountText() {
        tvHeadCount.setText(String.valueOf(headCount));
    }

    private void addStudentRow() {
        addStudentRow(false);
    }

    private void addStudentRow(boolean scrollToNewRow) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_student_row, studentList, false);
        attachStudentRowValidation(row);
        studentList.addView(row);
        studentRows.add(row);

    }

    private void removeLastStudentRow() {
        if (studentRows.isEmpty()) return;
        View lastRow = studentRows.remove(studentRows.size() - 1);
        studentList.removeView(lastRow);
    }

    private void setupAutoScrollOnGrowth() {
        View cardContent = cardScrollView.getChildAt(0);
        if (cardContent == null) return;

        cardContent.addOnLayoutChangeListener((v, left, top, right, bottom,
                                                oldLeft, oldTop, oldRight, oldBottom) -> {
            if (!autoScrollTrackingStarted) return;
            int grown = bottom - oldBottom;
            if (grown > 0) {
                cardScrollView.post(() -> cardScrollView.smoothScrollBy(0, grown));
            }
        });

        cardScrollView.post(() -> autoScrollTrackingStarted = true);
    }

    private void setupShareToggle() {
        ivShareToggle.setOnClickListener(v -> {
            isShareEnabled = !isShareEnabled;
            ivShareToggle.setImageResource(
                    isShareEnabled ? R.drawable.bg_share : R.drawable.bg_chip_default
            );
            tvShareHint.setVisibility(isShareEnabled ? View.VISIBLE : View.GONE);
        });
    }

    private void setupRealtimeValidation() {
        TextWatcher timeWatcher = simpleWatcher(this::clearTimeConflictError);
        etStartHour.addTextChangedListener(timeWatcher);
        etStartMinute.addTextChangedListener(timeWatcher);
        etEndHour.addTextChangedListener(timeWatcher);
        etEndMinute.addTextChangedListener(timeWatcher);

        etReason.addTextChangedListener(simpleWatcher(this::updateReasonStyle));
    }

    private void clearTimeConflictError() {
        updateTimeFieldStyles();
        tvTimeConflictError.setVisibility(View.GONE);
    }

    private void attachStudentRowValidation(View row) {
        EditText etId = row.findViewById(R.id.etStudentIdRow);
        EditText etName = row.findViewById(R.id.etStudentNameRow);

        TextWatcher watcher = simpleWatcher(() -> {
            updateStudentFieldStyle(etId);
            updateStudentFieldStyle(etName);
        });
        etId.addTextChangedListener(watcher);
        etName.addTextChangedListener(watcher);
    }

    private void updateTimeFieldStyles() {
        applyFieldStyle(etStartHour, isValidTimePart(etStartHour, 23), COLOR_VALID_BLACK);
        applyFieldStyle(etStartMinute, isValidTimePart(etStartMinute, 59), COLOR_VALID_BLACK);
        applyFieldStyle(etEndHour, isValidTimePart(etEndHour, 23), COLOR_VALID_BLACK);
        applyFieldStyle(etEndMinute, isValidTimePart(etEndMinute, 59), COLOR_VALID_BLACK);
    }

    private boolean isValidTimePart(EditText editText, int max) {
        return parseTimeField(editText, 0, max) != null;
    }

    private void updateReasonStyle() {
        boolean filled = !TextUtils.isEmpty(etReason.getText().toString().trim());
        applyFieldStyle(etReason, filled, COLOR_VALID_BLACK);
    }

    private void updateStudentFieldStyle(EditText editText) {
        boolean filled = !TextUtils.isEmpty(editText.getText().toString().trim());
        applyFieldStyle(editText, filled, COLOR_VALID_BLACK);
    }

    private void applyFieldStyle(TextView field, boolean isValid, int validTextColor) {
        if (isValid) {
            field.setBackgroundResource(R.drawable.bg_chip_outline_selected);
            field.setTextColor(validTextColor);
        } else {
            field.setBackgroundResource(R.drawable.bg_chip_default);
            field.setTextColor(COLOR_DEFAULT_GRAY);
        }
    }

    private void setFieldError(TextView field) {
        field.setBackgroundResource(R.drawable.bg_edittext_error);
    }

    private TextWatcher simpleWatcher(Runnable onChanged) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                onChanged.run();
            }
        };
    }

    private void setupSubmitButton() {
        btnSubmitReservation.setOnClickListener(v -> handleSubmit());
    }

    private static final String MSG_RESERVATION_CONFLICT = "선택한 시간에 이미 예약이 있는 강의실입니다.";
    private static final String MSG_CLASS_CONFLICT = "선택한 시간에 수업이 있는 강의실입니다.";

    private void handleSubmit() {
        if (!validateAndHighlightFields()) {

            return;
        }

        Integer startHour = parseTimeField(etStartHour, 0, 23);
        Integer startMinute = parseTimeField(etStartMinute, 0, 59);
        Integer endHour = parseTimeField(etEndHour, 0, 23);
        Integer endMinute = parseTimeField(etEndMinute, 0, 59);

        String dateStr = String.format(Locale.getDefault(), "%04d.%02d.%02d",
                selectedYear, selectedMonth, selectedDay);
        String timeStr = String.format(Locale.getDefault(), "%02d:%02d ~ %02d:%02d",
                startHour, startMinute, endHour, endMinute);
        String reason = etReason.getText().toString().trim();

        String dbDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                selectedYear, selectedMonth, selectedDay);

        boolean classConflict = RoomStatusHelper.isInClassAt(
                selectedRoomName, dbDate, startHour, startMinute, endHour, endMinute);
        if (classConflict) {
            showTimeConflictError(MSG_CLASS_CONFLICT);
            return;
        }

        boolean conflict = ReservationRepository.getInstance().hasTimeConflict(
                selectedRoomName, dbDate, startHour, startMinute, endHour, endMinute, null);

        if (conflict) {
            showTimeConflictError(MSG_RESERVATION_CONFLICT);
            return;
        }

        tvTimeConflictError.setVisibility(View.GONE);
        showConfirmDialog(selectedRoomName, dateStr, timeStr, headCount, reason, isShareEnabled);
    }

    private void showTimeConflictError(String message) {
        setFieldError(etStartHour);
        setFieldError(etStartMinute);
        setFieldError(etEndHour);
        setFieldError(etEndMinute);
        tvTimeConflictError.setText(message);
        tvTimeConflictError.setVisibility(View.VISIBLE);
    }

    private boolean validateAndHighlightFields() {
        boolean isValid = true;

        if (selectedRoomChip == null) {
            roomChipGroup.setBackgroundResource(R.drawable.bg_edittext_error);
            isValid = false;
        } else {
            roomChipGroup.setBackground(null);
        }

        boolean hasDate = selectedYear != 0 && selectedMonth != 0 && selectedDay != 0;
        if (!hasDate) {
            setFieldError(tvDateYear);
            setFieldError(tvDateMonth);
            setFieldError(tvDateDay);
            isValid = false;
        }

        Integer startHour = parseTimeField(etStartHour, 0, 23);
        Integer startMinute = parseTimeField(etStartMinute, 0, 59);
        Integer endHour = parseTimeField(etEndHour, 0, 23);
        Integer endMinute = parseTimeField(etEndMinute, 0, 59);

        if (startHour == null) { setFieldError(etStartHour); isValid = false; }
        if (startMinute == null) { setFieldError(etStartMinute); isValid = false; }
        if (endHour == null) { setFieldError(etEndHour); isValid = false; }
        if (endMinute == null) { setFieldError(etEndMinute); isValid = false; }

        if (startHour != null && startMinute != null && endHour != null && endMinute != null) {
            int startTotalMinutes = startHour * 60 + startMinute;
            int endTotalMinutes = endHour * 60 + endMinute;
            if (endTotalMinutes <= startTotalMinutes) {
                setFieldError(etEndHour);
                setFieldError(etEndMinute);
                isValid = false;
            }
        }

        for (View row : studentRows) {
            EditText etId = row.findViewById(R.id.etStudentIdRow);
            EditText etName = row.findViewById(R.id.etStudentNameRow);

            if (!etId.getText().toString().trim().matches("\\d{7}")) {
                setFieldError(etId);
                isValid = false;
            }
            if (TextUtils.isEmpty(etName.getText().toString().trim())) {
                setFieldError(etName);
                isValid = false;
            }
        }

        if (TextUtils.isEmpty(etReason.getText().toString().trim())) {
            setFieldError(etReason);
            isValid = false;
        }

        return isValid;
    }

    private Integer parseTimeField(EditText editText, int min, int max) {
        String text = editText.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return null;
        try {
            int value = Integer.parseInt(text);
            if (value < min || value > max) return null;
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showConfirmDialog(String room, String date, String time,
                                   int headCount, String reason, boolean share) {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_confirm_reservation, null);

        TextView tvRoom = dialogView.findViewById(R.id.tvSummaryRoom);
        TextView tvDate = dialogView.findViewById(R.id.tvSummaryDate);
        TextView tvTime = dialogView.findViewById(R.id.tvSummaryTime);
        TextView tvHeadCountSummary = dialogView.findViewById(R.id.tvSummaryHeadCount);
        TextView tvReason = dialogView.findViewById(R.id.tvSummaryReason);
        TextView tvShare = dialogView.findViewById(R.id.tvSummaryShare);
        TextView btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        TextView btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        int brandBlue = ContextCompat.getColor(this, R.color.brand_blue);

        setLabelValueText(tvRoom, "강의실: ", room, brandBlue);
        setLabelValueText(tvDate, "날짜: ", date, brandBlue);
        setLabelValueText(tvTime, "시간: ", time, brandBlue);
        setLabelValueText(tvHeadCountSummary, "인원 수: ", headCount + "명", brandBlue);
        setLabelValueText(tvReason, "사유: ", reason, brandBlue);
        setLabelValueText(tvShare, "강의실 공유: ", share ? "O" : "X", brandBlue);

        Dialog dialog = DialogUtils.buildDimmedDialog(this, dialogView);

        btnConfirm.setOnClickListener(v -> {

            ReservationRepository.getInstance().addReservation(buildNewReservation());
            dialog.dismiss();
            goToMainActivity();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private ReservationDetail buildNewReservation() {
        Integer startHour = parseTimeField(etStartHour, 0, 23);
        Integer startMinute = parseTimeField(etStartMinute, 0, 59);
        Integer endHour = parseTimeField(etEndHour, 0, 23);
        Integer endMinute = parseTimeField(etEndMinute, 0, 59);

        String date = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                selectedYear, selectedMonth, selectedDay);

        List<ReservationDetail.Student> students = new ArrayList<>();
        for (View row : studentRows) {
            EditText etId = row.findViewById(R.id.etStudentIdRow);
            EditText etName = row.findViewById(R.id.etStudentNameRow);
            students.add(new ReservationDetail.Student(
                    etId.getText().toString().trim(), etName.getText().toString().trim()));
        }

        ReservationDetail detail = new ReservationDetail(
                selectedRoomName,
                date,
                startHour, startMinute, endHour, endMinute,
                headCount,
                students,
                etReason.getText().toString().trim(),
                isShareEnabled,
                false
        );

        detail.setOwnerId(UserSession.getInstance().getStudentId());
        return detail;
    }

    private void setLabelValueText(TextView textView, String label, String value, int valueColor) {
        String fullText = label + value;
        SpannableString spannable = new SpannableString(fullText);
        spannable.setSpan(new ForegroundColorSpan(Color.BLACK),
                0, label.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(valueColor),
                label.length(), fullText.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(spannable);
    }

    private void goToMainActivity() {
        Intent intent = new Intent(ReserveActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}