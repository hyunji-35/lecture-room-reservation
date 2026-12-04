package com.example.lectureroom_test;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    private List<Reservation> reservationList = new ArrayList<>();

    public void setReservationList(List<Reservation> newList) {
        this.reservationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation item = reservationList.get(position);
        holder.tvCardRoom.setText(item.getRoom());
        holder.tvCardDate.setText(item.getDate());
        holder.tvCardTime.setText(item.getTime());
        holder.tvCardShared.setText(item.isShared() ? "O" : "X");
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCardRoom, tvCardDate, tvCardTime, tvCardShared;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCardRoom = itemView.findViewById(R.id.tvCardRoom);
            tvCardDate = itemView.findViewById(R.id.tvCardDate);
            tvCardTime = itemView.findViewById(R.id.tvCardTime);
            tvCardShared = itemView.findViewById(R.id.tvCardShared);
        }
    }
}
