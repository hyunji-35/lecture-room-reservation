package com.example.lectureroom_test;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// 조교 모드 예약 카드 리스트 어댑터 (승인 대기 / 당일 수락 내역 공용)
public class AdminPendingAdapter extends RecyclerView.Adapter<AdminPendingAdapter.ViewHolder> {

    public interface OnDecision {
        void onApprove(ReservationDetail reservation);
        void onReject(ReservationDetail reservation);
    }

    private final List<ReservationDetail> items;
    private final OnDecision listener;
    private final boolean showActions;

    public AdminPendingAdapter(List<ReservationDetail> items, OnDecision listener) {
        this(items, listener, true);
    }

    public AdminPendingAdapter(List<ReservationDetail> items, OnDecision listener, boolean showActions) {
        this.items = items;
        this.listener = listener;
        this.showActions = showActions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pending_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReservationDetail r = items.get(position);

        holder.tvRoomDate.setText(r.getRoom() + " · " + r.getDate().replace("-", "."));
        holder.tvTime.setText(r.getTimeText().replace("~", " ~ "));

        StringBuilder sb = new StringBuilder();
        for (ReservationDetail.Student s : r.getStudents()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(s.getName()).append("(").append(s.getStudentId()).append(")");
        }
        holder.tvStudents.setText(sb.toString());

        String reason = r.getReason();
        if (reason != null && !reason.trim().isEmpty()) {
            holder.tvReason.setText("사유: " + reason);
            holder.tvReason.setVisibility(View.VISIBLE);
        } else {
            holder.tvReason.setVisibility(View.GONE);
        }

        if (showActions) {
            holder.llActions.setVisibility(View.VISIBLE);
            holder.tvRejectReason.setVisibility(View.GONE);
            holder.btnApprove.setOnClickListener(v -> listener.onApprove(r));
            holder.btnReject.setOnClickListener(v -> listener.onReject(r));
        } else {

            holder.llActions.setVisibility(View.GONE);
            holder.tvRejectReason.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomDate, tvTime, tvStudents, tvReason, btnApprove, btnReject, tvRejectReason;
        LinearLayout llActions;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomDate = itemView.findViewById(R.id.tvRoomDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStudents = itemView.findViewById(R.id.tvStudents);
            tvReason = itemView.findViewById(R.id.tvReason);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            tvRejectReason = itemView.findViewById(R.id.tvRejectReason);
            llActions = itemView.findViewById(R.id.llActions);
        }
    }
}