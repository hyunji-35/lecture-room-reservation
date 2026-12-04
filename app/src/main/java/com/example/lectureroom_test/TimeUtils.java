package com.example.lectureroom_test;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

// 앱 전체 '오늘/지금' 기준을 한국 표준시(KST)로 고정하는 유틸
public final class TimeUtils {

    public static final TimeZone KST = TimeZone.getTimeZone("GMT+09:00");

    private TimeUtils() {}

    public static Calendar nowInKst() {
        return Calendar.getInstance(KST);
    }

    public static String todayDateKst() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        sdf.setTimeZone(KST);
        return sdf.format(new Date());
    }

    public static long todayMinDateMillisForPicker() {
        Calendar kstNow = nowInKst();
        Calendar local = Calendar.getInstance();
        local.set(kstNow.get(Calendar.YEAR), kstNow.get(Calendar.MONTH), kstNow.get(Calendar.DAY_OF_MONTH),
                0, 0, 0);
        local.set(Calendar.MILLISECOND, 0);
        return local.getTimeInMillis();
    }
}
