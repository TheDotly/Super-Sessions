package com.hionz.supersessions.Common;

import com.hionz.supersessions.Config;
import com.hionz.supersessions.SaveData.ConfigMatrixSD;
import com.hionz.supersessions.Types.SessionState;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import static com.hionz.supersessions.SuperSessions.LOGGER;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Session{

    private int session_id;
    private SessionState sessionState = SessionState.ONLINE;
    private Timer session_timer = new Timer();
    private Timer overtime_timer = new Timer();
    private Timer break_timer = new Timer();
    private Timer end_timer = new Timer();

    private SessionState oldState = sessionState;

    private final MinecraftServer server;

    private Set<UUID> breakVotes = new HashSet<>();

    private int breakCount = 0;


    public Session(MinecraftServer server){
        ConfigMatrix.incrementSessionCount();
        this.server = server;
        session_id = ConfigMatrix.getSession();

        session_timer.setTime(ConfigMatrix.getSessionLength());
        overtime_timer.setTime(ConfigMatrix.getOvertimeLength());
        break_timer.setTime(ConfigMatrix.getBreakLength());
        end_timer.setTime(300);

        session_timer.Start();


        if(session_id > ConfigMatrix.getMaxSessions()) {
            sessionState = SessionState.OVERTIME;
            session_timer.Pause();
            overtime_timer.Start();

            for(ServerPlayer player : server.getPlayerList().getPlayers()){
                player.connection.send(
                        new ClientboundSetTitleTextPacket(
                                Component.literal("OVERTIME")
                                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                        )
                );

                player.connection.send(
                        new ClientboundSetSubtitleTextPacket(
                                Component.literal("Lives are Limited be Careful")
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

                for(int i = 0; i < 3; i ++) {
                    int x = player.blockPosition().getX() + (int)player.getRandomX(5)+1;
                    int z = player.blockPosition().getZ() + (int)player.getRandomZ(5)+1;
                    int y = player.blockPosition().getY()+1;

                    BlockPos p = new BlockPos(x,y,z);
                    EntityType.LIGHTNING_BOLT.spawn((ServerLevel) player.level(), p , MobSpawnType.MOB_SUMMONED);
                }
            }
        }else {
            for(ServerPlayer player : server.getPlayerList().getPlayers()){
                player.connection.send(
                        new ClientboundSetTitleTextPacket(
                                Component.literal("Session Started")
                                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
                        )
                );

                player.connection.send(
                        new ClientboundSetSubtitleTextPacket(
                                Component.literal("Session: " + session_id + "/" + ConfigMatrix.getMaxSessions())
                                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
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

        GameManager.getInstance().SetToSurvival();
    }

    public void EndBreak() {
        if(sessionState != SessionState.BREAK) return;
        GameManager.getInstance().SetToSurvival();
        breakVotes = new HashSet<>();
        sessionState = oldState;
        break_timer = null;
        if(sessionState == SessionState.ONLINE) {
            session_timer.Start();
        } else if(sessionState == SessionState.OVERTIME) {
            overtime_timer.Start();
        }
    }

    public void PlayerDied(ServerPlayer player) {

    }

    public int getSessionID() {
        return session_id;
    }

    public void CallBreak(ServerPlayer player) {
        if(breakVotes.contains(player.getUUID())) {
            breakVotes.remove(player.getUUID());
        } else  {
            breakVotes.add(player.getUUID());
        }
    }

    public boolean inOvertime() {
        return sessionState == SessionState.OVERTIME || oldState == SessionState.OVERTIME;
    }

    public boolean inBreak() {
        return sessionState == SessionState.BREAK;
    }

    public String PrettyBreak() {
        return breakVotes.size() + "/" + server.getPlayerList().getPlayers().size();
    }


    public boolean CanHaveBreak() {
        return breakCount < ConfigMatrix.getMaxBreaks() || sessionState == SessionState.ENDING || sessionState == SessionState.BREAK;
    }

    public void Update() {
        if(session_timer != null) {
            session_timer.update();

        }
        if(overtime_timer != null) {
            overtime_timer.update();

        }
        if(break_timer != null) {
            break_timer.update();

        }
        if(end_timer != null) {
            end_timer.update();

        }

        if(sessionState != SessionState.BREAK &&
                server.getPlayerList().getPlayers().size() <= breakVotes.size() &&
                !server.getPlayerList().getPlayers().isEmpty() &&
                CanHaveBreak()
        ){
            oldState = sessionState;
            sessionState = SessionState.BREAK;
            breakCount++;
            session_timer.Pause();
            break_timer = new Timer();
            break_timer.setTime(ConfigMatrix.getBreakLength());
            break_timer.Start();

            MutableComponent message = Component.empty().append(Component.literal("Break Started").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            for(ServerPlayer player : server.getPlayerList().getPlayers()){
                player.sendSystemMessage(message);
            }

            GameManager.getInstance().SetToSpectator();
        }

        if(sessionState == SessionState.BREAK) {
            if(break_timer == null) {
                break_timer = new Timer();
                break_timer.setTime(ConfigMatrix.getBreakLength());
                break_timer.Start();
            }
            if(break_timer.getFinished()){
                EndBreak();
            }
        }

        if(sessionState == SessionState.ONLINE) {
            if(ConfigMatrix.getSessionLength() != 0 && session_timer.getFinished()){
                sessionState = SessionState.ENDING;
                end_timer = new Timer();
                end_timer.setTime(300);
                end_timer.Start();

                for(ServerPlayer player : server.getPlayerList().getPlayers()){
                    player.connection.send(
                            new ClientboundSetTitleTextPacket(
                                    Component.literal("SESSION ENDING")
                                            .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                            )
                    );

                    player.connection.send(
                            new ClientboundSetSubtitleTextPacket(
                                    Component.literal("Please Get to a Safe Place")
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
        }

        if(sessionState == SessionState.ENDING) {
            if(end_timer.getFinished()){
                GameManager.getInstance().StopSession();
            }
        }

        if(sessionState == SessionState.OVERTIME){
            if(ConfigMatrix.getOvertimeLength() != 0 && overtime_timer.getFinished()){
                sessionState = SessionState.ENDING;
                end_timer = new Timer();
                end_timer.setTime(300);
                end_timer.Start();
            }
        }
    }


    public SessionState getState() {
        return sessionState;
    }

    public String getPrettyTimeSession() {
        if(session_timer == null) return "00:00:00";
        return session_timer.getReadableTime();
    }

    public String getPrettyTimeBreak() {
        if(break_timer == null) return "00:00:00";
        return break_timer.getReadableTime();
    }

    public String getPrettyTimeOvertime() {
        if(overtime_timer == null) return "00:00:00";
        return overtime_timer.getReadableTime();
    }

    public String getPrettyTimeEnd() {
        if(end_timer == null) return "00:00:00";
        return end_timer.getReadableTime();
    }

    public void Destroy() {
        GameManager.getInstance().SetToSpectator();
    }
}
