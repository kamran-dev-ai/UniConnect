package com.example.uniconnect;

public class ScheduleItem {
    public final String day;
    public final String time;
    public final String course;
    public final String room;
    public final String type;

    public ScheduleItem(String day, String time, String course, String room, String type) {
        this.day = day;
        this.time = time;
        this.course = course;
        this.room = room;
        this.type = type;
    }
}