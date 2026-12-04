package com.example.lectureroom_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NoticeActivity extends BaseActivity{

    ImageView ivBack;
    LinearLayout containerNotices;
    TextView tvNoticeUpdatedAt;

    private final SimpleDateFormat updatedAtFormat = new SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault());

    {

        updatedAtFormat.setTimeZone(TimeUtils.KST);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);
        setupBottomNav(NavTab.HOME);

        ivBack = findViewById(R.id.ivBack);
        containerNotices = findViewById(R.id.containerNotices);
        tvNoticeUpdatedAt = findViewById(R.id.tvNoticeUpdatedAt);

        ivBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        renderNotices();
        NoticeRepository.getInstance().addOnReadyListener(this::renderNotices);
    }

    private void renderNotices() {
        List<Notice> notices = NoticeRepository.getInstance().getNotices();

        containerNotices.removeAllViews();
        for (Notice notice : notices) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_notice_bullet, containerNotices, false);
            TextView tvMessage = row.findViewById(R.id.tvNoticeMessage);
            tvMessage.setText(notice.getMessage());
            containerNotices.addView(row);
        }

        if (!notices.isEmpty()) {
            tvNoticeUpdatedAt.setText(updatedAtFormat.format(notices.get(0).getTimestamp()));
        } else {
            tvNoticeUpdatedAt.setText("");
        }
    }
}