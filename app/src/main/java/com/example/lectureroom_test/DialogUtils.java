package com.example.lectureroom_test;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

// 앱 다이얼로그 배경(dim) 스타일을 통일하기 위한 유틸
public final class DialogUtils {

    private DialogUtils() {}

    public static Dialog buildDimmedDialog(Activity activity, View dialogView) {
        return buildDimmedDialog(activity, dialogView, Gravity.CENTER, ViewGroup.LayoutParams.WRAP_CONTENT,
                activity.getColor(R.color.dialog_dim));
    }

    public static Dialog buildDimmedBottomSheetDialog(Activity activity, View dialogView) {
        return buildDimmedDialog(activity, dialogView, Gravity.BOTTOM, ViewGroup.LayoutParams.MATCH_PARENT,
                activity.getColor(R.color.dialog_dim_share_write));
    }

    private static Dialog buildDimmedDialog(Activity activity, View dialogView, int cardGravity, int cardWidth,
                                             int dimColor) {
        FrameLayout wrapper = new FrameLayout(activity);
        wrapper.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        wrapper.setBackgroundColor(dimColor);

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(
                cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT, cardGravity);
        wrapper.addView(dialogView, cardParams);

        Dialog dialog = new Dialog(activity, R.style.ReserveConfirmDialogTheme);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(wrapper);
        dialog.setCancelable(true);

        dialogView.setClickable(true);
        wrapper.setOnClickListener(v -> dialog.dismiss());

        Window window = dialog.getWindow();
        if (window != null) {

            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            WindowManager.LayoutParams lp = window.getAttributes();

            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.MATCH_PARENT;
            lp.gravity = cardGravity == Gravity.BOTTOM ? Gravity.BOTTOM : Gravity.CENTER;
            if (cardGravity != Gravity.BOTTOM) {

                lp.windowAnimations = android.R.style.Animation;
            }
            window.setAttributes(lp);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

                window.setDecorFitsSystemWindows(true);
            }
        }
        return dialog;
    }
}
