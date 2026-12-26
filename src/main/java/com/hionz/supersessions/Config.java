package com.hionz.supersessions;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {

    public enum HUDPosition {
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT,
        TOP_CENTER,
        BOTTOM_CENTER
    }

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();




    public  static final ModConfigSpec.BooleanValue SHOW_TIMER;
    public  static final ModConfigSpec.EnumValue<HUDPosition> TIMER_POSITION;

    static {
        BUILDER.push("sessions");

        SHOW_TIMER = BUILDER.comment("Enable the On Screen Timer").define("showTimer", true);

        TIMER_POSITION = BUILDER.comment("Change the Position of the Timer").defineEnum("timerPos", HUDPosition.BOTTOM_LEFT);

        BUILDER.pop();


    }

    static final ModConfigSpec SPEC = BUILDER.build();
}
