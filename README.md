<p align="center"><img src="assets/logo.png" width="160" alt="Everwyn logo"></p>
<h1 align="center">EVERWYN · PLAYER LAUNCHER</h1>
<p align="center">A quiet fantasy world, built together.</p>
<p align="center"><img src="assets/hero.jpg" width="900" alt="Everwyn fantasy landscape"></p>

<p align="center">Minecraft 1.21.1 · NeoForge · Desktop Alpha 0.6 · In development</p>

[English](#english) · [Русский](#русский) · [Roadmap](ROADMAP.md)

## English

Everwyn is an independent community Minecraft project, initially developed for a small group of friends. Our RPG world is designed for relaxed adventures: dragons, horses, animal husbandry, farming, cooking, trading, races, professions, settlements and kingdoms.

This is the public repository for the **player launcher only**. The project is currently a development preview, not a fully functioning Minecraft launcher.

### Desktop Alpha 0.6
Source: [desktop/](desktop/). Windows bootstrap detects Java 21; the Java desktop client prepares isolated test profiles, downloads pinned Modrinth releases and required dependencies with SHA-512 validation, and supports manual local JAR import. Game launch still uses the official Minecraft Launcher with a separately installed NeoForge profile. Windows bootstrap, actual downloads and game compatibility have not yet been tested. Source archive requires building with Build-Everwyn.cmd.

### Available in the HTML preview
- Fantasy-inspired player interface, pack preview and settings.
- Local demo character import (race, profession, title and nickname).
- Fictional player list, local demo chat and a clearly labelled installation simulation.
- Local display preferences. The character import does not store the email from the profile.

### Planned functionality
- Full runtime and modpack updates, verified by real client tests.
- Supported Minecraft and Microsoft account authentication, linked Everwyn account.
- Multiplayer game launch, site/game/launcher chat and player statistics.
- Authorized CurseForge and Modrinth integration for content acquisition and dependency resolution.

The HTML preview does not call either content API, download Minecraft files, start Minecraft, authenticate accounts, or connect to a real game server. The CurseForge API application is for private project development and testing prior to planned public availability; keys will not be bundled in the player launcher.

### Try it
1. Download the source from GitHub using **Code → Download ZIP**.
2. Extract the entire archive and open `index.html` in a browser.
3. For testing, use the included fictional profile `examples/demo-profile.json` in the account screen. Do not enter real credentials.
4. The prototype works locally without Java. It is not the final desktop launcher.

### Content creators
We intend to respect content authors' licenses, distribution options and platform terms, use authorized downloads, identify creators and link to their original project pages. We will not rehost third-party mod files without permission, or bypass download restrictions. No third-party mods or Minecraft files are included in this repository.

[CurseForge API](https://docs.curseforge.com/rest-api/) · [Modrinth API](https://docs.modrinth.com/api/)

The project is currently noncommercial and for private testing. The future public community server may consider voluntary donations and optional cosmetic benefits to support infrastructure. No final business model has been adopted.

## Русский

**Everwyn (Эвервин)** — независимый фэнтези-проект Minecraft для друзей, который в будущем планируется открыть для сообщества. Мы создаём мир драконов, лошадей, ферм, кулинарии, торговли, рас, профессий и поселений.

Этот репозиторий содержит **исключительно игроковую версию прототипа**. Интерфейс, список игроков, локальный чат, импорт тестового профиля и демонстрационная установка работают на уровне HTML-прототипа. Они не подключены к реальному серверу, Minecraft и API скачивания.

### Настольная альфа 0.6
Исходники: [desktop/](desktop/). Java 21, отдельные тестовые профили, загрузка релизов Modrinth с проверкой SHA-512, ручной импорт JAR. Для сборки исходников нужен Java JDK 21 и Build-Everwyn.cmd. Реальный запуск игры — через официальный Minecraft Launcher. Windows и загрузка модов ещё требуют проверки.

### Как посмотреть HTML-прототип
- Нажми **Code → Download ZIP**.
- Распакуй архив целиком.
- Открой `index.html` в браузере.
- Для теста используй вымышленный профиль `examples/demo-profile.json`.

Планируем привязку учётной записи, самостоятельный запуск игры, общий чат и автообновления.

[Сайт проекта Everwyn (тестовая версия)](https://everwyn-world.elvenflame16384.chatgpt.site) · [Дорожная карта](ROADMAP.md)

Не публикуйте ключи API, пароли и личные данные в Issues или коммитах.

---

Everwyn is an independent, unofficial project and is not affiliated with Mojang Studios, Microsoft, CurseForge, or Modrinth. Third-party trademarks belong to their respective owners. A source-code license has not yet been selected.
