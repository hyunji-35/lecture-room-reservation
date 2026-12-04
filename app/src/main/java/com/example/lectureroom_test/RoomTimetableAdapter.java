package com.example.lectureroom_test;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RoomTimetableAdapter extends RecyclerView.Adapter<RoomTimetableAdapter.ViewHolder> {

    private static final String[] PERIOD_LABELS = {
            "\n1교시\n09:00\n~09:50\n",
            "\n2교시\n10:00\n~10:50\n",
            "\n3교시\n11:00\n~11:50\n",
            "\n4교시\n12:00\n~12:50\n",
            "\n5교시\n13:00\n~13:50\n",
            "\n6교시\n14:00\n~14:50\n",
            "\n7교시\n15:00\n~15:50\n",
            "\n8교시\n16:00\n~16:50\n",
            "\n\n\n\n",
            "\n12교시\n18:50\n~19:35\n",
            "\n13교시\n19:40\n~20:25\n",
            "\n14교시\n20:30\n~21:15\n",

    };

    private final List<RoomTimetable> rooms;

    public RoomTimetableAdapter(List<RoomTimetable> rooms) {
        this.rooms = rooms;
    }

    @NonNull
    @Override

    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room_timetable_page, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(rooms.get(position));
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TableLayout table;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            table = itemView.findViewById(R.id.tableTimetable);
        }

        void bind(RoomTimetable room) {

            while (table.getChildCount() > 1) {
                table.removeViewAt(1);
            }

            int rowHeight = table.getResources()
                    .getDimensionPixelSize(R.dimen.timetable_period_row_height);

            int borderPx = table.getResources()
                    .getDimensionPixelSize(R.dimen.timetable_border_width);

            for (int row = 0; row < room.schedule.length; row++) {
                TableRow tr = new TableRow(table.getContext());

                tr.setLayoutParams(new TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT,
                        rowHeight));

                TextView timeCell = new TextView(
                        table.getContext(),
                        null,
                        0,
                        R.style.period);

                timeCell.setText(PERIOD_LABELS[row]);

                TableRow.LayoutParams timeCellParams = new TableRow.LayoutParams(
                        0, TableRow.LayoutParams.MATCH_PARENT, 1f);
                timeCellParams.setMargins(0, 0, borderPx, borderPx);
                timeCell.setLayoutParams(timeCellParams);

                tr.addView(timeCell);

                for (int col = 0; col < room.schedule[row].length; col++) {
                    TextView cell = new TextView(
                            table.getContext(),
                            null,
                            0,
                            R.style.period);

                    cell.setText(room.schedule[row][col]);

                    TableRow.LayoutParams cellParams = new TableRow.LayoutParams(
                            0,
                            TableRow.LayoutParams.MATCH_PARENT,
                            1f);
                    cellParams.setMargins(0, 0, borderPx, borderPx);
                    cell.setLayoutParams(cellParams);

                    tr.addView(cell);
                }

                table.addView(tr);
            }
        }
    }
}