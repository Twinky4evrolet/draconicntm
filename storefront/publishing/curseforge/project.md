# CurseForge project metadata

## Project page fields

- **Name:** Draconic NTM: Rad Shielding
- **Slug:** `draconicntm` (URL: https://www.curseforge.com/minecraft/mc-mods/draconicntm)
- **Summary:** Draconic Evolution × NTM: Decentralized Edition compatibility: 95%/100% NTM radiation and 100% digamma protection on DE chestpieces, Curios support, Draconic/Chaotic shield modules, a 5x core crafting chain, and NTM damage reduction.
- **Game:** Minecraft
- **Category (primary):** Armor, Tools, and Weapons
- **Additional categories:** Technology, API and Library (optional)
- **Game version:** 1.21.1
- **Mod loader:** NeoForge
- **License:** MIT
- **Source:** https://github.com/Twinky4evrolet/draconicntm
- **Issues:** https://github.com/Twinky4evrolet/draconicntm/issues
- **Description:** paste the contents of `description.html` (CurseForge description editor accepts HTML).
- **Icon / avatar:** upload `publishing/icon.png` (512×512).

## Relations (Dependencies)

| Relation | Project | Type | Notes |
|---|---|---|---|
| Required | Draconic Evolution (`draconic-evolution`) | Required dependency | MC 1.21.1 NeoForge build, 3.1.4+ |
| Required | NTM: Decentralized Edition (`ntm-decentralized-edition`) | Required dependency | 1.0.0-beta.16+ (NeoForge 1.21.1) |
| Optional | Curios API (`curios`) | Optional dependency | needed only for wearing the chestpiece in a Curios slot |

## File for v1.2.0

- **File:** `draconicntm-1.2.0.jar` (53 162 bytes, sha256 `630d685dadeb28e565cecb6972780cb60a4521912351b56e4590dd6005a13f46`)
- **CurseForge file ID:** `10734704`
- **Display name:** Draconic NTM: Rad Shielding 1.2.0
- **Release type:** Release
- **Game version:** 1.21.1
- **Mod loader:** NeoForge
- **Java:** Java 21
- **Changelog:** section 1.2.0 of `publishing/CHANGELOG.md` (uploaded via API).

### Plain-text changelog for CurseForge file upload

```
1.2.0
- New Chaotic-only module roster: Draconic Radiation Shield (95% radiation, simple craft, 40k RF/t), Chaotic Radiation Shield (100% radiation, 50M RF/t), Chaotic Digamma Shield (100% digamma, 100M RF/t). All 1x1.
- Core crafting chain: Dragon Core (4 gold + 4 unawakened draconium + 1 diamond), 7 compression tiers 5 -> 1, Radiation Core (300k draconium + 300k gold + 75k diamonds), Digamma Core (1M draconium + 1M gold + 250k diamonds).
- Module upkeep is drained every tick while worn; fixed drain for DE's receive-only ModularOPStorage (modifyEnergyStored instead of extractOP).
- Chaotic Radiation Shield gives 100% on any chestpiece tier; digamma protection comes only from the Chaotic Digamma Shield.
- Removed Chaotic Large Digamma Shield (2x2), Wyvern Radiation Shield, Wyvern Digamma Shield and Draconic Digamma Shield.
- Chaotic modules require Draconic Evolution ModuleStats.cfg overrides (chaotic_energy capacity 64B / transfer 1.024B, chaotic_energy_link transfer 500M/t, activation 0) - see the description.

1.1.0
- Curios support; Chaotic chestpiece + Chaotic Radiation Shield = 100% radiation protection; digamma protection; Wyvern/Draconic/Chaotic Digamma Shield modules; DE + vanilla-only recipes; tooltips with NTM damage cuts.

1.0.0
- Initial release.
```

## Uploading files

Automated via `storefront/tools/publish_curseforge.py` with `CURSEFORGE_TOKEN` and `CURSEFORGE_PROJECT_ID=1918951`.
The description itself is updated manually in the CurseForge web editor using `description.html` (or `description.md`).
