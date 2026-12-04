package com.example.lectureroom_test;

import android.app.Application;
import android.content.Context;

// Context 없이도 시스템 알림을 띄울 수 있게 앱 전역 Context를 들고 있음
public class AppContext extends Application {

    private static Context context;

    @Override
    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        NotificationHelper.createChannel(context);
    }

    public static Context get() {
        return context;
    }
}
