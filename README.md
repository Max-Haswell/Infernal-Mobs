# Infernal Mobs

#### This mod randomly imbues spawning Living Things in the World with Diablo-style random Enchantments, making them much harder and much more rewarding to kill. They drop bonus XP and enchanted loot scaled by how many modifiers the mob carried.

Originally by AtomicStryker; this is the GTNewHorizons port for Minecraft 1.7.10.

## Installation

- Requires Minecraft 1.7.10 with Forge 10.13.4.1614 (as shipped in GTNewHorizons packs).
- Drop the built jar into your `mods/` folder. No other mods are required.
- [Dashboard](https://github.com/GTNewHorizons/Dashboard) is an optional soft dependency: with it installed, the elite mob health bar can be moved/resized/hidden in Dashboard's HUD editor.
- With [Waila](https://github.com/GTNewHorizons/Waila) installed, the health bar automatically stacks below the Waila tooltip when the two would overlap.

## Tiers

| Tier | Chance | Modifiers (default) | Loot tier |
|---|---|---|---|
| Elite (Rare) | 1 in `eliteRarity` (15) mobs | `minEliteModifiers`–`maxEliteModifiers` (2–5) | Elite table |
| Ultra | 1 in `ultraRarity` (7) Elites | `minUltraModifiers`–`maxUltraModifiers` (5–10) | Ultra table |
| Infernal | 1 in `infernoRarity` (7) Ultras | `minInfernoModifiers`–`maxInfernoModifiers` (8–15) | Infernal table |

A modified mob's health is its class base health multiplied by its number of modifiers and by `mobHealthFactor` (default 1.0). On death it drops a fixed 25 XP plus one enchanted item per five modifiers, drawn from its tier's drop table (`droppedItemIDsElite` / `droppedItemIDsUltra` / `droppedItemIDsInfernal`).

## Configuration

Settings live in the Forge config file `config/InfernalMobs.cfg`:

- **General:** rarities above, modifier count ranges, `mobHealthFactor`, `dimensionIDBlackList`, `disableGUIoverlay`, `useSimpleEntityClassnames`, the three drop tables, and anti-mob-farming (`AntiMobfarmingEnabled`, `AntiMobFarmCheckInterval`, `mobFarmDamageThreshold` — posts a `MobFarmDetectedEvent` other mods can listen to).
- **Per modifier:** every modifier has an `<Modifier> enabled` toggle under `General`, plus its own category with tunables such as `coolDownMillis`.
- **Per entity class:** `permittedentities`, `entitiesalwaysinfernal` and `entitybasehealth` entries are generated with defaults the first time a mob class is seen.

Invalid values are logged and clamped at startup: rarities are at least 1, modifier counts are never negative, and `mobHealthFactor` must be a positive finite number.

## Commands (permission level 2)

- `/feclass <substring>` — lists registered entity classes whose registry name contains the substring (for writing per-entity config entries).
- `/spawninfernal <x> <y> <z> <entity class> <modifiers|~>` — spawns an entity at the given position (`~` = each coordinate of the sender) with the named modifiers (space-separated modifier names) or random ones for `~`.

## Modifiers

List of modifiers that the mobs can have:

- 1UP - Mob heals fully, once, upon getting low
- Alchemist - throws Potions at you
- Berserk - Mob deals double damage, but hurts itself on attacking
- Blastoff - Tosses Players into the air
- Bulwark - Mob has 50% damage resistance
- Choke - Drowns you on land; hit the mob to breathe for a moment
- Cloaking - Invisibility Potion effect on Mob
- Darkness - Blindness Potion effect on Player
- Ender - can teleport dodge attacks, reflecting damage on the Player
- Exhaust - Exhaust Potion effect on Player
- Fiery - sets Player on Fire
- Ghastly - shoots Fireballs
- Gravity - knocks back or pulls Players
- Lifesteal - heals from attacking
- Ninja - can teleport dodge attacks, reflecting damage on the Player
- Poisonous - poisons Player
- Quicksand - Slow Potion effect on Player
- Regen - heals Health back
- Rust - causes high amounts of wear on weapons and armour when fought
- Sapper - Hunger Potion effect on Player
- Sprint - high movement speed bursts
- Sticky - can snatch Items the Player attacks them with
- Storm - calls down Lightning
- Vengeance - reflects a portion of all damage done
- Weakness - Weakness Potion effect on Player
- Webber - spawns Webs at the Players legs
- Wither - Wither effect

Some combinations are never rolled together; for example Webber is incompatible with Gravity and Blastoff.

## Localization

Translations ship for English, German, Italian, Chinese and Russian (`ru_RU`).

## Credits & License

Original mod by AtomicStryker; GTNewHorizons port and maintenance by the GTNH contributors.

Distribution is governed by the upstream author's terms in [`license atomicstryker.txt`](license%20atomicstryker.txt): modpacks may include the mod, standalone redistribution is restricted — please check that file before redistributing.

## Release process

Releases are published automatically by GitHub Actions when a tag is pushed (`release-tags.yml`):

1. Add release notes to `.changelogs/<tag>.md` (e.g. `.changelogs/v2.md`) in the established format: a «Внесённые изменения» table (numbered rows, each linking its commit), then an «Установка» section naming the exact jar. The release workflow uses this file as the release body instead of auto-generated notes; for non-first releases also end with a `Полный список коммитов: [vPrev...vNew](...)` footer linking the compare view.
2. Commit, push to the repository, then tag (`git tag -a vN`) and push the tag.
3. The workflow builds the mod and publishes the GitHub release with artifacts named `Infernal.Mobs-vN.jar` (plus `-dev` and `-sources`). Afterwards set the release title to `Infernal Mobs - vN` if needed.
