package com.draconicntm.addon.mixin;

import com.draconicntm.addon.compat.RadCompat;
import com.hbm.handler.HazmatRegistry;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds the resistance of Draconic Evolution chestpieces (+ rad shield modules) to NTM's
 * radiation resistance lookup.
 *
 * <p>NTM calls this method for every radiation dose applied to a player
 * ({@code ContaminationUtil.calculateRadiationMod} = {@code 10^-resistance}) and for the
 * geiger counter's "player resistance" readout. Injecting here means DE armor is treated
 * exactly like native NTM hazmat gear, without touching any NTM damage code.
 *
 * <p>Target signature verified against {@code ntm-decentralized-neoforge-1.21.1-1.0.0-beta.16.jar}:
 * {@code public static float getResistance(LivingEntity)}.
 */
@Mixin(value = HazmatRegistry.class, remap = false)
public abstract class HazmatRegistryMixin {

    @Inject(
            method = "getResistance(Lnet/minecraft/world/entity/LivingEntity;)F",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void draconicntm$addChestpieceResistance(LivingEntity entity, CallbackInfoReturnable<Float> cir) {
        float extra = RadCompat.extraResistance(entity);
        if (extra > 0.0F) {
            cir.setReturnValue(cir.getReturnValueF() + extra);
        }
    }
}
