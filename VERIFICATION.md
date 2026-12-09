# Проверка Online PatPat 1.3.0

Дата: 25 октября 2026. Исходная версия аддона: локальный `online-patpat` 1.2 для Fabric 1.21.11. Изменения делались в этом проекте; соседние `github-mod` и `PatPat` не изменялись.

## Автоматические проверки

Все шесть проектов собираются отдельно под соответствующую версию Minecraft: 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3. Для 1.21.11 используются Java 21 и Loom Remap; для 26.x — Java 25 и Loom для необфусцированных версий.

Каждая сборка запускает `packetRegressionTest`: 638 проверок, включая границы VarInt, неизменность ID сущности, компактные стили, приём старого формата, повреждённые данные, фактическое количество пакетов кодировщика ProxLib, отклонение спама без продления задержки и переполнение монотонных часов.

При ID сущности 12345 реальный `fullyEncodeProxPacketToProxDataUnits` показывает:

| Стиль | До | После |
|---|---:|---:|
| default | 17 | 9 |
| meow_meow | 18 | 10 |
| patpat_loomian_ecstatic_v1_11 | 36 | 10 |

Это количество исходящих ванильных пакетов на один переданный пат. Ограничение применяется после расчёта фактической стоимости. Паты сверх бюджета отбрасываются, очередь не создаётся.

## Проверка запуска и ограничения

Клиенты 1.21.11, 26.1 и 26.2 с PatPat и аддоном прошли инициализацию и загрузку текстур в изолированном Xvfb; ошибок применения mixin’ов не обнаружено. Для 26.1/26.2 виден экран первого запуска. В окружении есть предупреждения об отсутствии звука, курсора и авторизации тестового аккаунта; звук отдельно не проверен. Первоначально обнаруженные ошибки статического поля mixin и сигнатур обработчиков исправлены.

Клиент 26.3 прошёл инициализацию аддона и настройку пакетного режима, однако графический запуск остановился: окружение не предоставляет подходящий GLX visual / Vulkan GPU. Поэтому успешная компиляция 26.3 не означает подтверждённый вход в мир.

Многопользовательский сервер с двумя клиентами не запускался, фактический пинг до/после не измерялся. Проверка сетевой очереди реального сервера, античита, совместной анимации двух клиентов и длительного удержания кнопки остаётся ручной проверкой. Утверждение, что пинг гарантированно не растёт на любом сервере, не делается.

## Адаптации порта

- 26.1.x: GuiGraphicsExtractor / extractRenderState, ClientCommands, PacketPat; восстановление пустых методов ProxLib в PatPat 1.3.1.
- 26.2: дополнительно PlayerConfig.uuid(), setScreenAndShow.
- 26.3: дополнительно SwingAnimation.DEFAULT и обработка OpenUrl через Screen.
- Стабильные ID встроенных стилей зафиксированы в ProximityPatCodec; добавление новых ID допускается только в конец списка.
- Текстуры и параметры встроенных стилей сохранены; декомпилированный код PatPat и игровые классы в артефакты не включаются.

Зависимости зафиксированы в `dependencies.lock.json` с SHA-512. `scripts/package-builds.py` проверяет версии в метаданных, наличие ограничителя и отсутствие классов Minecraft/PatPat перед упаковкой. Финальные SHA-256 находятся в `dist/SHA256SUMS`.


## Fabric 1.21.1–1.21.10: 28 октября 2026

Все десять дополнительных портов собраны на Java 21 с Fabric Loader 0.18.4 и Loom Remap 1.16.3. Каждый выполнил 638 проверок packetRegressionTest. Каждый клиент прошёл инициализацию аддона, настройку пакетного режима и регистрацию ресурсов PatPat в Xvfb; ошибок применения mixin’ов нет. Логи находятся в versions/<Minecraft>/build.log и client-smoke.log. Это ограниченная проверка запуска, без подключения двух игроков и измерения пинга.

Адаптер scripts/prepare-legacy.py генерирует ResourceLocation вместо Identifier и старый путь net.minecraft.Util. Для PatPat 1.3.1 используется PacketPat и восстановленная регистрация ProxLib; отсутствующие в upstream методы кодировщика не перехватываются. Для 1.21.2/1.21.3 используется PatPat 1.2.3 с его существующими методами кодировщика. Все десять релизов требуют отдельный ProxLib 0.2.4+1.21 и Fabric API; точная версия PatPat закреплена в Modrinth.

В PatPat 1.2.3 на 1.21.2/1.21.3 обнаружена обработанная upstream ошибка создания начального списка серверов (standardValues == null). Аддон затем очищает список, сохраняет конфигурацию и успешно применяет пакетный режим. В этих версиях отсутствует relayConfig upstream; это ожидаемо и не мешает настройке packet mode. Звук и narrator недоступны в тестовом окружении.

Сложных переделок для этих десяти версий не понадобилось, поэтому ни одна не исключена. scripts/package-backports.py проверяет результаты сборки и запуска перед выдачей релизных JAR. dist/backports/SHA256SUMS содержит контрольные суммы отдельных файлов; общий архив и исходники обновлены для всех 16 целей.


## Hotfix 1.3.1+1.21.11 — 28 октября 2026

Исправлена несовместимость со свежим PatPat 1.3.1+1.21.11+fabric (Modrinth z8VBk6yE): обновлены зависимость и адаптация PacketPat/ProxLib. Применяется генератор prepare-legacy.py с сохранением Identifier и net.minecraft.util.Util для 1.21.11. Сборка hotfix-build.log прошла 638 проверок; client-smoke.log подтверждает успешную инициализацию с PatPat 1.3.1 и загрузку ресурсов без ошибок mixin. Версия аддона увеличена до 1.3.1+1.21.11. Проверка двух игроков/пинга не выполнялась.


## Local style / preview fix — 2026-11-04

Addon 1.3.2+1.21.11, PatPat 1.3.1. Local author recognition now accepts either the in-world player UUID or PatPat currentSession UUID. This addresses a false-negative in the identity comparison when these UUIDs differ; the user's exact server scenario has not been reproduced. Added animated frame preview beside the style selector, using the unsaved selection and cached animation texture dimensions.

Built with Java 21 / locally available Gradle 9.5.1. style-fix-build.log: 643 regression checks including five author-identity cases. style-fix-client.log: client initialized and registered PatPat resources in Xvfb without mixin errors. All 15 custom preview PNGs are readable. Visual interaction with the settings screen and actual in-world patting were not verified. The 1.21.11 release was subsequently published on Modrinth (ePkKQfyF). The release JAR and SHA-256 are in dist.


## Release 1.3.2 for all supported targets — 2026-11-04

Published 16 Fabric client releases on Modrinth: Minecraft 1.21.1–1.21.11, 26.1, 26.1.1, 26.1.2, 26.2 and 26.3. All builds passed 643 regression checks each. Legacy 1.21.5 uses RenderType::guiTextured for the preview; 26.2/26.3 adapt currentSession().uuid(). Java 21 / Gradle 9.5.1 used for 1.21.x; Java 25 / Gradle 9.8.0 for 26.x.

Public API verification confirms exact Minecraft target, Fabric loader, required Fabric API/PatPat/ProxLib dependencies, pinned compatible PatPat and ProxLib versions, and SHA-512 equality for every uploaded JAR. Evidence: ../dist/modrinth-releases-1.3.2.json, ../dist/release-1.3.2-builds.json, ../dist/SHA256SUMS-1.3.2. Multiplayer and settings visual verification were not repeated for these ports; prior startup checks do not establish runtime verification of all 1.3.2 ports.

## 1.3.3 — вложенный ProxLib

Fabric Loader 0.19.3 resolver проверен отдельно на JAR Online PatPat для 1.21.1, 26.1 и 26.3: в модели зависимостей выбирается ровно один ProxLib как без отдельного JAR, так и при его наличии. Метаданные Online PatPat и вложенной библиотеки взяты из собранных JAR; Minecraft, Java, Fabric API и PatPat представлены тестовыми кандидатами. Это проверка разрешения зависимостей, а не запуск клиента или проверка сетевого обмена. Тестовый исходник: `scripts/resolver-test/`.
