package com.hionz.supersessions.Subscribers;

import com.hionz.supersessions.Common.ConfigMatrix;
import com.hionz.supersessions.Common.GameManager;
import com.hionz.supersessions.SaveData.ConfigMatrixSD;
import com.hionz.supersessions.SaveData.WorldConfig;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import static com.hionz.supersessions.SuperSessions.LOGGER;
import static com.hionz.supersessions.SuperSessions.MODID;

@EventBusSubscriber(modid = MODID)
public class ServerEvents {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();

        ConfigMatrixSD.setup(server);

        if(WorldConfig.isSetup(server)) {
            GameManager manager = new GameManager(server);
        }

        LOGGER.info("Config Created for Super Sessions Manager");
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppingEvent event) {
        if(GameManager.getInstance() != null) {
            GameManager.getInstance().Destroy();
        }
    }

    @SubscribeEvent
    public static void onPlayerJoined(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {
            if(GameManager.getInstance() != null) {
                GameManager.getInstance().PlayerJoined(player);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {
            if(GameManager.getInstance() != null) {
                GameManager.getInstance().PlayerLeft(player);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if(!(event.getEntity() instanceof  ServerPlayer player)) {
            return;
        }

        if(GameManager.getInstance() == null) return;

        GameManager.getInstance().PlayerDeath(player);
        GameManager.getInstance().updatePlayerScore(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {
            if(GameManager.getInstance() == null) return;;
            GameManager.getInstance().updatePlayerScore(player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if(GameManager.getInstance() == null) return;

        GameManager.getInstance().Update();
    }

    }
