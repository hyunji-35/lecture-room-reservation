package com.example.lectureroom_test;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.app.Dialog;
import androidx.core.widget.NestedScrollView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// 마이페이지 '현재 예약' 화면 - 예약 수정/취소 처리
public class CurrentReservationsActivity extends BaseActivity {

    public static final String EXTRA_RESERVATION_ID = "extra_reservation_id";

    private static final int COLOR_DEFAULT_GRAY = 0xFFC1C1C1;
    private static final int COLOR_VALID_BLACK = 0xFF000000;
    private static final int COLOR_VALID_WHITE = 0xFFFFFFFF;

    private String reservationId;
    private ReservationDetail original;

    private LinearLayout roomChipGroup;
    private TextView chipPC21, chipPC22, chipPC23, chipPC25, chipPC26, chipDXBigData;
    private final List<TextView> roomChips = new ArrayList<>();
    private TextView selectedRoomChip = null;
    private String selectedRoomName = null;

    private TextView tvDateYear, tvDateMonth, tvDateDay;
    private ImageView ivCalendarIcon;
    private int selectedYear, selectedMonth, selectedDay;

    private EditText etStartHour, etStartMinute, etEndHour, etEndMinute;

    private TextView tvHeadCount;
    private ImageView btnHeadCountUp, btnHeadCountDown;
    private NestedScrollView cardScrollView;
    private LinearLayout studentList;
    private final List<View> studentRows = new ArrayList<>();

    private static final int MIN_HEAD_COUNT = 1;
    private static final int MAX_HEAD_COUNT = 10;
    private int headCount = MIN_HEAD_COUNT;

    private EditText etReason;

    private ImageView ivShareToggle;
    private TextView tvShareHint;
    private boolean isShareEnabled = false;

    private TextView btnCancelReservation, btnEditReservation;
    private ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_reservations);
        setupBottomNav(NavTab.USER);

        reservationId = getIntent().getStringExtra(EXTRA_RESERVATION_ID);
        original = ReservationRepository.getInstance().getById(reservationId);

        if (original == null) {

            goToMyPage();
            return;
        }

        initViews();
        setupRoomChips();
        setupDatePicker();
        setupHeadCountStepper();
        setupShareToggle();
        setupRealtimeValidation();

        prefillFromReservation();

        ivBack.setOnClickListener(v -> goToMyPage());
        btnCancelReservation.setOnClickListener(v -> showCancelDialog());
        btnEditReservation.setOnClickListener(v -> handleEditClick());
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);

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

        tvHeadCount = findViewById(R.id.tvHeadCount);
        btnHeadCountUp = findViewById(R.id.btnHeadCountUp);
        btnHeadCountDown = findViewById(R.id.btnHeadCountDown);
        cardScrollView = findViewById(R.id.cardScrollView);
        studentList = findViewById(R.id.studentList);

        etReason = findViewById(R.id.etReason);

        ivShareToggle = findViewById(R.id.ivShareToggle);
        tvShareHint = findViewById(R.id.tvShareHint);

        btnCancelReservation = findViewById(R.id.btnCancelReservation);
        btnEditReservation = findViewById(R.id.btnEditReservation);
    }

    private void prefillFromReservation() {

        for (TextView chip : roomChips) {
            if (chip.getText().toString().equals(original.getRoom())) {
                selectRoomChip(chip);
                break;
            }
        }

        String[] dateParts = original.getDate().split("-");
        if (dateParts.length == 3) {
            selectedYear = Integer.parseInt(dateParts[0]);
            selectedMonth = Integer.parseInt(dateParts[1]);
            selectedDay = Integer.parseInt(dateParts[2]);
            updateDateText();
        }

        etStartHour.setText(String.format(Locale.getDefault(), "%02d", original.getStartHour()));
        etStartMinute.setText(String.format(Locale.getDefault(), "%02d", original.getStartMinute()));
        etEndHour.setText(String.format(Locale.getDefault(), "%02d", original.getEndHour()));
        etEndMinute.setText(String.format(Locale.getDefault(), "%02d", original.getEndMinute()));
        updateTimeFieldStyles();

        List<ReservationDetail.Student> students = original.getStudents();
        headCount = Math.max(original.getHeadCount(), MIN_HEAD_COUNT);
        updateHeadCountText();
        for (int i = 0; i < headCount; i++) {
            View row = addStudentRow();
            if (i < students.size()) {
                ReservationDetail.Student student = students.get(i);
                EditText etId = row.findViewById(R.id.etStudentIdRow);
                EditText etName = row.findViewById(R.id.etStudentNameRow);
                etId.setText(student.getStudentId());
                etName.setText(student.getName());
                updateStudentFieldStyle(etId);
                updateStudentFieldStyle(etName);
            }
        }
        updateHeadCountStyle();

        etReason.setText(original.getReason());
        updateReasonStyle();

        isShareEnabled = original.isShared();
        updateShareToggleAppearance();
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

        if (ivShareToggle != null) {
            updateShareToggleAppearance();
        }
    }

    private void setupHeadCountStepper() {
        btnHeadCountUp.setOnClickListener(v -> increaseHeadCount());
        btnHeadCountDown.setOnClickListener(v -> decreaseHeadCount());
    }

    private void increaseHeadCount() {
        if (headCount >= MAX_HEAD_COUNT) return;
        headCount++;
        updateHeadCountText();
        addStudentRow();
    }

    private void decreaseHeadCount() {
        if (headCount <= MIN_HEAD_COUNT) return;
        headCount--;
        updateHeadCountText();
        removeLastStudentRow();
    }

    private void updateHeadCountText() {
        tvHeadCount.setText(String.valueOf(headCount));
    }

    private View addStudentRow() {
        View row = LayoutInflater.from(this).inflate(R.layout.item_student_row, studentList, false);
        attachStudentRowValidation(row);
        studentList.addView(row);
        studentRows.add(row);

        cardScrollView.post(() -> cardScrollView.smoothScrollTo(0, row.getBottom()));
        updateHeadCountStyle();
        return row;
    }

    private void removeLastStudentRow() {
        if (studentRows.isEmpty()) return;
        View lastRow = studentRows.remove(studentRows.size() - 1);
        studentList.removeView(lastRow);
        updateHeadCountStyle();
    }

    private void setupShareToggle() {
        ivShareToggle.setOnClickListener(v -> {
            isShareEnabled = !isShareEnabled;
            updateShareToggleAppearance();
        });
    }

    private void updateShareToggleAppearance() {
        boolean hasDate = selectedYear != 0 && selectedMonth != 0 && selectedDay != 0;
        String selectedDateStr = hasDate
                ? String.format(Locale.getDefault(), "%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay)
                : null;
        boolean isToday = selectedDateStr != null && TimeUtils.todayDateKst().equals(selectedDateStr);

        boolean showGreen = isShareEnabled && isToday;
        ivShareToggle.setImageResource(showGreen ? R.drawable.bg_share : R.drawable.bg_chip_default);
        tvShareHint.setVisibility(isShareEnabled ? View.VISIBLE : View.GONE);
    }

    private void setupRealtimeValidation() {
        TextWatcher timeWatcher = simpleWatcher(this::updateTimeFieldStyles);
        etStartHour.addTextChangedListener(timeWatcher);
        etStartMinute.addTextChangedListener(timeWatcher);
        etEndHour.addTextChangedListener(timeWatcher);
        etEndMinute.addTextChangedListener(timeWatcher);

        etReason.addTextChangedListener(simpleWatcher(this::updateReasonStyle));
    }

    private void attachStudentRowValidation(View row) {
        EditText etId = row.findViewById(R.id.etStudentIdRow);
        EditText etName = row.findViewById(R.id.etStudentNameRow);

        TextWatcher watcher = simpleWatcher(() -> {
            updateStudentFieldStyle(etId);
            updateStudentFieldStyle(etName);
            updateHeadCountStyle();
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

    private void updateHeadCountStyle() {
        boolean anyFilled = false;
        for (View row : studentRows) {
            EditText etId = row.findViewById(R.id.etStudentIdRow);
            EditText etName = row.findViewById(R.id.etStudentNameRow);
            if (!TextUtils.isEmpty(etId.getText().toString().trim())
                    && !TextUtils.isEmpty(etName.getText().toString().trim())) {
                anyFilled = true;
                break;
            }
        }
        applyFieldStyle(tvHeadCount, anyFilled, COLOR_VALID_BLACK);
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

    private void showCancelDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_cancel_reservation, null);
        TextView btnDialogCancel = dialogView.findViewById(R.id.btnDialogCancel);
        TextView btnDialogBack = dialogView.findViewById(R.id.btnDialogBack);

        Dialog dialog = buildDialog(dialogView);

        btnDialogCancel.setOnClickListener(v -> {
            ReservationRepository.getInstance().removeReservation(reservationId);
            dialog.dismiss();
            goToMyPage();
        });
        btnDialogBack.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void handleEditClick() {
        if (!validateAndHighlightFields()) return;
        showEditDialog();
    }

    private void showEditDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_reservation, null);
        TextView btnDialogEdit = dialogView.findViewById(R.id.btnDialogEdit);
        TextView btnDialogBack = dialogView.findViewById(R.id.btnDialogBack);

        Dialog dialog = buildDialog(dialogView);

        btnDialogEdit.setOnClickListener(v -> {
            ReservationDetail updated = buildUpdatedReservation();
            ReservationRepository.getInstance().updateReservation(updated);
            dialog.dismiss();
            goToMyPage();
        });
        btnDialogBack.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private Dialog buildDialog(View dialogView) {
        return DialogUtils.buildDimmedDialog(this, dialogView);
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

    private ReservationDetail buildUpdatedReservation() {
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

        ReservationDetail updated = new ReservationDetail(
                reservationId,
                selectedRoomName,
                date,
                startHour, startMinute, endHour, endMinute,
                headCount,
                students,
                etReason.getText().toString().trim(),
                isShareEnabled,
                original.getSharePostId(),
                false
        );

        updated.setOwnerId(original.getOwnerId());
        return updated;
    }

    private void goToMyPage() {
        Intent intent = new Intent(this, MyPageActivity.class);
        startActivity(intent);
        finish();
    }
}
