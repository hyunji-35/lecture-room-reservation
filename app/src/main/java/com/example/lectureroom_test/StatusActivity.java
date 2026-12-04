package com.example.lectureroom_test;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatusActivity extends BaseActivity {

    public static final String EXTRA_ROOM_NAME = "extra_room_name";

    ImageView ivBack;

    private TextView tvStPC21, tvStPC22, tvStPC23, tvStPC25, tvStPC26, tvStDX;
    private List<TextView> roomChips = new ArrayList<>();
    private String selectedRoom = null;

    private TextView tvStYear, tvStMonth, tvStDay;
    private ImageView ivCalendarIcon;
    private String selectedDate = null;

    private TextView tvStCount, tvEmptyState;
    private RecyclerView rvReservations;
    private ReservationAdapter adapter;
    private List<Reservation> allReservations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);
        setupBottomNav(BaseActivity.NavTab.HOME);

        initViews();
        initRoomChips();
        initDatePicker();
        initRecyclerView();
        loadReservations();

        applyPreselectedRoomFromIntent();

        updateReservationView();

        ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(v -> {

            Intent intent = new Intent(this, RoomTimetableActivity.class);
            if (selectedRoom != null) {
                intent.putExtra(RoomTimetableActivity.EXTRA_ROOM_NAME, selectedRoom);
            }
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadReservations();
        updateReservationView();
    }

    private void initViews() {
        tvStPC21 = findViewById(R.id.tvStPC21);
        tvStPC22 = findViewById(R.id.tvStPC22);
        tvStPC23 = findViewById(R.id.tvStPC23);
        tvStPC25 = findViewById(R.id.tvStPC25);
        tvStPC26 = findViewById(R.id.tvStPC26);
        tvStDX = findViewById(R.id.tvStDX);

        tvStYear = findViewById(R.id.tvStYear);
        tvStMonth = findViewById(R.id.tvStMonth);
        tvStDay = findViewById(R.id.tvStDay);
        ivCalendarIcon = findViewById(R.id.ivCalendarIcon);

        tvStCount = findViewById(R.id.tvStCount);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        rvReservations = findViewById(R.id.rvReservations);
    }

    private void initRoomChips() {
        roomChips.add(tvStPC21);
        roomChips.add(tvStPC22);
        roomChips.add(tvStPC23);
        roomChips.add(tvStPC25);
        roomChips.add(tvStPC26);
        roomChips.add(tvStDX);

        View.OnClickListener chipListener = v -> {
            TextView clicked = (TextView) v;
            String room = clicked.getText().toString();

            if (room.equals(selectedRoom)) {

                selectedRoom = null;
                setChipSelected(clicked, false);
            } else {

                for (TextView chip : roomChips) {
                    if (chip.getText().toString().equals(selectedRoom)) {
                        setChipSelected(chip, false);
                    }
                }
                selectedRoom = room;
                setChipSelected(clicked, true);
            }
            updateReservationView();
        };

        for (TextView chip : roomChips) {
            chip.setOnClickListener(chipListener);
        }
    }

    private void applyPreselectedRoomFromIntent() {
        String presetRoomName = getIntent().getStringExtra(EXTRA_ROOM_NAME);
        if (presetRoomName == null || presetRoomName.isEmpty()) return;

        String normalizedTarget = normalizeRoomName(presetRoomName);

        for (TextView chip : roomChips) {
            if (normalizeRoomName(chip.getText().toString()).equals(normalizedTarget)) {
                selectedRoom = chip.getText().toString();
                setChipSelected(chip, true);
                break;
            }
        }
    }

    private String normalizeRoomName(String roomName) {
        if (roomName == null) return "";
        return roomName.endsWith("실") ? roomName.substring(0, roomName.length() - 1) : roomName;
    }

    private void setChipSelected(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_status_selected);
            chip.setTextColor(getResources().getColor(android.R.color.white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_status_default);
            chip.setTextColor(0xFF333333);
        }
    }

    private void initDatePicker() {
        View.OnClickListener openDatePicker = v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    StatusActivity.this,
                    (view, pickedYear, pickedMonth, pickedDay) -> {
                        int displayMonth = pickedMonth + 1;

                        tvStYear.setText(String.valueOf(pickedYear));
                        tvStMonth.setText(String.format(Locale.KOREA, "%02d", displayMonth));
                        tvStDay.setText(String.format(Locale.KOREA, "%02d", pickedDay));

                        tvStYear.setTextColor(0xFF000000);
                        tvStMonth.setTextColor(0xFF000000);
                        tvStDay.setTextColor(0xFF000000);

                        selectedDate = String.format(Locale.KOREA, "%04d-%02d-%02d",
                                pickedYear, displayMonth, pickedDay);

                        updateReservationView();
                    },
                    year, month, day
            );
            dialog.show();
        };

        ivCalendarIcon.setOnClickListener(openDatePicker);
        tvStYear.setOnClickListener(openDatePicker);
        tvStMonth.setOnClickListener(openDatePicker);
        tvStDay.setOnClickListener(openDatePicker);
    }

    private void initRecyclerView() {
        adapter = new ReservationAdapter();
        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        rvReservations.setAdapter(adapter);
    }

    private void loadReservations() {
        allReservations = ReservationRepository.getInstance().toReservationList();
    }

    private void updateReservationView() {
        boolean bothSelected = selectedRoom != null && selectedDate != null;

        if (!bothSelected) {
            rvReservations.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("강의실과 날짜를 선택해주세요.");
            tvStCount.setText("0건이 존재합니다.");
            return;
        }

        List<Reservation> filtered = new ArrayList<>();
        for (Reservation r : allReservations) {

            if (!ReservationDetail.STATUS_APPROVED.equals(r.getStatus())) continue;
            if (r.getRoom().equals(selectedRoom) && r.getDate().equals(selectedDate)) {
                filtered.add(r);
            }
        }

        tvStCount.setText(filtered.size() + "건이 존재합니다.");

        if (filtered.isEmpty()) {
            rvReservations.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("예약 내역이 없습니다.");
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvReservations.setVisibility(View.VISIBLE);
            adapter.setReservationList(filtered);
        }
    }
}
