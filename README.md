# Sneak to Grow

Hold sneak near crops and they grow faster. For Minecraft 1.21.11 (Fabric).

## Requirements
- Fabric Loader 0.19.3 or newer, Java 21
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [YetAnotherConfigLib (YACL)](https://modrinth.com/mod/yacl) 3.8.1 or newer
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu), for the in-game settings screen

## How it works
While you sneak, nearby crops get extra random ticks. Vanilla growth rules (light, farmland, space) still apply,
so a crop that cannot grow normally will not grow here either.

Affected: wheat, carrots, potatoes, beetroot, melon and pumpkin stems, torchflower, pitcher plants,
nether wart, cocoa and sweet berries. Data packs can change the list with the block tag `sneaktogrow:growable`.

## Settings
Open through Mod Menu, or edit `config/sneaktogrow.json` (restart after editing by hand).

| Setting | Default | Range |
|---|---|---|
| `enabled` | true | true/false |
| `radius` (sideways; height is always 1 block up and down) | 4 | 1-8 |
| `intervalTicks` (20 ticks = 1 second) | 10 | 1-100 |
| `chancePercent` (per crop, each interval) | 50 | 1-100 |
| `particles` | true | true/false |

## Singleplayer and servers
Growth happens on the server. In singleplayer or a world you host, only the host needs the mod.
On a dedicated server, install it with Fabric API and YACL on the server; players do not need it.
The server's config file is the one that counts.

## Building
`./gradlew build` runs the server game tests and puts the jar in `build/libs/`.

## AI disclosure
The code, tests and documentation of this mod were written by an AI assistant (Claude, by Anthropic).

## License
MIT, Copyright (c) 2026 `__roseee`. See [LICENSE](LICENSE).
