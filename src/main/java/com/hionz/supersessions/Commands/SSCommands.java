package com.hionz.supersessions.Commands;

import com.hionz.supersessions.Common.ConfigMatrix;
import com.hionz.supersessions.Common.GameManager;
import com.hionz.supersessions.Common.Session;
import com.hionz.supersessions.Common.SessionPlayer;
import com.hionz.supersessions.Types.SessionTimes;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class SSCommands {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("ss")
                        .then(Commands.literal("lives").requires(source -> source.hasPermission(2)).then(Commands.literal("reset").then(Commands.argument("players", EntityArgument.players()).executes(c -> {

                            Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
                            var i = GameManager.getInstance();

                            if(i == null) return 0;
                            for(ServerPlayer player : players){
                                i.resetPlayerLives(player);
                            }

                            return Command.SINGLE_SUCCESS;
                        }))))
                        .then(Commands.literal("stats").requires(source -> source.hasPermission(0)).executes(context -> {
                            MutableComponent message = Component.empty();


                            if(GameManager.getInstance() == null) {
                                message = Component.empty().append("Please Setup Super Sessions").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                                final MutableComponent f = message;
                                context.getSource().sendSuccess(() -> f, false);
                                return Command.SINGLE_SUCCESS;
                            }

                            SessionPlayer p = GameManager.getInstance().getPlayer(context.getSource().getPlayer().getUUID());

                            if(p == null){
                                message = Component.empty().append("Player Has No Data").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                                final MutableComponent f = message;
                                context.getSource().sendSuccess(() -> f, false);
                                return Command.SINGLE_SUCCESS;
                            }

                            message = message.append("==================================\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                            message = message.append("Deaths: " + p.getDeaths() + "\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                            message = message.append("OT Deaths: " + p.getOvertimeDeaths() + "\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                            message = message.append("Lives: " + (ConfigMatrix.getMaxLives() -  p.getOvertimeDeaths()) + "\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                            message = message.append("Last Position: " + p.getPosition().ToString() + "\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                            message = message.append("==================================").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);

                            final MutableComponent f = message;
                            context.getSource().sendSuccess(() -> f, false);

                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("setup").requires(source -> source.hasPermission(2)).executes(context -> {
                            GameManager manager = null;

                            if(GameManager.getInstance() != null) {
                                GameManager.getInstance().Destroy();
                            }
                            manager = new GameManager(context.getSource().getServer());


                            MutableComponent message = Component.empty();

                            message = message.append("Super Sessions Setup").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);

                            for(ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.sendSystemMessage(message);
                            }


                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("destroy").requires(source -> source.hasPermission(2)).executes(context -> {
                            MutableComponent message = Component.empty();

                            message = message.append("Super Sessions Destroyed").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);

                            if(GameManager.getInstance() != null) {
                                GameManager.getInstance().DeSetup();
                            } else {
                                message = Component.empty().append("Super Sessions Hasn't Been Setup Yet").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                            }


                            for(ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.sendSystemMessage(message);
                            }


                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("start").requires(source -> source.hasPermission(2)).executes(context -> {
                            MutableComponent message = Component.empty();
                            if(GameManager.getInstance() == null) {
                                message = Component.empty().append("Please Setup Super Sessions").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                            } else {
                                if(GameManager.getInstance().hasActiveSession()) {
                                    message = Component.empty().append("Please End the Current Session Before Starting a new one").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                } else {
                                    GameManager.getInstance().StartSession();
                                    if (GameManager.getInstance().getSession().inOvertime()) {
                                        message = message.append("Overtime Started Good Luck").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                    } else {
                                        message = message.append("Session " + GameManager.getInstance().getSession().getSessionID() + " Started").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                    }
                                }
                            }
                            for(ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.sendSystemMessage(message);
                            }

                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("stop").requires(source -> source.hasPermission(2)).executes(context -> {
                            MutableComponent message = Component.empty();
                            if(GameManager.getInstance() == null) {
                                message = Component.empty().append("Please Setup Super Sessions").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                            } else {
                                if(!GameManager.getInstance().hasActiveSession()) {
                                    message = Component.empty().append("Please Start a session").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                } else {
                                    if(GameManager.getInstance().getSession().inBreak()){
                                        message = Component.empty().append("Cannot End Session While in a Break").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                    }else {
                                        GameManager.getInstance().StopSession();

                                        message = message.append("Session Over").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                    }

                                }
                            }
                            for(ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.sendSystemMessage(message);
                            }

                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("smite").requires(source -> source.hasPermission(2)).then(Commands.argument("players", EntityArgument.players()).then(Commands.argument("times", IntegerArgumentType.integer()).executes(c -> {
                            Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
                            int times = IntegerArgumentType.getInteger(c, "times");

                            for(ServerPlayer player : players){
                                for(int i = 0; i < times; i++){
                                    var bolt = EntityType.LIGHTNING_BOLT.create(player.level());

                                    if(bolt == null) continue;

                                    bolt.moveTo(player.position());
                                    player.level().addFreshEntity(bolt);
                                }
                            }

                            return Command.SINGLE_SUCCESS;
                        }))))
                        .then(Commands.literal("break").requires(source -> source.hasPermission(0)).executes(context -> {
                            MutableComponent message = Component.empty();
                            if(GameManager.getInstance() == null) {
                                message = Component.empty().append("Please Setup Super Sessions").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                            } else {
                                if(!GameManager.getInstance().getSession().CanHaveBreak()){
                                    message = Component.empty().append("All Breaks Expended For this Session").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                                }else {
                                    GameManager.getInstance().CallForBreak(context.getSource().getPlayer());
                                    message = Component.empty().append(GameManager.getInstance().BreakVote()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
                                }

                            }
                            for(ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.sendSystemMessage(message);
                            }
                            return Command.SINGLE_SUCCESS;
                        }).then(Commands.literal("end").requires(source -> source.hasPermission(2)).executes(context -> {
                            MutableComponent message = Component.empty();
                            if(GameManager.getInstance() == null) {
                                message = Component.empty().append("Please Setup Super Sessions").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                            } else {
                                message = Component.empty().append("Break Ended By Admin").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                                GameManager.getInstance().EndBreak();

                            }
                            for(ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.sendSystemMessage(message);
                            }
                            return Command.SINGLE_SUCCESS;
                        })))
                        .then(Commands.literal("tp").requires(source -> source.hasPermission(2) || source.getEntity() instanceof ServerPlayer player &&
                                player.isSpectator()).then(Commands.argument("players", EntityArgument.players()).then(Commands.argument("dimension", ResourceLocationArgument.id()).suggests(
                                ((context, builder) -> {
                                    MinecraftServer server = context.getSource().getServer();

                                    List<String> dim = server.levelKeys().stream().map(ResourceKey::location).map(ResourceLocation::toString).toList();

                                    return SharedSuggestionProvider.suggest(
                                            dim,
                                            builder
                                    );
                                })
                        ).then(Commands.argument("X", DoubleArgumentType.doubleArg()).then(Commands.argument("Y", DoubleArgumentType.doubleArg()).then(Commands.argument("Z", DoubleArgumentType.doubleArg())
                                        .executes(c -> {
                                            Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
                                            double x = DoubleArgumentType.getDouble(c, "X");
                                            double y = DoubleArgumentType.getDouble(c, "Y");
                                            double z = DoubleArgumentType.getDouble(c, "Z");

                                            ResourceLocation dim = ResourceLocationArgument.getId(c, "dimension");

                                            if(c.getSource().getPlayer() != null) {


                                                ResourceKey<Level> dimensionKey =
                                                        ResourceKey.create(Registries.DIMENSION, dim);

                                                ServerLevel level = c.getSource().getServer().getLevel(dimensionKey);

                                                if(level == null){
                                                    level = c.getSource().getServer().overworld();
                                                }

                                                boolean op = c.getSource().getPlayer().hasPermissions(2);

                                                if(op){
                                                    for(ServerPlayer p : players){
                                                        p.teleportTo(
                                                                level,
                                                                x,y,z,
                                                                c.getSource().getPlayer().getYRot(), c.getSource().getPlayer().getXRot()
                                                        );
                                                    }
                                                } else {
                                                    c.getSource().getPlayer().teleportTo(
                                                            level,
                                                            x,y,z,
                                                            c.getSource().getPlayer().getYRot(), c.getSource().getPlayer().getXRot()
                                                    );

                                                }
                                            }

                                            return Command.SINGLE_SUCCESS;
                                        })
                                ))))))
                        .then(Commands.literal("config")
                                .then(Commands.literal("time").requires(source -> source.hasPermission(2))
                                        .then(Commands.literal("remove").then(Commands.argument("utc_24h_time", IntegerArgumentType.integer(0, 2369))
                                                .then(Commands.argument("day", StringArgumentType.word())
                                                        .suggests((((context, builder) -> {
                                                            for (SessionTimes.DayOfWeek day : SessionTimes.DayOfWeek.values()){
                                                                builder.suggest(day.name());


                                                            }
                                                            return builder.buildFuture();
                                                        }))).executes((context -> {

                                                            int time = IntegerArgumentType.getInteger(context,"utc_24h_time");

                                                            if(!SessionTimes.validateTime(time)) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal("Invalid Time. Time must be 24 hour format meaning hours cannot be more than 23 and min cannot be more than 59.")
                                                                );
                                                                return 0;
                                                            }

                                                            String input = StringArgumentType.getString(context, "day");

                                                            SessionTimes.DayOfWeek day;

                                                            try {
                                                                day = SessionTimes.DayOfWeek.valueOf(input);
                                                            } catch (IllegalArgumentException e){
                                                                context.getSource().sendFailure(
                                                                        Component.literal("Invalid day. Choose Monday through Sunday.")
                                                                );
                                                                return 0;
                                                            }

                                                            SessionTimes t = new SessionTimes(time, day);

                                                            ConfigMatrix.removeTime(t);

                                                            return Command.SINGLE_SUCCESS;
                                                        }))
                                                )
                                        ))
                                        .then(Commands.literal("add").requires(source -> source.hasPermission(2)).then(Commands.argument("utc_24h_time", IntegerArgumentType.integer(0, 2369))
                                                .then(Commands.argument("day", StringArgumentType.word())
                                                        .suggests((((context, builder) -> {
                                                            for (SessionTimes.DayOfWeek day : SessionTimes.DayOfWeek.values()){
                                                                builder.suggest(day.name());
                                                            }
                                                            return builder.buildFuture();
                                                        }))).executes((context -> {

                                                            int time = IntegerArgumentType.getInteger(context,"utc_24h_time");

                                                            if(!SessionTimes.validateTime(time)) {
                                                                context.getSource().sendFailure(
                                                                        Component.literal("Invalid Time. Time must be 24 hour format meaning hours cannot be more than 23 and min cannot be more than 59.")
                                                                );
                                                                return 0;
                                                            }

                                                            String input = StringArgumentType.getString(context, "day");

                                                            SessionTimes.DayOfWeek day;

                                                            try {
                                                                day = SessionTimes.DayOfWeek.valueOf(input);
                                                            } catch (IllegalArgumentException e){
                                                                context.getSource().sendFailure(
                                                                        Component.literal("Invalid day. Choose Monday through Sunday.")
                                                                );
                                                                return 0;
                                                            }

                                                            SessionTimes t = new SessionTimes(time, day);

                                                            ConfigMatrix.addTime(t);

                                                            return Command.SINGLE_SUCCESS;
                                                        }))
                                                )
                                        ))
                                )
                                .then(Commands.literal("set").requires(source -> source.hasPermission(2)).requires(source -> source.hasPermission(2))
                                        .then(Commands.literal("ALL").then(Commands.argument("serialised", StringArgumentType.string())
                                                .executes(c->{
                                                    String seralised = StringArgumentType.getString(c,"serialised");

                                                    String[] strings = seralised.split(";");

                                                    if(strings.length != 8) {
                                                        c.getSource().sendFailure(
                                                                Component.literal("Invalid Serialised Config")
                                                        );

                                                        return 0;
                                                    }
                                                    int[] intArr;
                                                    try {
                                                        intArr = Arrays.stream(strings).mapToInt(Integer::parseInt).toArray();
                                                    } catch (NumberFormatException e) {
                                                        c.getSource().sendFailure(
                                                                Component.literal("Invalid Serialised Config Non Numbers")
                                                        );

                                                        return 0;
                                                    }
                                                    ConfigMatrix.LOAD(intArr[0], intArr[1], intArr[2], intArr[3], intArr[4], intArr[6], intArr[7]);


                                                    return Command.SINGLE_SUCCESS;
                                                })))
                                        .then(Commands.literal("MaxBreaks").then(Commands.argument("breaks", IntegerArgumentType.integer(1,Integer.MAX_VALUE)).executes(context -> {
                                            int sessions = IntegerArgumentType.getInteger(context, "breaks");

                                            ConfigMatrix.setMaxBreaks(sessions);
                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("Max Breaks: " + ConfigMatrix.getMaxBreaks()),
                                                    false
                                            );
                                            return Command.SINGLE_SUCCESS;
                                        })))
                                        .then(Commands.literal("MaxSessions").then(Commands.argument("sessions", IntegerArgumentType.integer(0,Integer.MAX_VALUE)).executes(context -> {
                                            int sessions = IntegerArgumentType.getInteger(context, "sessions");

                                            ConfigMatrix.setMaxSessions(sessions);
                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("Max Sessions: " + ConfigMatrix.getMaxSessions()),
                                                    false
                                            );
                                            return Command.SINGLE_SUCCESS;
                                        })))
                                        .then(Commands.literal("OvertimeLength").then(Commands.argument("seconds", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(c -> {
                                                    int seconds = IntegerArgumentType.getInteger(c, "seconds");

                                                    ConfigMatrix.setOvertimeLength(seconds);
                                                    c.getSource().sendSuccess(
                                                            () -> Component.literal("Overtime Time: " + ConfigMatrix.ToOvertimeReadableTime()),
                                                            false
                                                    );

                                                    return Command.SINGLE_SUCCESS;
                                                })))
                                        .then(Commands.literal("BreaktimeLength").then(Commands.argument("seconds", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(c -> {
                                                    int seconds = IntegerArgumentType.getInteger(c, "seconds");

                                                    ConfigMatrix.setBreakLength(seconds);
                                                    c.getSource().sendSuccess(
                                                            () -> Component.literal("Break Time: " + ConfigMatrix.ToBreakReadableTime()),
                                                            false
                                                    );

                                                    return Command.SINGLE_SUCCESS;
                                                })))
                                        .then(Commands.literal("PlayerLives").then(Commands.argument("lives", IntegerArgumentType.integer(1, Integer.MAX_VALUE))
                                                .executes(c -> {
                                                    int lives = IntegerArgumentType.getInteger(c, "lives");

                                                    ConfigMatrix.setMaxLives(lives);
                                                    c.getSource().sendSuccess(
                                                            () -> Component.literal("Player Lives: " + ConfigMatrix.getMaxLives()),
                                                            false
                                                    );

                                                    return Command.SINGLE_SUCCESS;
                                                })))

                                        .then(Commands.literal("SessionLength").then(Commands.argument("seconds", IntegerArgumentType.integer(0,Integer.MAX_VALUE))
                                                .executes(c -> {
                                                    int seconds = IntegerArgumentType.getInteger(c, "seconds");
                                                    ConfigMatrix.setSessionLength(seconds);
                                                    c.getSource().sendSuccess(
                                                            () -> Component.literal("Session Time: " + ConfigMatrix.ToSesReadableTime()),
                                                            false
                                                    );


                                                    return Command.SINGLE_SUCCESS;
                                                }))

                                ))
                                .then(Commands.literal("view").requires(source -> source.hasPermission(0)).executes(c -> {
                                    MutableComponent message = Component.empty()
                                            .append(Component.literal("======== (SUPER SESSIONS) ========\n")
                                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))

                                            .append(Component.literal("Current Session: ").withStyle(ChatFormatting.GRAY))

                                            .append(Component.literal(ConfigMatrix.getSession() + "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                                            .append(Component.literal("Maximum Session: ").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal(ConfigMatrix.getMaxSessions() + "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                                            .append(Component.literal("Session Length: ").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal(ConfigMatrix.ToSesReadableTime()+ "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                                            .append(Component.literal("Overtime Length: ").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal(ConfigMatrix.ToOvertimeReadableTime()+ "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                                            .append(Component.literal("Player Lives: ").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal(ConfigMatrix.getMaxLives()+ "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                                            .append(Component.literal("Break Length: ").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal(ConfigMatrix.ToBreakReadableTime()+ "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                                            .append(Component.literal("Max Breaks: ").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal(ConfigMatrix.getMaxBreaks()+ "\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))

                                            .append(Component.literal(ConfigMatrix.getSerialised() + "\n").withStyle(ChatFormatting.GRAY))
                                            .append(Component.literal("=================================")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

                                    message = message.withStyle(style -> style.withFont(
                                            ResourceLocation.withDefaultNamespace("uniform")
                                    ));

                                    final MutableComponent finalmessage = message;

                                    c.getSource().sendSuccess(() -> finalmessage,false);
                                    return Command.SINGLE_SUCCESS;
                                }).then(Commands.literal("time").requires(source -> source.hasPermission(0)).executes(c -> {
                                    MutableComponent message = Component.empty()
                                            .append(Component.literal("======== (SUPER SESSIONS TIMES) ========\n")
                                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

                                    for(SessionTimes t : ConfigMatrix.getTimes()) {
                                        message = message.append(
                                                Component.literal("┌───────────────┐\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                                        ).append(
                                                Component.literal("│ Time: " + t.getTimeString() + "       │\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                                        ).append(
                                                Component.literal("│ Day: " + t.getDayString() + "   │\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                                        ).append(Component.literal("└───────────────┘\n").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                                    }

                                    message = message.append(Component.literal("=======================================")
                                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

                                    message = message.withStyle(style -> style.withFont(
                                            ResourceLocation.withDefaultNamespace("uniform")
                                    ));

                                    final MutableComponent finalmessage = message;

                                    c.getSource().sendSuccess(() -> finalmessage,false);
                                    return Command.SINGLE_SUCCESS;
                                })))

                        )
                );
    }
}
