package com.example.lectureroom_test;

import android.content.Intent;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public abstract class BaseActivity extends AppCompatActivity {

    protected enum NavTab { HOME, ROOM, USER}

    protected void setupBottomNav(NavTab selectedTab) {
        View bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav == null) return;

        int blue = ContextCompat.getColor(this, R.color.brand_blue);
        int gray = ContextCompat.getColor(this, R.color.nav_gray);

        ImageView ivNavHome = bottomNav.findViewById(R.id.ivNavHome);
        ImageView ivNavRoom = bottomNav.findViewById(R.id.ivNavRoom);
        ImageView ivNavUser = bottomNav.findViewById(R.id.ivNavUser);

        ivNavHome.setColorFilter(selectedTab == NavTab.HOME ? blue : gray);
        ivNavRoom.setColorFilter(selectedTab == NavTab.ROOM ? blue : gray);
        ivNavUser.setColorFilter(selectedTab == NavTab.USER ? blue : gray);

        bottomNav.findViewById(R.id.navHome).setOnClickListener(v -> {
            if (!(this instanceof MainActivity)) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });

        bottomNav.findViewById(R.id.navRoom).setOnClickListener(v -> {
            if (!(this instanceof ReserveActivity)) {
                startActivity(new Intent(this, ReserveActivity.class));
                finish();
            }
        });
        bottomNav.findViewById(R.id.navUser).setOnClickListener(v -> {
            if (!(this instanceof MyPageActivity)) {
                startActivity(new Intent(this, MyPageActivity.class));
                finish();
            }
        });
    }
}
