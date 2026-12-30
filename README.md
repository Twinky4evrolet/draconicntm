# Draconic NTM: Rad Shielding (v1.1.0)

Аддон-совместимость между **Draconic Evolution** и **NTM: Decentralized Edition** (modid `hbm`)
для Minecraft **1.21.1**, NeoForge 21.1.x, Java 21. ModId: `draconicntm`. Лицензия: MIT.

## Что делает

1. **Радиационная защита от нагрудников DE (работает и в Curios).**
   Надетый модульный нагрудник DE (Wyvern / Draconic / Chaotic) даёт сопротивление радиации NTM
   через mixin в `HazmatRegistry.getResistance(LivingEntity)`. Нагрудник ищется сначала в
   ванильном слоте CHEST, затем в любом активном слоте Curios (`CuriosApi.findFirstCurio`,
   Curios — опциональная зависимость). NTM умножает дозу на `10^-resistance`:
   - база: Wyvern `0.4` (~60%), Draconic `0.7` (~80%), Chaotic `1.1` (~92%);
   - бонус модулей: `0.3 / 0.5 / 0.9` за модуль, суммарно не более `maxModuleBonus = 1.5`,
     общий предел `maxTotalResistance = 3.0`;
   - **Chaotic chestpiece + Chaotic Radiation Shield = 100%** (`chaoticFullRadImmunity = true`):
     сопротивление считается равным 100 (доза умножается на 10^-100, т.е. ноль);
   - без энергии (`< minEnergyForProtection`, по умолчанию 200 OP) защита отключается
     (`noEnergyResistanceScale = 0.0`), включая спецслучай 100%.
2. **Защита от дигаммы (80% база + модули).**
   Каждое получение дигаммы NTM проходит через `HbmLivingProps.incrementDigamma`; mixin
   масштабирует прирост на `1 - resistance`:
   - база: Wyvern `50%`, Draconic `65%`, Chaotic `80%`;
   - модули Wyvern / Draconic / Chaotic Digamma Shield: `+10% / +15% / +20%` каждый,
     суммарный предел `maxDigammaResistance = 1.0` (полный иммунитет);
   - без энергии защита от дигаммы, как и радиационная, отключается.
   Прямой урон `hbm:digamma` дополнительно режется обработчиком урона (см. п.4).
3. **Шесть модулей DE** (регистрируются в `draconicevolution:modules`, ставятся в сетку
   модулей в нагрудник, отображаются в DE-вкладке «modules» и в собственной вкладке):
   Radiation Shield и Digamma Shield для Wyvern / Draconic / Chaotic.
   Расход энергии — `energyPerSecondWhileIrradiated` (по умолчанию 40 OP/с) на нагрудник.
4. **Срез урона NTM.** `LivingDamageEvent.Pre` для любых источников с namespace `hbm`, пока
   нагрудник запитан: радиационные типы (`hbm:radiation`, `nuclear_blast`, `tau_blast`,
   `pink_cloud`, `cloud`, `taint`, `digamma`) умножаются на `radiationDamageMultiplier` (0.1 = -90%),
   остальные — на `ntmDamageMultiplier` (0.5 = -50%). За каждую поглощённую единицу урона
   списывается `energyPerDamagePointAbsorbed` OP. В заражённой зоне (или при наличии rad-буфера)
   дополнительно тратится `energyPerSecondWhileIrradiated` OP/с.
5. **Тултип нагрудника** в инвентаре показывает:
   - «☢ Блокировка радиации NTM: N%» (для связки Chaotic + Chaotic модуль — 100%);
   - «☣ Защита от дигаммы NTM: N%»;
   - статус «Активна / Отключена: нет энергии»;
   - вклад радиационных модулей и модулей от дигаммы (если установлены);
   - «Срез радиационного урона NTM: -90%» и «Срез прочего урона NTM: -50%»
     (значения берутся из конфига; без энергии — 0%).

## Рецепты

Все рецепты — `3x3` shaped `#I# / ABA / #I#` и используют **только Draconic Evolution,
ванильный Minecraft и собственные модули аддона** (никаких предметов NTM):

| Предмет | `#` | `I` | `A` | `B` |
|---|---|---|---|---|
| Wyvern Radiation Shield | тег `c:ingots/draconium` | `minecraft:ghast_tear` | `minecraft:iron_block` | `draconicevolution:module_core` |
| Draconic Radiation Shield | тег `c:ingots/draconium_awakened` | `minecraft:diamond_block` | Wyvern Radiation Shield | `draconicevolution:awakened_core` |
| Chaotic Radiation Shield | `minecraft:netherite_ingot` | `minecraft:nether_star` | Draconic Radiation Shield | `draconicevolution:chaotic_core` |
| Wyvern Digamma Shield | тег `c:ingots/draconium` | `minecraft:amethyst_block` | `minecraft:ender_eye` | `draconicevolution:wyvern_core` |
| Draconic Digamma Shield | тег `c:ingots/draconium_awakened` | `minecraft:end_crystal` | Wyvern Digamma Shield | `draconicevolution:awakened_core` |
| Chaotic Digamma Shield | `minecraft:netherite_ingot` | `minecraft:sculk_shrieker` | Draconic Digamma Shield | `draconicevolution:chaotic_core` |

## Конфиг

`config/draconicntm-common.toml` (COMMON). Основные параметры:

| Секция | Параметр | По умолчанию | Описание |
|---|---|---|---|
| resistance | `baseWyvern` / `baseDraconic` / `baseChaotic` | 0.4 / 0.7 / 1.1 | база радиации по тирам |
| resistance | `moduleBonusWyvern` / `moduleBonusDraconic` / `moduleBonusChaotic` | 0.3 / 0.5 / 0.9 | бонус радиационного модуля |
| resistance | `maxModuleBonus` / `maxTotalResistance` | 1.5 / 3.0 | пределы бонуса и суммы |
| resistance | `chaoticFullRadImmunity` | true | Chaotic + Chaotic rad-модуль = 100% |
| resistance | `noEnergyResistanceScale` | 0.0 | множитель защиты без энергии |
| digamma | `baseDigammaWyvern` / `Draconic` / `Chaotic` | 0.5 / 0.65 / 0.8 | база защиты от дигаммы |
| digamma | `moduleDigammaBonusWyvern` / `Draconic` / `Chaotic` | 0.1 / 0.15 / 0.2 | бонус модуля от дигаммы |
| digamma | `maxDigammaResistance` | 1.0 | предел (1.0 = иммунитет) |
| energy | `minEnergyForProtection` | 200 | минимальная энергия для активности |
| energy | `energyPerSecondWhileIrradiated` | 40 | OP/с в заражённой зоне |
| energy | `energyPerDamagePointAbsorbed` | 25 | OP за единицу поглощённого урона |
| damage | `radiationDamageMultiplier` / `ntmDamageMultiplier` | 0.1 / 0.5 | срез радиационного / прочего урона NTM |
| damage | `radiationDamageTypes` | 7 типов hbm | список радиационных damage type id |
| detection | `irradiatedZoneRadPerSecond` / `irradiatedPlayerRadBuffer` / `drainCheckIntervalTicks` | 0.001 / 0.001 / 20 | детект облучения и период проверки |

## Сборка

```bash
cd /work/addon
./gradlew build --offline   # результат: build/libs/draconicntm-1.1.0.jar
```

ModDevGradle 2.0.152, NeoForge 21.1.266. DE / BrandonsCore / NTM / CCL / Curios подключены
как `compileOnly` из `/work/modpack/mods` и в jar не входят.

## Установка

1. Скопировать `draconicntm-1.1.0.jar` в папку `mods/` сборки (старый `draconicntm-1.0.0.jar` удалить).
2. Запустить игру. Зависимости `draconicevolution [3.1.4,)` и `hbm [1.0.0-beta.16,)` обязательны,
   `curios [9.0.0,)` — опционален.
3. Проверка:
   - нагрудник Chaotic + Chaotic Radiation Shield: в тултипе `100%`, радиация не растёт;
   - нагрудник надет в слот Curios: защита работает так же;
   - дигамма: база Chaotic `80%` + модули `+10/15/20%`, в тултипе «Защита от дигаммы NTM»;
   - тултип показывает срезы урона NTM;
   - рецепты модулей находятся в JEI и крафтятся без предметов NTM.

## Технические заметки

- Mixin-конфиг `draconicntm.mixins.json` (`defaultRequire: 0`):
  `HazmatRegistryMixin` (радиация) и `HbmLivingPropsMixin` (дигамма).
  Сигнатуры сверены через `javap` с jar NTM beta.16:
  `HazmatRegistry.getResistance(LivingEntity)F`,
  `HbmLivingProps.incrementDigamma(LivingEntity, double)V`, `setDigamma/getDigamma`.
- `RadCompat` — единая точка расчёта защиты (энергия, 100% спецслучай, дигамма).
- `CuriosCompat` грузится только при наличии мода `curios` (`ModList.isLoaded`).
- Модули — `ModuleImpl` + `ModuleTypeImpl`, capability `DECapabilities.Module.ITEM`,
  текстуры-провайдер `DraconicAPI.addModuleProvider("draconicntm")`.
- Тултипы используют только `AddonConfig` + `RadCompat`, поэтому всегда совпадают с фактическими числами.

## Осознанные ограничения

- Полный HAZMAT/SEALED-иммунитет NTM (data-компонент `hbm:suit_protection`) не выдаётся:
  `ContaminationType.RAD_BYPASS` и жёсткие проверки костюма в NTM по-прежнему обходят защиту.
- Защита от дигаммы — процентное снижение прироста, а не флаг полного иммунитета; при
  `maxDigammaResistance = 1.0` и достаточном числе модулей достигается 100%.
- Mixin-и с `require = 0`: при смене версии NTM инжекторы могут не примениться — тогда
  защита просто перестанет работать, ошибок загрузки не будет.
- В контейнере нет запущенного клиента Minecraft: сборка проверена Gradle, игровая проверка — на пользователе.
