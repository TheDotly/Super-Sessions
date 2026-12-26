package com.hionz.supersessions.Client;

import com.hionz.supersessions.Common.SessionData;

public class SessionClientData {
    private static SessionData data;

    public static void setSessionData(SessionData ndata) {
        data = ndata;
    }

    public static SessionData getData() {
        return data;
    }
}
