# Everwyn: тестовая сборка 0.1 Alpha (16.12.2026)

Цель: Minecraft Java Edition 1.21.1; Java 21 x64; NeoForge 21.1.x.
Точный выпуск NeoForge фиксируем только после теста требований модов. Сначала
обычный NeoForge на клиенте и тестовом сервере; потом отдельно гибридный движок.

## Тест A — драконы (отдельный профиль dragons-dev)
| Мод | Версия кандидата | Официальный источник |
| --- | --- | --- |
| Book of Dragons | 1.4.2-1.21.1 NeoForge | https://modrinth.com/mod/book-of-dragons/version/j1PQ6mlI |
| FAUNA Engine | 1.3 NeoForge 1.21.1 | https://modrinth.com/mod/fauna-engine/version/jSD5oqK8 |
Лаунчер получит обязательные зависимости через официальный API Modrinth. Проверить
приручение, полёт, поведение, кормление, сохранение дракона после перезагрузки,
существующие функции разведения. Не утверждаем, что все функции доступны
каждой породе или что это уже проверено. Тест одиночный, затем сетевой.

## Тест B — лошади (horses-dev)
| Мод | Версия кандидата | Официальный источник |
| --- | --- | --- |
| SWEM | 1.6.14, файл 9156395 | https://www.curseforge.com/minecraft/mc-mods/swem/files/9156395 |
| GeckoLib | 4.9.6, файл 9939003, кандидат | https://www.curseforge.com/minecraft/mc-mods/geckolib/files/9939003 |
| playerAnimator | 2.0.4+1.21.1, файл 7389814, кандидат | https://www.curseforge.com/minecraft/mc-mods/playeranimator/files/7389814 |
На странице проекта SWEM указаны GeckoLib и playerAnimator. Требования
конкретного JAR и точные минимальные версии необходимо проверить: не добавлять
дополнительные библиотеки наугад. Скачать через официальные страницы; не
обходить API-ограничения. Проверить лошадей, экипировку, анимации, генетику
и доступные механики разведения, синхронизацию с сервером.

## Тест C — кулинария (cooking-dev)
Farmer's Delight 1.21.1-1.2.9 NeoForge:
https://modrinth.com/mod/farmers-delight/version/opCbq7uB
Проверка культур, готовки, блюд, эффектов.
- Hands-On Delight 1.9.0+1.21.1-neoforge: https://modrinth.com/mod/handson-delight/version/c4xEMHT4
- Diegesis 1.0.0-beta.22+1.21.1-neoforge: https://modrinth.com/mod/diegesis-api/version/1.0.0-beta.22%2B1.21.1-neoforge
  Проверить совместимость выбранной версии Farmer's Delight и интерактивных станций с двумя клиентами.

## Тест D — животноводство и интеграция со SWEM
- DragN's Livestock Overhaul 4.0.1 (выбран вместо Tom's), NeoForge 1.21.1:
  https://www.curseforge.com/minecraft/mc-mods/dragns-livestock-overhaul/files/10318277
- Сначала отдельно, затем вместе со SWEM. Проверить конфигурацию замены ванильных лошадей и спавна; если возможно, отключить замену лошадей DragN, оставив остальной скот. Точное имя параметра пока не подтверждено.
- Не использовать сторонний датапак конверсии лошадей для 1.18.2/1.20.1 без проверки и адаптации для 1.21.1. Не заменять существующих прирученных лошадей автоматически.
- Проверить спавн, разведение, приручение, кормление, рецепты продуктов, перезаход и сохранение.

## Тест E — мебель, лесорубство (кандидаты)
| Мод | Версия для 1.21.1 NeoForge | Источник |
| --- | --- | --- |
| Hollow Furnishings | 0.1.5 | https://www.curseforge.com/minecraft/mc-mods/hollow-furnishings-horror-furniture-decoration/files/9550324 |
| Komorebi Living | 1.0.4 | https://www.curseforge.com/minecraft/mc-mods/komorebi-living-japanese-furniture-collection/files/9740526 |
| Timber Tales | 1.1.3 | https://www.curseforge.com/minecraft/mc-mods/timber-tales-dynamic-tree-system/files/8967432 |
| Raven Night | отложен — найден только Bedrock Add-On | https://www.curseforge.com/minecraft-bedrock/addons/raven-night-haunted-furniture-halloween-decor |

Для Raven Night не подтвержден официальный Java-релиз. В качестве возможной альтернативы можно предложить Medieval Furnishings, но без согласия не добавлять.
Проверить рецепты, размещение, взаимодействия с мебелью, производительность. Timber Tales — физика рубки деревьев; проверить защиту приватов и серверную нагрузку.

## Тест F — HUD (клиентский кандидат)
Raven's RPG Resource Orbs 1.0.4+1.21.1 NeoForge (beta):
https://modrinth.com/mod/dynamic-resource-bars/version/OQXt8HqI
Проверить HUD здоровья, голода, брони, совместимость с будущими расами/магией и обязательную библиотеку по метаданным. Мод сам по себе не создаёт систему маны.
Устанавливать на клиент; не включать в выделенный сервер без подтверждённой необходимости.

После независимых тестов объединить A–F в новый профиль, зафиксировать все версии, хэши и конфиги. Все новые позиции — пока кандидаты, не загружены и не проверены в игре. Следующие этапы: погода, питомцы, расы, профессии, торговля, поселения, боссы, оптимизация.

## Дополнения к основным модам (кандидаты 16.12.2026)
Все ниже — предложения для тестов, не установленный состав. Требуются проверка точных зависимостей, лицензий, совместный запуск и согласование финального набора.

### SWEM 1.21.1 NeoForge
| Дополнение | Версия кандидата | Источник |
| --- | --- | --- |
| SWEM Addendum | 1.0.1 | https://www.curseforge.com/minecraft/mc-mods/swem-addendum |
| SWEM Addendum Spawner | 1.0.0 | https://www.curseforge.com/minecraft/mc-mods/swem-addendum-spawner |
| Tre's Tack Shop | 5.2.1 | https://www.curseforge.com/minecraft/mc-mods/tres-tack-shop |
| The Luminara Collection | 1.3.0 | https://www.curseforge.com/minecraft/mc-mods/the-luminara-collection/files/7708062 |
| SWEM Ranch Hands | 0.20.188 | https://www.curseforge.com/minecraft/mc-mods/swem-ranch-hands |
| SwemCull (только клиент) | 1.1.0 | https://www.curseforge.com/minecraft/mc-mods/swemcull/files/9183598 |

Проверить Addendum, затем спавнер, затем совместный спавн с DragN's. Амуниция отдельно, Ranch Hands — отдельно (нагрузка NPC, права и сохранение профессии конюха для игроков). SwemCull тестировать с десятками лошадей; производительность не гарантируется.

### Book of Dragons 1.21.1 NeoForge
- Draggle-Tail Utils 2.4-1.21.1: https://modrinth.com/mod/draggle-tail-utils/version/GZhjO4Id — новые предметы, виды и механики, проверить спавн охотников и ограничения мира драконов.
- Playable Dragons 3.7.0: https://modrinth.com/mod/playabledragons/version/eEJHmTH5 — отдельный эксперимент; требует Book of Dragons >=1.4.1 и FAUNA >=1.1, клиент и сервер. Встроены Geno Studio, Roost, Swatchbook: отдельные JAR не ставить. Проверить права на смену формы, изменение генетики, внешнюю облачную библиотеку/рынок и возможность отключения, экономику и приватность. Не включать в основную сборку до проверки.

### DragN's Livestock Overhaul
Оригинальные аддоны пока только Forge 1.20.1: Pets, Permafrost, Reptiles, Scraps & Extras. Не устанавливать в нашу 1.21.1; ждать портов.
- https://www.curseforge.com/minecraft/mc-mods/dragns-livestock-overhaul-pets-addon
- https://www.curseforge.com/minecraft/mc-mods/dragns-livestock-overhaul-permafrost
- https://www.curseforge.com/minecraft/mc-mods/dragns-lo-reptiles
- https://www.curseforge.com/minecraft/mc-mods/dragns-lo-scraps-extras
Альтернативный независимый кандидат: K9 & Kitties 0.1.0 (новый мод) — https://www.curseforge.com/minecraft/mc-mods/k9-kitties/files/10310006 . Проверить породы и генетику, конфликты с DragN's и SWEM. Redomesticate 2.2.0 — https://modrinth.com/mod/redomesticate/version/VEnQDhEZ — отдельная альтернатива поведения приручённых существ, не ставить одновременно до проверки, исключить вмешательство в механизм драконов и лошадей.

## Контроль качества (не выполнено)
1. 10 минут запуск без ошибок, новый одиночный мир.
2. Dedicated NeoForge: соединение 2 клиентов, проверка движений/анимаций,
   синхронизации, сохранения и повторного входа.
3. Замер нагрузки CPU/RAM и FPS на ПК слабее основного.
4. Дальше гибридный движок, тесты тех же модов, потом серверные механики.
5. Изолированные тестовые миры; копательный, основной и мир драконов —
   последующие механики. Не вайпать основной мир.
