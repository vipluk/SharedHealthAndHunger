# Changelog - SharedHealthAndHunger v1.6

### What's New & Fixed in v1.6

* 🌍 **German Language Support:** Added full German translation alongside English and Polish.
* 💬 **Per-Player Language & Better Help:**
  * `/sh language` (or `/sh lang`) now changes your own personal language and is available to all players. Running it without a language cycles between English, German, and Polish.
  * Added `/sh languageall` (`/sh langall`) for admins to change the default server language.
  * Reworked `/sh help [command]` so it's easier to read, available to all players, and includes detailed descriptions for every command.
  * Older language files are updated automatically with new messages without overwriting your custom edits.
* 🔧 **Bug Fixes:**
  * Fixed the backwards enabled/disabled message for `/sh toggle attackerfeeldamage`.
  * Fixed broken color codes showing up in console messages and on the Action Bar.
  * No-permission messages now correctly show which permission is missing.
  * `/sh set maxhealth` and `/sh set hungermult` now reject invalid numbers and out-of-range values, and always show the actual saved value.
  * Fixed tab-completion and help visibility for players with individual command permissions.
* ✅ **Compatibility Testing:**
  * Tested and verified alongside `WorldReset v2.0fix4` on **Paper 26.4**, **Purpur 26.4**, and **Purpur 26.4.1**.
