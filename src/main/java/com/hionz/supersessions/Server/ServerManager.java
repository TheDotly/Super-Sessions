package com.hionz.supersessions.Server;

import net.minecraft.server.MinecraftServer;
import static com.hionz.supersessions.SuperSessions.LOGGER;

public class ServerManager {
    private static ServerManager instance;
    private final MinecraftServer server;

    private ServerManager(MinecraftServer server) {
        this.server = server;

        LOGGER.info("SessionManager Created");
    }

    public static void Initialise(MinecraftServer server) {
        instance = new ServerManager(server);
    }
}
