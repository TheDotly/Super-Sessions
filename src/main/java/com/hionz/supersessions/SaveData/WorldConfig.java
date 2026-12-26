package com.hionz.supersessions.SaveData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WorldConfig {
    public static final  String FILE_NAME = "super_sessions.dat";

    public static boolean isSetup(MinecraftServer server) {
        Path path = server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);

        if(!Files.exists(path)) return false;

        try {
            CompoundTag tag = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
            return tag.getBoolean("setup");
        }catch (IOException e) {
            throw new RuntimeException("Failed to read world config", e);
        }
    }

    public static void setSetup(MinecraftServer server, boolean setup) {
        Path path = server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);

        CompoundTag tag = new CompoundTag();
        tag.putBoolean("setup", setup);

        try {
            NbtIo.writeCompressed(tag, path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save world config", e);
        }
    }
}
