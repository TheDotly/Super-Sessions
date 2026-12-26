package com.hionz.supersessions.Types;

import java.time.DayOfWeek;

public class SessionTimes {
    public enum DayOfWeek {
        Monday,
        Tuesday,
        Wednesday,
        Thursday,
        Friday,
        Saturday,
        Sunday
    }
    private int time_24hour;
    private DayOfWeek day;

    public static boolean validateTime(int time_24hour) {
        int hours = time_24hour/100;
        int min = time_24hour % 100;

        if(hours < 0 || hours > 23 || min < 0 || min > 59) {
            return  false;
        }

        return  true;
    }

    /// Takes 24 hour time
    public void setTime(int time_24hour){
        if(validateTime(time_24hour)) {
            this.time_24hour = time_24hour;
        }
    }

    public void setDate(DayOfWeek day) {
        this.day = day;
    }

    public SessionTimes() {
        time_24hour = 0;
        day = DayOfWeek.Monday;
    }

    public SessionTimes(int time_24hour, DayOfWeek day) {
        setTime(time_24hour);
        setDate(day);
    }

    public SessionTimes(String serialised){
        var str = serialised.split(":");
        int time = Integer.parseInt(str[0]);
        if(!validateTime(time)) time = 0;

        DayOfWeek d = DayOfWeek.valueOf(str[1]);

        time_24hour = time;
        day = d;
    }

    public String serialise() {
        return time_24hour+":"+day;
    }

    public int getTime() {
        return time_24hour;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public java.time.DayOfWeek getDayUTC() {
        java.time.DayOfWeek d = null;

        switch (this.day){
            case Monday -> {
                d = java.time.DayOfWeek.MONDAY;
                break;
            }
            case Tuesday -> {
                d = java.time.DayOfWeek.TUESDAY;
                break;
            }
            case Wednesday -> {
                d = java.time.DayOfWeek.WEDNESDAY;
                break;
            }
            case Thursday -> {
                d = java.time.DayOfWeek.THURSDAY;
                break;
            }
            case Friday -> {
                d = java.time.DayOfWeek.FRIDAY;
                break;
            }
            case Saturday -> {
                d = java.time.DayOfWeek.SATURDAY;
                break;
            }
            case Sunday -> {
                d = java.time.DayOfWeek.SUNDAY;
                break;
            }
        }

        return d;
    }

    public String getTimeString() {
        int hours = time_24hour/100;
        int min = time_24hour % 100;

        return String.format("%02d:%02d",hours,min);
    }

    public String getDayString() {
        return String.format("%-10s",day.name());
    }

    public boolean equal(SessionTimes time) {
        return time.getTime() == getTime() && time.getDay() == getDay();
    }
}
