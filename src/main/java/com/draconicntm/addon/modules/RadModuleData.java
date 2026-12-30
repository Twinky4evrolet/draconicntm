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
 * Registration of the rad / digamma shield modules, their items and the crafting cores.
 *
 * <p>The modules are registered into DE's custom module registry
 * ({@code draconicevolution:modules}) so they behave exactly like vanilla DE modules:
 * they can be installed in the module grid, are synced to clients, serialize with the
 * host item and show up in the module table's "supported modules" list.
 *
 * <p>v1.2.0 module roster:
 * <ul>
 *   <li>Draconic Radiation Shield (1x1, Draconic): 95% NTM radiation protection, cheap craft, 40k RF/t.
 *   <li>Chaotic Radiation Shield (1x1, Chaotic): 100% NTM radiation immunity, 50M RF/t.
 *   <li>Chaotic Digamma Shield (1x1, Chaotic): 100% NTM digamma immunity, 100M RF/t.
 * </ul>
 */
public final class RadModuleData {
    private RadModuleData() {}

    public static final DeferredRegister<Module<?>> MODULES =
            DeferredRegister.create(DEModules.MODULE_KEY, DraconicNtm.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, DraconicNtm.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DraconicNtm.MODID);

    // ------------------------------------------------------------------ radiation modules

    /** Cheap Draconic-tier shield: raises radiation protection to 95% (resistance 1.30103). */
    public static final Supplier<Module<RadData>> DRACONIC_RAD_SHIELD = MODULES.register("draconic_rad_shield",
            () -> new ModuleImpl<>(RadModuleTypes.RAD_PROTECTION, TechLevel.DRACONIC,
                    m -> new RadData(AddonConfig.get(AddonConfig.DRACONIC_MODULE_BONUS, 1.30103D), 0.0D,
                            AddonConfig.get(AddonConfig.RAD_MODULE_ENERGY_PER_TICK, 40000L), 0L, 0)));

    /** Chaotic-tier radiation shield: full 100% radiation immunity, 50M RF/t upkeep. */
    public static final Supplier<Module<RadData>> CHAOTIC_RAD_SHIELD = MODULES.register("chaotic_rad_shield",
            () -> new ModuleImpl<>(RadModuleTypes.RAD_PROTECTION, TechLevel.CHAOTIC,
                    m -> new RadData(1.0D, 0.0D,
                            AddonConfig.get(AddonConfig.CHAOTIC_RAD_MODULE_ENERGY_PER_TICK, 50000000L), 0L, 1)));

    // ------------------------------------------------------------------ digamma modules

    /** The only digamma module: full 100% digamma immunity, 100M RF/t upkeep. */
    public static final Supplier<Module<RadData>> CHAOTIC_DIGAMMA_SHIELD = MODULES.register("chaotic_digamma_shield",
            () -> new ModuleImpl<>(RadModuleTypes.DIGAMMA_PROTECTION, TechLevel.CHAOTIC,
                    m -> new RadData(0.0D, AddonConfig.get(AddonConfig.CHAOTIC_DIGAMMA_BONUS, 1.0D),
                            0L, AddonConfig.get(AddonConfig.CHAOTIC_DIGAMMA_MODULE_ENERGY_PER_TICK, 100000000L), 0)));

    // ------------------------------------------------------------------ module items

    public static final Supplier<Item> ITEM_DRACONIC_RAD_SHIELD =
            ITEMS.register("item_draconic_rad_shield", () -> new RadModuleItem(DRACONIC_RAD_SHIELD));
    public static final Supplier<Item> ITEM_CHAOTIC_RAD_SHIELD =
            ITEMS.register("item_chaotic_rad_shield", () -> new RadModuleItem(CHAOTIC_RAD_SHIELD));
    public static final Supplier<Item> ITEM_CHAOTIC_DIGAMMA_SHIELD =
            ITEMS.register("item_chaotic_digamma_shield", () -> new RadModuleItem(CHAOTIC_DIGAMMA_SHIELD, true));

    // ------------------------------------------------------------------ crafting cores
    // Compression chain: each tier = 5 of the previous tier (fits the 3x3 grid as a plus shape).
    // A base Dragon Core = 4 unawakened draconium ingots + 4 gold ingots + 1 diamond.
    //   T0 = 1, T1 = 5, T2 = 25, T3 = 125, T4 = 625, T5 = 3,125, T6 = 15,625, T7 = 78,125 base cores.
    // Digamma Core = 3 x T7 + 1 x T6  = 250,000 base cores = 1,000,000 draconium + 1,000,000 gold + 250,000 diamonds.
    // Radiation Core = 4 x T6 + 4 x T5 = 75,000 base cores = 300,000 draconium + 300,000 gold + 75,000 diamonds.

    public static final Supplier<Item> ITEM_DRAGON_CORE =
            ITEMS.register("item_dragon_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_DENSE_DRAGON_CORE =
            ITEMS.register("item_dense_dragon_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_COMPRESSED_DRAGON_CORE =
            ITEMS.register("item_compressed_dragon_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_ENRICHED_DRAGON_CORE =
            ITEMS.register("item_enriched_dragon_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_CRYSTALLINE_DRAGON_CORE =
            ITEMS.register("item_crystalline_dragon_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_DRACONIC_SINGULARITY =
            ITEMS.register("item_draconic_singularity", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_DRACONIC_NEXUS =
            ITEMS.register("item_draconic_nexus", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_ASCENDANT_DRAGON_CORE =
            ITEMS.register("item_ascendant_dragon_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_RAD_CORE =
            ITEMS.register("item_rad_core", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> ITEM_DIGAMMA_CORE =
            ITEMS.register("item_digamma_core", () -> new Item(new Item.Properties()));

    // ------------------------------------------------------------------ creative tab

    public static final Supplier<CreativeModeTab> TAB = TABS.register("modules", () -> CreativeModeTab.builder()
            .title(net.minecraft.network.chat.Component.translatable("itemGroup.draconicntm.modules"))
            .icon(() -> new ItemStack(ITEM_CHAOTIC_DIGAMMA_SHIELD.get()))
            .displayItems((params, output) -> {
                output.accept(ITEM_DRACONIC_RAD_SHIELD.get());
                output.accept(ITEM_CHAOTIC_RAD_SHIELD.get());
                output.accept(ITEM_CHAOTIC_DIGAMMA_SHIELD.get());
                output.accept(ITEM_DRAGON_CORE.get());
                output.accept(ITEM_DENSE_DRAGON_CORE.get());
                output.accept(ITEM_COMPRESSED_DRAGON_CORE.get());
                output.accept(ITEM_ENRICHED_DRAGON_CORE.get());
                output.accept(ITEM_CRYSTALLINE_DRAGON_CORE.get());
                output.accept(ITEM_DRACONIC_SINGULARITY.get());
                output.accept(ITEM_DRACONIC_NEXUS.get());
                output.accept(ITEM_ASCENDANT_DRAGON_CORE.get());
                output.accept(ITEM_RAD_CORE.get());
                output.accept(ITEM_DIGAMMA_CORE.get());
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
        registerModuleCap(event, ITEM_DRACONIC_RAD_SHIELD.get());
        registerModuleCap(event, ITEM_CHAOTIC_RAD_SHIELD.get());
        registerModuleCap(event, ITEM_CHAOTIC_DIGAMMA_SHIELD.get());
    }

    private static void registerModuleCap(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event, Item item) {
        event.registerItem(com.brandon3055.draconicevolution.api.capability.DECapabilities.Module.ITEM,
                (stack, ctx) -> (com.brandon3055.draconicevolution.api.capability.ModuleProvider<?>) item,
                item);
    }

    /** Also expose the modules and cores in DE's own "modules" creative tab. */
    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation deModulesTab = ResourceLocation.fromNamespaceAndPath("draconicevolution", "modules");
        if (event.getTabKey().location().equals(deModulesTab)) {
            event.accept(ITEM_DRACONIC_RAD_SHIELD.get());
            event.accept(ITEM_CHAOTIC_RAD_SHIELD.get());
            event.accept(ITEM_CHAOTIC_DIGAMMA_SHIELD.get());
            event.accept(ITEM_DRAGON_CORE.get());
            event.accept(ITEM_DENSE_DRAGON_CORE.get());
            event.accept(ITEM_COMPRESSED_DRAGON_CORE.get());
            event.accept(ITEM_ENRICHED_DRAGON_CORE.get());
            event.accept(ITEM_CRYSTALLINE_DRAGON_CORE.get());
            event.accept(ITEM_DRACONIC_SINGULARITY.get());
            event.accept(ITEM_DRACONIC_NEXUS.get());
            event.accept(ITEM_ASCENDANT_DRAGON_CORE.get());
            event.accept(ITEM_RAD_CORE.get());
            event.accept(ITEM_DIGAMMA_CORE.get());
        }
    }
}
