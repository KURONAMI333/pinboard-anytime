# Pinboard, Anytime

A craftable bulletin board for SMP servers. Leave notes for your friends — they'll see them next time they log in.

[![License: All Rights Reserved](https://img.shields.io/badge/License-All%20Rights%20Reserved-lightgrey.svg)](LICENSE)
[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen.svg)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.227%2B-orange.svg)](https://neoforged.net/)

---

## What it does

Two blocks, same UI, different scope:

- **Pinboard** — per-block. Each board you place is its own surface. Drop one in each base / each room. Local context, like a chest.
- **Ender Pinboard** — server-shared. Every Ender Pinboard on the server shows the same notes. Use one for global SMP announcements; place copies in every base so anyone can read/write the global board from where they are.

Right-click either block to open a two-pane editor: notes list on the left, selected note's detail on the right. Click **New** to write a note (title + body), **Delete** to remove the selected one, **Close** to walk away. Notes persist with the world (per-block via block entity, shared pool via saved data).

The boards mount flat on a wall like a vanilla sign — no collision, and they pop off if their wall is removed.

### Extras

- **Login alerts** — when you join, you're told how many new Ender Pinboard notes you haven't read yet. Opening the board clears the count.
- **Attach location** — tick "Attach my location" when writing a note and it stamps your current coordinates + dimension, shown in the note's detail. Perfect for "diamond mine here" or "new base →".
- **Comparator output** — a local Pinboard emits a redstone signal scaled to how many notes it holds; wire up a lamp that lights when the board fills.
- **Fill-aware look** — a local Pinboard's front shows empty cork / one note / a crowded board as it fills up.
- **Delete permissions** — by default anyone can delete on a local board, while the Ender Pinboard restricts deletes to a note's author or operators (configurable).

## Why use it

Voice chat and party mods are great when everyone's online at the same time. They don't help when your SMP friends are in different time zones, or you log on late and want to know what people were up to. Pinboard is the **async board** — drop a note on the wall next to the iron farm saying "needed 2 stacks, restocked Tuesday", and the next person who comes by sees it.

## Recipes

**Pinboard** — same shape as a vanilla painting, planks-and-paper instead of sticks-and-wool:

```
P P P     P = any planks
P H P     H = paper
P P P
```

**Ender Pinboard** — shapeless: 1 eye of ender + 1 pinboard. The eye carries the dimensional essence that lets every copy share the same notes.

## Configuration

This is a **server config**: it lives at `<world>/serverconfig/pinboard_anytime-server.toml` (and is synced to clients on join), not in the global `config/` folder.

| Option | Default | What it does |
|---|---|---|
| `maxNotesPerBoard` | 16 | Cap on notes a single local pinboard can hold |
| `maxNotesEnderBoard` | 64 | Cap on notes in the server-wide ender pool |
| `maxNotesPerPlayerEnder` | 8 | Max ender notes one player may hold at once (0 = unlimited) |
| `maxTitleLength` | 64 | Max characters in a note's title |
| `maxBodyLength` | 512 | Max characters in a note's body |
| `restrictDeleteLocal` | false | If true, only the author or an operator may delete on a local board |
| `restrictDeleteEnder` | true | If true, only the author or an operator may delete on the ender board |
| `loginNotify` | true | Tell players about new ender notes on login |

## Requirements

- Minecraft **1.21.1**
- NeoForge **21.1.227+**

## Roadmap

- **v1.1.0**: Fabric + Forge ports
- **v1.2.0**: 1.20.1 port
- **v1.3.0**: 26.1.2 port
- **Later**: `/pinboard search <keyword>` cross-board search, away-digest integration, addressed notes, seals (permanent vs auto-expire)

## License

[All Rights Reserved](LICENSE).

## Credits

- Author: KURONAMI

## Downloads and support

Downloads: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/pinboard-anytime).

For bugs and questions, comment on the [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/pinboard-anytime) or DM [@kuronami333 on X](https://x.com/kuronami333).

[Source](https://github.com/KURONAMI333/pinboard-anytime) · [License](LICENSE)
