# SharedHealthAndHunger v1.6 — Update Notes

Version 1.6 aligns the help menu and language system with **WorldReset**, adds German (`de`) translations, fixes multiple command feedback and validation bugs, and verifies compatibility on **Paper 26.4**, **Purpur 26.4**, and **Purpur 26.4.1**.

---

## Language System & German Support

* Added [`messages_de.yml`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/resources/messages_de.yml) with full key parity across `en`, `de`, and `pl` (33 keys each).
* [`LanguageManager.java`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/java/org/example/sharedhealthandhunger/LanguageManager.java) now supports:
  * Per-player languages persisted in `user_data.yml` (`player-languages.<uuid>`).
  * Automatic cycling (`en -> de -> pl -> en`) when running `/sh language` / `/sh lang` or `/sh languageall` without an argument.
  * Single-pass `LegacyComponentSerializer.legacyAmpersand()` rendering (eliminating raw `§` leaks from mixing `legacySection` and `legacyAmpersand`).
  * Safe upgrade fallback: bundled JAR language defaults are loaded and merged into older `messages_*.yml` files for missing keys without overwriting custom text.
  * Per-player localized broadcasts and Action Bar messages.

---

## Help Menu & Command Fixes

* [`SharedHealthCommand.java`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/java/org/example/sharedhealthandhunger/SharedHealthCommand.java):
  * Added `/sh help [command]` (alias `/sh ?`) with permission-filtered sections and detailed EN/DE/PL topic help for `respawn`, `reload`, `sync`, `language`/`lang`, `languageall`/`langall`, `toggle`, `set`, and `help`.
  * Added `/sh lang` and `/sh languageall` (`/sh langall`).
  * Fixed `{permission}` placeholder replacement in `no-permission` messages.
  * Fixed inverted state message on `/sh toggle attackerfeeldamage`.
  * Added `Double.isFinite` and range checks (`maxhealth`: `1.0 - 1024.0`, `hungermult`: `0.0 - 100.0`) with `Locale.US` formatting, printing the actual saved value.
  * Fixed tab-completion and help section visibility for granular `sharedhealth.toggle.<opt>` and `sharedhealth.set.<opt>` permissions.
* [`ConfigManager.java`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/java/org/example/sharedhealthandhunger/ConfigManager.java):
  * Added finite and range clamping for `max-health` and `hunger-loss-multiplier`.
* [`Main.java`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/java/org/example/sharedhealthandhunger/Main.java):
  * Dynamic startup version logging via `getPluginMeta().getVersion()`.
  * Proper `HandlerList.unregisterAll(this)` and suppression/task cleanup in `onDisable()`.
  * Reloads `user_data.yml` during `/sh reload`.
* [`plugin.yml`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/resources/plugin.yml):
  * Updated to `1.6`, `default: true` for `sharedhealth.help` and `sharedhealth.language`, added `sharedhealth.language.all` (`default: op`).

---

## Documentation & Compatibility

* Updated `destription.md` and `README.md` to reflect **Paper / Purpur** (removed inaccurate `Spigot` mention because the plugin uses Paper Adventure API) and **Minecraft 1.21 – 26.4.1**.
* Verified live on **Paper 26.4**, **Purpur 26.4**, and **Purpur 26.4.1** alongside `WorldReset v2.0fix4`.
