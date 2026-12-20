❤️ **If you enjoy this plugin, please consider leaving a like! It means a lot for me.** ❤️

Supports **Minecraft 1.21 – 26.4.1** (Paper, Purpur). Tested with [WorldReset](https://modrinth.com/plugin/worldreset) and [Geyser](https://modrinth.com/plugin/geyser).  
Bug reports / suggestions: [Discord](https://discord.gg/A7WVnYj3BP)

# SharedHealthAndHunger

A plugin for the shared-life challenge. All players share one health bar, hunger bar, and potion effects. When one player takes damage, eats, or drinks a potion, it applies to everyone.

## Features

**Shared gameplay**
* Shared health, hunger, saturation, and potion effects (including drinking milk).
* Totem of Undying support for both main hand and off-hand.
* Hurt feedback (camera tilt and red flash) without damaging armor durability or breaking invulnerability frames.
* Periodic damage and regeneration throttling so Poison, Wither, fire, drowning, starvation, and saturation don't stack per player.
* Two death modes: Spectator (Game Over) or simultaneous team death. In Spectator mode, respawning puts you back at your death spot instead of bed/spawn, with void clamping in The End and below bedrock.

**Compatibility & extras**
* WorldReset integration: ignores the `limbo` world (or any world listed in `ignored-worlds`) and handles resets cleanly.
* Geyser / Bedrock crossplay: optional heart bar scaling (`geyser-health-scale`) when max health is higher than 20 HP.
* Configurable hunger loss multiplier that follows vanilla exhaustion cycles.
* Action Bar damage notifications showing who took damage and how much.
* English, German, and Polish translations (per-player or global).
* Anonymous server metrics via [bStats](https://bstats.org) and [FastStats](https://faststats.dev).

## Commands & Permissions

Main command: `/sharedhealth` (alias: `/sh`)

| Command | Description | Permission |
| --- | --- | --- |
| `/sh respawn` | Resets the game, heals players, clears effects, and teleports to spawn. | `sharedhealth.respawn` |
| `/sh reload` | Reloads `config.yml`, language files, and saved player languages. | `sharedhealth.reload` |
| `/sh sync` | Forces full team health and food synchronization. | `sharedhealth.sync` |
| `/sh language [en/de/pl]` | Changes or cycles your personal language (English / German / Polish). Alias: `/sh lang`. | — |
| `/sh languageall [en/de/pl]` | Changes or cycles the default server language in `config.yml`. Alias: `/sh langall`. | `sharedhealth.language.all` |
| `/sh set maxhealth <value>` | Sets maximum team health (`1.0` to `1024.0`, e.g. `40.0` = 20 hearts). | `sharedhealth.set.maxhealth` |
| `/sh set hungermult <value>` | Sets the hunger loss multiplier (`0.0` to `100.0`, e.g. `2.0` = 2x faster). | `sharedhealth.set.hungermult` |
| `/sh toggle health` | Toggles health synchronization. | `sharedhealth.toggle.health` |
| `/sh toggle food` | Toggles hunger synchronization. | `sharedhealth.toggle.food` |
| `/sh toggle effects` | Toggles potion effect synchronization. | `sharedhealth.toggle.effects` |
| `/sh toggle actionbar` | Toggles Action Bar notifications. | `sharedhealth.toggle.actionbar` |
| `/sh toggle attackerfeeldamage` | Toggles whether the attacker takes shared damage when hitting others. | `sharedhealth.toggle.attackerfeeldamage` |
| `/sh toggle respawn` | Toggles Spectator mode on death. | `sharedhealth.toggle.respawn` |
| `/sh help [command]` | Shows help menu or detailed usage for a specific command. Alias: `/sh ?`. | — |

Wildcards: `sharedhealth.toggle.*`, `sharedhealth.set.*`. Use `sharedhealth.*` for everything.

## Installation

1. Download `SharedHealthAndHunger-1.6.jar`.
2. Put it in your `/plugins/` folder (Paper or Purpur 1.21+).
3. Restart the server.
4. `config.yml` and language files (`messages_en.yml`, `messages_de.yml`, `messages_pl.yml`) are created automatically.
