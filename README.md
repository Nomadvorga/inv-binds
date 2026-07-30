# InvBinds

Client-side Fabric mod for Minecraft 1.21.4, 1.21.8, and 1.21.11.

InvBinds lets a player assign inventory slot numbers to ten configurable key
bindings. Pressing a binding temporarily moves the item into the active hand,
uses it, and puts the remaining stack back into the same inventory slot.

An optional overlay can show the numeric id in the center of every player
inventory slot. It follows Minecraft's scaled GUI coordinates and remains
centered at GUI scales 1–4.

## Slot numbers

- `9–35`: main inventory
- `36–44`: hotbar
- `45`: offhand
- `-1`: disabled

Slots `0–8` belong to the crafting and armor areas and are intentionally not
supported because moving or using them as ordinary items would be ambiguous.

## Controls

1. Press `O` in game to open the InvBinds slot settings, or open its
   configuration page through Mod Menu when that optional mod is installed.
2. Set a slot number for one of the five bindings.
3. Optionally enable **Show inventory slot numbers** on the same screen.
4. Open **Options → Controls → Key Binds → InvBinds** and assign its key.

The first of ten bindings defaults to inventory slot `22`; all action keys are
unassigned by default.

## Build

```powershell
.\gradlew.bat buildAll
```

Artifacts:

- `mc1.21.4/build/libs/invbinds-1.21.4-1.1.7+1.21.4.jar`
- `mc1.21.8/build/libs/invbinds-1.21.8-1.1.7+1.21.8.jar`
- `mc1.21.11/build/libs/invbinds-1.21.11-1.1.7+1.21.11.jar`
