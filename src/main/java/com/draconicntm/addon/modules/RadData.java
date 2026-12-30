package com.draconicntm.addon.modules;

import com.brandon3055.draconicevolution.api.modules.data.ModuleData;
import com.brandon3055.draconicevolution.api.modules.lib.ModuleContext;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Data of the radiation / digamma shield modules.
 *
 * @param resistance         NTM radiation resistance (dose multiplier is 10^-resistance)
 * @param digammaResistance  fraction of incoming digamma removed (0.2 = 20%)
 * @param energyPerSecond    OP drained per second while protection is active
 * @param chaoticRadModules  number of installed Chaotic radiation shield modules
 */
public record RadData(double resistance, double digammaResistance, long energyPerSecond, int chaoticRadModules)
        implements ModuleData<RadData> {
    public static final RadData ZERO = new RadData(0.0D, 0.0D, 0L, 0);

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
                this.energyPerSecond + other.energyPerSecond,
                this.chaoticRadModules + other.chaoticRadModules);
    }

    @Override
    public void addInformation(Map<Component, Component> map, @Nullable ModuleContext context) {
        if (resistance > 0.0D) {
            double blocked = (1.0D - Math.pow(10.0D, -resistance)) * 100.0D;
            map.put(Component.translatable("module.draconicntm.rad_resistance"),
                    Component.literal(String.format("+%.1f%%", blocked)).withStyle(ChatFormatting.DARK_GREEN));
        }
        if (digammaResistance > 0.0D) {
            map.put(Component.translatable("module.draconicntm.digamma_resistance"),
                    Component.literal(String.format("+%.0f%%", digammaResistance * 100.0D)).withStyle(ChatFormatting.DARK_GREEN));
        }
        if (energyPerSecond > 0) {
            map.put(Component.translatable("module.draconicntm.rad_drain"),
                    Component.literal(energyPerSecond + " OP/s").withStyle(ChatFormatting.DARK_GREEN));
        }
    }
}
