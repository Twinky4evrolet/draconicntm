package com.draconicntm.addon.handlers;

import com.brandon3055.brandonscore.api.power.IOPStorage;
import com.draconicntm.addon.AddonConfig;
import com.draconicntm.addon.compat.DECompat;
import com.draconicntm.addon.compat.NtmCompat;
import com.draconicntm.addon.compat.RadCompat;
import com.draconicntm.addon.modules.RadData;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Active protection provided by DE chestpieces against NTM damage and the energy drain
 * for standing in irradiated areas.
 *
 * <p>Radiation *accumulation* (rads) is handled by the {@code HazmatRegistry} mixin;
 * this handler covers direct health damage with {@code hbm:} damage types (radiation
 * poisoning at 1000 rads, nuclear blasts, NTM weapons, ...) and keeps the protection
 * costing energy.
 */
public final class RadProtectionHandler {
    private RadProtectionHandler() {}

    /** Damage events: scale down NTM damage while the chestpiece has energy, drain OP. */
    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || event.getNewDamage() <= 0.0F) {
            return;
        }
        DamageSource source = event.getSource();
        if (!isNtmDamage(source)) {
            return;
        }
        ItemStack chest = DECompat.getWornChestpiece(entity);
        if (chest.isEmpty() || !RadCompat.isPowered(chest)) {
            return; // no chestpiece / no energy -> no protection
        }

        float original = event.getNewDamage();
        double multiplier = isRadiationDamage(source)
                ? AddonConfig.get(AddonConfig.RADIATION_DAMAGE_MULTIPLIER, 0.1D)
                : AddonConfig.get(AddonConfig.NTM_DAMAGE_MULTIPLIER, 0.5D);
        float reduced = (float) (original * multiplier);
        if (reduced >= original) {
            return;
        }
        event.setNewDamage(reduced);

        float absorbed = original - reduced;
        long cost = Math.round(absorbed * AddonConfig.get(AddonConfig.ENERGY_PER_DAMAGE, 25L));
        if (cost > 0 && !(entity instanceof Player player && player.getAbilities().instabuild)) {
            drainEnergy(chest, cost);
        }
    }

    /**
     * Entity tick: installed Rad / Digamma Shield modules consume energy EVERY tick while
     * the chestpiece is worn, regardless of whether the player is currently irradiated.
     * The legacy per-second irradiated-area drain is applied on top of that.
     */
    @SubscribeEvent
    public static void onEntityTickPost(EntityTickEvent.Post event) {
        Entity raw = event.getEntity();
        if (!(raw instanceof Player player)
                || player.level().isClientSide()
                || player.isSpectator()
                || player.getAbilities().instabuild
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack chest = DECompat.getWornChestpiece(player);
        if (chest.isEmpty()) {
            return;
        }
        RadData data = DECompat.getRadModuleData(chest);
        if (data != null) {
            long moduleUpkeep = data.radEnergyPerTick() + data.digammaEnergyPerTick();
            if (moduleUpkeep > 0L) {
                drainEnergy(chest, moduleUpkeep);
            }
        }

        int interval = Math.max(1, AddonConfig.get(AddonConfig.DRAIN_CHECK_INTERVAL_TICKS, 20));
        if (player.tickCount % interval != 0 || !RadCompat.isPowered(chest)) {
            return;
        }

        double zoneDose = NtmCompat.doseAt(level, player.blockPosition());
        double radBuffer = NtmCompat.playerRadBuffer(player);
        double zoneThreshold = AddonConfig.get(AddonConfig.IRRADIATED_ZONE_RAD_PER_SECOND, 0.001D);
        double bufThreshold = AddonConfig.get(AddonConfig.IRRADIATED_PLAYER_RAD_BUFFER, 0.001D);
        if (zoneDose < zoneThreshold && radBuffer < bufThreshold) {
            return; // nothing to protect from right now
        }

        long upkeep = AddonConfig.get(AddonConfig.ENERGY_PER_SECOND, 40L) * interval / 20L;
        drainEnergy(chest, upkeep);
    }

    private static void drainEnergy(ItemStack chest, long amount) {
        if (amount <= 0L) {
            return;
        }
        IOPStorage storage = DECompat.getEnergy(chest);
        if (storage == null) {
            return;
        }
        long stored = storage.getOPStored();
        if (stored <= 0L) {
            return;
        }
        // DE modular armor exposes its OP storage as receive-only (CapabilityOP.ITEM -> ModularOPStorage),
        // so extractOP() always returns 0. DE itself drains armor energy via modifyEnergyStored(-amount),
        // which bypasses the receive-only guard and writes the new value back into the item component.
        storage.modifyEnergyStored(-Math.min(amount, stored));
    }

    private static boolean isNtmDamage(DamageSource source) {
        return source.typeHolder().unwrapKey()
                .map(key -> key.location().getNamespace().equals("hbm"))
                .orElse(false);
    }

    private static boolean isRadiationDamage(DamageSource source) {
        List<? extends String> ids = AddonConfig.get(AddonConfig.RADIATION_DAMAGE_TYPES,
                List.of("hbm:radiation", "hbm:nuclear_blast", "hbm:tau_blast", "hbm:pink_cloud", "hbm:cloud", "hbm:taint", "hbm:digamma"));
        return source.typeHolder().unwrapKey()
                .map(key -> {
                    ResourceLocation loc = key.location();
                    for (String id : ids) {
                        if (ResourceLocation.tryParse(id).equals(loc)) {
                            return true;
                        }
                    }
                    return false;
                })
                .orElse(false);
    }
}
