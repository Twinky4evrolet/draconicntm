# Draconic NTM: Rad Shielding (v1.2.0)

Небольшой аддон-совместимость между **Draconic Evolution** и **NTM: Decentralized Edition** (modid `hbm`)
для Minecraft **1.21.1**, NeoForge 21.1.x, Java 21. ModId: `draconicntm`. Лицензия: MIT.

## Что делает

1. **Радиационная защита от нагрудников DE (работает и в обычном слоте, и в Curios).**
   Надетый модульный нагрудник DE (Wyvern / Draconic / Chaotic) даёт сопротивление радиации NTM через mixin
   в `HazmatRegistry.getResistance(LivingEntity)`. NTM умножает дозу на `10^-resistance`:
   - база по тирам: Wyvern `0.4` (~60%), Draconic `0.7` (~80%), Chaotic `1.1` (~92%);
   - **Draconic Radiation Shield** (1×1, Draconic): поднимает защиту нагрудника до **95%**
     (`resistance = 1.30103`, не ниже базы тира), крафт простой, расход **40 000 RF/тик**;
   - **Chaotic Radiation Shield** (1×1, Chaotic): **100% иммунитет к радиации** на нагруднике любого тира
     (`chaoticFullRadImmunity = true`), расход **50 000 000 RF/тик**;
   - расход модулей идёт **всегда, пока нагрудник надет** (не только в зоне радиации), и списывается с OP-буфера
     нагрудника. Без энергии (`< minEnergyForProtection`, по умолчанию 200 OP) защита отключается
     (`noEnergyResistanceScale = 0.0`);
   - отдельно остаётся старый расход `40 OP/с` при нахождении в заражённой зоне / при наличии rads.

2. **Защита от дигаммы — только один модуль.**
   У самого нагрудника DE **нет врождённого сопротивления дигамме (база 0)**. Единственный модуль —
   **Chaotic Digamma Shield** (1×1, Chaotic): **100% защита от дигаммы**
   (`chaoticDigammaBonus = 1.0`, `maxDigammaResistance = 1.0`), расход **100 000 000 RF/тик**, всегда, пока надет.
   Mixin в `HbmLivingProps.incrementDigamma` уменьшает прирост дигаммы на `resistance`;
   прямые повреждения `hbm:digamma` также режутся обработчиком урона (п. 4).

3. **Три модуля DE** (настоящие модули: реестр `draconicevolution:modules`, сетка модулей, синхронизация с клиентом,
   вкладка Modules в DE и отдельная вкладка аддона):
   - Draconic Radiation Shield (1×1);
   - Chaotic Radiation Shield (1×1);
   - Chaotic Digamma Shield (1×1).

4. **Срез урона NTM.** `LivingDamageEvent.Pre`: пока нагрудник с энергией, урон с namespace `hbm` уменьшается:
   - radiation-типы (`hbm:radiation`, `nuclear_blast`, `tau_blast`, `pink_cloud`, `cloud`, `taint`, `digamma`) —
     множитель `0.1` (-90%);
   - остальной урон NTM — множитель `0.5` (-50%).
   За каждую поглощённую единицу урона списывается `25 OP`. Без энергии среза нет (0%).

5. **Тултипы.** На нагруднике показываются: `NTM Radiation Blocked`, `NTM Digamma Protection`, статус Active/Offline,
   вклад модулей, расход радиационных/дигамма-модулей в RF/тик, срезы урона NTM. На самих модулях — их бонусы
   и расход в RF/тик.

## Крафты

Все рецепты — `3×3` shaped, только **Draconic Evolution, ванильный Minecraft и предметы аддона** (без предметов NTM).

### Цепочка ядер

Базовое **Драконье ядро** (`item_dragon_core`) — как на скриншоте: золотые слитки в углах, не пробуждённые
слитки дракония (тег `c:ingots/draconium`) по краям, алмаз в центре:

```
G D G      G = minecraft:gold_ingot
D X D      D = c:ingots/draconium
G D G      X = minecraft:diamond
```

Далее — сжатие **5 → 1** (плюс/крест: ` C / CCC / C `), каждая ступень в 5 раз «дороже» предыдущей:

| Ступень | Предмет | Базовых ядер | Слитков дракония | Золота | Алмазов |
|---|---|---|---|---|---|
| T0 | Драконье ядро (`item_dragon_core`) | 1 | 4 | 4 | 1 |
| T1 | Плотное драконье ядро (`item_dense_dragon_core`) | 5 | 20 | 20 | 5 |
| T2 | Сжатое драконье ядро (`item_compressed_dragon_core`) | 25 | 100 | 100 | 25 |
| T3 | Обогащённое драконье ядро (`item_enriched_dragon_core`) | 125 | 500 | 500 | 125 |
| T4 | Кристаллическое драконье ядро (`item_crystalline_dragon_core`) | 625 | 2 500 | 2 500 | 625 |
| T5 | Драконья сингулярность (`item_draconic_singularity`) | 3 125 | 12 500 | 12 500 | 3 125 |
| T6 | Драконий нексус (`item_draconic_nexus`) | 15 625 | 62 500 | 62 500 | 15 625 |
| T7 | Высшее драконье ядро (`item_ascendant_dragon_core`) | 78 125 | 312 500 | 312 500 | 78 125 |

Итоговые ядра:

| Предмет | Рецепт | Базовых ядер | Слитков дракония | Золота | Алмазов |
|---|---|---|---|---|---|
| **Ядро радиационной защиты** (`item_rad_core`) | 4× T6 в углах + 4× T5 по краям (`ABA / B B / ABA`) | 75 000 | **300 000** | 300 000 | 75 000 |
| **Ядро дигамма-защиты** (`item_digamma_core`) | 3× T7 + 1× T6 (`AAA / B / пусто`) | 250 000 | **1 000 000** | 1 000 000 | **250 000** |

### Модули

| Предмет | Рецепт |
|---|---|
| **Draconic Radiation Shield** (простой) | `G A G / A E A / G A G`: `G` = `minecraft:gold_ingot`, `A` = тег `c:ingots/draconium_awakened`, `E` = `draconicevolution:awakened_core` |
| **Chaotic Radiation Shield** | `C N C / N R N / C N C`: `C` = `draconicevolution:chaotic_core`, `N` = `minecraft:nether_star`, `R` = Ядро радиационной защиты |
| **Chaotic Digamma Shield** | `C N C / N D N / C N C`: `C` = `draconicevolution:chaotic_core`, `N` = `minecraft:nether_star`, `D` = Ядро дигамма-защиты |

## Конфигурация

`config/draconicntm-common.toml` (COMMON).

| Секция | Ключ | По умолчанию | Значение |
|---|---|---|---|
| resistance | `baseWyvern` / `baseDraconic` / `baseChaotic` | 0.4 / 0.7 / 1.1 | база радиации по тирам |
| resistance | `draconicModuleBonus` | 1.30103 | уровень радиационной защиты от Draconic Radiation Shield (95%) |
| resistance | `maxModuleBonus` / `maxTotalResistance` | 1.5 / 3.0 | потолки бонуса модуля и суммы |
| resistance | `chaoticFullRadImmunity` | true | Chaotic Radiation Shield = 100% радиации на любом нагруднике |
| resistance | `noEnergyResistanceScale` | 0.0 | защита без энергии |
| digamma | `chaoticDigammaBonus` | 1.0 | защита Chaotic Digamma Shield (1.0 = 100%, базы у нагрудника нет) |
| digamma | `maxDigammaResistance` | 1.0 | потолок (1.0 = полная защита) |
| energy | `minEnergyForProtection` | 200 | минимум OP для активной защиты |
| energy | `radModuleEnergyPerTick` | 40000 | RF/тик за Draconic Radiation Shield (всегда) |
| energy | `chaoticRadModuleEnergyPerTick` | 50000000 | RF/тик за Chaotic Radiation Shield (всегда) |
| energy | `chaoticDigammaModuleEnergyPerTick` | 100000000 | RF/тик за Chaotic Digamma Shield (всегда) |
| energy | `energyPerSecondWhileIrradiated` | 40 | OP/с в заражённой зоне (доп. расход) |
| energy | `energyPerDamagePointAbsorbed` | 25 | OP за единицу поглощённого урона NTM |
| damage | `radiationDamageMultiplier` / `ntmDamageMultiplier` | 0.1 / 0.5 | срез радиационного / прочего урона NTM |
| damage | `radiationDamageTypes` | 7 типов `hbm:` | список radiation damage type id |
| detection | `irradiatedZoneRadPerSecond` / `irradiatedPlayerRadBuffer` / `drainCheckIntervalTicks` | 0.001 / 0.001 / 20 | порог и период доп. расхода в зоне |

## Настройка Draconic Evolution (нужна для Chaotic-модулей)

Chaotic-модули жрут 50M / 100M RF/тик, а стоковые лимиты DE намного меньше: `chaotic_energy` — 64M
ёмкости и 1,024,000 transfer, `chaotic_energy_link` — 128,000 OP/тик, да ещё активация ссылки стоит 64M
и списывается из энергии самого нагрудника (он не успевает её накопить и линк не запускается).
Поэтому в `config/brandon3055/ModuleStats.cfg` (и на клиенте, и на сервере) нужно включить override:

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

Что это даёт:
- один Chaotic Energy Module (64B ёмкости, 1.024B transfer) держит запас на ~426 сек работы
  Chaotic Digamma Shield (100M/тик) или ~1280 сек Chaotic Radiation Shield (50M/тик);
- один Chaotic Energy Link передаёт из Energy Core до 500M OP/тик и активируется сразу (`activation=0`),
  чего хватает на оба Chaotic-модуля одновременно (150M/тик) с запасом;
- заряжать нагрудник конденсатором/другими модами тоже реально: приём ограничен `transfer` энерго-модуля.

Draconic Radiation Shield (40k RF/тик) работает и на стоковых настройках DE. Если не хочется править DE,
уменьшите `chaoticRadModuleEnergyPerTick` / `chaoticDigammaModuleEnergyPerTick` в `draconicntm-common.toml`.

## Что лежит в репозитории

- `src/`, `build.gradle`, `gradle*` — исходники аддона и сборка (`./gradlew build` → `build/libs/draconicntm-<версия>.jar`).
- `tools/gen_textures.py`, `tools/gen_v12_data.py` — генераторы текстур и ресурсов v1.2.0.
- `extras/ModuleStats.cfg` — готовый `config/brandon3055/ModuleStats.cfg` для Draconic Evolution с увеличенными
  `chaotic_energy` и `chaotic_energy_link` (см. раздел выше). Его можно просто положить в `config/brandon3055/` вместо дефолтного.
- `storefront/publishing/` — материалы витрин: `CHANGELOG.md`, иконка, описания для Modrinth и CurseForge, метаданные версии.
- `storefront/tools/` — скрипты публикации (`publish_modrinth.py`, `publish_curseforge.py`, `publish_github_release.py`,
  `update_cf_description.py`, `md_to_html.py`, `html_to_md.py`). Токены в репозиторий не входят: они передаются через переменные
  окружения `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN` (+ `CURSEFORGE_PROJECT_ID=1918951`), `GH_TOKEN`.
  Jar для публикации берётся из `build/libs/` (или из `../dist/`, если он там есть).

## Сборка

```bash
cd /work/addon
./gradlew build --offline   # результат: build/libs/draconicntm-1.2.0.jar
```

ModDevGradle 2.0.152, NeoForge 21.1.266. DE / BrandonsCore / NTM / CCL / Curios подключаются
`compileOnly` из `/work/modpack/mods`, в jar не бандлятся.

## Установка

1. Закинуть `draconicntm-1.2.0.jar` в `mods/` (старый `draconicntm-1.1.0.jar` удалить).
2. Зависимости: `draconicevolution [3.1.4,)` и `hbm [1.0.0-beta.16,)` обязательны,
   `curios [9.0.0,)` — опционально.
3. При обновлении с 1.1.0 старые ключи `baseDigamma*`, `moduleBonus*` и `moduleDigammaBonus*` из конфига можно удалить —
   они больше не используются; Wyvern/Draconic Digamma, Wyvern Radiation и Chaotic Large Digamma Shield удалены.
4. Для Chaotic-модулей поправьте `config/brandon3055/ModuleStats.cfg` по разделу выше (иначе энергии нагрудника
   не хватит даже на запуск Energy Link).

## Ограничения

- Нет полного HAZMAT/SEALED-иммунитета NTM (data-driven `hbm:suit_protection` не поддерживается):
  `ContaminationType.RAD_BYPASS` игнорирует сопротивление по правилам самой NTM.
- Mixin-ы с `require = 0`: при смене сигнатур в другой версии NTM аддон не упадёт, но защита отключится.
- Расход Chaotic-модулей (50M / 100M RF/тик) очень большой: нагруднику нужен постоянный мощный источник OP.
