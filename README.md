# Piglin Accord

Smarter piglins: they remember how you treat them, barter with gold nuggets and blocks, craft
and share golden gear, eat, breed and grow up. Hoglins and zoglins get new behaviors too.

## Origin

Piglin Accord is a port of **Sapience** by the_infamous_1 (Minecraft 1.20.1) to newer Minecraft
versions. Licensed under the MIT License (see `LICENSE` and `NOTICE`).
Piglin Accord is unofficial and is not affiliated with or endorsed by the original author.

## Features

- **Reputation:** each piglin has its own opinion of you, shares it by gossip and slowly forgets.
  Barter, gifts and killing Withers or Wither Skeletons raise it; theft and violence lower it.
- **Bartering:** gold nuggets and blocks of gold work too, each with its own rewards.
- **Gold crafting:** piglins keep the gold you barter with, craft golden swords and armor, and equip
  other piglins once they are fully equipped.
- **Food and families:** porkchops heal piglins; well-fed adults breed, and babies grow up.
- **Hoglins:** they eat crimson fungi from the ground, and piglins feed them after a hunt.
- **Reactions:** particles, sounds, head shaking and a visible eating animation.

| Reputation (default) | Effect |
|---|---|
| 100 or more | You can mine gold and open containers near them |
| 50 or more | You do not need to wear gold |
| -50 or less | They take your gold and give nothing back |
| -100 or less | Wearing gold no longer calms them |

To check your reputation, sneak and use an empty hand on a piglin or a villager.

## Configuration

Reputation values and requirements, breeding, crafting and dancing are set in
`config/piglin_accord-common.toml`.

Data packs can change these tags and loot tables (namespace `piglin_accord`):

| Type | Names |
|---|---|
| Item tags | `piglins_barter`, `piglins_barter_cheap`, `piglins_barter_expensive`, `hoglin_food_items` |
| Entity type tags | `piglins_hate`, `piglins_avoid`, `piglins_hunt`, `zoglins_ignore` |
| Loot tables | `gameplay/piglin_bartering_cheap`, `gameplay/piglin_bartering_expensive` |

`zoglins_ignore` can only add creatures: zoglins always ignore other zoglins and creepers.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.259 or newer (21.1.x)
- No other mods required
- Install it on both the client and the server

## Status

Beta (`0.0.0-beta.1`). All planned features are implemented and pass automated tests on a
server; testing in the game client is still pending.

## Links

- Original mod: https://www.curseforge.com/minecraft/mc-mods/sapience
- Original source: https://github.com/Thelnfamous1/Sapience
