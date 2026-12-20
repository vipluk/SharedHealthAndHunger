Supports **Minecraft 1.21 – 26.4.1** (Paper, Purpur). Tested with **WorldReset** and **Geyser** (Bedrock Edition).

Bug reports / suggestions: [Discord](https://discord.gg/A7WVnYj3BP)  
Also check out **[WorldReset](https://modrinth.com/plugin/worldreset)**.

# SharedHealthAndHunger v1.6

A plugin for the shared-life challenge. All players share one health bar, hunger bar, and potion effects.

## Features

* **Shared health, hunger, saturation, and potion effects:** Damage, healing, eating, drinking potions, and milk apply to the whole team.
* **Totem of Undying support:** Works in both main hand and off-hand and syncs restored health across the team.
* **Hurt feedback without armor damage:** Visual hurt animation and optional knockback without wearing down armor durability.
* **Periodic effect throttling:** Poison, Wither, fire, drowning, starvation, and regeneration do not stack per player.
* **Death modes:** Switch between Spectator mode (respawn at death location with void clamping) and simultaneous team death.
* **WorldReset integration:** Ignores `limbo` (and any world in `ignored-worlds`) and handles resets cleanly.
* **Geyser / Bedrock crossplay:** Optional heart scaling (`geyser-health-scale`) for Bedrock clients when max health exceeds 20 HP.
* **Hunger multiplier:** Configurable `hunger-loss-multiplier` following vanilla exhaustion cycles.
* **Multi-language:** English, German, and Polish with per-player (`/sh lang`) and global (`/sh languageall`) settings.
* **Metrics:** Anonymous stats via [bStats](https://bstats.org) and [FastStats](https://faststats.dev).

## Commands & Permissions

Main command: `/sharedhealth` (alias: `/sh`)

| Command | Description | Permission |
| --- | --- | --- |
| `/sh respawn` | Resets the game, heals players, clears effects, and teleports to spawn. | `sharedhealth.respawn` |
| `/sh reload` | Reloads `config.yml`, language files, and saved player languages. | `sharedhealth.reload` |
| `/sh sync` | Forces full team health and food synchronization. | `sharedhealth.sync` |
| `/sh language [en/de/pl]` | Changes or cycles your personal language (English / German / Polish). Alias: `/sh lang`. | — |
| `/sh languageall [en/de/pl]` | Changes or cycles the default server language in `config.yml`. Alias: `/sh langall`. | `sharedhealth.language.all` |
| `/sh set maxhealth <value>` | Sets maximum team health (`1.0` to `1024.0`). | `sharedhealth.set.maxhealth` |
| `/sh set hungermult <value>` | Sets the hunger loss multiplier (`0.0` to `100.0`). | `sharedhealth.set.hungermult` |
| `/sh toggle health` | Toggles health synchronization. | `sharedhealth.toggle.health` |
| `/sh toggle food` | Toggles hunger synchronization. | `sharedhealth.toggle.food` |
| `/sh toggle effects` | Toggles potion effect synchronization. | `sharedhealth.toggle.effects` |
| `/sh toggle actionbar` | Toggles Action Bar notifications. | `sharedhealth.toggle.actionbar` |
| `/sh toggle attackerfeeldamage` | Toggles whether the attacker takes shared damage. | `sharedhealth.toggle.attackerfeeldamage` |
| `/sh toggle respawn` | Toggles Spectator mode on death. | `sharedhealth.toggle.respawn` |
| `/sh help [command]` | Shows help menu or detailed usage for a specific command. Alias: `/sh ?`. | — |

Wildcards: `sharedhealth.toggle.*`, `sharedhealth.set.*`, `sharedhealth.*`.

## Installation

1. Download `SharedHealthAndHunger-1.6.jar`.
2. Put it in your `/plugins/` folder (Paper or Purpur 1.21+).
3. Restart the server.
