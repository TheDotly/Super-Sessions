package com.hionz.supersessions.Common;

import com.hionz.supersessions.Helpers.ChatHelpers;
import com.hionz.supersessions.SaveData.PlayerData;
import com.hionz.supersessions.Types.Position;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import static com.hionz.supersessions.SuperSessions.LOGGER;

import java.util.UUID;

public class SessionPlayer {
    private final MinecraftServer server;
    private final UUID uuid;
    private final ServerPlayer player;

    private int deaths = 0;
    private int overtime_deaths = 0;

    private Position position;



    public void setPlayerTeam(){
        ChatFormatting colour = ChatHelpers.getLifeColour(overtime_deaths, ConfigMatrix.getMaxLives());

        Scoreboard scoreboard = server.getScoreboard();

        String teamName = switch (colour) {
            case GREEN -> "ss_green";
            case DARK_GREEN -> "ss_d_green";
            case YELLOW -> "ss_yellow";
            case GOLD -> "ss_d_yellow";
            case RED -> "ss_red";
            case DARK_RED -> "ss_d_red";
            default -> "ss_eliminated";
        };
        LOGGER.info(teamName);

        PlayerTeam team = scoreboard.getPlayerTeam(teamName);
        if(team == null) {
            LOGGER.error("Could not find team " + team);
            return;
        }

        scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
    }

    public void ResetLives() {
        overtime_deaths = 0;
        deaths = 0;
        setPlayerTeam();
        Save();
    }

    public SessionPlayer(MinecraftServer server, ServerPlayer player) {
        this.server = server;
        this.uuid = player.getUUID();
        this.player = player;

        BlockPos spawn = server.overworld().getSharedSpawnPos();

        double x = spawn.getX() + 0.5;
        double y = spawn.getY();
        double z = spawn.getZ() + 0.5;

        ResourceLocation dim = server.overworld().dimension().location();

        position = new Position(dim.toString(), x, y, z, 0,0);

        Load();

        setPlayerTeam();
    }

    public MinecraftServer getServer(){
        return server;
    }

    public UUID getUUID() {
        return uuid;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getDeaths() {
        return deaths;
    }

    public int getOvertimeDeaths() {
        return overtime_deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public void setOvertimeDeaths(int deaths){
        this.overtime_deaths = deaths;
    }

    public void Destroy() {
        PlayerData.save(this);
    }
    public void Save() {
        Entity entity = player.getVehicle() != null
                ? player.getVehicle()
                : player;


        position = new Position(
                entity.level().dimension().location().toString(),
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                entity.getYRot(),
                entity.getXRot()
        );

        PlayerData.save(this);
    }

    public void Load() {
        PlayerData.load(this);
    }
}
