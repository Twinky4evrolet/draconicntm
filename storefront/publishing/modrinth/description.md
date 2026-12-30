# Draconic NTM: Rad Shielding

A lightweight compatibility addon between **[Draconic Evolution](https://modrinth.com/mod/draconic-evolution)** and **NTM: Decentralized Edition** (HBM's Nuclear Tech Mod for Minecraft 1.21.1).

Draconic Evolution armour is powerful — but it does nothing against NTM radiation or digamma. This addon connects the two mods: your DE chestpiece (including one worn in a **Curios** slot) now protects you from NTM radiation and digamma, and you can install new **Radiation Shield** and **Digamma Shield** modules into its module grid.

> **Minecraft 1.21.1 · NeoForge 21.1.x · Java 21**

---

## Features

### ☢ NTM radiation protection

A worn Draconic Evolution modular chestpiece grants NTM radiation resistance. NTM multiplies incoming radiation doses by `10^-resistance`, so higher resistance means exponentially less radiation:

| Chestpiece | Base protection | Equivalent resistance |
|---|---|---|
| Wyvern | ~60% | 0.4 |
| Draconic | ~80% | 0.7 |
| Chaotic | ~92% | 1.1 |

- **Draconic Radiation Shield** (1×1, Draconic): raises radiation protection to **95%** on any chestpiece tier. Upkeep **40,000 RF/t**.
- **Chaotic Radiation Shield** (1×1, Chaotic): **100% radiation immunity** on any chestpiece tier. Upkeep **50,000,000 RF/t**.
- Works when the chestpiece is worn in the vanilla chest slot **or in any active Curios slot**.
- Protection is **energy-aware**: the chestpiece needs at least 200 OP stored. Without energy protection switches off (configurable).

### ☣ NTM digamma protection

NTM's digamma permanently shrinks your maximum health. Chestpieces have **no innate digamma resistance**; protection comes only from the **Chaotic Digamma Shield**:

- **Chaotic Digamma Shield** (1×1, Chaotic): **100% digamma immunity**, reduces every digamma gain from NTM sources to zero. Upkeep **100,000,000 RF/t**.
- Direct `hbm:digamma` damage is also reduced by the damage handler below.

### 🧩 Three new Draconic Evolution modules

All modules are real DE modules: registered in DE's module registry, installable in the module grid of a modular chestpiece (CHESTPIECE category), synced to clients, and shown in Draconic Evolution's **Modules** creative tab as well as in the addon's own creative tab.

- **Draconic Radiation Shield** — 95% radiation protection, cheap craft, 40,000 RF/t.
- **Chaotic Radiation Shield** — 100% radiation immunity, 50,000,000 RF/t.
- **Chaotic Digamma Shield** — 100% digamma immunity, 100,000,000 RF/t.

Module upkeep is charged **every tick while the chestpiece is worn**, not only in irradiated areas.

### 🛡 NTM damage reduction

While the chestpiece has enough energy, direct damage from NTM (`hbm:` damage sources) is reduced:

- Radiation-type damage (`hbm:radiation`, `hbm:nuclear_blast`, `hbm:tau_blast`, `hbm:pink_cloud`, `hbm:cloud`, `hbm:taint`, `hbm:digamma`) — **×0.1 (-90%)**
- All other NTM damage — **×0.5 (-50%)**

Each point of absorbed damage drains **25 OP** from the chestpiece. Standing in an irradiated area (or carrying rads) drains **40 OP/s**. Both multipliers are configurable.

### 📋 Informative tooltips

The chestpiece tooltip shows everything relevant at a glance, both in your inventory and when held:

- `NTM Radiation Blocked: 100%`
- `NTM Digamma Protection: 100%`
- `Active (powered by chestpiece energy)` / `Offline: chestpiece is out of energy`
- Rad shield module contribution and digamma module contribution
- Module energy drain in RF/t
- `NTM radiation damage cut: -90%` and `NTM damage cut: -50%`

---

## Modules & recipes

All recipes are shaped `3×3` and use **only Draconic Evolution, vanilla Minecraft and the addon's own items** — no NTM items are required.

### Core chain

**Dragon Core** — gold ingots in the corners, unawakened draconium ingots (`c:ingots/draconium`) on the edges, diamond in the center:

```
G D G
D X D
G D G
```

Then compress **5 → 1** in a plus shape (` C / CCC / C `) through seven tiers:

| Tier | Item | Base cores | Draconium ingots | Gold ingots | Diamonds |
|---|---|---|---|---|---|
| T0 | Dragon Core | 1 | 4 | 4 | 1 |
| T1 | Dense Dragon Core | 5 | 20 | 20 | 5 |
| T2 | Compressed Dragon Core | 25 | 100 | 100 | 25 |
| T3 | Enriched Dragon Core | 125 | 500 | 500 | 125 |
| T4 | Crystalline Dragon Core | 625 | 2,500 | 2,500 | 625 |
| T5 | Draconic Singularity | 3,125 | 12,500 | 12,500 | 3,125 |
| T6 | Draconic Nexus | 15,625 | 62,500 | 62,500 | 15,625 |
| T7 | Ascendant Dragon Core | 78,125 | 312,500 | 312,500 | 78,125 |

Final cores:

| Item | Recipe | Base cores | Draconium ingots | Gold ingots | Diamonds |
|---|---|---|---|---|---|
| **Radiation Core** | 4× Draconic Nexus + 4× Draconic Singularity | 75,000 | **300,000** | 300,000 | 75,000 |
| **Digamma Core** | 3× Ascendant Dragon Core + 1× Draconic Nexus | 250,000 | **1,000,000** | 1,000,000 | 250,000 |

### Modules

| Module | Recipe |
|---|---|
| **Draconic Radiation Shield** | `G A G / A E A / G A G`: `G` = `minecraft:gold_ingot`, `A` = `c:ingots/draconium_awakened`, `E` = `draconicevolution:awakened_core` |
| **Chaotic Radiation Shield** | `C N C / N R N / C N C`: `C` = `draconicevolution:chaotic_core`, `N` = `minecraft:nether_star`, `R` = Radiation Core |
| **Chaotic Digamma Shield** | `C N C / N D N / C N C`: `C` = `draconicevolution:chaotic_core`, `N` = `minecraft:nether_star`, `D` = Digamma Core |

---

## ⚠ Required Draconic Evolution config for Chaotic modules

Chaotic modules cost 50M / 100M RF per tick, which is far above DE's default limits (64M capacity per Chaotic Energy Module, 1,024,000 transfer, 128,000 OP/t Energy Link, plus a 64M activation cost that is paid from the chestpiece itself). Edit `config/brandon3055/ModuleStats.cfg` on the host/server (and ideally on clients too) and enable the overrides:

```cfg
"draconicevolution:chaotic_energy" {
    B:"override"=true
    L:"capacity"=64000000000
    L:"transfer"=1024000000
}

"draconicevolution:chaotic_energy_link" {
    B:"override"=true
    L:"activation"=0
    L:"operation"=8192
    L:"transfer"=500000000
    B:"dimensional"=true
}
```

This gives one Chaotic Energy Module 64B OP capacity and 1.024B OP/t input, and lets one Chaotic Energy Link pull up to 500M OP/t from an Energy Core with instant activation. Restart the game after editing. The Draconic Radiation Shield (40,000 RF/t) works with default DE settings. If you do not want to edit DE, lower `chaoticRadModuleEnergyPerTick` / `chaoticDigammaModuleEnergyPerTick` in `config/draconicntm-common.toml`.

---

## Requirements

| Dependency | Required? | Version |
|---|---|---|
| Minecraft | yes | **1.21.1** |
| NeoForge | yes | **21.1.x** (built against 21.1.266) |
| [Draconic Evolution](https://modrinth.com/mod/draconic-evolution) | yes | **3.1.4+** (tested with 3.1.4.633) |
| [NTM: Decentralized Edition](https://www.curseforge.com/minecraft/mc-mods/ntm-decentralized-edition) | yes | **1.0.0-beta.16+** (tested with beta.16) |
| [Curios API](https://modrinth.com/mod/curios) | optional | 9.x (only needed to wear the chestpiece in a Curios slot) |

> **Note:** NTM: Decentralized Edition is hosted on CurseForge, not on Modrinth. Install it from CurseForge together with this addon. The addon itself does not bundle any code or assets from Draconic Evolution or NTM.

---

## Installation

1. Install NeoForge 21.1.x for Minecraft 1.21.1.
2. Put **Draconic Evolution**, **NTM: Decentralized Edition** and this mod (`draconicntm-1.2.0.jar`) into your `mods/` folder.
3. Optionally add **Curios API** if you want to wear the chestpiece in a Curios slot.
4. For Chaotic modules apply the `ModuleStats.cfg` overrides above.
5. Launch the game. The mod works on both client and server; on a dedicated server it must be installed on both sides.

---

## Configuration

The common config is generated at `config/draconicntm-common.toml`:

```toml
[resistance]
    baseWyvern = 0.4
    baseDraconic = 0.7
    baseChaotic = 1.1
    draconicModuleBonus = 1.30103   # Draconic Radiation Shield -> 95%
    maxModuleBonus = 1.5
    maxTotalResistance = 3.0
    chaoticFullRadImmunity = true   # Chaotic Radiation Shield -> 100%
    noEnergyResistanceScale = 0.0

[digamma]
    chaoticDigammaBonus = 1.0       # Chaotic Digamma Shield -> 100%
    maxDigammaResistance = 1.0

[energy]
    minEnergyForProtection = 200
    radModuleEnergyPerTick = 40000             # Draconic Radiation Shield (always)
    chaoticRadModuleEnergyPerTick = 50000000   # Chaotic Radiation Shield (always)
    chaoticDigammaModuleEnergyPerTick = 100000000  # Chaotic Digamma Shield (always)
    energyPerSecondWhileIrradiated = 40
    energyPerDamagePointAbsorbed = 25

[damage]
    radiationDamageMultiplier = 0.1
    ntmDamageMultiplier = 0.5
    radiationDamageTypes = ["hbm:radiation", "hbm:nuclear_blast", "hbm:tau_blast", "hbm:pink_cloud", "hbm:cloud", "hbm:taint", "hbm:digamma"]
```

---

## How it works

- **Radiation:** a Mixin injects into `com.hbm.handler.HazmatRegistry#getResistance(LivingEntity)` and adds the DE chestpiece resistance, so every NTM system that scales doses by armour resistance uses it automatically.
- **Digamma:** a Mixin into `com.hbm.extprop.HbmLivingProps#incrementDigamma(LivingEntity, double)` scales every digamma gain by `1 - resistance`.
- **Chestpiece lookup:** the chestpiece is searched in the vanilla chest slot first, then in Curios slots via the Curios API. Curios is an optional dependency, loaded only if present.
- **Damage:** `LivingDamageEvent.Pre` scales `hbm:` damage sources and drains OP.
- **Energy drain:** `EntityTickEvent.Post` drains the module upkeep every tick while the chestpiece is worn, plus the legacy irradiated-area upkeep every second.

This addon does **not** modify Draconic Evolution or NTM jars — it is a separate mod that hooks into their public APIs and a few stable NTM methods.

---

## Limitations

- This addon does **not** grant NTM's full HAZMAT / SEALED suit immunity (`hbm:suit_protection`). It is a percentage-based resistance layered on top of NTM radiation handling. NTM's `ContaminationType.RAD_BYPASS` still ignores resistance.
- Mixins use `require = 0`: if a future NTM update renames the target methods, the addon will load without crashing but the affected protection will silently stop working.
- Protection is disabled when the chestpiece drops below 200 OP. Chaotic modules need the DE `ModuleStats.cfg` overrides above to be sustainable.

---

## Links & license

- **Source code (GitHub):** https://github.com/Twinky4evrolet/draconicntm
- **Issues / bug reports:** https://github.com/Twinky4evrolet/draconicntm/issues
- **License:** MIT (addon code only). Draconic Evolution and NTM: Decentralized Edition are separate projects by their respective authors; this addon is not affiliated with or endorsed by them.

---

<details>
<summary><b>Русское описание (кратко)</b></summary>

**Draconic NTM: Rad Shielding** — аддон-совместимость Draconic Evolution и NTM: Decentralized Edition для Minecraft 1.21.1 (NeoForge).

- Надетый нагрудник DE (Wyvern / Draconic / Chaotic) защищает от радиации NTM: база ~60% / ~80% / ~92%, работает в слоте брони и в слотах Curios.
- **Драконий радиационный щит** (1×1): защита от радиации 95% на любом нагруднике, расход 40 000 RF/тик, простой крафт.
- **Хаотический радиационный щит** (1×1): 100% защита от радиации, расход 50 000 000 RF/тик.
- **Хаотический дигамма-щит** (1×1): 100% защита от дигаммы (у нагрудников врождённой защиты от дигаммы нет), расход 100 000 000 RF/тик.
- Расход модулей списывается каждый тик, пока нагрудник надет. Без энергии (< 200 OP) защита отключается.
- Крафт через ядра: базовое Драконье ядро (4 золота + 4 не пробуждённых слитка дракония + алмаз), 7 ступеней сжатия 5→1 (до Высшего драконьего ядра). Ядро радиационной защиты = 300 000 слитков дракония + 300 000 золота + 75 000 алмазов; Ядро дигамма-защиты = 1 000 000 слитков дракония + 1 000 000 золота + 250 000 алмазов.
- Пока нагрудник запитан: урон NTM режется (радиационный на 90%, прочий на 50%), расход 40 OP/с в заражённой зоне и 25 OP за единицу поглощённого урона.
- Для Chaotic-модулей нужно поднять лимиты в `config/brandon3055/ModuleStats.cfg` (см. раздел выше): `chaotic_energy` capacity 64 млрд / transfer 1,024 млрд, `chaotic_energy_link` transfer 500 млн/тик, activation 0. Драконьему щиту (40k RF/тик) это не нужно.
- Требования: Minecraft 1.21.1, NeoForge 21.1.x, Draconic Evolution 3.1.4+, NTM: Decentralized Edition 1.0.0-beta.16+ (с CurseForge), Curios — опционально.
- Не выдаёт полный HAZMAT/SEALED-иммунитет NTM; `ContaminationType.RAD_BYPASS` игнорирует сопротивление.

</details>
