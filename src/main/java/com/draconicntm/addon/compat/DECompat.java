package com.draconicntm.addon.compat;

import com.brandon3055.brandonscore.api.power.IOPStorage;
import com.brandon3055.brandonscore.capability.CapabilityOP;
import com.brandon3055.draconicevolution.api.capability.DECapabilities;
import com.brandon3055.draconicevolution.api.capability.ModuleHost;
import com.brandon3055.draconicevolution.items.equipment.IModularArmor;
import com.draconicntm.addon.modules.RadData;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Small helpers around the Draconic Evolution API. All DE classes are only touched from
 * here so class loading stays contained (DE is a hard dependency, but keeping the surface
 * small makes version drift obvious).
 */
public final class DECompat {
    private DECompat() {}

    /**
     * @return the worn DE modular chestpiece (any tier): vanilla chest slot first,
     *         otherwise any active Curios slot, or {@link ItemStack#EMPTY}.
     */
    public static ItemStack getWornChestpiece(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (isModularArmor(chest)) {
            return chest;
        }
        ItemStack curio = CuriosCompat.findModularArmor(entity);
        return isModularArmor(curio) ? curio : ItemStack.EMPTY;
    }

    private static boolean isModularArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof IModularArmor;
    }

    /** @return the OP storage of the chestpiece, or null if it has none. */
    public static IOPStorage getEnergy(ItemStack chestpiece) {
        return chestpiece.getCapability(CapabilityOP.ITEM);
    }

    /** @return combined {@link RadData} of all installed rad/digamma shield modules, or null. */
    public static RadData getRadModuleData(ItemStack chestpiece) {
        try (ModuleHost host = DECapabilities.getHost(chestpiece)) {
            if (host == null) {
                return null;
            }
            RadData rad = host.getModuleData(com.draconicntm.addon.modules.RadModuleTypes.RAD_PROTECTION);
            RadData digamma = host.getModuleData(com.draconicntm.addon.modules.RadModuleTypes.DIGAMMA_PROTECTION);
            if (rad == null) {
                return digamma;
            }
            return digamma == null ? rad : rad.combine(digamma);
        }
    }
}
