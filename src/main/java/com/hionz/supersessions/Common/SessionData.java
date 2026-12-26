package com.hionz.supersessions.Common;

import com.hionz.supersessions.Types.SessionState;

public class SessionData {
    public boolean hasSession = false;
    public int session_id = 0;
    public SessionState sessionState = SessionState.ONLINE;
    public String session_timer = "";
    public String overtime_timer = "";
    public String break_timer = "";
    public String end_timer = "";

    public boolean session_inf = false;
    public boolean overtime_inf = false;
}
