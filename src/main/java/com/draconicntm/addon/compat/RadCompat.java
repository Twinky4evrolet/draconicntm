package com.draconicntm.addon.compat;

import com.brandon3055.brandonscore.api.TechLevel;
import com.brandon3055.brandonscore.api.power.IOPStorage;
import com.draconicntm.addon.AddonConfig;
import com.draconicntm.addon.DraconicNtm;
import com.draconicntm.addon.modules.RadData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Computes how much NTM radiation / digamma resistance this addon grants to an entity.
 *
 * <p>The radiation part is injected into {@code com.hbm.handler.HazmatRegistry#getResistance(LivingEntity)}
 * by {@link com.draconicntm.addon.mixin.HazmatRegistryMixin}, so every NTM system that
 * scales radiation by armor resistance (doses, geiger display, ...) automatically
 * takes DE gear into account. The digamma part is applied by
 * {@link com.draconicntm.addon.mixin.HbmLivingPropsMixin}.
 */
public final class RadCompat {
    private RadCompat() {}

    private static volatile long lastWarnMillis = 0L;

    /** Special resistance value used for the Chaotic chestpiece + Chaotic rad module combo (100%). */
    public static final double FULL_IMMUNITY_RESISTANCE = 100.0D;

    /** Extra radiation resistance (NTM scale) granted by a worn DE chestpiece + modules. */
    public static float extraResistance(LivingEntity entity) {
        try {
            ItemStack chest = DECompat.getWornChestpiece(entity);
            if (chest.isEmpty()) {
                return 0.0F;
            }
            double[] total = {0.0D};
            boolean powered = compute(chest, total);
            double noEnergyScale = AddonConfig.get(AddonConfig.NO_ENERGY_RESISTANCE_SCALE, 0.0D);
            double value;
            if (powered) {
                value = total[0];
            } else if (total[0] >= FULL_IMMUNITY_RESISTANCE) {
                // 100% combo is a binary special case; it is simply off without energy.
                value = 0.0D;
            } else {
                value = total[0] * noEnergyScale;
            }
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
     * Sums base + module radiation resistance and reports whether the chestpiece has
     * enough energy for active protection. {@code outTotal[0]} receives the potential
     * resistance (before the no-energy scale is applied).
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

        // Chaotic chestpiece + Chaotic radiation shield module = 100% radiation protection.
        if (data != null && data.chaoticRadModules() > 0
                && hostTechLevel(chestpiece) == TechLevel.CHAOTIC
                && AddonConfig.get(AddonConfig.CHAOTIC_FULL_RAD_IMMUNITY, true)) {
            total = FULL_IMMUNITY_RESISTANCE;
        }

        outTotal[0] = Math.max(0.0D, total);
        return powered;
    }

    /** Config-driven base radiation resistance for the tier of the given chestpiece. */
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

    /** Potential digamma resistance (0..1) of the chestpiece + digamma modules, before energy. */
    public static double rawDigammaResistance(ItemStack chestpiece) {
        double base = baseDigammaResistance(chestpiece);
        RadData data = DECompat.getRadModuleData(chestpiece);
        double moduleBonus = data == null ? 0.0D : data.digammaResistance();
        double max = AddonConfig.get(AddonConfig.MAX_DIGAMMA_RESISTANCE, 1.0D);
        return Math.max(0.0D, Math.min(base + moduleBonus, Math.max(0.0D, Math.min(1.0D, max))));
    }

    /** Effective digamma resistance (0..1) of the given chestpiece, taking energy into account. */
    public static double digammaResistance(ItemStack chestpiece) {
        double raw = rawDigammaResistance(chestpiece);
        if (raw <= 0.0D) {
            return 0.0D;
        }
        if (isPowered(chestpiece)) {
            return Math.min(1.0D, raw);
        }
        double scale = AddonConfig.get(AddonConfig.NO_ENERGY_RESISTANCE_SCALE, 0.0D);
        return Math.max(0.0D, Math.min(1.0D, raw * scale));
    }

    /** Effective digamma resistance (0..1) granted by the entity's equipped DE chestpiece. */
    public static double digammaResistance(LivingEntity entity) {
        try {
            ItemStack chest = DECompat.getWornChestpiece(entity);
            if (chest.isEmpty()) {
                return 0.0D;
            }
            return digammaResistance(chest);
        } catch (Throwable t) {
            long now = System.currentTimeMillis();
            if (now - lastWarnMillis > 30_000L) {
                lastWarnMillis = now;
                DraconicNtm.LOGGER.warn("draconicntm: failed to compute digamma resistance", t);
            }
            return 0.0D;
        }
    }

    /** Config-driven base digamma resistance for the tier of the given chestpiece. */
    public static double baseDigammaResistance(ItemStack chestpiece) {
        TechLevel techLevel = hostTechLevel(chestpiece);
        if (techLevel == null) {
            return 0.0D;
        }
        return switch (techLevel) {
            case WYVERN -> AddonConfig.get(AddonConfig.BASE_DIGAMMA_WYVERN, 0.5D);
            case DRACONIC -> AddonConfig.get(AddonConfig.BASE_DIGAMMA_DRACONIC, 0.65D);
            case CHAOTIC -> AddonConfig.get(AddonConfig.BASE_DIGAMMA_CHAOTIC, 0.8D);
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
