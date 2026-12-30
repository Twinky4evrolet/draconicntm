package com.draconicntm.addon.compat;

import com.brandon3055.brandonscore.api.TechLevel;
import com.brandon3055.brandonscore.api.power.IOPStorage;
import com.draconicntm.addon.AddonConfig;
import com.draconicntm.addon.DraconicNtm;
import com.draconicntm.addon.modules.RadData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Computes how much NTM radiation resistance this addon grants to an entity.
 *
 * <p>Result is injected into {@code com.hbm.handler.HazmatRegistry#getResistance(LivingEntity)}
 * by {@link com.draconicntm.addon.mixin.HazmatRegistryMixin}, so every NTM system that
 * scales radiation by armor resistance (doses, geiger display, ...) automatically
 * takes DE gear into account.
 */
public final class RadCompat {
    private RadCompat() {}

    private static volatile long lastWarnMillis = 0L;

    /** Extra resistance (NTM scale) granted by a worn DE chestpiece + rad shield modules. */
    public static float extraResistance(LivingEntity entity) {
        try {
            ItemStack chest = DECompat.getWornChestpiece(entity);
            if (chest.isEmpty()) {
                return 0.0F;
            }
            double[] total = {0.0D};
            boolean powered = compute(chest, total);
            double value = powered ? total[0] : total[0] * AddonConfig.get(AddonConfig.NO_ENERGY_RESISTANCE_SCALE, 0.0D);
            return (float) Math.max(0.0D, value);
        } catch (Throwable t) {
            // This runs on every radiation tick, so throttle the log (max once per 30 s).
            long now = System.currentTimeMillis();
            if (now - lastWarnMillis > 30_000L) {
                lastWarnMillis = now;
                DraconicNtm.LOGGER.warn("draconicntm: failed to compute rad resistance", t);
            }
            return 0.0F;
        }
    }

    /**
     * Sums base + module resistance (both already energy-uncapped) and reports whether the
     * chestpiece has enough energy for active protection.
     */
    public static boolean compute(ItemStack chestpiece, double[] outTotal) {
        double base = baseResistance(chestpiece);
        RadData data = DECompat.getRadModuleData(chestpiece);
        double moduleBonus = data == null ? 0.0D : data.resistance();
        double maxModuleBonus = AddonConfig.get(AddonConfig.MAX_MODULE_BONUS, 1.5D);
        moduleBonus = Math.min(moduleBonus, maxModuleBonus);

        IOPStorage storage = DECompat.getEnergy(chestpiece);
        long stored = storage == null ? 0L : storage.getOPStored();
        long minEnergy = AddonConfig.get(AddonConfig.MIN_ENERGY_FOR_PROTECTION, 200L);
        boolean powered = storage != null && stored >= minEnergy;

        double total = Math.min(base + moduleBonus, AddonConfig.get(AddonConfig.MAX_TOTAL_RESISTANCE, 3.0D));
        outTotal[0] = Math.max(0.0D, total);
        return powered;
    }

    /** Config-driven base resistance for the tier of the given chestpiece. */
    public static double baseResistance(ItemStack chestpiece) {
        TechLevel techLevel = hostTechLevel(chestpiece);
        if (techLevel == null) {
            return 0.0D;
        }
        return switch (techLevel) {
            case WYVERN -> AddonConfig.get(AddonConfig.BASE_WYVERN, 0.4D);
            case DRACONIC -> AddonConfig.get(AddonConfig.BASE_DRACONIC, 0.7D);
            case CHAOTIC -> AddonConfig.get(AddonConfig.BASE_CHAOTIC, 1.1D);
            default -> 0.0D;
        };
    }

    /** Whether the chestpiece currently has enough energy for active protection. */
    public static boolean isPowered(ItemStack chestpiece) {
        IOPStorage storage = DECompat.getEnergy(chestpiece);
        if (storage == null) {
            return false;
        }
        return storage.getOPStored() >= AddonConfig.get(AddonConfig.MIN_ENERGY_FOR_PROTECTION, 200L);
    }

    private static TechLevel hostTechLevel(ItemStack chestpiece) {
        try (var host = com.brandon3055.draconicevolution.api.capability.DECapabilities.getHost(chestpiece)) {
            return host == null ? null : host.getHostTechLevel();
        }
    }
}
