package com.example.lectureroom_test;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

// 커스텀 디자인 토스트로 통일해서 띄우는 유틸
public final class ToastUtils {

    private ToastUtils() {}

    public static void show(Context context, String message) {
        View layout = LayoutInflater.from(context).inflate(R.layout.toast_custom, null);
        TextView tvMessage = layout.findViewById(R.id.tvToastMessage);
        tvMessage.setText(message);

        Toast toast = new Toast(context.getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }
}
