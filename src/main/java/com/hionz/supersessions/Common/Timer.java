package com.hionz.supersessions.Common;

import java.sql.Time;

public class Timer {
    private int time_remaining_ticks = 0;

    private boolean running = false;

    public void setTime(int time) {
        time_remaining_ticks = time * 20;
    }

    public void addTime(int seconds) {
        time_remaining_ticks += (seconds * 20);
    }

    public void removeTime(int seconds) {
        time_remaining_ticks -= (seconds * 20);
    }

    public int getTime() {
        return time_remaining_ticks / 20;
    }

    public String getReadableTime() {
        int sec = getTime();

        int finalSec = sec%60;
        int min = sec/60;
        int finalmin = min%60;
        int hour = min/60;

        return String.format("%02d:%02d:%02d", hour, finalmin, finalSec);
    }

    // Update 20 ticks a second
    public void update() {
        if(running) {
            time_remaining_ticks--;

            if(time_remaining_ticks < 0) {
                time_remaining_ticks = 0;
                running = false;
            }

        }
    }

    public boolean getPaused() {
        return running && time_remaining_ticks != 0;
    }

    public void Pause() {
        running = false;
    }

    public void Start() {
        if(time_remaining_ticks == 0) return;
        running = true;
    }

    public boolean getFinished() {
        return running && time_remaining_ticks == 0;
    }

    public String serialise() {
        return time_remaining_ticks +";"+running;
    }

    public Timer() {}
    public Timer(String deserialise) {
        if(deserialise.isEmpty()) return;
        String[] parts = deserialise.split(";",2);

        time_remaining_ticks = Integer.parseInt(parts[0]);
        running = Boolean.parseBoolean(parts[1]);
    }

}
