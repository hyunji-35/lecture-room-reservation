package com.example.lectureroom_test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// 메인 강의실 카드 상태(수업중/사용중/비어있음) 계산 유틸
public final class RoomStatusHelper {

    private static final int[][] PERIODS = {
            {9, 0, 9, 50},
            {10, 0, 10, 50},
            {11, 0, 11, 50},
            {12, 0, 12, 50},
            {13, 0, 13, 50},
            {14, 0, 14, 50},
            {15, 0, 15, 50},
            {16, 0, 16, 50},
            {0, 0, 0, 0},
            {18, 50, 19, 35},
            {19, 40, 20, 25},
            {20, 30, 21, 15},
    };

    private static final int MAX_BREAK_MINUTES = 15;

    private static int effectiveEndMinutes(int row) {
        int end = PERIODS[row][2] * 60 + PERIODS[row][3];
        if (row + 1 < PERIODS.length) {
            int nextStart = PERIODS[row + 1][0] * 60 + PERIODS[row + 1][1];
            int gap = nextStart - end;
            if (gap >= 0 && gap <= MAX_BREAK_MINUTES) return nextStart;
        }
        return end;
    }

    private RoomStatusHelper() {}

    public static MainRoom.Status computeStatus(String roomName) {
        if (isInClass(roomName)) return MainRoom.Status.IN_CLASS;
        if (isReserved(roomName)) return MainRoom.Status.IN_USE;
        return MainRoom.Status.AVAILABLE;
    }

    private static boolean isInClass(String roomName) {
        RoomTimetable timetable = findTimetable(roomName);
        if (timetable == null) return false;

        Calendar now = TimeUtils.nowInKst();
        int col = now.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY;
        if (col < 0 || col > 4) return false;

        int nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);

        for (int row = 0; row < PERIODS.length && row < timetable.schedule.length; row++) {
            int start = PERIODS[row][0] * 60 + PERIODS[row][1];
            int end = effectiveEndMinutes(row);
            if (nowMinutes < start || nowMinutes > end) continue;

            String[] cols = timetable.schedule[row];
            if (col >= cols.length) continue;
            String cell = cols[col];
            if (cell != null && !cell.trim().isEmpty()) return true;
        }
        return false;
    }

    public static boolean isInClassAt(String roomName, String date,
                                      int startHour, int startMinute, int endHour, int endMinute) {
        RoomTimetable timetable = findTimetable(roomName);
        if (timetable == null || date == null) return false;

        int col = dayOfWeekColumn(date);
        if (col < 0 || col > 4) return false;

        int reqStart = startHour * 60 + startMinute;
        int reqEnd = endHour * 60 + endMinute;

        for (int row = 0; row < PERIODS.length && row < timetable.schedule.length; row++) {
            int periodStart = PERIODS[row][0] * 60 + PERIODS[row][1];
            int periodEnd = effectiveEndMinutes(row);

            if (reqStart >= periodEnd || reqEnd <= periodStart) continue;

            String[] cols = timetable.schedule[row];
            if (col >= cols.length) continue;
            String cell = cols[col];
            if (cell != null && !cell.trim().isEmpty()) return true;
        }
        return false;
    }

    private static int dayOfWeekColumn(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA);
            sdf.setTimeZone(TimeUtils.KST);
            Calendar cal = Calendar.getInstance(TimeUtils.KST);
            cal.setTime(sdf.parse(date));
            return cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY;
        } catch (ParseException | NullPointerException e) {
            return -1;
        }
    }

    private static boolean isReserved(String roomName) {
        String today = TimeUtils.todayDateKst();
        int nowMinutes;
        {
            Calendar now = TimeUtils.nowInKst();
            nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        }

        List<ReservationDetail> reservations = ReservationRepository.getInstance().getAll();
        for (ReservationDetail r : reservations) {
            if (r.isPast()) continue;
            if (!ReservationDetail.STATUS_APPROVED.equals(r.getStatus())) continue;
            if (!sameRoom(r.getRoom(), roomName)) continue;
            if (!today.equals(r.getDate())) continue;

            int start = r.getStartHour() * 60 + r.getStartMinute();
            int end = r.getEndHour() * 60 + r.getEndMinute();
            if (nowMinutes >= start && nowMinutes < end) return true;
        }
        return false;
    }

    private static RoomTimetable findTimetable(String roomName) {
        String normalized = normalize(roomName);
        for (RoomTimetable t : TimetableRepository.getAll()) {
            if (normalize(t.roomName).equals(normalized)) return t;
        }
        return null;
    }

    private static boolean sameRoom(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    private static String normalize(String roomName) {
        if (roomName == null) return "";
        return roomName.endsWith("실") ? roomName.substring(0, roomName.length() - 1) : roomName;
    }
}
