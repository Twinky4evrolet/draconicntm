package com.draconicntm.addon.compat;

import com.brandon3055.draconicevolution.items.equipment.IModularArmor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/**
 * Optional Curios integration. This class is only touched after checking that Curios is
 * loaded, so the addon still works in packs without Curios.
 */
final class CuriosCompat {
    private CuriosCompat() {}

    /** Finds a modular DE chestpiece equipped in any active Curios slot (body/chest/...). */
    static ItemStack findModularArmor(LivingEntity entity) {
        if (!ModList.get().isLoaded("curios")) {
            return ItemStack.EMPTY;
        }
        try {
            return CuriosApi.getCuriosInventory(entity)
                    .flatMap(handler -> handler.findFirstCurio(CuriosCompat::isModularArmor))
                    .map(SlotResult::stack)
                    .orElse(ItemStack.EMPTY);
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    private static boolean isModularArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof IModularArmor;
    }
}
