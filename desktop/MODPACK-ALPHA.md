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
- Hands-On Delight 1.10.0+1.21.1-neoforge: https://modrinth.com/mod/handson-delight/version/mpTc6u7q
- Diegesis 1.0.0-beta.27+1.21.1-neoforge (единый кандидат для серии Hands-On): https://www.curseforge.com/minecraft/mc-mods/diegesis/files/10297191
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

## Тест F — HUD (клиентский)
Основной выбор: Miki's Fantasy HUD 1.1.0, https://www.curseforge.com/minecraft/mc-mods/mikis-fantasy-hud/files/9820909 (заявлена совместимость с Farmer's Delight, AppleSkin, Spell Engine, Iron's Spells). Тестировать отдельно, не ставить два HUD одновременно.
Альтернатива: Raven's RPG Resource Orbs 1.0.4+1.21.1 NeoForge (beta):
https://modrinth.com/mod/dynamic-resource-bars/version/OQXt8HqI
Проверить HUD здоровья, голода, брони, совместимость с будущими расами/магией и обязательную библиотеку по метаданным. Мод сам по себе не создаёт систему маны.
Устанавливать на клиент; не включать в выделенный сервер без подтверждённой необходимости.

После независимых тестов объединить A–F в новый профиль, зафиксировать все версии, хэши и конфиги. Все новые позиции — пока кандидаты, не загружены и не проверены в игре. Следующие этапы: погода, питомцы, расы, профессии, торговля, поселения, боссы, оптимизация.

## Дополнения к основным модам (кандидаты 16.12.2026)
Пользователь подтвердил все предложенные дополнения для включения после тестов, кроме Permafrost (исключён). Это план релиза, а не установленный или проверенный состав. Требуются точные зависимости, лицензии и совместный запуск.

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
Оригинальные аддоны пока только Forge 1.20.1: Pets, Reptiles, Scraps & Extras. Permafrost исключён по решению пользователя (доисторические животные не нужны). Не устанавливать в нашу 1.21.1; ждать портов.
- https://www.curseforge.com/minecraft/mc-mods/dragns-livestock-overhaul-pets-addon
- https://www.curseforge.com/minecraft/mc-mods/dragns-lo-reptiles
- https://www.curseforge.com/minecraft/mc-mods/dragns-lo-scraps-extras
Выбранный независимый мод: K9 & Kitties 0.1.0 (новый мод) — https://www.curseforge.com/minecraft/mc-mods/k9-kitties/files/10310006 . Проверить породы и генетику, конфликты с DragN's и SWEM. Redomesticate 2.2.0 — https://modrinth.com/mod/redomesticate/version/VEnQDhEZ — отдельная альтернатива поведения приручённых существ, не ставить одновременно до проверки, исключить вмешательство в механизм драконов и лошадей.

## Тест G — серия Hands-On и расширенная кухня, рыбалка
Пользователь запросил серию Hands-On. Версии для 1.21.1 NeoForge; кандидат Diegesis beta.27 общий для всех, точные требования проверить по метаданным и запустить. Не устанавливать несколько версий библиотеки.
| Мод | Версия кандидата | Источник |
| --- | --- | --- |
| Hands-On Delight | 1.10.0 | https://modrinth.com/mod/handson-delight/version/mpTc6u7q |
| Hands-On Fishing | 1.1.6 | https://www.curseforge.com/minecraft/mc-mods/hands-on-fishing/files/10297321 |
| Hands-On Vanilla (клиент) | 1.2.9 | https://modrinth.com/mod/handson-vanilla/version/1.2.9%2B1.21.1-neoforge |
| Hands-On Let's Do | 1.3.4 | https://www.curseforge.com/minecraft/mc-mods/hands-on-lets-do/files/10237477 |
| Hands-On Furniture (опционально, современная мебель) | 1.4.0 | https://www.curseforge.com/minecraft/mc-mods/hands-on-furniture/files/10270289 |
| Diegesis | 1.0.0-beta.27 | https://www.curseforge.com/minecraft/mc-mods/diegesis/files/10297191 |

Hands-On Furniture требует MrCrayfish's Furniture: Refurbished (https://www.curseforge.com/minecraft/mc-mods/refurbished-furniture/files/all?page=1&version=1.21.1); проверить стиль, электричество, права доступа и требования до установки. Hands-On TFC Fishing не включать, т.к. TerraFirmaCraft не выбран.

### Рыбалка
Заявленная интеграция Hands-On Fishing: Aquaculture 2 (https://modrinth.com/mod/aquaculture), Tide 2 2.1.1 (https://www.curseforge.com/minecraft/mc-mods/tide/files/8570111), Starcatcher 5.3 (https://www.curseforge.com/minecraft/mc-mods/starcatcher/files/10346791), Lava Fishing 1.2.13 (https://www.curseforge.com/minecraft/mc-mods/lavafishing).
Также заявлены Crabber's Delight 1.3.1 (https://www.curseforge.com/minecraft/mc-mods/crabbers-delight) и Lili's Lucky Lures 1.1.6 (https://www.curseforge.com/minecraft/mc-mods/lets-do-lilis-lucky-lures/files/9750954) в changelog 1.1.2. Aquaculture Delight 1.2.0 (https://modrinth.com/mod/aquaculture-delight/version/1.2.0) связывает рыбу и Farmer's Delight.
Сначала Hands-On Fishing + Aquaculture 2 + Aquaculture Delight, затем Crabber's, отдельно Tide и Starcatcher, затем сравнить совмещение лутов, механик и веса рыб. Не считать поддержку по отдельности гарантией одновременной работы всех.

### Кулинария
Автор Hands-On Delight перечисляет станции (https://modrinth.com/project/handson-delight). Для первой волны кандидаты Extra Delight 2.7.2 (https://www.curseforge.com/minecraft/mc-mods/extradelight), Barbeque's Delight 1.3.0 (https://www.curseforge.com/minecraft/mc-mods/barbeques-delight), Cultural Delights (https://www.curseforge.com/minecraft/mc-mods/cultural-delights), Farmer's Respite (неофициальный порт 3.0.1: https://www.curseforge.com/minecraft/mc-mods/farmers-respite-unofficial-port), Gensokyo Delight 1.1.3 (https://www.curseforge.com/minecraft/mc-mods/gensokyo-delight-youkais-feasts), Brewin' and Chewin' 4.4.2 (https://modrinth.com/mod/brewin-and-chewin/version/CKLYp96Y), Hearth and Harvest (https://modrinth.com/mod/hearth-and-harvest), Cooking for Blockheads 21.1.26 (https://modrinth.com/mod/cooking-for-blockheads/version/21.1.26%2Bneoforge-1.21.1).
Другие заявленные станции 1.21.1: Chopper's Delight, Dungeons Delight, End's Delight, Farmer's Spell 'n Spell Book, Miner's Delight, My Nether's Delight, Sable Trees, Trail&Tales Delight (частично), Twilight's Flavor & Delight. Проверить требуемые базовые моды и необходимость для концепции; не добавлять большие измерения/магию только ради еды. Nether's Delight, Vintage Delight, Youkai's Homecoming не заявлены для 1.21.1 в этой таблице; запланированные интеграции не считать готовыми.

### Let's Do
Farm & Charm 1.1.31 (https://www.curseforge.com/minecraft/mc-mods/lets-do-farm-charm), Bakery Farm&Charm Compat 2.1.12 (https://www.curseforge.com/minecraft/mc-mods/lets-do-bakery-farm-charm-compat), HerbalBrews 1.1.4 (https://www.curseforge.com/minecraft/mc-mods/lets-do-herbal-brews). Проверить рецепты на дублирование с Farmer's Delight, затем добавлять станции Candlelight/Wok & Bowl/Corn Expansion по наличию точных версий и зависимостей.

## Контроль качества (не выполнено)
1. 10 минут запуск без ошибок, новый одиночный мир.
2. Dedicated NeoForge: соединение 2 клиентов, проверка движений/анимаций,
   синхронизации, сохранения и повторного входа.
3. Замер нагрузки CPU/RAM и FPS на ПК слабее основного.
4. Дальше гибридный движок, тесты тех же модов, потом серверные механики.
5. Изолированные тестовые миры; копательный, основной и мир драконов —
   последующие механики. Не вайпать основной мир.

## Тест H — таверны, мебель, фермы (пользователь одобрил 16.12.2026)
- Kaleidoscope Tavern: https://modrinth.com/project/r9RZvhiJ/version/W9ILsQt7
- Kaleidoscope World Liquor: https://modrinth.com/mod/kaleidoscope-world-liquor
- Kaleidoscope: Mellow (бывший Tavern: Decor, один мод): https://www.curseforge.com/minecraft/mc-mods/kaleidoscope-mellow
- Let's Do Vinery: https://www.curseforge.com/minecraft/mc-mods/lets-do-vinery
- Let's Do Brewery Farm&Charm Compat: https://www.curseforge.com/minecraft/mc-mods/lets-do-brewery-farm-charm-compat
- Medieval Furnishings: https://www.curseforge.com/minecraft/mc-mods/medieval-furnishings-medieval-furniture-decoration
- Fantasy's Furniture (неофициальный порт, проверить автора и версию): https://www.curseforge.com/minecraft/mc-mods/fantasy-furniture
- Handcrafted: https://modrinth.com/mod/handcrafted
- Macaw's Furniture: https://www.curseforge.com/minecraft/mc-mods/macaws-furniture/files/7255584
- Another Furniture: https://modrinth.com/mod/another-furniture
- Livestock (Kosmo): https://www.curseforge.com/minecraft/mc-mods/vanilla-livestock/files/10094695 — отдельно проверить конфликт замены животных со SWEM и DragN.
- Incubation: https://modrinth.com/mod/incubation
- Farmers Structures: https://www.curseforge.com/minecraft/mc-mods/farmers-structures
Farm & Charm уже включён в G. Не устанавливать второй раз.
## Тест I — генерация и блоки (первый выбор)
- Dynamic Waters: https://modrinth.com/mod/dynamic-waters-realistic-flowing-rivers
- Tectonic: https://modrinth.com/mod/tectonic
- Nature's Spirit: https://modrinth.com/mod/natures-spirit
- Chipped: https://modrinth.com/mod/chipped
- Rechiseled: https://modrinth.com/mod/rechiseled
Использовать один основной набор генерации в новом тестовом мире. Dynamic Waters заявляет поддержку Tectonic; проверять течение, спавн, FPS/TPS, разрывы границ, генерацию ферм и культур. Не устанавливать альтернативные генераторы поверх этого набора. Континентальный пресет будет настроен после теста. Библиотеки брать по официальным метаданным конкретного файла, не дублировать один mod ID.

## Alpha 0.2 — фиксация файлов для тестовой сборки
Все 25 ранее недостающих позиций CurseForge получили конкретные project ID/file ID на NeoForge 1.21.1. Дополнительно Framework 0.13.11 (beta), Jade 15.10.6 и Patchouli 93 (Jade/Patchouli — эксперимент Livestock). Итого 83 кандидата: 70 общих, 8 клиентских, 5 экспериментальных. Подготовлен приватный архив с импортом CF и загрузчиком Modrinth. NeoForge 21.1.268 — кандидат для теста, версия не подтверждена запуском. Cook's Collection не добавлять с Cultural Delights. Файлы еще не установлены, совместимость и зависимости из JAR не проверены.
