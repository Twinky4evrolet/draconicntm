package com.draconicntm.addon.modules;

import com.brandon3055.draconicevolution.api.modules.ModuleCategory;
import com.brandon3055.draconicevolution.api.modules.ModuleType;
import com.brandon3055.draconicevolution.api.modules.types.ModuleTypeImpl;

/**
 * Module types added by this addon. Plain static instances (module types are not
 * registry entries in DE, they are referenced by identity).
 */
public final class RadModuleTypes {
    private RadModuleTypes() {}

    /** Radiation shielding for DE modular chestpieces (uses the default grid entity). */
    public static final ModuleType<RadData> RAD_PROTECTION =
            new ModuleTypeImpl<>("rad_protection", 1, 1, ModuleCategory.CHESTPIECE);

    /** Digamma shielding for DE modular chestpieces (Chaotic Digamma Shield only). */
    public static final ModuleType<RadData> DIGAMMA_PROTECTION =
            new ModuleTypeImpl<>("digamma_protection", 1, 1, ModuleCategory.CHESTPIECE);
}
