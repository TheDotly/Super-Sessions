package com.hionz.supersessions.mixin;

import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.AdvancementHolder;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {

    @Shadow
    @Final
    private ServerPlayer player;

    @Inject(method = "award", at = @At("HEAD"), cancellable = true, remap = false)
    private void preventSpectatorAdvancements(
            AdvancementHolder advancement,
            String criterion,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (player.isSpectator()) {
            cir.setReturnValue(false);
        }
    }
}