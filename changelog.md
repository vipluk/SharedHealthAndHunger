# Changelog - SharedHealthAndHunger v1.5

### 🚀 New Features
* 👁️ **Instant Death-Point Spectator Respawn:** When a player dies in Spectator mode (`respawn-spectator: true`), clicking "Respawn" now puts them right back at the exact spot where they died, instead of sending them back to world spawn or bed. You can immediately continue watching your team right where the action happened!
* 🕳️ **Void Fall Protection for Spectators:** If a player dies by falling into the void, their spectator respawn position is automatically placed safely just above the bottom of the world, preventing camera glitches or falling through the void forever.

### 🐛 Fixes & Improvements
* 📍 **Bed & Spawn Desync Protection:** Fixed an issue where vanilla bed spawnpoints or anchor blocks could override spectator positioning, ensuring you always end up at your actual death location.
* 🔒 **One-Time Respawn Guarantee:** Death locations are used strictly once; future respawns or game resets will never unexpectedly teleport you back to a previous death spot.
* 🌐 **Cross-World Dimension Stability:** Ensures players dying in the Nether or End cleanly respawn in the correct dimension without camera or world loading errors.
