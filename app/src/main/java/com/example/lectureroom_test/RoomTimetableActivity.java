package com.example.lectureroom_test;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.viewpager2.widget.ViewPager2;
import java.util.List;

public class RoomTimetableActivity extends BaseActivity{

    public static final String EXTRA_ROOM_NAME = "extra_room_name";

    private List<RoomTimetable> rooms;
    private TextView tvPrevRoom, tvCurrentRoom, tvNextRoom, btnReserve, btnRsStatus;
    private ViewPager2 viewPager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_timetable);
        setupBottomNav(NavTab.HOME);

        viewPager = findViewById(R.id.viewPager);
        tvPrevRoom = findViewById(R.id.tvPrevRoom);
        tvCurrentRoom = findViewById(R.id.tvCurrentRoom);
        tvNextRoom = findViewById(R.id.tvNextRoom);
        btnReserve = findViewById(R.id.btnReserve);
        btnRsStatus = findViewById(R.id.btnRsStatus);

        btnReserve.setOnClickListener(v -> {

            String currentRoomName = rooms.get(viewPager.getCurrentItem()).roomName;

            Intent intent = new Intent(this, ReserveActivity.class);
            intent.putExtra(ReserveActivity.EXTRA_ROOM_NAME, currentRoomName);
            startActivity(intent);
            finish();
        });

        btnRsStatus.setOnClickListener(v -> {

            String currentRoomName = rooms.get(viewPager.getCurrentItem()).roomName;

            Intent intent = new Intent(this, StatusActivity.class);
            intent.putExtra(StatusActivity.EXTRA_ROOM_NAME, currentRoomName);
            startActivity(intent);
            finish();
        });

        rooms = TimetableRepository.getAll();
        RoomTimetableAdapter adapter = new RoomTimetableAdapter(rooms);
        viewPager.setAdapter(adapter);

        int startPosition = findRoomPosition(getIntent().getStringExtra(EXTRA_ROOM_NAME));
        viewPager.setCurrentItem(startPosition, false);
        updateHeader(startPosition);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateHeader(position);
            }
        });

        tvPrevRoom.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            int prev = (current - 1 + rooms.size()) % rooms.size();
            viewPager.setCurrentItem(prev, true);
        });

        tvNextRoom.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            int next = (current + 1) % rooms.size();
            viewPager.setCurrentItem(next, true);
        });
    }

    private int findRoomPosition(String roomName) {
        if (roomName == null || roomName.isEmpty()) return 0;
        for (int i = 0; i < rooms.size(); i++) {
            String name = rooms.get(i).roomName;
            if (name.equals(roomName) || name.equals(roomName + "실")) {
                return i;
            }
        }
        return 0;
    }

    private void updateHeader(int position) {
        int prevIndex = (position - 1 + rooms.size()) % rooms.size();
        int nextIndex = (position + 1 ) % rooms.size();

        tvPrevRoom.setText(rooms.get(prevIndex).roomName);
        tvCurrentRoom.setText(rooms.get(position).roomName);
        tvNextRoom.setText(rooms.get(nextIndex).roomName);
    }
}
