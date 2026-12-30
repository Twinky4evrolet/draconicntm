package com.draconicntm.addon.handlers;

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
 * Shows the NTM radiation protection of DE chestpieces directly in the item tooltip:
 * base resistance of the tier + installed module bonus + active/offline state.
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
        if (total[0] <= 0.0D && !hasRadModules(stack)) {
            return; // plain DE chestpiece without modules and base protection disabled in config
        }

        List<Component> tooltip = event.getToolTip();
        double percent = (1.0D - Math.pow(10.0D, -total[0])) * 100.0D;
        if (powered) {
            tooltip.add(Component.translatable("tooltip.draconicntm.rad_resistance",
                    Component.literal(String.format("%.1f%%", percent)).withStyle(ChatFormatting.GREEN))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.draconicntm.status_active").withStyle(ChatFormatting.DARK_GREEN));
        } else {
            tooltip.add(Component.translatable("tooltip.draconicntm.rad_resistance",
                    Component.literal(String.format("%.1f%%", percent)).withStyle(ChatFormatting.RED))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.draconicntm.status_no_energy").withStyle(ChatFormatting.RED));
        }

        RadData data = DECompat.getRadModuleData(stack);
        if (data != null && data.resistance() > 0.0D) {
            double modulePercent = (1.0D - Math.pow(10.0D, -data.resistance())) * 100.0D;
            tooltip.add(Component.translatable("tooltip.draconicntm.module_bonus",
                    Component.literal(String.format("%.1f%%", modulePercent)).withStyle(ChatFormatting.DARK_GREEN))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static boolean hasRadModules(ItemStack chestpiece) {
        RadData data = DECompat.getRadModuleData(chestpiece);
        return data != null && data.resistance() > 0.0D;
    }
}
