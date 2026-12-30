package com.draconicntm.addon.handlers;

import com.draconicntm.addon.AddonConfig;
import com.draconicntm.addon.compat.DECompat;
import com.draconicntm.addon.compat.RadCompat;
import com.draconicntm.addon.modules.RadData;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Shows the NTM radiation / digamma protection and the NTM damage cuts of DE chestpieces
 * directly in the item tooltip.
 */
public final class TooltipHandler {
    private TooltipHandler() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof com.brandon3055.draconicevolution.items.equipment.IModularArmor)) {
            return;
        }

        double[] total = {0.0D};
        boolean powered;
        try {
            powered = RadCompat.compute(stack, total);
        } catch (Throwable t) {
            return;
        }
        RadData data = DECompat.getRadModuleData(stack);
        double rawDigamma = 0.0D;
        try {
            rawDigamma = RadCompat.rawDigammaResistance(stack);
        } catch (Throwable ignored) {
        }
        if (total[0] <= 0.0D && rawDigamma <= 0.0D
                && (data == null || (data.radEnergyPerTick() <= 0L && data.digammaEnergyPerTick() <= 0L))) {
            return; // nothing to show for this chestpiece
        }

        List<Component> tooltip = event.getToolTip();
        double noEnergyScale = AddonConfig.get(AddonConfig.NO_ENERGY_RESISTANCE_SCALE, 0.0D);
        double effectiveRad = powered
                ? total[0]
                : (total[0] >= RadCompat.FULL_IMMUNITY_RESISTANCE ? 0.0D : total[0] * noEnergyScale);
        double percent = (1.0D - Math.pow(10.0D, -effectiveRad)) * 100.0D;

        if (total[0] > 0.0D) {
            tooltip.add(Component.translatable("tooltip.draconicntm.rad_resistance",
                    Component.literal(formatPercent(percent)).withStyle(powered ? ChatFormatting.GREEN : ChatFormatting.RED))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (rawDigamma > 0.0D) {
            double effectiveDigamma = powered ? rawDigamma : rawDigamma * noEnergyScale;
            tooltip.add(Component.translatable("tooltip.draconicntm.digamma_resistance",
                    Component.literal(formatPercent(effectiveDigamma * 100.0D)).withStyle(powered ? ChatFormatting.GREEN : ChatFormatting.RED))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (powered) {
            tooltip.add(Component.translatable("tooltip.draconicntm.status_active").withStyle(ChatFormatting.DARK_GREEN));
        } else {
            tooltip.add(Component.translatable("tooltip.draconicntm.status_no_energy").withStyle(ChatFormatting.RED));
        }

        if (data != null && data.chaoticRadModules() > 0
                && AddonConfig.get(AddonConfig.CHAOTIC_FULL_RAD_IMMUNITY, true)) {
            tooltip.add(Component.translatable("tooltip.draconicntm.module_bonus",
                    Component.literal("100%").withStyle(ChatFormatting.DARK_GREEN))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else if (data != null && data.resistance() > 0.0D) {
            double modulePercent = (1.0D - Math.pow(10.0D, -data.resistance())) * 100.0D;
            tooltip.add(Component.translatable("tooltip.draconicntm.module_bonus",
                    Component.literal(formatPercent(modulePercent)).withStyle(ChatFormatting.DARK_GREEN))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (data != null && data.digammaResistance() > 0.0D) {
            tooltip.add(Component.translatable("tooltip.draconicntm.digamma_module_bonus",
                    Component.literal(formatPercent(data.digammaResistance() * 100.0D)).withStyle(ChatFormatting.DARK_GREEN))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (data != null && data.radEnergyPerTick() > 0L) {
            tooltip.add(Component.translatable("tooltip.draconicntm.rad_module_drain",
                    Component.literal(RadData.formatRate(data.radEnergyPerTick())).withStyle(powered ? ChatFormatting.DARK_GREEN : ChatFormatting.RED))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (data != null && data.digammaEnergyPerTick() > 0L) {
            tooltip.add(Component.translatable("tooltip.draconicntm.digamma_module_drain",
                    Component.literal(RadData.formatRate(data.digammaEnergyPerTick())).withStyle(powered ? ChatFormatting.DARK_GREEN : ChatFormatting.RED))
                    .withStyle(ChatFormatting.GRAY));
        }

        // NTM damage cuts actually applied by the damage handler right now.
        double radMultiplier = powered ? AddonConfig.get(AddonConfig.RADIATION_DAMAGE_MULTIPLIER, 0.1D) : 1.0D;
        double otherMultiplier = powered ? AddonConfig.get(AddonConfig.NTM_DAMAGE_MULTIPLIER, 0.5D) : 1.0D;
        double radCut = Math.max(0.0D, 1.0D - radMultiplier) * 100.0D;
        double otherCut = Math.max(0.0D, 1.0D - otherMultiplier) * 100.0D;
        tooltip.add(Component.translatable("tooltip.draconicntm.damage_rad",
                Component.literal(formatWholePercent(radCut)).withStyle(radCut > 0.0D ? ChatFormatting.GREEN : ChatFormatting.RED))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.draconicntm.damage_other",
                Component.literal(formatWholePercent(otherCut)).withStyle(otherCut > 0.0D ? ChatFormatting.GREEN : ChatFormatting.RED))
                .withStyle(ChatFormatting.GRAY));
    }

    private static String formatPercent(double percent) {
        if (percent >= 99.95D) {
            return "100%";
        }
        if (percent <= 0.05D) {
            return "0%";
        }
        return String.format("%.1f%%", percent);
    }

    private static String formatWholePercent(double percent) {
        if (percent >= 99.5D) {
            return "100%";
        }
        if (percent <= 0.5D) {
            return "0%";
        }
        return String.format("%.0f%%", percent);
    }
}
