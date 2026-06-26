# Vertical Bottom Left HUD — Fabric 26.1.2

Client-side Fabric mod for Minecraft Java 26.1.2.

## What it does

- Replaces the vanilla in-game hotbar/decorations render extraction pass.
- Draws a vertical 9-slot hotbar at the bottom-left.
- Draws item icons and stack counts inside the vertical slots.
- Draws a vertical XP meter next to the hotbar.
- Omits the vanilla HP, hunger, armor, vehicle health, air, and vanilla XP bar render calls.
- Does not modify inventory/menu screens.

## Requirements

Minecraft 26.1.2 uses Java classfile major version 69, so compile/run with **JDK 25**.

You need:

- JDK 25
- Gradle 8.10+ or 9.x
- Fabric Loader for Minecraft 26.1.2

## Build

From this folder:

```bash
gradle build
```

The built jar will be in:

```text
build/libs/
```

Copy the non-`sources` jar into your `.minecraft/mods` folder.

## Config

The mod writes this file on first launch:

```text
.minecraft/config/vertical_bottom_left_hud.json
```

Useful values:

- `hotbarX`: horizontal offset from the left edge.
- `bottomMargin`: distance from the bottom edge.
- `xpGap`: gap between hotbar and XP meter.
- `slotSize`, `slotStep`: slot box sizing/spacing.

## Notes

This is intentionally not a shader/resource-pack solution. It replaces the HUD extraction step before Minecraft batches GUI render state, so item icons, stack counts, XP, and menus are not forced through fragile shader heuristics.
