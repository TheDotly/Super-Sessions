package com.hionz.supersessions.Common;

import com.hionz.supersessions.SaveData.ConfigMatrixSD;
import com.hionz.supersessions.Types.SessionTimes;
import net.minecraft.world.level.saveddata.SavedData;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;


public class ConfigMatrix {
    private static ConfigMatrix instance = null;

    private int session_count = 0;


    public final static int d_session_max_count = 20;
    // session length (0 means infinite sessions or until admin calls it)
    // default is 4 hours
    public final static int d_session_length_sec = 14400;
    // 0 means infinite session time
    public final static int d_overtime_session_length_sec = 0;

    // Overtime is now where players die
    public final static int d_player_lives = 5;

    public final static int d_break_length_sec = 1800;

    // CONFIG
    // max normal sessions
    private int session_max_count = 20;
    // session length (0 means infinite sessions or until admin calls it)
    // default is 4 hours
    private int session_length_sec = 14400;
    // 0 means infinite session time
    private int overtime_session_length_sec = 0;

    // Overtime is now where players die
    private int player_lives = 5;

    private int break_length_sec = 1800;

    private int break_max_count = 1;

    private List<SessionTimes> times = new ArrayList<>();

    public static ConfigMatrix getInstance() {
        if(instance == null) {
            instance = new ConfigMatrix();
        }

        return instance;
    }

    public static void DEFAULT() {
        var i = getInstance();

        i.session_count = 0;
        i.session_max_count = d_session_max_count;
        i.session_length_sec = d_session_length_sec;
        i.overtime_session_length_sec = d_overtime_session_length_sec;
        i.player_lives = d_player_lives;
        i.break_length_sec = d_break_length_sec;
        i.times = new ArrayList<>();
        if(ConfigMatrixSD.getInstance() != null) {
            ConfigMatrixSD.getInstance().makeDirty();
        }
    }

    public static void LOAD(
            int SessionCount,
            int SessionMaxCount,
            int SessionLength,
            int OvertimeLength,
            int PlayerLives,
            int BreakLength,
            int MaxBreaks
    ) {
        var i = getInstance();

        i.session_count = SessionCount;
        i.session_max_count = SessionMaxCount;
        i.session_length_sec = SessionLength;
        i.overtime_session_length_sec = OvertimeLength;
        i.player_lives = PlayerLives;
        i.break_length_sec = BreakLength;
        i.break_max_count = MaxBreaks;

        if(ConfigMatrixSD.getInstance() != null) {
            ConfigMatrixSD.getInstance().makeDirty();
        }
    }

    public static void LOAD_TIMES (
            String[] ses_times
    ) {

        var i = getInstance();
        i.times = new ArrayList<>();
        for(String s : ses_times) {
            SessionTimes t = new SessionTimes(s);

            i.times.add(t);
        }
    }

    public static int getBreakLength() {
        return getInstance().break_length_sec;
    }

    public static void setBreakLength(int break_length) {
        if(break_length == 0) return;
        getInstance().break_length_sec = break_length;
        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static int getSession() {
        return getInstance().session_count;
    }

    public static void incrementSessionCount() {
        getInstance().session_count++;
        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static int getSessionLength() {
        return getInstance().session_length_sec;
    }

    public static int getOvertimeLength() {
        return getInstance().overtime_session_length_sec;
    }

    public static void setSessionLength(int SessionLength) {
        getInstance().session_length_sec = SessionLength;
        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static void setOvertimeLength(int Overtime) {
        getInstance().overtime_session_length_sec = Overtime;
        ConfigMatrixSD.getInstance().makeDirty();
        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static int getMaxSessions() {
        return getInstance().session_max_count;
    }

    public static void setMaxSessions(int MaxSessions) {
        getInstance().session_max_count = MaxSessions;

        if(getInstance().session_max_count < 0) {
            getInstance().session_max_count = 0;
        }
        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static int getMaxLives() {
        return getInstance().player_lives;
    }

    public static void setMaxLives(int Lives) {
        getInstance().player_lives = Lives;

        if(getInstance().player_lives < 1) {
            getInstance().player_lives = 1;
        }

        ConfigMatrixSD.getInstance().makeDirty();
    }


    public static String ToSesReadableTime() {
        if(getInstance().session_length_sec == 0) {
            return "INFINITY ∞";
        }

        int all_seconds = getInstance().session_length_sec;

        int sec = all_seconds % 60;
        int all_min = all_seconds / 60;
        int min = all_min % 60;
        int hours = all_min / 60;

        return String.format("%02d:%02d:%02d",hours,min,sec);
    }

    public static String ToOvertimeReadableTime() {
        if(getInstance().overtime_session_length_sec == 0) {
            return "INFINITY ∞";
        }

        int all_seconds = getInstance().overtime_session_length_sec;

        int sec = all_seconds % 60;
        int all_min = all_seconds / 60;
        int min = all_min % 60;
        int hours = all_min / 60;

        return String.format("%02d:%02d:%02d",hours,min,sec);
    }

    public static String ToBreakReadableTime() {
        int all_seconds = getInstance().break_length_sec;

        int sec = all_seconds % 60;
        int all_min = all_seconds / 60;
        int min = all_min % 60;
        int hours = all_min / 60;

        return String.format("%02d:%02d:%02d",hours,min,sec);
    }

    public static String getSerialised() {
        var i = getInstance();
        return i.session_count + ";" + i.session_max_count + ";" + i.session_length_sec + ";" + i.overtime_session_length_sec + ";" + i.player_lives + ";" + i.break_length_sec + ";" + i.break_max_count;
    }

    // Time Options
    public static void addTime(SessionTimes time) {
        for(SessionTimes t : getInstance().times) {
            if(t.equal(time)) return;
        }
        getInstance().times.add(time);
        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static void removeTime(SessionTimes time) {
        var i = getInstance();

        i.times.removeIf(t -> t.equal(time));

        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static List<SessionTimes> getTimes() {
        return getInstance().times;
    }

    public static List<String> getAllTimes() {
        List<String> alltime = new ArrayList<>();

        for(SessionTimes t : getInstance().times) {
            alltime.add(t.serialise());
        }

        return alltime;
    }

    public static int getMaxBreaks() {
        return getInstance().break_max_count;
    }

    public static void setMaxBreaks(int max_breaks) {
        if(max_breaks <= 0) {
            return;
        }

        getInstance().break_max_count = max_breaks;

        ConfigMatrixSD.getInstance().makeDirty();
    }

    public static boolean shouldStart(){
        ZonedDateTime now  = ZonedDateTime.now(ZoneOffset.UTC);

        java.time.DayOfWeek day = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();

        List<SessionTimes> todaysTimes = getTimes().stream()
                .filter(t -> t.getDayUTC() == day)
                .sorted(Comparator.comparingInt(SessionTimes::getTime))
                .toList();

        boolean shouldStart = todaysTimes.stream()
                .anyMatch(t ->
                        t.getTime() / 100 == now.getHour() &&
                        t.getTime() % 100 == now.getMinute());

        return shouldStart;
    }
}
