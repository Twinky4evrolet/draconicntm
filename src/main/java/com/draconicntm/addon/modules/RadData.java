package com.draconicntm.addon.modules;

import com.brandon3055.draconicevolution.api.modules.data.ModuleData;
import com.brandon3055.draconicevolution.api.modules.lib.ModuleContext;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Data of the radiation shield modules: how much NTM radiation resistance the module
 * provides and how much energy it burns per second while actively protecting.
 *
 * @param resistance      resistance in the NTM scale (dose multiplier is 10^-resistance)
 * @param energyPerSecond OP drained per second while protection is active
 */
public record RadData(double resistance, long energyPerSecond) implements ModuleData<RadData> {
    public static final RadData ZERO = new RadData(0.0D, 0L);

    @Override
    public RadData combine(RadData other) {
        if (other == null) {
            return this;
        }
        if (other == ZERO) {
            return this;
        }
        if (this == ZERO) {
            return other;
        }
        return new RadData(this.resistance + other.resistance, this.energyPerSecond + other.energyPerSecond);
    }

    @Override
    public void addInformation(Map<Component, Component> map, @Nullable ModuleContext context) {
        double blocked = (1.0D - Math.pow(10.0D, -resistance)) * 100.0D;
        map.put(Component.translatable("module.draconicntm.rad_resistance"),
                Component.literal(String.format("+%.1f%%", blocked)).withStyle(ChatFormatting.DARK_GREEN));
        if (energyPerSecond > 0) {
            map.put(Component.translatable("module.draconicntm.rad_drain"),
                    Component.literal(energyPerSecond + " OP/s").withStyle(ChatFormatting.DARK_GREEN));
        }
    }
}
