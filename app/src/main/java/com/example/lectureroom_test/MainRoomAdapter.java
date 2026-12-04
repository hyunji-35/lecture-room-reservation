package com.example.lectureroom_test;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainRoomAdapter extends RecyclerView.Adapter<MainRoomAdapter.RoomViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(MainRoom room);
    }

    private List<MainRoom> roomList;
    private final OnRoomClickListener listener;

    public MainRoomAdapter(List<MainRoom> roomList, OnRoomClickListener listener) {
         this.roomList = roomList;
         this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        MainRoom room = roomList.get(position);
        int statusColor = ContextCompat.getColor(holder.itemView.getContext(), room.getStatus().colorRes);

        holder.tvRoomName.setText(room.getRoomName());
        holder.tvLocation.setText(room.getFloor());
        holder.tvState.setText(room.getStatus().label);
        holder.tvState.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.black));
        holder.ivState.setColorFilter(statusColor);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoomClick(room);
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvLocation, tvState;
        ImageView ivState;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvState = itemView.findViewById(R.id.tvState);
            ivState = itemView.findViewById(R.id.ivState);
        }
    }
}