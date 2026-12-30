package com.draconicntm.addon;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server/common config for all tunables of the addon.
 *
 * <p>How NTM radiation resistance works: NTM multiplies every radiation dose by
 * {@code 10^-resistance}, so {@code resistance = 1.0} means 90% of the dose is blocked,
 * {@code 2.0} means 99% and so on. All resistance values in this config use that scale.
 */
public final class AddonConfig {
    private AddonConfig() {}

    public static final ModConfigSpec SPEC;

    // --- resistance -------------------------------------------------------
    public static final ModConfigSpec.DoubleValue BASE_WYVERN;
    public static final ModConfigSpec.DoubleValue BASE_DRACONIC;
    public static final ModConfigSpec.DoubleValue BASE_CHAOTIC;
    public static final ModConfigSpec.DoubleValue DRACONIC_MODULE_BONUS;
    public static final ModConfigSpec.DoubleValue MAX_MODULE_BONUS;
    public static final ModConfigSpec.DoubleValue MAX_TOTAL_RESISTANCE;
    public static final ModConfigSpec.BooleanValue CHAOTIC_FULL_RAD_IMMUNITY;
    public static final ModConfigSpec.DoubleValue NO_ENERGY_RESISTANCE_SCALE;

    // --- digamma ----------------------------------------------------------
    public static final ModConfigSpec.DoubleValue CHAOTIC_DIGAMMA_BONUS;
    public static final ModConfigSpec.DoubleValue MAX_DIGAMMA_RESISTANCE;

    // --- energy -----------------------------------------------------------
    public static final ModConfigSpec.LongValue MIN_ENERGY_FOR_PROTECTION;
    public static final ModConfigSpec.LongValue ENERGY_PER_SECOND;
    public static final ModConfigSpec.LongValue RAD_MODULE_ENERGY_PER_TICK;
    public static final ModConfigSpec.LongValue CHAOTIC_RAD_MODULE_ENERGY_PER_TICK;
    public static final ModConfigSpec.LongValue CHAOTIC_DIGAMMA_MODULE_ENERGY_PER_TICK;
    public static final ModConfigSpec.LongValue ENERGY_PER_DAMAGE;

    // --- NTM damage -------------------------------------------------------
    public static final ModConfigSpec.DoubleValue RADIATION_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NTM_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> RADIATION_DAMAGE_TYPES;

    // --- detection --------------------------------------------------------
    public static final ModConfigSpec.DoubleValue IRRADIATED_ZONE_RAD_PER_SECOND;
    public static final ModConfigSpec.DoubleValue IRRADIATED_PLAYER_RAD_BUFFER;
    public static final ModConfigSpec.IntValue DRAIN_CHECK_INTERVAL_TICKS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("NTM radiation resistance granted by Draconic Evolution gear.",
                  "NTM scales radiation doses by 10^-resistance (0.4 => ~60% blocked, 1.0 => 90%, 2.0 => 99%).").push("resistance");
        BASE_WYVERN = b.comment("Base resistance of a worn Wyvern chestpiece.")
                .defineInRange("baseWyvern", 0.4D, 0.0D, 10.0D);
        BASE_DRACONIC = b.comment("Base resistance of a worn Draconic chestpiece.")
                .defineInRange("baseDraconic", 0.7D, 0.0D, 10.0D);
        BASE_CHAOTIC = b.comment("Base resistance of a worn Chaotic chestpiece.")
                .defineInRange("baseChaotic", 1.1D, 0.0D, 10.0D);
        DRACONIC_MODULE_BONUS = b.comment("Radiation resistance granted by the Draconic Radiation Shield module.",
                                         "The module raises the chestpiece protection to this level on any tier:",
                                         "1.30103 = 95% of incoming radiation blocked (NTM scales dose by 10^-resistance).")
                .defineInRange("draconicModuleBonus", 1.30103D, 0.0D, 10.0D);
        MAX_MODULE_BONUS = b.comment("Upper limit for the bonus of a non-chaotic rad shield module.")
                .defineInRange("maxModuleBonus", 1.5D, 0.0D, 10.0D);
        MAX_TOTAL_RESISTANCE = b.comment("Upper limit for the total resistance added by this addon (base + modules).",
                                         "The total resistance shown by the NTM geiger can still be higher from NTM gear itself.")
                .defineInRange("maxTotalResistance", 3.0D, 0.0D, 100.0D);
        CHAOTIC_FULL_RAD_IMMUNITY = b.comment("When a (powered) chestpiece has a Chaotic Radiation Shield module installed,",
                                              "radiation protection becomes full 100% on any chestpiece tier (dose multiplier effectively zero).")
                .define("chaoticFullRadImmunity", true);
        NO_ENERGY_RESISTANCE_SCALE = b.comment("Multiplier for base + module resistance when the chestpiece has less energy than minEnergyForProtection.",
                                               "0.0 = radiation protection turns off completely without energy, 1.0 = always fully active.")
                .defineInRange("noEnergyResistanceScale", 0.0D, 0.0D, 1.0D);
        b.pop();

        b.comment("NTM digamma resistance comes ONLY from the Chaotic Digamma Shield module: worn DE chestpieces",
                  "have no innate digamma resistance (base = 0) and no other digamma modules exist.",
                  "Fraction of incoming digamma removed (1.0 = 100% immunity).").push("digamma");
        CHAOTIC_DIGAMMA_BONUS = b.comment("Digamma resistance of the Chaotic Digamma Shield module (1.0 = 100% immunity).")
                .defineInRange("chaoticDigammaBonus", 1.0D, 0.0D, 1.0D);
        MAX_DIGAMMA_RESISTANCE = b.comment("Upper limit for total digamma resistance (1.0 = full immunity).")
                .defineInRange("maxDigammaResistance", 1.0D, 0.0D, 1.0D);
        b.pop();

        b.comment("Energy (Redstone Flux equivalent \"OP\") consumed by the protection.").push("energy");
        MIN_ENERGY_FOR_PROTECTION = b.comment("Chestpiece needs at least this much stored energy for the protection to be considered active.")
                .defineInRange("minEnergyForProtection", 200L, 0L, Long.MAX_VALUE);
        ENERGY_PER_SECOND = b.comment("OP drained per second while the player stands in an irradiated area / carries rads and protection is active.")
                .defineInRange("energyPerSecondWhileIrradiated", 40L, 0L, Long.MAX_VALUE);
        RAD_MODULE_ENERGY_PER_TICK = b.comment("OP/RF drained per tick by the Draconic Radiation Shield module.",
                                              "Paid ALWAYS while worn (not only in irradiated areas).")
                .defineInRange("radModuleEnergyPerTick", 40000L, 0L, Long.MAX_VALUE);
        CHAOTIC_RAD_MODULE_ENERGY_PER_TICK = b.comment("OP/RF drained per tick by the Chaotic Radiation Shield module.",
                                                       "Paid ALWAYS while worn (not only in irradiated areas).")
                .defineInRange("chaoticRadModuleEnergyPerTick", 50000000L, 0L, Long.MAX_VALUE);
        CHAOTIC_DIGAMMA_MODULE_ENERGY_PER_TICK = b.comment("OP/RF drained per tick by the Chaotic Digamma Shield module.",
                                                           "Paid ALWAYS while worn (not only in irradiated areas).")
                .defineInRange("chaoticDigammaModuleEnergyPerTick", 100000000L, 0L, Long.MAX_VALUE);
        ENERGY_PER_DAMAGE = b.comment("OP drained per point of NTM damage absorbed by the chestpiece damage handler.")
                .defineInRange("energyPerDamagePointAbsorbed", 25L, 0L, Long.MAX_VALUE);
        b.pop();

        b.comment("Direct damage (health, not rads) coming from NTM machines, weapons and explosions.").push("damage");
        RADIATION_DAMAGE_MULTIPLIER = b.comment("Multiplier for NTM radiation-type damage while protection is active (0.1 = 90% absorbed).",
                                                "With no energy the multiplier is 1.0 (no protection).")
                .defineInRange("radiationDamageMultiplier", 0.1D, 0.0D, 1.0D);
        NTM_DAMAGE_MULTIPLIER = b.comment("Multiplier for all other NTM damage types while protection is active (0.5 = 50% absorbed).",
                                          "The DE shield module still applies on top of this.")
                .defineInRange("ntmDamageMultiplier", 0.5D, 0.0D, 1.0D);
        RADIATION_DAMAGE_TYPES = b.comment("hbm damage type ids treated as \"radiation\" for radiationDamageMultiplier.")
                .defineListAllowEmpty("radiationDamageTypes",
                        List.of("hbm:radiation", "hbm:nuclear_blast", "hbm:tau_blast", "hbm:pink_cloud", "hbm:cloud", "hbm:taint", "hbm:digamma"),
                        () -> "hbm:radiation",
                        o -> o instanceof String s && s.contains(":"));
        b.pop();

        b.comment("How the addon detects \"the player is being irradiated right now\" for the energy drain.").push("detection");
        IRRADIATED_ZONE_RAD_PER_SECOND = b.comment("NTM chunk dose (RAD/s) at the player position above which protection counts as active.")
                .defineInRange("irradiatedZoneRadPerSecond", 0.001D, 0.0D, 1.0E9D);
        IRRADIATED_PLAYER_RAD_BUFFER = b.comment("Player radiation buffer (RAD/s) above which protection counts as active.")
                .defineInRange("irradiatedPlayerRadBuffer", 0.001D, 0.0D, 1.0E9D);
        DRAIN_CHECK_INTERVAL_TICKS = b.comment("Interval in ticks between irradiation checks and energy drains.")
                .defineInRange("drainCheckIntervalTicks", 20, 1, 1200);
        b.pop();

        SPEC = b.build();
    }

    // Safe accessors: config values throw when the config is not (yet) loaded,
    // e.g. while DE reloads module data during common setup.

    public static double get(ModConfigSpec.DoubleValue value, double fallback) {
        try {
            return value.get();
        } catch (Exception e) {
            return fallback;
        }
    }

    public static long get(ModConfigSpec.LongValue value, long fallback) {
        try {
            return value.get();
        } catch (Exception e) {
            return fallback;
        }
    }

    public static int get(ModConfigSpec.IntValue value, int fallback) {
        try {
            return value.get();
        } catch (Exception e) {
            return fallback;
        }
    }

    public static boolean get(ModConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (Exception e) {
            return fallback;
        }
    }

    public static List<? extends String> get(ModConfigSpec.ConfigValue<List<? extends String>> value, List<? extends String> fallback) {
        try {
            return value.get();
        } catch (Exception e) {
            return fallback;
        }
    }
}
