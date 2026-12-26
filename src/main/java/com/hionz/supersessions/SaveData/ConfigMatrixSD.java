package com.hionz.supersessions.SaveData;

import com.hionz.supersessions.Common.ConfigMatrix;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import static com.hionz.supersessions.SuperSessions.LOGGER;

public class ConfigMatrixSD extends SavedData {
    public static ConfigMatrixSD instance;

    public static final SavedData.Factory<ConfigMatrixSD> FACTORY =
            new SavedData.Factory<>(
                    ConfigMatrixSD::new,
                    ConfigMatrixSD::load,
                    null
            );

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries){
        LOGGER.info("SAVING CONFIG");
        tag.putInt("currentSession", ConfigMatrix.getSession());
        tag.putInt("sessionMax", ConfigMatrix.getMaxSessions());
        tag.putInt("sessionLength", ConfigMatrix.getSessionLength());
        tag.putInt("overtimeLength", ConfigMatrix.getOvertimeLength());
        tag.putInt("playerLives", ConfigMatrix.getMaxLives());
        tag.putInt("breakLength", ConfigMatrix.getBreakLength());
        tag.putInt("breakMax", ConfigMatrix.getMaxBreaks());
        ListTag list = new ListTag();

        for (String s : ConfigMatrix.getAllTimes()) {
            LOGGER.info(s);
            list.add((StringTag.valueOf(s)));
        }

        tag.put("times", list);
        return tag;
    }

    public ConfigMatrixSD() {
        ConfigMatrix.DEFAULT();
    }

    public static ConfigMatrixSD load(CompoundTag tag, HolderLookup.Provider registries){
        ConfigMatrixSD data = new ConfigMatrixSD();
        ConfigMatrix.LOAD(
                tag.getInt("currentSession"),
                tag.getInt("sessionMax"),
                tag.getInt("sessionLength"),
                tag.getInt("overtimeLength"),
                tag.getInt("playerLives"),
                tag.getInt("breakLength"),
                tag.getInt("breakMax")
        );

        ListTag list = tag.getList("times", StringTag.TAG_STRING);

        String[] times = new String[list.size()];

        for (int i = 0; i < list.size(); i++) {
            times[i] = list.getString(i);
            LOGGER.info(list.getString(i));
        }

        ConfigMatrix.LOAD_TIMES(times);
        instance = data;
        return data;
    }

    public static boolean exists(MinecraftServer server) {
        return server.overworld().getDataStorage().get(FACTORY, "super_sessions_config") != null;
    }

    public static void setup(MinecraftServer server) {
        instance = server.overworld()
                .getDataStorage()
                .computeIfAbsent(FACTORY, "super_sessions_config");
    }

    public static ConfigMatrixSD getInstance() {
        return instance;
    }

    public void makeDirty(){
        setDirty();
    }
}
