package com.example.lectureroom_test;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private static final int COLOR_NEW = 0xFF000000;
    private static final int COLOR_PAST = 0xFF888888;

    private final List<AppNotification> notifications;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    {

        timeFormat.setTimeZone(TimeUtils.KST);
    }

    public NotificationAdapter(List<AppNotification> notifications) {
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppNotification n = notifications.get(position);
        holder.tvMessage.setText(n.getMessage());
        holder.tvTime.setText(timeFormat.format(n.getTimestamp()));

        boolean isNew = !n.isRead();
        holder.tvMessage.setTextColor(isNew ? COLOR_NEW : COLOR_PAST);
        holder.dotNew.setVisibility(isNew ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime;
        View dotNew;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            dotNew = itemView.findViewById(R.id.dotNew);
        }
    }
}