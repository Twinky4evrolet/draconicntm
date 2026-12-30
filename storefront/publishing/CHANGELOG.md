# Changelog

## 1.2.0 — 2026-12-30

### Added
- **Core-based crafting chain for the Chaotic modules:**
  - Dragon Core = 4 gold ingots + 4 unawakened draconium ingots (`c:ingots/draconium`) + 1 diamond.
  - 7 compression tiers (5 → 1 plus shape): Dense, Compressed, Enriched, Crystalline Dragon Core, Draconic Singularity, Draconic Nexus, Ascendant Dragon Core.
  - **Radiation Core** (4× Draconic Nexus + 4× Draconic Singularity) = 75,000 base cores = **300,000 draconium ingots + 300,000 gold + 75,000 diamonds**.
  - **Digamma Core** (3× Ascendant Dragon Core + 1× Draconic Nexus) = 250,000 base cores = **1,000,000 draconium ingots + 1,000,000 gold + 250,000 diamonds**.
- **Draconic Radiation Shield:** raises NTM radiation protection to 95% on any chestpiece tier; simple craft (gold + awakened draconium + Awakened Core); upkeep 40,000 RF/t.
- **Chaotic Radiation Shield:** 100% NTM radiation immunity on any chestpiece tier; upkeep 50,000,000 RF/t.
- **Chaotic Digamma Shield:** 100% NTM digamma immunity; upkeep 100,000,000 RF/t.
- README section with the DE `ModuleStats.cfg` overrides needed to sustain the Chaotic modules (chaotic energy capacity 64B / transfer 1.024B, chaotic energy link 500M OP/t, activation 0).

### Changed
- Digamma protection now comes **only** from the Chaotic Digamma Shield (chestpieces have no innate digamma resistance; no other digamma modules exist).
- Module upkeep is charged every tick while the chestpiece is worn (not only in irradiated areas). Draining now uses `modifyEnergyStored(-amount)` because DE's `ModularOPStorage` is receive-only and `extractOP()` always returned 0.
- Chaotic Radiation Shield no longer requires a Chaotic chestpiece for 100% immunity.
- Simplified Draconic Radiation Shield craft: `minecraft:gold_ingot` + `c:ingots/draconium_awakened` + `draconicevolution:awakened_core`.

### Removed
- Chaotic Large Digamma Shield (2×2 module), Wyvern Radiation Shield, Wyvern Digamma Shield and Draconic Digamma Shield with their recipes, models, textures, lang keys and config options.

## 1.1.0 — 2026-12-30

### Added
- **Curios support:** DE modular chestpieces are now found both in the vanilla chest slot and in any active Curios slot (`CuriosApi.findFirstCurio`). Curios is an optional dependency.
- **100% radiation protection:** a Chaotic chestpiece with a Chaotic Radiation Shield module installed and powered now blocks 100% of NTM radiation (`chaoticFullRadImmunity`, enabled by default).
- **NTM digamma protection:** new mixin into `HbmLivingProps.incrementDigamma` scales every digamma gain by `1 - resistance`.
  - Base reduction: Wyvern 50%, Draconic 65%, Chaotic 80%.
  - New modules: Wyvern / Draconic / Chaotic Digamma Shield (+10% / +15% / +20% each, cap 100%).
- **New Digamma Shield modules:** Wyvern, Draconic and Chaotic variants registered in DE's module registry, with textures, models, recipes, en_us/ru_ru localizations and creative tab entries.
- **Tooltip damage cuts:** chestpiece tooltips now show NTM damage reduction (`NTM radiation damage cut: -90%`, `NTM damage cut: -50%`), digamma protection and module contributions.
- `hbm:digamma` added to the default radiation damage type list.
- `curios` declared as an optional dependency in `neoforge.mods.toml`.

### Changed
- **Module recipes reworked:** all radiation shield recipes now use only Draconic Evolution, vanilla Minecraft and addon items — NTM items (lead plates, gas mask filter, schrabidium, euphemium, etc.) removed.
- Digamma protection is energy-aware like radiation protection: it turns off below `minEnergyForProtection`.

### Fixed
- Curios-worn chestpieces no longer lose radiation/digamma protection, energy drain, damage reduction or tooltip values.

## 1.0.0 — 2026-12-29

### Added
- Initial release: NTM radiation resistance for Wyvern / Draconic / Chaotic DE chestpieces via `HazmatRegistry` mixin.
- Three Radiation Shield modules for the DE module grid.
- NTM damage reduction and energy drain while the chestpiece is powered.
- Common config (`config/draconicntm-common.toml`).
