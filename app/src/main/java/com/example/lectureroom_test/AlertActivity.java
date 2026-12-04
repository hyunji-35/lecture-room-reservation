package com.example.lectureroom_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class AlertActivity extends BaseActivity{

    ImageView ivBack;
    RecyclerView rvNotifications;
    TextView tvEmpty;
    NotificationAdapter adapter;
    List<AppNotification> notifications = new ArrayList<>();

    private ListenerRegistration listenerRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alert);
        setupBottomNav(NavTab.HOME);

        ivBack = findViewById(R.id.ivBack);
        rvNotifications = findViewById(R.id.rvNotifications);
        tvEmpty = findViewById(R.id.tvEmpty);

        ivBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(notifications);
        rvNotifications.setAdapter(adapter);

        String studentId = UserSession.getInstance().getStudentId();
        listenerRegistration = NotificationRepository.getInstance().listenForStudent(studentId, list -> {
            notifications.clear();
            notifications.addAll(list);
            adapter.notifyDataSetChanged();
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    protected void onPause() {
        super.onPause();

        List<String> unreadIds = new ArrayList<>();
        for (AppNotification n : notifications) {
            if (!n.isRead()) unreadIds.add(n.getId());
        }
        NotificationRepository.getInstance().markAsRead(unreadIds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}