package com.draconicntm.addon.modules;

import com.brandon3055.draconicevolution.api.modules.data.ModuleData;
import com.brandon3055.draconicevolution.api.modules.lib.ModuleContext;
import com.draconicntm.addon.AddonConfig;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Data of the radiation / digamma shield modules.
 *
 * @param resistance          NTM radiation resistance (dose multiplier is 10^-resistance)
 * @param digammaResistance   fraction of incoming digamma removed (0.2 = 20%)
 * @param radEnergyPerTick    OP/RF drained per tick by radiation modules (always-on upkeep)
 * @param digammaEnergyPerTick OP/RF drained per tick by digamma modules (always-on upkeep)
 * @param chaoticRadModules   number of installed Chaotic radiation shield modules
 */
public record RadData(double resistance, double digammaResistance, long radEnergyPerTick,
                      long digammaEnergyPerTick, int chaoticRadModules)
        implements ModuleData<RadData> {
    public static final RadData ZERO = new RadData(0.0D, 0.0D, 0L, 0L, 0);

    @Override
    public RadData combine(RadData other) {
        if (other == null || other == ZERO) {
            return this;
        }
        if (this == ZERO) {
            return other;
        }
        return new RadData(
                this.resistance + other.resistance,
                this.digammaResistance + other.digammaResistance,
                this.radEnergyPerTick + other.radEnergyPerTick,
                this.digammaEnergyPerTick + other.digammaEnergyPerTick,
                this.chaoticRadModules + other.chaoticRadModules);
    }

    @Override
    public void addInformation(Map<Component, Component> map, @Nullable ModuleContext context) {
        if (chaoticRadModules > 0 && AddonConfig.get(AddonConfig.CHAOTIC_FULL_RAD_IMMUNITY, true)) {
            map.put(Component.translatable("module.draconicntm.rad_resistance"),
                    Component.literal("+100%").withStyle(ChatFormatting.DARK_GREEN));
        } else if (resistance > 0.0D) {
            double blocked = (1.0D - Math.pow(10.0D, -resistance)) * 100.0D;
            map.put(Component.translatable("module.draconicntm.rad_resistance"),
                    Component.literal(String.format("+%.1f%%", blocked)).withStyle(ChatFormatting.DARK_GREEN));
        }
        if (digammaResistance > 0.0D) {
            map.put(Component.translatable("module.draconicntm.digamma_resistance"),
                    Component.literal(String.format("+%.0f%%", digammaResistance * 100.0D)).withStyle(ChatFormatting.DARK_GREEN));
        }
        if (radEnergyPerTick > 0L) {
            map.put(Component.translatable("module.draconicntm.rad_drain"),
                    Component.translatable("module.draconicntm.drain_always", Component.literal(formatRate(radEnergyPerTick)))
                            .withStyle(ChatFormatting.DARK_GREEN));
        }
        if (digammaEnergyPerTick > 0L) {
            map.put(Component.translatable("module.draconicntm.rad_drain"),
                    Component.translatable("module.draconicntm.drain_always", Component.literal(formatRate(digammaEnergyPerTick)))
                            .withStyle(ChatFormatting.DARK_GREEN));
        }
    }

    public static String formatRate(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
