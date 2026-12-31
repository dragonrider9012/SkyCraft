# Rimehold

An original open-world fantasy RPG mod for Minecraft Java 1.21.1 (Fabric). You start on a fixed, hand-designed map: a frozen inland sea ringed by mountains, where miners have broken a seal they should have left alone.

## Chapter one

- Four locations: Deepcut Mine, the village of Harrowmere, Cutpurse Hollow and the Barrow of the Quiet King
- A main quest, "What the Mountain Kept", with dialogue and a journal
- Six skills that improve as you use them, with perks at levels 15, 30 and 50
- Stamina, power attacks and sneak attacks
- Bandits, draugr, a bandit captain and a boss
- Rimesteel ore, weapons and two unique swords

## Controls

| Key | Action |
|---|---|
| R | Power attack (30 stamina) |
| G | Stillness, once you earn it |
| K | Skills and perks |
| J | Journal |

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.1.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.1 in your `mods` folder.
3. Open the latest green run under this repo's **Actions** tab, download `rimehold-mod`, unzip it, and put `rimehold-0.1.0.jar` in `mods` (not the `-sources` jar, if there is one).
4. Create a new world. You are moved to Rimehold about a second after you join.

## Development

`./gradlew build` compiles the mod. `python3 tools/make_assets.py` redraws the textures and rewrites the JSON assets (needs Pillow).
