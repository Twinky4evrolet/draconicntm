package com.draconicntm.addon;

import com.draconicntm.addon.handlers.RadProtectionHandler;
import com.draconicntm.addon.handlers.TooltipHandler;
import com.draconicntm.addon.modules.RadModuleData;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Draconic NTM: Rad Shielding
 *
 * <p>Compatibility addon between Draconic Evolution (modid {@code draconicevolution}) and
 * NTM: Decentralized Edition (modid {@code hbm}) for Minecraft 1.21.1 / NeoForge.
 *
 * <ul>
 *   <li>Adds NTM radiation resistance to DE modular chestpieces (config driven, energy aware).
 *   <li>Adds three DE module items (wyvern / draconic / chaotic rad shield).
 *   <li>Reduces NTM-sourced damage while the chestpiece has energy, draining OP per point absorbed.
 * </ul>
 */
@Mod(DraconicNtm.MODID)
public final class DraconicNtm {
    public static final String MODID = "draconicntm";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DraconicNtm(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, AddonConfig.SPEC);

        RadModuleData.init(modEventBus);
        NeoForge.EVENT_BUS.register(RadProtectionHandler.class);
        NeoForge.EVENT_BUS.register(TooltipHandler.class);

        // Register this mod as a module texture provider so our module textures are stitched
        // into the Draconic Evolution module atlas (draconicevolution:textures/atlas/module.png).
        // Must happen during construction, before client resources are loaded.
        if (ModList.get().isLoaded("draconicevolution")) {
            com.brandon3055.draconicevolution.api.DraconicAPI.addModuleProvider(MODID);
        }

        LOGGER.info("Draconic NTM: Rad Shielding loaded (DE: {}, NTM: {})",
                ModList.get().isLoaded("draconicevolution"),
                ModList.get().isLoaded("hbm"));
    }
}
