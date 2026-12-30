# Публикация на Modrinth и CurseForge

Здесь собраны все материалы для публикации аддона. Папка `storefront/` лежит рядом с репозиторием (`project/storefront`), а не в git — чтобы в GitHub-репозитории мода были только исходники, как у большинства модов. В jar эти файлы тоже не попадают.

## Что уже готово

| Файл | Назначение |
|---|---|
| `icon.png` | иконка проекта 512×512 (сгенерирована `tools/gen_icon.py`) |
| `CHANGELOG.md` | общий changelog для 1.1.0 и 1.0.0 |
| `modrinth/description.md` | подробное описание для Modrinth (Markdown, EN + кратко RU) |
| `modrinth/project.json` | метаданные проекта Modrinth (slug `draconicntm`, категории, лицензия, ссылки) |
| `modrinth/version.json` | метаданные версии 1.1.0 (NeoForge, 1.21.1, зависимости) |
| `curseforge/description.html` | подробное описание для CurseForge (HTML, EN + кратко RU) |
| `curseforge/project.md` | поля страницы CurseForge, связи с зависимостями, текст changelog для файла |

Проверено по API:
- слаг `draconicntm` на Modrinth свободен (404);
- Draconic Evolution на Modrinth: `draconic-evolution` (id `nBqivi8H`), Curios: `curios` (id `vvuO3ImH`);
- NTM: Decentralized Edition есть на CurseForge (`ntm-decentralized-edition`), но **не** на Modrinth — в описании Modrinth это указано, в зависимостях версии не проставлен.

## Modrinth

Статус: проект **опубликован на Modrinth** — https://modrinth.com/mod/draconicntm (id `egHqLGZf`), версия 1.1.0 загружена (`esP7eOEP`), проект отправлен на модерацию (`processing`). После одобрения страница станет полностью публичной.

Для повторной публикации/обновлений: `storefront/tools/publish_modrinth.py` (запуск с `MODRINTH_TOKEN=...`, jar берётся из `project/dist/` или `addon/build/libs/`).

Нужен **Personal Access Token**: https://modrinth.com/settings/personal-access-tokens
Права: `Create projects`, `Read projects`, `Write projects`, `Create versions`, `Read versions`, `Write versions`.

API v2 работает так (учитывает требования Modrinth):
1. `POST /v2/project` (multipart: `data` + `icon`) — создать черновик (`is_draft: true`), затем
2. `POST /v2/version` (multipart: `data` + файл) — загрузить `draconicntm-1.1.0.jar` с метаданными из `modrinth/version.json` и changelog,
3. `PATCH /v2/project/{id}` `{"requested_status":"approved"}` — отправить на модерацию.

Новые проекты/версии на Modrinth проходят модерацию (обычно быстро).

## CurseForge

1. Создать проект на сайте CurseForge: https://authors.curseforge.com/ (или в личном кабинете CurseForge → Author Dashboard → Projects → Create Project). Поля взять из `curseforge/project.md`, описание вставить из `curseforge/description.html`.
2. Загрузить иконку `publishing/icon.png`, выбрать игру Minecraft, версию 1.21.1, загрузчик NeoForge, лицензию MIT.
3. В Relations добавить: Draconic Evolution (required), NTM: Decentralized Edition (required), Curios (optional).
4. Загрузить файл `draconicntm-1.1.0.jar` (Release, 1.21.1, NeoForge) с changelog из `curseforge/project.md`.

Автоматическая загрузка файла возможна через авторский токен CurseForge (`X-Api-Token`), но **создание страницы проекта** через публичный API недоступно — её нужно один раз создать вручную в веб-интерфейсе.

## Чек-лист перед публикацией

- [x] jar собран `./gradlew build --offline`, версия 1.1.0;
- [x] в jar нет кода/ассетов DE и NTM (только собственные классы и текстуры, DE-текстуры используются как слои моделей по ссылке);
- [x] лицензия MIT, ссылка на исходники в описании;
- [x] зависимости указаны (DE и NTM обязательны, Curios опционален);
- [x] проект Modrinth создан (id `egHqLGZf`), иконка, описание и версия 1.1.0 загружены, отправлен на модерацию;
- [ ] создана страница CurseForge и загружен файл (нужен веб-интерфейс/токен).
