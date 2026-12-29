# Blood Client 0.7.0 (beta)

Client-side HUD utility mod for Minecraft 26.3 (Fabric), 40 modules in one list.

## Build
JDK 25 and Gradle 9.6.0: `gradle clean build`. The JAR is written to `build/libs/`.
GitHub Actions also builds every push and attaches the JAR to the run.

## Use
- Right Shift opens the menu, C zooms, Left Alt holds freelook (rebind under Controls).
- HUD editor: drag to move, scroll to resize, right-click to reset.
- Config: `config/bloodclient.json`

## Modules
FPS, CPS, Ping, Keystrokes, Reach Display, Coordinates, Server IP, Toggle Sprint, Toggle Sneak,
Hurt Cam, Potion Status, Arrow Count, Pot Count, Totem Count, Armor Status, Crosshair, Nametags,
Zoom, Hit Color, Hitbox, Freelook, Time Changer, Time, Golden Apples, Ender Pearls, Health, Hunger,
Held Item, Direction, Speed, Light Level, Experience, Free Slots, Player Count, Memory Usage,
Session Time, Fullbright, No View Bobbing, Static FOV, No Glint.

## Freelook
Server rules on freelook differ. It is switched off on Hypixel; check the rules elsewhere.

## Discord presence
Off until you set your own Discord Application ID in the config:
`"global": {"discord_app_id": "123456789012345678"}`, then restart the game.
