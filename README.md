# Draconic NTM: Rad Shielding

Неофициальный аддон-мод совместимости **Draconic Evolution × NTM: Decentralized Edition**
(Minecraft **1.21.1**, **NeoForge 21.1.x**, Java 21). ModId: `draconicntm`. Лицензия: **MIT**.

## Что делает мод

1. **Радиационная защита от NTM.** Нагрудники Draconic Evolution (Wyvern / Draconic / Chaotic
   chestpiece) получают сопротивление радиации NTM. NTM умножает каждую дозу радиации на
   `10^-resistance`, поэтому:
   - базовая защита тира (по умолчанию): Wyvern `0.4` (~60% дозы блокируется),
     Draconic `0.7` (~80%), Chaotic `1.1` (~92%);
   - сопротивление суммируется с любой штатной NTM-защитой и учитывается **всеми** системами NTM:
     накопление радов (`ContaminationUtil.contaminate`), счётчик Гейгера (`geiger.playerRes`),
     урон от накопленной радиации и т.д. Это реализовано точечным mixin'ом в
     `com.hbm.handler.HazmatRegistry#getResistance(LivingEntity)`;
   - защита **энергозависима**: пока в нагруднике меньше `minEnergyForProtection` OP,
     бонус модулей отключается, а базовая защита умножается на
     `noEnergyResistanceScale` (по умолчанию 0 — защита выключается полностью).
2. **Новые модули DE.** Три модуля для модульной сетки нагрудника (категория CHESTPIECE,
   тип `rad_protection`): Wyvern / Draconic / Chaotic Radiation Shield. Модули:
   - регистрируются в штатном реестре модулей DE (`draconicevolution:modules`), поэтому
     устанавливаются в модульный стол/инвентарь DE, синхронизируются на клиент, сериализуются
     вместе с нагрудником и отображаются в списке «supported modules» интерфейса DE;
   - дают бонус к сопротивлению (0.3 / 0.5 / 0.9 по умолчанию), суммируются с базой,
     но ограничены потолком `maxModuleBonus` и общим потолком `maxTotalResistance`;
   - видны в тултипе модуля (заблокированный процент и расход энергии) и в тултипе нагрудника;
   - имеют собственные текстуры 16×16 (сгенерированы кодом, `tools/gen_textures.py`);
   - крафтятся из предметов DE и NTM (рецепты ниже).
3. **Усиление брони против NTM.** Прямой урон с типом урона из namespace `hbm`
   (радиационный урон при 1000 рад, ядерные взрывы, оружие NTM и т.п.) при активной защите
   умножается на `radiationDamageMultiplier` (по умолчанию 0.1) для радиационных типов и
   `ntmDamageMultiplier` (0.5) для остальных; за каждый поглощённый очко урона нагрудник
   отдаёт `energyPerDamagePointAbsorbed` OP. При нехватке энергии множители не применяются.
   Штатный щит DE (Shield Control) продолжает работать как раньше и расходует свою энергию.
4. **Пассивный расход энергии.** Пока игрок находится в заражённой зоне (доза NTM в чанке
   или rad-буфер игрока выше порогов) и защита активна, нагрудник теряет
   `energyPerSecondWhileIrradiated` OP в секунду.

Броня **не** становится бессмертной: сопротивление лишь уменьшает дозу экспоненциально
(остаток всегда проходит), прямой урон лишь умножается, при пустой батарее защита отключается,
а полного иммунитета NTM-типов (HAZMAT/SEALED full-suit) аддон сознательно **не** даёт.

## Рецепты

Все три рецепта — shaped `3×3` вида `#I# / ABA / #I#`:

| Модуль | `#` | `I` | `A` | `B` |
|---|---|---|---|---|
| Wyvern Radiation Shield | тег `c:ingots/draconium` | `hbm:plate_lead` | `hbm:gas_mask_filter` | `draconicevolution:module_core` |
| Draconic Radiation Shield | тег `c:ingots/draconium_awakened` | `hbm:ingot_schrabidium` | Wyvern Radiation Shield | `draconicevolution:awakened_core` |
| Chaotic Radiation Shield | тег `c:ingots/netherite` | `hbm:plate_euphemium` | Draconic Radiation Shield | `draconicevolution:chaotic_core` |

## Конфиг

`config/draconicntm-common.toml` (тип COMMON):

| Секция | Параметр | По умолчанию | Смысл |
|---|---|---|---|
| resistance | `baseWyvern` / `baseDraconic` / `baseChaotic` | 0.4 / 0.7 / 1.1 | базовое сопротивление тира |
| resistance | `moduleBonusWyvern` / `moduleBonusDraconic` / `moduleBonusChaotic` | 0.3 / 0.5 / 0.9 | бонус одного модуля |
| resistance | `maxModuleBonus` | 1.5 | потолок суммы бонусов модулей |
| resistance | `maxTotalResistance` | 3.0 | потолок суммарного сопротивления аддона |
| resistance | `noEnergyResistanceScale` | 0.0 | множитель защиты без энергии |
| energy | `minEnergyForProtection` | 200 | порог активности защиты, OP |
| energy | `energyPerSecondWhileIrradiated` | 40 | расход OP/с в заражённой зоне |
| energy | `energyPerDamagePointAbsorbed` | 25 | расход OP за очко поглощённого урона |
| damage | `radiationDamageMultiplier` | 0.1 | множитель радиационного урона NTM |
| damage | `ntmDamageMultiplier` | 0.5 | множитель прочего урона NTM |
| damage | `radiationDamageTypes` | hbm:radiation, hbm:nuclear_blast, hbm:tau_blast, hbm:pink_cloud, hbm:cloud, hbm:taint | какие типы урона считать радиационными |
| detection | `irradiatedZoneRadPerSecond` | 0.001 | порог дозы зоны для «активной» защиты |
| detection | `irradiatedPlayerRadBuffer` | 0.001 | порог rad-буфера игрока |
| detection | `drainCheckIntervalTicks` | 20 | период проверки/списания |

## Как собрать

Нужны JDK 21 и Gradle 8.10.2+ (в контейнере уже есть):

```bash
cd /work/addon
./gradlew build          # или: gradle build
# результат: build/libs/draconicntm-1.0.0.jar
```

Сборка использует ModDevGradle 2.0.152 и NeoForge 21.1.266. DE / BrandonsCore / NTM / CCL
подключаются как `compileOnly` прямо из `/work/modpack/mods` и **не** бандлятся в jar.

## Как установить в сборку

1. Скопировать `draconicntm-1.0.0.jar` в папку `mods/` сборки (рядом с
   `Draconic-Evolution-*.jar` и `ntm-decentralized-*.jar`).
2. Запустить игру. Мод требует `draconicevolution [3.1.4,)` и `hbm [1.0.0-beta.16,)` —
   при отсутствии любого из них NeoForge не даст загрузиться (dependency screen), краша нет.
3. Готово. Проверить можно так:
   - надеть DE-нагрудник, зарядить его;
   - в тултипе нагрудника появится строка «☢ NTM Radiation Blocked: …%»;
   - в игре ввести команды NTM (гейгер): в строке `playerRes` появится сопротивление от DE-брони;
   - поставить в нагрудник модуль через модульный стол DE и убедиться, что процент вырос.

## Как это работает (кратко о реализации)

- **Mixin** (единственный): `HazmatRegistryMixin` → `@Inject(RETURN)` в
  `HazmatRegistry.getResistance(LivingEntity)`, добавляет сопротивление DE-экипировки.
  Сигнатура сверена с jar NTM через `javap`. Если NTM изменит сигнатуру, инъекция тихо
  не применится (`require = 0`) — аддон продолжит работать без rad-защиты.
- **Регистрация модулей**: `DeferredRegister` в кастомный реестр `draconicevolution:modules`
  + `DeferredRegister` предметов в своём namespace; capability `DECapabilities.Module.ITEM`
  регистрируется для моих предметов в `RegisterCapabilitiesEvent`... — точнее, предметы
  `RadModuleItem` наследуют `ModuleItem` и реализуют `ModuleProvider`, а capability
  регистрируется моим обработчиком `RegisterCapabilitiesEvent` (см. `RadModuleData`).
- **Текстуры**: мод регистрируется как module-provider (`DraconicAPI.addModuleProvider`),
  поэтому текстуры из `assets/draconicntm/textures/module/*.png` сшиваются в атлас модулей DE,
  а те же спрайты используются в item-моделях поверх рамок DE.
- **Урон NTM**: `LivingDamageEvent.Pre` — если damage type из namespace `hbm` и нагрудник
  заряжен, урон уменьшается, энергия списывается.
- **Расход в заражённой зоне**: `EntityTickEvent.Post` раз в `drainCheckIntervalTicks`
  проверяет `RadiationSystemNT.doseAt(...)` и rad-буфер игрока.

## Что проверено сборкой, а что нужно проверить в игре

**Проверено:**
- проект собирается `./gradlew build` без ошибок и без warning'ов; jar содержит классы, ресурсы,
  `META-INF/neoforge.mods.toml` (TOML валиден, зависимости от neoforge/minecraft/draconicevolution/hbm
  + таблица `[[mixins]]`), `draconicntm.mixins.json`, manifest-атрибут `MixinConfigs`;
- все JSON в jar парсятся; версии классов — Java 21 (major 65);
- сигнатуры NTM/DE API, использованные в коде, сверены с реальными jar (javap/декомпиляция):
  `HazmatRegistry.getResistance(LivingEntity)F`, `RadiationSystemNT.doseAt(ServerLevel, BlockPos)D`,
  `HbmLivingProps.getRadBuf(LivingEntity)D`, `ModuleHost.getModuleData/...`,
  `ModuleImpl`/`ModuleTypeImpl`/`ModuleItem`, реестр `hbm:hazmat_protection` и др.;
- оффлайн smoke-тесты на реальном classpath (MC 1.21.1 + NeoForge 21.1.266 + DE + BC + NTM):
  все классы аддона линкуются (`Class.forName(..., false)` — 12/12 без ошибок),
  `RadData.combine`/тултипы корректны, `ModuleTypeImpl`/`ModuleImpl` создаются так же, как
  при регистрации, `ModConfigSpec` строится и safe-getter'ы возвращают дефолты до загрузки конфига;
- байткод mixin-хендлера проверен: `static (LivingEntity, CallbackInfoReturnable)V` — точное
  соответствие цели `getResistance(Lnet/minecraft/world/entity/LivingEntity;)F`.

**Нужно проверить в живой игре** (в контейнере нет дисплея и полного клиента):
- загрузка мода вместе с DE + NTM в сборке;
- установка модулей в модульный стол DE, отображение текстур в сетке и в инвентаре;
- значения в гейгере NTM при надетом нагруднике; отключение защиты при разряде нагрудника;
- списание энергии в заражённой зоне и при поглощении урона;
- крафты (рецепты валидны по id, но в игре их стоит перепроверить глазами).

## Известные осознанные ограничения

- Полного «иммунитета костюма» (NTM `suit_protection`, HAZMAT/SEALED) для DE-брони нет:
  система NTM проверяет точный набор предметов костюма и не даёт точки для энергозависимой
  интеграции; вместо этого DE-броня получает сильное *сопротивление* + снижение прямого урона.
- `ContaminationType.RAD_BYPASS` у NTM по определению игнорирует сопротивление брони —
  так задумано в самом NTM (например, плотный радон в замкнутом объёме); аддон это не обходит.
- Тултип-статус считается на клиенте из синхронизированных данных стека; в редких случаях
  рассинхрона может показать устаревший заряд.
