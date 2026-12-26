package com.hionz.supersessions.SaveData;

import com.hionz.supersessions.Common.GameManager;
import com.hionz.supersessions.Common.SessionPlayer;
import com.hionz.supersessions.Types.Position;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.rmi.registry.Registry;

public class PlayerData {
    private static Path getPath(SessionPlayer player) {
        return player.getServer().getWorldPath(LevelResource.ROOT).resolve("super_sessions").resolve("players").resolve(player.getUUID() + ".dat");
    }

    public static void save(SessionPlayer player) {
        Path path = getPath(player);

        Position pos = player.getPosition();

        CompoundTag tag = new CompoundTag();

        tag.putDouble("pos_x", pos.getX());
        tag.putDouble("pos_y", pos.getY());
        tag.putDouble("pos_z", pos.getZ());
        tag.putFloat("pos_yaw", pos.getYaw());
        tag.putFloat("pos_pitch", pos.getPitch());
        tag.putString("pos_dim", pos.getLevel());

        tag.putInt("deaths", player.getDeaths());
        tag.putInt("ot_deaths", player.getOvertimeDeaths());

        try {
            Files.createDirectories(path.getParent());
            NbtIo.writeCompressed(tag, path);
        } catch (IOException e){
            throw new RuntimeException("Failed to save player data", e);
        }

    }

    public static void load(SessionPlayer player){
        Path path = getPath(player);

        if(!Files.exists(path)){
            return;
        }

        try {
            CompoundTag tag = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());

            double x = tag.getDouble("pos_x");
            double y = tag.getDouble("pos_y");
            double z = tag.getDouble("pos_z");
            float yaw = tag.getFloat("pos_yaw");
            float pitch = tag.getFloat("pos_pitch");

            String dimID = tag.getString("pos_dim");


            Position pos = new Position(dimID,x,y,z,yaw,pitch);
            player.setPosition(pos);
            player.setDeaths(tag.getInt("deaths"));
            player.setOvertimeDeaths(tag.getInt("ot_deaths"));
        } catch (IOException e){
            throw new RuntimeException("Failed to Load Player data", e);
        }
    }
}
