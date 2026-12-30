package com.draconicntm.addon.mixin;

import com.draconicntm.addon.compat.RadCompat;
import com.hbm.extprop.HbmLivingProps;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales digamma gain from every NTM source by the DE chestpiece / digamma module
 * resistance (percent-based, unlike NTM's binary full-suit digamma immunity).
 *
 * <p>Every NTM path ends up in {@code HbmLivingProps.incrementDigamma(LivingEntity, double)}
 * (both {@code ContaminationUtil.applyDigammaData} and the DIGAMMA contamination branch in
 * {@code contaminate}). We cancel the original call and re-apply the scaled amount through
 * {@code setDigamma}, which avoids any recursion and keeps NTM's clamping/effects intact.
 *
 * <p>Target signature verified against {@code ntm-decentralized-neoforge-1.21.1-1.0.0-beta.16.jar}:
 * {@code public static void incrementDigamma(LivingEntity, double)}.
 */
@Mixin(value = HbmLivingProps.class, remap = false)
public abstract class HbmLivingPropsMixin {

    @Inject(
            method = "incrementDigamma(Lnet/minecraft/world/entity/LivingEntity;D)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void draconicntm$scaleDigammaGain(LivingEntity entity, double amount, CallbackInfo ci) {
        if (entity == null || amount <= 0.0D) {
            return;
        }
        double resistance = RadCompat.digammaResistance(entity);
        if (resistance <= 0.0D) {
            return;
        }
        double reduced = amount * Math.max(0.0D, 1.0D - Math.min(1.0D, resistance));
        ci.cancel();
        if (reduced > 0.0D) {
            HbmLivingProps.setDigamma(entity, HbmLivingProps.getDigamma(entity) + reduced);
        }
    }
}
