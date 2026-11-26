# TechnoPigCrown

[![Release](https://img.shields.io/github/v/release/ArthurWillers/TechnoPigCrown?style=flat-square)](https://github.com/ArthurWillers/TechnoPigCrown/releases)
[![Build](https://github.com/ArthurWillers/TechnoPigCrown/actions/workflows/build.yml/badge.svg)](https://github.com/ArthurWillers/TechnoPigCrown/actions/workflows/build.yml)
[![Paper](https://img.shields.io/badge/Paper-1.21.6--26.3%2B-blue?style=flat-square)](https://papermc.io/)
[![Java](https://img.shields.io/badge/Java-21%2B-orange?style=flat-square)](https://adoptium.net/)
[![OptiFine / ETF](https://img.shields.io/badge/OptiFine%20%2F%20ETF-1.13--26.3%2B-brightgreen?style=flat-square)](https://github.com/ArthurWillers/TechnoPigCrown/releases)
[![License](https://img.shields.io/github/license/ArthurWillers/TechnoPigCrown?style=flat-square)](LICENSE)

Gives any pig named `technoblade` **Technoblade's crown** — and his **royal red cape** when saddled.

Available in two formats on [Releases](https://github.com/ArthurWillers/TechnoPigCrown/releases):
1. **Paper Plugin (`TechnoPigCrown-<version>.jar`)** — works for **100% vanilla clients** (no client mods) via custom `Pig.Variant` and an automatic Server Resource Pack.
2. **Standalone Resource Pack (`TechnoPigCrown-OptiFine-ETF.zip`)** — works in **Singleplayer, Realms, or any server** with **OptiFine** or **ETF (Entity Texture Features)**.

## Compatibility

### Paper Plugin (`TechnoPigCrown-<version>.jar`)

| Requirement | Supported Versions |
| --- | --- |
| **Minecraft** | `1.21.6` – `1.21.11`, `26.1` – `26.3+` |
| **Server** | **Paper** (and Paper forks such as Purpur) — *Spigot/CraftBukkit not supported* |
| **Java** | **Java 21+** (runs on Java 21 and Java 25) |
| **Client** | **Vanilla** (no mods; accepts the automatic Server Resource Pack) |

### Standalone Resource Pack (`TechnoPigCrown-OptiFine-ETF.zip`)

| Requirement | Supported Versions |
| --- | --- |
| **Minecraft** | `1.13` – `1.21.11`, `26.1` – `26.3+` (`pack_format` `4`–`99`) |
| **Client Mod** | **OptiFine** or **ETF (Entity Texture Features)** *(required for name-based textures)* |
| **Server / World** | Singleplayer, LAN, Realms, or any multiplayer server (no server plugin needed) |

> **Note:** On Minecraft `1.21.5`, the saddle texture moved to 64×64 before relocating to `equipment/pig_saddle/saddle.png` in `1.21.6`; the crown works on `1.21.5`, while the saddle cape is tailored for `1.13–1.21.4` (64×32) and `1.21.6–26.3+` (64×64).

## Features

- **Native crown & cape**: Rename any pig to `technoblade` (case-insensitive, ignores color codes) to apply the crown. Equipping a saddle on an adult pig adds the royal red cape.
- **Vanilla-safe behavior (Paper plugin)**: Unsaddled pigs cannot be ridden and drop no fake saddle. Saddled pigs work normally and drop a clean vanilla saddle when sheared or killed. Renaming the pig restores its original variant.
- **Automatic Server Resource Pack (Paper plugin)**: Served via a built-in HTTP server (`public-host: "auto"` supports localhost, LAN, and ZeroTier) or an external URL (e.g. the `technopigcrown-pack.zip` attached to each GitHub Release).
- **Multi-language (Paper plugin)**: Automatically translates the join prompt and command messages to each player's Minecraft client language (`en`, `pt`, `es`, `fr`, `de`, `it`, `ru`, `zh`, `ja`, `ko`), with optional override in `config.yml`.

## Installation

### Paper Server (no client mods)
1. Download `TechnoPigCrown-<version>.jar` from [Releases](https://github.com/ArthurWillers/TechnoPigCrown/releases).
2. Place it in your server's `plugins/` folder and start Paper.
3. For public servers, either open `embedded-server.port` (default `8085` TCP) or set `resource-pack.external-url` to the `technopigcrown-pack.zip` URL from Releases.

### Client-Only (OptiFine / ETF)
1. Install **OptiFine** or **Entity Texture Features (ETF)** on your client.
2. Download `TechnoPigCrown-OptiFine-ETF.zip` from [Releases](https://github.com/ArthurWillers/TechnoPigCrown/releases).
3. Place it in `.minecraft/resourcepacks/` and enable it under **Options → Resource Packs**.
4. Rename any pig to `technoblade` with a Name Tag (and add a saddle for the royal cape).

## Commands & Permissions (Paper Plugin)

Aliases: `/technopigcrown`, `/tpc`

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/technopigcrown reload` | Reloads `config.yml`, restarts the pack server, and refreshes loaded pigs | `technopigcrown.admin` | `op` |
| `/technopigcrown pack` | Resends the Server Resource Pack to the player | None | Everyone |

## Building

Requires **Java 21+**:

```bash
./gradlew build
```

Outputs:
- `build/libs/TechnoPigCrown-<version>.jar` — Paper plugin (with bundled server resource pack)
- `build/generated-resources/technopigcrown-pack.zip` — Server Resource Pack (for `external-url`)
- `build/generated-resources/TechnoPigCrown-OptiFine-ETF.zip` — Standalone OptiFine / ETF Resource Pack

## License

Copyright (C) 2026 Arthur Willers — licensed under [GNU GPL-3.0](LICENSE).

<p align="center"><em>Technoblade never dies!</em></p>
