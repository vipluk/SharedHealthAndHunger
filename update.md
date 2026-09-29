# SharedHealthAndHunger v1.5 — Update Notes

Version 1.5 introduces seamless death-location spectator respawns, native Paper/Spigot `PlayerRespawnEvent` intercepting, void safety boundaries, and cross-world dimension consistency.

---

## 👁️ Death-Point Spectator Respawn Architecture

In previous versions, when `respawn-spectator: true` was enabled:
* Alive teammates were transitioned to `GameMode.SPECTATOR` in place immediately upon team death.
* The player who suffered fatal damage had to go through the vanilla death screen and click "Respawn".
* Upon respawn, Minecraft sent the player to their default bed, respawn anchor, or world spawn point, and only set them to `SPECTATOR` 1 tick later.
* Players were forced to fly back hundreds or thousands of blocks to rejoin their teammates.

### How v1.5 Solves This:
1. **Death Position Snapshot:** During `PlayerDeathEvent` in [`SharedGameListener.java`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/java/org/example/sharedhealthandhunger/SharedGameListener.java), the dying player's exact coordinates and orientation are cloned and stored in memory:
   ```java
   pendingSpectatorDeathLocations.put(dyingPlayer.getUniqueId(), dyingPlayer.getLocation().clone());
   ```
2. **Native Respawn Interception:** In `PlayerRespawnEvent`, the position is retrieved and atomically removed:
   ```java
   Location deathLoc = pendingSpectatorDeathLocations.remove(player.getUniqueId());
   if (deathLoc != null && plugin.getConfigManager().isRespawnSpectator()) {
       ...
       event.setRespawnLocation(deathLoc);
   }
   ```
   Setting the location via `event.setRespawnLocation` forces the server's respawn packet to spawn the player directly at the death coordinates, avoiding extra teleport screens or packet hitching.
3. **1-Tick Spectator Sync & Fallback Teleport:** In the 1-tick delayed task, `GameMode.SPECTATOR` is applied. In the event that vanilla bed mechanics or another plugin forcibly overrode the respawn location, a fallback verification checks world match and distance before issuing a corrective teleport:
   ```java
   if (deathLoc != null && deathLoc.getWorld() != null) {
       if (!deathLoc.getWorld().equals(player.getWorld()) || player.getLocation().distanceSquared(deathLoc) > 4.0) {
           player.teleport(deathLoc);
       }
   }
   ```

---

## 🕳️ Edge Cases & Safety Guards

### 1. Void Death Clamping (`minHeight`)
If a player dies from falling into the Void (e.g. in The End or below Y = -64 in the Overworld):
* `deathLoc.getY()` can be significantly below `world.getMinHeight()`.
* v1.5 checks `if (deathLoc.getY() < minHeight)` and clamps the Y-coordinate to `minHeight + 2`.
* This prevents the spectator client from falling infinitely outside the rendered world chunk boundaries.

### 2. Atomic Consumption & Single-Use State
* Using `pendingSpectatorDeathLocations.remove(uuid)` ensures the death position is consumed exactly once.
* Subsequent respawns, administrative resets (`/sh respawn`), or world transfers will not reuse stale death coordinates.

### 3. Cross-World Distance Dimension Safety
* Vanilla Bukkit throws an `IllegalArgumentException: Cannot measure distance between different worlds` if `distanceSquared` is called between two different worlds.
* v1.5 verifies `!deathLoc.getWorld().equals(player.getWorld())` before comparing coordinates, preventing server console exceptions when dimension hopping.

### 4. WorldReset & Ignored Worlds Compatibility
* If a player respawns into an ignored world (e.g. `limbo`), the pending death location is safely evicted and normal lobby spawning takes precedence.

---

## ⚡ Technical Summary

* **Modified Files:** [`SharedGameListener.java`](file:///c:/Users/vipluk/.gemini/antigravity-ide/scratch/SharedHealthAndHunger/src/main/java/org/example/sharedhealthandhunger/SharedGameListener.java)
* **API Events Leveraged:**
  * `PlayerDeathEvent` (`EventPriority.HIGHEST`) — Caches exact death location snapshot.
  * `PlayerRespawnEvent` (`EventPriority.HIGHEST`) — Intercepts respawn destination via `setRespawnLocation`.
  * `BukkitScheduler#runTaskLater` (1L) — Applies `GameMode.SPECTATOR` and validates final client positioning.
* **Compatibility:** Fully compliant with Paper 1.21 – 26.2, Geyser/Floodgate crossplay, and WorldReset.
