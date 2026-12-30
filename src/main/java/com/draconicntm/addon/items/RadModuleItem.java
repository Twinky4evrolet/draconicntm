package com.draconicntm.addon.items;

import com.brandon3055.draconicevolution.api.modules.Module;
import com.brandon3055.draconicevolution.api.modules.items.ModuleItem;
import com.draconicntm.addon.modules.RadData;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Module item for the radiation / digamma shield modules. Adds a short description line
 * below the stat block that {@link ModuleItem} already renders.
 */
public class RadModuleItem extends ModuleItem<RadData> {
    private final boolean digamma;

    public RadModuleItem(Supplier<? extends Module<?>> moduleSupplier) {
        this(moduleSupplier, false);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public RadModuleItem(Supplier<? extends Module<?>> moduleSupplier, boolean digamma) {
        super((Supplier) moduleSupplier);
        this.digamma = digamma;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (digamma) {
            tooltip.add(Component.translatable("module.draconicntm.digamma_shield.desc").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("module.draconicntm.digamma_shield.install").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.translatable("module.draconicntm.rad_shield.desc").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("module.draconicntm.rad_shield.install").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
