# HANDOFF — The Deep Void: NeoForge + Fabric, 1.21.1 – 26.4

Агенту: прочитай этот файл первым. Общие правила владельца — в его глобальном `CLAUDE.md` (ответы на русском,
коммиты от `Vladeezyy <vladeezym@gmail.com>` без AI-атрибуции, LGPL-3.0-only, 6 обязательных языков, тесты перед
релизом, записи в `Vladeezyy/modding-kb`). Этот файл одинаковый во всех ветках.

## Состояние (2026-11-20)
Задача владельца от 2026-10-30 («1.21.11 и все 26.x, Fabric + NeoForge») **выполнена и выпущена**.

| Ветка | MC | NeoForge | Fabric API | GeckoLib | Java | Последний релиз |
| --- | --- | --- | --- | --- | --- | --- |
| `multiloader` | 1.21.1 | 21.1.259 (от 21.1.197) | 0.116.17 | 4.9.3 | 21 | `v1.99.3.1.12+1.21.1` |
| `mc/1.21.11` | 1.21.11 | 21.11.48 | 0.141.6 | 5.4.5 | 21 | `v1.99.3.1.12+1.21.11` |
| `mc/26.1.2` | 26.1.2 | 26.1.2.125 | 0.155.3 | 5.5.2 | 25 | `v1.99.3.1.12+26.1.2` |
| `mc/26.2` | 26.2 | 26.2.0.93 | 0.161.0 | 5.5.6 | 25 | `v1.99.3.1.12+26.2` |
| `mc/26.3` | 26.3 | 26.3.0.99 | 0.165.0 | 5.5.7 | 25 | `v1.99.3.1.12+26.3` |
| `mc/26.4` | 26.4.1 (от 26.4) | 26.4.1.5-beta | 0.170.1 | 5.6 | 25 | `v1.99.3.1.12+26.4.1` |

Fabric Loader 0.19.5 (26.4 — 0.20.1). GeckoLib 5.5 для 26.x — с Modrinth Maven (в `gradle.properties` id версии, а не номер).
Каждый релиз — два jar (NeoForge и Fabric) из зелёного CI (`.github/workflows/build.yml`: сборка + запуск серверов
обоих загрузчиков на каждый push).

- **`main`** — намеренно остаётся NeoForge-оригиналом 1.21.1 (с оптимизацией тиковых обработчиков): из него
  `tools/restore_common.sh main` берёт исходники для конвейера разделения. В `main` ничего не сливать из `multiloader`.
  1.21.1 для игроков выходит из `multiloader`.
- **Ветки `mc/*` не сливаются друг в друга и в `multiloader`**: каждая сделана от разделённого 1.21.1 своим конвейером.
  Исправление, нужное на нескольких версиях, переносится в каждую ветку отдельно (как фикс клавиш 1.99.3.1.2).
- Репозиторий публичный. CurseForge: **The Deep Void (Unofficial Port), проект 1775380**, описание —
  `docs/curseforge-description.md`, загрузка — `~/Desktop/modrinth-publish/cf_ports.py dv --tag <тег> --go` (MacBook;
  с Windows-ПК — `python tools/cf_upload.py <mc>... [--go]` из ветки `multiloader`: jar и changelog берёт из
  GitHub-релиза `v<mod_version>+<mc>`, без `--go` только печатает план);
  номера файлов — в `modding-kb/conventions/curseforge.md`.

### Ревизии порта (пятая цифра версии)
- **1.99.3.1.1** (2026-10-31) — первый выпуск NeoForge + Fabric на всех пяти версиях.
- **1.99.3.1.2** (2026-10-31, все версии) — клавиши мода и кнопки GUI больше не роняют игру
  (`Payload the_deep_void:key_* may not be sent to the server`: после разделения сообщения не регистрировались).
  Сцена `-Pscene=keys` нажимает все клавиши.
- **1.99.3.1.3** (2026-11-01, только 1.21.1) — оружие в руке роняло игру (`IllegalStateException: Not building!`,
  issue #1, закрыт): руки над костями пушки рисуются из своего буфера (`utils/AnimUtils`). На 1.21.11+ руки рисуются
  через GeckoLib 5 по-другому, этого кода там нет.
- **1.99.3.1.4** (2026-11-14, все версии): культовый храм под спавном (0 -64 0), гробница Ткача душ (-40 1 -40 в
  `the_deep_void:deep_void`) и яма (`the_deep_void:the_pit`) не ставились при загрузке мира.
  Причина: в MCreator триггер «World load» записан с полным именем события; `tools/port_multiloader.py` переписал его
  на `<pkg>.port.bus.LevelEvent.Load`, а генератор EventIndex выбросил обработчик
  `CultTemplePlacementProcedure.onWorldLoad` (по комментарию на CurseForge).
  Исправление — в `port_multiloader.py`. `tools/check_index.py` в CI ловит любой обработчик, которого нет в шине мода.
  Новый серверный тест `port/PortServerTest` (свойство `deepvoid.servertest`; `RESTART=1` в `tools/servertest.sh`
  проверяет второй запуск).
- **1.99.3.1.5** (2026-11-20, все версии): issue #3 — при входе в Deep Void и выходе из него играла поэма Края
  (шаблон телепорта MCreator 1.20 слал `WIN_GAME 0`, с 1.21 клиент отвечает на него титрами; строка удалена в 13
  местах и правилом в `port_multiloader.py`). Issue #2 — отделка брони мода была missing texture на 1.21.11 и 26.x
  (текстуры узоров не в `trims/entity/humanoid[_leggings]`; на 26.3 ещё палитры не в namespace `palette_id` и нет
  `.png.mcmeta` с `trim_base`): `armor_trims()` в `port_resources_1_21_11.py`, `assets()` в `port_resources_26_3.py`;
  на 1.21.1 в атлас добавлены ванильные flow и bolt. Оба issue закрыты. Сцена `-Pscene=regress` проверяет оба бага
  (19 проверок, все версии и оба загрузчика).
- **1.99.3.1.6** (2026-11-20, все версии): issue #4 (закрыт) — щиты мода (Lavendite, Eye, Devourer, Voidrium Bulwark)
  не поднимались на 1.21.11 и 26.x: с 1.21.5 блок задаёт компонент `BLOCKS_ATTACKS`, теперь `Registrar.shieldProps()`
  со значениями ванильного щита. Аудит кода по тому же типу поломок: с 1.21.5 `inventoryTick` идёт только на сервере,
  а Fly/Soul Wings, Tombstone, Claw Scythe и Stinger двигают игрока на клиенте → `port/PortClientItemTick`
  (`PortItemHooks.ClientInventoryTick`); на NeoForge 21.11+ `onEntitySwing` с `InteractionHand` (способности при
  взмахе молчали); `SPEAR` → `TRIDENT` у Rotten Dart и Call Upon the Hive; напитки через `Consumables.defaultDrink()`;
  `ModBus.post` останавливается после отмены, `ItemFishedEvent` отменяемый (в Deep Void шёл ещё и ванильный улов);
  частицы 7 моделей предметов. Только 1.21.1 Fabric: NPE при крафте с Bottle of Ambrosia, Grimberry Juice, Voided
  Heart (`getRecipeRemainder`) и модификаторы атрибутов без тегов и конфига (`mixin/ItemStackMixin`). Правила — в
  `port_dv_1_21_11.py` (`items4`, `items5`) и `port_multiloader.py`. Сцена `-Pscene=regress`: 29 проверок на
  1.21.11+, 26 на 1.21.1, таймлайн по тикам сервера (под нагрузкой клиент обгонял сервер на ~300 тиков).
- **1.99.3.1.7** (2026-11-22, все версии): issue #5 (закрыт) — в больших сборках NeoForge клиент падал в конце загрузки
  с `Mod 'sodium' failed while registering config options ... Mod with id sodium not found in ModList`. Это следствие:
  при любой ошибке загрузки FML очищает ModList, и Sodium падает раньше экрана ошибки. Вероятный триггер у нас: мост
  NeoForge вызывал наши `FMLCommonSetupEvent`/`FMLClientSetupEvent` в параллельном потоке FML (`ItemProperties`,
  render layers, компост, зелья, раздатчик — ванильные HashMap). Теперь `event.enqueueWork(() -> ModBus.post(...))`.
  Гонку локально не воспроизвели (нужна огромная сборка); если краш повторится — нужен `latest.log` игрока.
- **1.99.3.1.8** (2026-11-24, только 1.21.1; CurseForge 9790776 fabric / 9790777 neoforge): issue #5 после 1.99.3.1.7 —
  лог игрока показал настоящую ошибку: `ClassCastException ... ClampedItemPropertyFunction` в
  `TheDeepVoidModItems.clientLoad`. Оригинал приводил свойство `blocking` ванильного щита к Clamped; Shield Expansion
  ставит туда обычную `ItemPropertyFunction`. Теперь `shieldBlocking()` (своё, обёртка или ванильное). Со Shield
  Expansion в сборке не запускали; regress 26/26.
- **1.99.3.1.9** (2026-11-29, только 1.21.1; CurseForge 9918184 fabric / 9918185 neoforge): issue #7 — с Vanilla Backport 1.2.2 создание мира зависало
  (`Requested chunk unavailable during world generation` в `LakeFeature.place`): его миксин центрирует каждое озеро
  (−8,−4,−8), а у `liquid_void_lakes` и `flesh_cave_ichor_lakes` из оригинала свой `random_offset −8`. Теперь −4
  (безопасно с миксином и без; то же изменение в `mc/1.21.11`, без релиза — Vanilla Backport только для 1.21.1).
  Проверено production-сервером NeoForge с Vanilla Backport, seed 1111: 1.99.3.1.8 падал, 1.99.3.1.9 нет.
- **1.99.3.1.10** (2026-11-30, все версии; CurseForge fabric/neoforge: 1.21.1 9932158/9932160, 1.21.11 9932298/9932299,
  26.1.2 9932301/9932302, 26.2 9932305/9932308, 26.3 9932310/9932312): issue #6 — Soul Orb, который игрок несёт к постаменту, разбивался от любой
  атаки по игроку, даже заблокированной щитом или пришедшей в неуязвимость после удара (оригинал проверял в событии атаки).
  **Осознанное отступление от оригинала:** теперь `LightAttackedProcedure.onEntityDamaged` на новом событии шины
  `LivingDamageEvent.Post` (NeoForge — своё событие, на 26.x `getHealthDamage()`; Fabric — `CombatTrackerMixin` на
  `CombatTracker.recordDamage`) ломает сферы только от урона, дошедшего до здоровья. Сцена `-Pscene=regress`: +3 проверки.
  На 1.21.11 в этот выпуск вошёл и сдвиг озёр −4 из 1.99.3.1.9.
- **1.99.3.1.11** (2026-12-15, все версии; CurseForge fabric/neoforge: 1.21.1 10326368/10326373, 1.21.11
  10326385/10326387, 26.1.2 10326391/10326392, 26.2 10326395/10326397, 26.3 10326401/10326403; ответы на GitHub #6/#8 и CurseForge (D_Chicken, novyblueofficial) опубликованы): issue #8 — маска Harvester и
  Soul Wings ломались от первого удара. (1) Все версии: прочность 0 в оригинале = «неломаемый» (1.20.1), с 1.20.5
  компонент `max_damage` 0 ломает предмет сразу — `port/PortDurability` убирает его у предметов мода (Soul Wings,
  Sentient, Tombstone, Coffin). (2) 1.21.11+: `humanoidArmor()` затирал прочность нулём у 10 комплектов брони
  (`armor()` в `port_dv_1_21_11.py` не находил множитель) — множитель теперь из частей брони. На 1.21.1 у Fly Wings
  не было прочности вовсе (`port_armor.py`), теперь 592. Серверный тест пишет `durability.txt`, `servertest.sh`
  сверяет с `tools/durability-expected.txt` (из исходников оригинала). Issue #6 снова (1.21.11+): с 1.21.11 сервер не
  сажает ничего на игрока (`EntityType.canSerialize()`), сфера садилась только на клиенте и пропадала за пару
  поворотов — `mixins/EntityOrbRidesPlayerMixin`. Сцены `-Pscene=orb` и проверка в `-Pscene=regress`. Вход в
  гробницу Ткача через крышу — как в оригинале (структура совпадает побайтно). Краш генерации с CurseForge
  (novyblueofficial, 1.99.3.1.8, NeoForge 1.21.1): по стеку тот же сбой, что #7 (озёра), исправленный в 1.99.3.1.9;
  со сборкой игрока не проверено — в стеке The Beyond (его миксин `LakeFeature` озёра не сдвигает), списка модов нет.
  На 26.x NeoForge связывает компоненты после события: `PortDurability` читает `max_damage` внутри патча
  (первая сборка 1.99.3.1.11 падала на старте с `Components not bound yet`).
  Тесты 2026-12-15: servertest PASS на всех версиях и обоих загрузчиках (198 ломаемых предметов как в оригинале);
  сцена regress (включая подбор сферы) OK на Fabric 1.21.1, 1.21.11, 26.1.2, 26.2 и NeoForge 1.21.11, 26.1.2;
  клиенты NeoForge 1.21.1, 26.2, 26.3 и Fabric 26.3 не запустились: закрыта крышка MacBook / перегрузка машины.
  `scenetest.sh`/`servertest.sh`: `pkill` только своего worktree, `kill -9` зависшего клиента, свой порт сервера.
- **1.99.3.1.12** (2026-12-31, все версии; CurseForge fabric/neoforge: 1.21.1 10784232/10784234,
  1.21.11 10784238/10784240, 26.1.2 10784244/10784248, 26.2 10784251/10784254, 26.3 10784257/10784261, 26.4–26.4.1
  10784263/10784265):
  комментарий на CurseForge (Rubrene) — рядом с двуручными пушками рисовалась
  третья рука. **Осознанное отступление от оригинала:** `mixins/OffhandBehindGunMixin` не рисует вторую руку от первого лица,
  пока в основной руке Heresy, Spite, Eldritch Maw, Misanthropy или Apostasy (`port/TwoHandedGuns`); предмет в ней работает.
  Peril одноручный (Akimbo кладёт второй Peril во вторую руку), с ним вторая рука остаётся. Сцена `-Pscene=offhand`.
  1.21.11 и 26.x: анимации выстрела и перезарядки пушек ломал GeckoLib 5 (контроллер без transition): idle их перекрывала
  (1.21.11, 26.2, 26.3), после первой анимации пушка застывала с руками перед камерой (26.1.2), в конце анимации был кадр в
  позе покоя модели (все, и 26.4) — `port/GeoAnims.Controller.checkControllerState`.
  Тест этой ветки: `-Pscene=offhand` на Fabric и NeoForge, кадры просмотрены (вторая рука, анимации Peril).

## Как работать
- Конвейеры повторяемы от оригиналов: 1.21.1 — `tools/restore_common.sh` + `tools/port_multiloader.py`;
  дальше в своей ветке `tools/port_1_21_11.sh` + `tools/port_resources_1_21_11.py`, `tools/port_26_1.sh` +
  `port_resources_26_1.py`, `tools/port_26_2.sh` + `port_resources_26_2.py`, `tools/port_26_3.sh` +
  `port_resources_26_3.py` (каждая версия запускает свои скрипты после скриптов предыдущих).
- Тесты: `LOADER=neoforge|fabric tools/servertest.sh` (dev-сервер), `tools/scenetest.sh` (сцена мира и мобов;
  `-Pscene=items` — пушки, броня, крылья; `-Pscene=offhand` — вторая рука рядом с пушками; `-Pscene=keys`; `-Pscene=regress` — issues #2 и #3; на 26.3
  `-Pscene=brewing`; на Windows ветки 26.x собирать с `-Dorg.gradle.java.home=<JDK 25>`: в `gradle.properties` путь с MacBook), `tools/bench.sh` (цена тиковых
  обработчиков против базы), `:fabric:prodServer` (production-сервер Fabric с jar); production-сервер NeoForge — `prodtest/serve.sh`
  (папка в `.gitignore`, в git её нет: на машине без неё поставить сервер NeoForge установщиком и положить jar сам).
  Все автозапуски — через `tools/watchdog.sh`.
- Индекс обработчиков: `tools/check_index.py` (в CI); серверный тест `port/PortServerTest` (`deepvoid.servertest`).
- Описание изменений и отклонений от оригинала — `PORTLOG.md` (разделы по версиям в соответствующих ветках),
  разборы — `modding-kb/porting/multiloader/the-deep-void.md` и `modding-kb/porting/mc-versions/<версия>/the-deep-void.md`.

## Не проверено
- Production-сервер NeoForge с jar на 1.21.11, 26.1.2, 26.2 (на 1.21.1 и 26.3 проверен).
- Руки пушек от первого лица на 1.21.11 и 26.1.2 (на 26.2 и 26.3 сцена снимает их с HUD и проверяет).
- MSPT/FPS на 1.21.11, 26.1.2, 26.2 (замерено на 1.21.1 и 26.3).
- Чтение мира, обновлённого с 1.21.11 на 26.1.2 (`TheDeepVoidModVariables.legacyData`).
- Игра в мире с несколькими игроками.

## Где что лежит
- ПК (Windows): репо `D:\mods\the-deep-void-1.21`; клон The Midnight Lurker (образец схемы) `D:\mods\_ref\midnight-lurker`;
  исходники MC/NeoForge для сверки API `D:\mods\_ref\mc1211src`, `mc2612src`, `mc262src`, `mc263src`, `neo2612src`.
- MacBook: `~/Desktop/the deep void 1.21+`.
