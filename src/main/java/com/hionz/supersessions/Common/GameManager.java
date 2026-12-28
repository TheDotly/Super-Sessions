package com.hionz.supersessions.Common;

import com.hionz.supersessions.Network.SessionDataPayload;
import com.hionz.supersessions.SaveData.WorldConfig;
import com.hionz.supersessions.Subscribers.ServerEvents;
import com.hionz.supersessions.Types.Position;
import com.hionz.supersessions.Types.SessionState;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.hionz.supersessions.SuperSessions.LOGGER;

import java.time.DayOfWeek;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;

public class GameManager {
    private static GameManager instance;

    private Session activeSession;
    private final MinecraftServer server;

    private Map<UUID,SessionPlayer> players = new HashMap();

    private static void createTeam(
            Scoreboard scoreboard,
            String name,
            ChatFormatting colour
    ) {
        PlayerTeam team = scoreboard.getPlayerTeam(name);

        if(team == null) {
            team = scoreboard.addPlayerTeam(name);
        }

        team.setColor(colour);
    }

    public void resetPlayerLives(ServerPlayer player) {
        SessionPlayer p = players.get(player.getUUID());
        if(p == null) return;

        p.ResetLives();
        p.setPlayerTeam();
    }

    public void updatePlayerScore(ServerPlayer player) {
        SessionPlayer p = players.get(player.getUUID());
        if(p == null) return;
        p.setPlayerTeam();
    }

    public GameManager(MinecraftServer server) {
        this.server = server;
        instance = this;

        if(!WorldConfig.isSetup(server)) {
            Setup();
        }

        Scoreboard scoreboard = server.getScoreboard();
        createTeam(scoreboard, "ss_blue", ChatFormatting.AQUA);

        createTeam(scoreboard, "ss_green", ChatFormatting.GREEN);
        createTeam(scoreboard, "ss_d_green", ChatFormatting.DARK_GREEN);

        createTeam(scoreboard, "ss_yellow", ChatFormatting.YELLOW);
        createTeam(scoreboard, "ss_d_yellow", ChatFormatting.GOLD);

        createTeam(scoreboard, "ss_red", ChatFormatting.RED);
        createTeam(scoreboard, "ss_d_red", ChatFormatting.DARK_RED);

        createTeam(scoreboard, "ss_eliminated", ChatFormatting.GRAY);

        for(ServerPlayer player : server.getPlayerList().getPlayers()){
            SessionPlayer p = new SessionPlayer(server, player);
            players.put(p.getUUID(), p);

            p.Save();
            player.setGameMode(GameType.SPECTATOR);
        }
    }

    public static GameManager getInstance() {
        return instance;
    }

    public void SetToSpectator() {
        for(ServerPlayer player : server.getPlayerList().getPlayers()){
            SessionPlayer p = players.get(player.getUUID());
            if( p != null) {
                p.Save();
            }
            player.setGameMode(GameType.SPECTATOR);

            player.server.getCommands().sendCommands(player);
        }
    }

    public Session getSession() {
        return activeSession;
    }

    public SessionPlayer getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public void SetToGamemode(GameType type) {
        for(ServerPlayer player : server.getPlayerList().getPlayers()){
            SessionPlayer p = players.get(player.getUUID());

            if(p == null) {
                continue;
            }

            p.Load();

            if(p.getOvertimeDeaths() >= ConfigMatrix.getMaxLives()){
                continue;
            }


            String dimID = p.getPosition().getLevel();

            ResourceLocation location = ResourceLocation.parse(dimID);

            ResourceKey<Level> dim = ResourceKey.create(
                    Registries.DIMENSION,
                    location
            );

            ServerLevel level = server.getLevel(dim);

            if(level == null) {
                level = server.overworld();
            }

            player.teleportTo(
                    level,
                    p.getPosition().getX(),
                    p.getPosition().getY(),
                    p.getPosition().getZ(),
                    p.getPosition().getYaw(),
                    p.getPosition().getPitch()
            );

            player.setGameMode(type);
        }
    }

    public void SetToSurvival() {
        SetToGamemode(GameType.SURVIVAL);
    }

    public MinecraftServer getServer() {
        return server;
    }

    public void PlayerJoined(ServerPlayer player) {
        UUID uuid = player.getUUID();

        if(players.containsKey(uuid)) return;

        SessionPlayer p = new SessionPlayer(server, player);
        players.put(uuid, p);


        if(activeSession == null && player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
            p.Save();
            player.setGameMode(GameType.SPECTATOR);
        }

        if(activeSession != null && activeSession.getState() == SessionState.ENDING) {
            player.setGameMode(GameType.SPECTATOR);
        }

        if(activeSession != null && activeSession.getState() == SessionState.BREAK){
            player.setGameMode(GameType.SPECTATOR);
        }

        if(activeSession != null && (activeSession.getState() == SessionState.ONLINE || activeSession.getState() == SessionState.OVERTIME)) {
            Position pos = p.getPosition();

            String dimID = pos.getLevel();

            if(dimID.isEmpty()) {
                dimID = server.overworld().dimension().location().toString();
            }

            ResourceLocation location = ResourceLocation.parse(dimID);

            ResourceKey<Level> dim = ResourceKey.create(
                    Registries.DIMENSION,
                    location
            );

            ServerLevel level = server.getLevel(dim);

            if(level == null) {
                level = server.overworld();
            }

            player.teleportTo(
                    level,
                    pos.getX(),pos.getY(),pos.getZ(),
                    pos.getYaw(),pos.getPitch()
            );

            player.setGameMode(GameType.SURVIVAL);

        }
    }

    public void PlayerLeft(ServerPlayer player) {
        SessionPlayer p = players.remove(player.getUUID());
        if(p == null) return;
        p.Destroy();
    }

    public boolean hasActiveSession() {
        return activeSession != null;
    }

    public void StartSession() {
        activeSession = new Session(server);

        for (SessionPlayer p : players.values()){
            p.setPlayerTeam();
        }
    }

    public void StopSession() {
        if(activeSession == null) return;
        activeSession.Destroy();
        activeSession = null;
    }

    public void CallForBreak(ServerPlayer player) {
        if(activeSession == null) return;
        activeSession.CallBreak(player);
    }



    public void Update() {
        if(ConfigMatrix.shouldStart() && activeSession == null){

            StartSession();
        }

         if(activeSession != null) {
             activeSession.Update();
         }

         if(server.getTickCount() % 20 == 0) {
             SessionData data = new SessionData();
             data.hasSession = activeSession != null;

             data.session_inf = ConfigMatrix.getSessionLength() == 0;
             data.overtime_inf = ConfigMatrix.getOvertimeLength() == 0;
             if(activeSession != null) {
                 data.session_id = activeSession.getSessionID();
                 data.sessionState = activeSession.getState();
                 data.session_timer = activeSession.getPrettyTimeSession();
                 data.break_timer = activeSession.getPrettyTimeBreak();
                 data.end_timer = activeSession.getPrettyTimeEnd();
                 data.overtime_timer = activeSession.getPrettyTimeOvertime();
             }
             PacketDistributor.sendToAllPlayers(
                     new SessionDataPayload(
                             data
                     )
             );
         }
    }

    public void EndBreak() {
        if(activeSession == null) return;
        activeSession.EndBreak();
    }

    public String BreakVote() {
        if(activeSession == null) {
            return "No active session";
        }
        return "Break " + activeSession.PrettyBreak();
    }

    public void PlayerDeath(ServerPlayer player) {
        SessionPlayer p = players.get(player.getUUID());

        if(p == null) {
            return;
        }

        p.setDeaths(p.getDeaths() + 1);

        p.setPlayerTeam();

        BlockPos bp;
        String dimID = player.getRespawnDimension().location().toString();

        if(dimID.isEmpty()) {
            dimID = server.overworld().dimension().location().toString();
        }

        if(player.getRespawnPosition() == null) {
            dimID = server.overworld().dimension().location().toString();
            bp = server.overworld().getSharedSpawnPos();
        } else {
            bp = player.getRespawnPosition();
        }

        Position pos = new Position(
            dimID,
            bp.getX(), bp.getY(), bp.getZ(),
                0,0
        );

        Position old = p.getPosition();

        p.setPosition(pos);

        ResourceLocation location = ResourceLocation.parse(dimID);

        ResourceKey<Level> dim = ResourceKey.create(
                Registries.DIMENSION,
                location
        );

        ServerLevel level = server.getLevel(dim);

        if(level == null) {
            level = server.overworld();
        }

        player.teleportTo(
                level,
                p.getPosition().getX(),
                p.getPosition().getY(),
                p.getPosition().getZ(),
                p.getPosition().getYaw(),
                p.getPosition().getPitch()
        );


        if(activeSession != null && activeSession.getState() == SessionState.OVERTIME) {
            p.setOvertimeDeaths(p.getOvertimeDeaths() + 1);
            EntityType.LIGHTNING_BOLT.spawn(level, BlockPos.containing(old.getX(), old.getY(), old.getZ()), MobSpawnType.MOB_SUMMONED);

            if(p.getOvertimeDeaths() >= ConfigMatrix.getMaxLives()) {
                player.setGameMode(GameType.SPECTATOR);
                player.connection.send(
                        new ClientboundSetTitleTextPacket(
                                Component.literal("ELIMINATED")
                                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                        )
                );

                player.connection.send(
                        new ClientboundSetSubtitleTextPacket(
                                Component.literal("Thank You For Playing")
                                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                        )
                );

                player.connection.send(
                        new ClientboundSetTitlesAnimationPacket(
                                10,
                                60,
                                10
                        )
                );
            }
        }

        p.Save();
    }

    public void Setup() {
        WorldConfig.setSetup(server, true);
    }

    public void DeSetup() {
        WorldConfig.setSetup(server, false);
        Destroy();
    }

    public void Destroy() {
        if(activeSession != null) {
            activeSession.Destroy();
        }

        for(SessionPlayer player : players.values()) {
            player.Save();
            player.Destroy();
        }
        instance = null;
    }
}
