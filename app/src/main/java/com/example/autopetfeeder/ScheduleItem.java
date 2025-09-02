package com.example.autopetfeeder;

import java.util.List;

public class ScheduleItem {
    private String key;
    private int hour;
    private int minute;
    private List<String> days;

    public ScheduleItem(String key, int hour, int minute, List<String> days) {
        this.key = key;
        this.hour = hour;
        this.minute = minute;
        this.days = days;
    }

    public String getKey() {
        return key;
    }

    public int getHour() {
        return hour;
    }

    public int getMinute() {
        return minute;
    }

    public List<String> getDays() {
        return days;
    }

    public String getDisplayText() {
        String daysStr = (days == null || days.isEmpty()) ? "No days" : String.join(", ", days);
        return String.format("%02d:%02d - %s", hour, minute, daysStr);
    }
}
