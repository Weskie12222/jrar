# Tractor & Submarine (Fabric, Minecraft 26.2)

## Build the .jar

**On your computer**
1. Install JDK 25 (for example from https://adoptium.net).
2. Unzip this folder and open a terminal inside it.
3. Windows: `gradlew.bat build`   Mac/Linux: `./gradlew build`
   (needs internet; the first run takes several minutes)
4. Your mod is `build/libs/tractorsub-1.0.0.jar` (not the "-sources" one).

**Without installing Java (GitHub)**
1. Create a new GitHub repository and upload everything in this folder,
   including the hidden `.github` folder.
2. Open the **Actions** tab, wait for "build" to finish.
3. Download **Artifacts** from that run; the .jar is inside.

## Install
Install Fabric Loader for 26.2, then put `tractorsub-1.0.0.jar` and **Fabric API**
for 26.2 into your `mods` folder.

## Play
Find both items in the Creative "Tools & Utilities" tab, or use
`/give @s tractorsub:tractor` and `/give @s tractorsub:submarine`.

| Action | Control |
|---|---|
| Place | Right-click ground (submarine also on water) with the item |
| Get in / out | Right-click / Shift |
| Drive and steer | W, S and A, D |
| Submarine dive / rise | Hold W and look down / up |
| Keep depth | Hold W and look straight ahead |
| Stop under water | Release W |
| Pick up | Shift + right-click the empty vehicle |

The tractor throws you off in deep water. The submarine gives water breathing and
night vision while you are in it, and floats up when empty.

## Survival recipes
    Tractor                      Submarine
    .  .  Iron                   Iron Glass   Iron
    Iron Furnace Iron            Iron Tractor Iron
    Coal block . Coal block      Iron Iron    Iron

## Tuning
- Land speed: `createTractorAttributes` / `createSubmarineAttributes`
- Dive speed: `WATER_SPEED` in `SubmarineEntity`
- Turning: `TURN_SPEED` in `VehicleMob`
