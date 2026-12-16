# CountryMod (Server-Side Fabric 26.3)

A 100% server-side Fabric mod for **Minecraft 26.3** (Java 25). Vanilla clients can join without installing anything on their client.

## Features

1. **Country Tool**
   - **Craft**: 4 Iron Ingots (top, bottom, left, right) + 1 Ender Pearl (center) in a Crafting Table.
   - **Use (Right-Click)**: Opens the **Country Tool - Builder** menu showing:
     - **Villager Spawn Thing**: Requires 2 stacks of Iron Ingots (128), 2 stacks of Oak Logs (128), and 2 stacks of Cobblestone (128).
     - **Watchtower**: Requires 3 stacks of Cobblestone (192).

2. **Villager Spawn Thing**
   - **Use (Right-Click)**: Opens the **Select Village Type** menu with all 5 available village types (`Plains`, `Desert`, `Taiga`, `Savanna`, `Snowy`) and runs `/place structure minecraft:village_<type>` at your location.

3. **Watchtower**
   - **Use (Right-Click)**: Builds a 7x7, 13-block-tall Cobblestone Watchtower with oak floors, interior ladder, battlements, and torches.

4. **Custom Speed Horses**
   - **Craft**: `Leather` + `Saddle` + `Potion of Swiftness` (Speed Potion) in a Crafting Table.
   - **Optional Jump Boost**: Add a `Potion of Leaping` (Jump Boost Potion) to the crafting grid as well. Without it, the horse spawns with low jump strength (`0.35`); with it, high jump strength (`0.95`).
   - **Use (Right-Click)**: Opens the **Choose Horse Speed** menu (`0.20` to `0.45`) and spawns a tamed, saddled horse with your chosen speed.

5. **Player Trading (with 0–100 Item Values)**
   - **On Join**: Sends a clickable **`[Trading]`** button in chat (or run `/trade`).
   - **Trade Requests**: Select an online player to send a request with clickable `[Accept]` / `[Decline]` buttons.
   - **Live Trade Window**: Both players place items into their side; every item displays its **Trade Value (0–100)** in its lore and in the center comparison panel. Both players click Ready to swap items safely.

## Building

Requires **Java 25** and **Gradle** (or IntelliJ IDEA):

```bash
./gradlew build
```

The compiled mod JAR will be in `build/libs/countrymod-1.0.0.jar`. Drop it into your Fabric 26.3 server's `mods/` folder alongside `fabric-api`.
