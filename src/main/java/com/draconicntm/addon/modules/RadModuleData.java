package com.draconicntm.addon.modules;

import com.brandon3055.brandonscore.api.TechLevel;
import com.brandon3055.draconicevolution.api.modules.Module;
import com.brandon3055.draconicevolution.api.modules.lib.ModuleImpl;
import com.brandon3055.draconicevolution.init.DEModules;
import com.draconicntm.addon.AddonConfig;
import com.draconicntm.addon.DraconicNtm;
import com.draconicntm.addon.items.RadModuleItem;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registration of the rad shield modules and their items.
 *
 * <p>The modules are registered into DE's custom module registry
 * ({@code draconicevolution:modules}) so they behave exactly like vanilla DE modules:
 * they can be installed in the module grid, are synced to clients, serialize with the
 * host item and show up in the module table's "supported modules" list.
 */
public final class RadModuleData {
    private RadModuleData() {}

    public static final DeferredRegister<Module<?>> MODULES =
            DeferredRegister.create(DEModules.MODULE_KEY, DraconicNtm.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, DraconicNtm.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DraconicNtm.MODID);

    // ------------------------------------------------------------------ modules

    public static final Supplier<Module<RadData>> WYVERN_RAD_SHIELD = MODULES.register("wyvern_rad_shield",
            () -> new ModuleImpl<>(RadModuleTypes.RAD_PROTECTION, TechLevel.WYVERN,
                    m -> new RadData(AddonConfig.get(AddonConfig.MODULE_BONUS_WYVERN, 0.3D),
                            AddonConfig.get(AddonConfig.ENERGY_PER_SECOND, 40L))));

    public static final Supplier<Module<RadData>> DRACONIC_RAD_SHIELD = MODULES.register("draconic_rad_shield",
            () -> new ModuleImpl<>(RadModuleTypes.RAD_PROTECTION, TechLevel.DRACONIC,
                    m -> new RadData(AddonConfig.get(AddonConfig.MODULE_BONUS_DRACONIC, 0.5D),
                            AddonConfig.get(AddonConfig.ENERGY_PER_SECOND, 40L))));

    public static final Supplier<Module<RadData>> CHAOTIC_RAD_SHIELD = MODULES.register("chaotic_rad_shield",
            () -> new ModuleImpl<>(RadModuleTypes.RAD_PROTECTION, TechLevel.CHAOTIC,
                    m -> new RadData(AddonConfig.get(AddonConfig.MODULE_BONUS_CHAOTIC, 0.9D),
                            AddonConfig.get(AddonConfig.ENERGY_PER_SECOND, 40L))));

    // ------------------------------------------------------------------ items

    public static final Supplier<Item> ITEM_WYVERN_RAD_SHIELD =
            ITEMS.register("item_wyvern_rad_shield", () -> new RadModuleItem(WYVERN_RAD_SHIELD));
    public static final Supplier<Item> ITEM_DRACONIC_RAD_SHIELD =
            ITEMS.register("item_draconic_rad_shield", () -> new RadModuleItem(DRACONIC_RAD_SHIELD));
    public static final Supplier<Item> ITEM_CHAOTIC_RAD_SHIELD =
            ITEMS.register("item_chaotic_rad_shield", () -> new RadModuleItem(CHAOTIC_RAD_SHIELD));

    // ------------------------------------------------------------------ creative tab

    public static final Supplier<CreativeModeTab> TAB = TABS.register("modules", () -> CreativeModeTab.builder()
            .title(net.minecraft.network.chat.Component.translatable("itemGroup.draconicntm.modules"))
            .icon(() -> new ItemStack(ITEM_DRACONIC_RAD_SHIELD.get()))
            .displayItems((params, output) -> {
                output.accept(ITEM_WYVERN_RAD_SHIELD.get());
                output.accept(ITEM_DRACONIC_RAD_SHIELD.get());
                output.accept(ITEM_CHAOTIC_RAD_SHIELD.get());
            })
            .build());

    public static void init(IEventBus modEventBus) {
        MODULES.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        modEventBus.addListener(RadModuleData::addCreative);
        modEventBus.addListener(RadModuleData::registerCapabilities);
    }

    /**
     * DE only registers the {@code module} item capability for its own module items.
     * Our items must expose it too, otherwise the module grid cannot resolve the module
     * from the stack ({@code ModuleItem.getModule(stack)} is capability based).
     */
    private static void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerItem(com.brandon3055.draconicevolution.api.capability.DECapabilities.Module.ITEM,
                (stack, ctx) -> (com.brandon3055.draconicevolution.api.capability.ModuleProvider<?>) ITEM_WYVERN_RAD_SHIELD.get(),
                ITEM_WYVERN_RAD_SHIELD.get());
        event.registerItem(com.brandon3055.draconicevolution.api.capability.DECapabilities.Module.ITEM,
                (stack, ctx) -> (com.brandon3055.draconicevolution.api.capability.ModuleProvider<?>) ITEM_DRACONIC_RAD_SHIELD.get(),
                ITEM_DRACONIC_RAD_SHIELD.get());
        event.registerItem(com.brandon3055.draconicevolution.api.capability.DECapabilities.Module.ITEM,
                (stack, ctx) -> (com.brandon3055.draconicevolution.api.capability.ModuleProvider<?>) ITEM_CHAOTIC_RAD_SHIELD.get(),
                ITEM_CHAOTIC_RAD_SHIELD.get());
    }

    /** Also expose the modules in DE's own "modules" creative tab. */
    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation deModulesTab = ResourceLocation.fromNamespaceAndPath("draconicevolution", "modules");
        if (event.getTabKey().location().equals(deModulesTab)) {
            event.accept(ITEM_WYVERN_RAD_SHIELD.get());
            event.accept(ITEM_DRACONIC_RAD_SHIELD.get());
            event.accept(ITEM_CHAOTIC_RAD_SHIELD.get());
        }
    }
}
