package com.example.lectureroom_test;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {

    ImageView ivNotification;
    RecyclerView rvRooms, rvSharePosts;
    LinearLayout btnNoticeMore, btnRoomMore, btnShareMore;
    LinearLayout bannerPendingShare;
    LinearLayout rowMainLatestNotice;
    android.widget.TextView tvPendingShareText;
    android.widget.TextView tvMainLatestNotice;
    MainSharePostAdapter sharePostAdapter;
    View loadingOverlay;
    SwipeRefreshLayout swipeRefresh;

    List<MainRoom> roomList;
    MainRoomAdapter roomAdapter;

    private boolean reservationsReady = false;
    private boolean sharePostsReady = false;

    private ListenerRegistration notificationListenerRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupBottomNav(NavTab.HOME);

        ivNotification = findViewById(R.id.ivNotification);
        btnNoticeMore = findViewById(R.id.btnNoticeMore);
        btnRoomMore = findViewById(R.id.btnRoomMore);
        btnShareMore = findViewById(R.id.btnShareMore);
        bannerPendingShare = findViewById(R.id.bannerPendingShare);
        tvPendingShareText = findViewById(R.id.tvPendingShareText);
        rowMainLatestNotice = findViewById(R.id.rowMainLatestNotice);
        tvMainLatestNotice = findViewById(R.id.tvMainLatestNotice);
        loadingOverlay = findViewById(R.id.loadingOverlay);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.brand_blue);
        swipeRefresh.setOnRefreshListener(this::refreshMainScreen);

        ivNotification.setOnClickListener(v -> {
            Intent intent = new Intent(this, AlertActivity.class);
            startActivity(intent);
            finish();
        });

        View.OnClickListener goToNotice = v -> {
            Intent intent = new Intent(this, NoticeActivity.class);
            startActivity(intent);
            finish();
        };

        btnNoticeMore.setOnClickListener(goToNotice);
        findViewById(R.id.rowNoticeLabel).setOnClickListener(goToNotice);
        findViewById(R.id.cardNotice).setOnClickListener(goToNotice);

        btnRoomMore.setOnClickListener(v -> {
            Intent intent = new Intent(this, RoomTimetableActivity.class);
            startActivity(intent);
            finish();
        });

        btnShareMore.setOnClickListener(v -> {
            Intent intent = new Intent(this, ShareActivity.class);
            startActivity(intent);
            finish();
        });

        setupRoomList();
        setupSharePostList();
        awaitRepositoriesReady();
        listenForUnreadNotifications();

        renderLatestNotice();
        NoticeRepository.getInstance().addOnReadyListener(this::renderLatestNotice);
    }

    private void listenForUnreadNotifications() {
        String studentId = UserSession.getInstance().getStudentId();
        if (studentId == null) return;
        notificationListenerRegistration = NotificationRepository.getInstance()
                .listenForStudent(studentId, list -> {
                    boolean hasUnread = false;
                    for (AppNotification n : list) {
                        if (!n.isRead()) {
                            hasUnread = true;
                            break;
                        }
                    }
                    ivNotification.setImageResource(
                            hasUnread ? R.drawable.ic_new_notification : R.drawable.ic_notification);
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notificationListenerRegistration != null) {
            notificationListenerRegistration.remove();
        }
    }

    private void renderLatestNotice() {
        List<Notice> notices = NoticeRepository.getInstance().getNotices();
        if (notices.isEmpty()) {
            rowMainLatestNotice.setVisibility(View.GONE);
            return;
        }
        tvMainLatestNotice.setText(notices.get(0).getMessage());
        rowMainLatestNotice.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sharePostAdapter != null) {
            sharePostAdapter.notifyDataSetChanged();
        }
        updatePendingShareBanner();
        refreshRoomStatuses();
    }

    private void refreshRoomStatuses() {
        if (roomList == null || roomAdapter == null) return;
        for (MainRoom room : roomList) {
            room.setStatus(RoomStatusHelper.computeStatus(room.getRoomName()));
        }
        roomAdapter.notifyDataSetChanged();
    }

    private void refreshMainScreen() {
        refreshRoomStatuses();
        updatePendingShareBanner();
        renderLatestNotice();
        if (sharePostAdapter != null) {
            sharePostAdapter.notifyDataSetChanged();
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (swipeRefresh != null) {
                swipeRefresh.setRefreshing(false);
            }
        }, 400);
    }

    private void awaitRepositoriesReady() {
        ReservationRepository.getInstance().addOnReadyListener(() -> {
            reservationsReady = true;
            onRepositoryReady();
        });
        SharePostRepository.getInstance().addOnReadyListener(() -> {
            sharePostsReady = true;
            onRepositoryReady();
        });
    }

    private void onRepositoryReady() {
        if (!reservationsReady || !sharePostsReady) return;

        loadingOverlay.setVisibility(View.GONE);
        sharePostAdapter.notifyDataSetChanged();
        updatePendingShareBanner();
        refreshRoomStatuses();
    }

    private void updatePendingShareBanner() {
        ReservationDetail pending = ReservationRepository.getInstance().findPendingShareReservation();

        if (pending == null) {
            bannerPendingShare.setVisibility(View.GONE);
            return;
        }

        tvPendingShareText.setText(pending.getRoom() + "실 예약을 강의실 공유에 작성해주세요");
        bannerPendingShare.setVisibility(View.VISIBLE);
        bannerPendingShare.setOnClickListener(v -> {
            Intent intent = new Intent(this, ShareActivity.class);
            intent.putExtra(ShareActivity.EXTRA_RESERVATION_ID, pending.getId());
            startActivity(intent);
            finish();
        });
    }

    private void setupRoomList() {
        rvRooms = findViewById(R.id.rvRooms);
        rvRooms.setLayoutManager(new GridLayoutManager(this, 3));

        roomList = new ArrayList<>();
        roomList.add(new MainRoom("PC21", "2F", RoomStatusHelper.computeStatus("PC21")));
        roomList.add(new MainRoom("PC22", "2F", RoomStatusHelper.computeStatus("PC22")));
        roomList.add(new MainRoom("PC23", "2F", RoomStatusHelper.computeStatus("PC23")));
        roomList.add(new MainRoom("PC25", "2F", RoomStatusHelper.computeStatus("PC25")));
        roomList.add(new MainRoom("PC26", "2F", RoomStatusHelper.computeStatus("PC26")));
        roomList.add(new MainRoom("DX-BigData", "6F", RoomStatusHelper.computeStatus("DX-BigData")));

        roomAdapter = new MainRoomAdapter(roomList, room -> {

            Intent intent = new Intent(MainActivity.this, RoomTimetableActivity.class);
            intent.putExtra(RoomTimetableActivity.EXTRA_ROOM_NAME, room.getRoomName());
            startActivity(intent);
            finish();
        });
        rvRooms.setAdapter(roomAdapter);
    }

    private void setupSharePostList() {
        rvSharePosts = findViewById(R.id.rvSharePosts);
        rvSharePosts.setLayoutManager(new LinearLayoutManager(this));

        List<MainSharePost> postList = SharePostRepository.getInstance().getPosts();
        sharePostAdapter = new MainSharePostAdapter(postList);
        rvSharePosts.setAdapter(sharePostAdapter);
    }
}