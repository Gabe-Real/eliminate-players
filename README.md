<div align="center">
  <h1>Eliminate Players</h1>

<a href="https://modrinth.com/mod/fabric-api"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/requires/fabric-api_vector.svg"></a>
<a href="https://discord.gabereal.co.uk"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/social/discord-plural_vector.svg"></a>
<a href="https://ko-fi.com/Gabe_Real"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/donate/kofi-plural-alt_vector.svg"></a>

  <h3>A ghostly Fabric mod that lets you "eliminate" players - hiding their chat, name, and presence, while replacing them with eerie visuals.</h3>

  <h3>⚠️ Please note: This mod was originally designed to be used on one server, with one player. Some features may not work as intended or may not be easy to change. ⚠️</h3>
</div>

## Features

Eliminated players:
- Have a **ghost skin** instead of their normal skin (no cape either)
- **Vanish when you look at them** - they only show up right at the edge of your screen, and never cast a shadow
- Are **hidden from the tab list** and command suggestions (`/msg`, `/tp` and so on)
- **Can't send chat messages**
- Don't get **advancement**, **join** or **leave** messages in chat

## Requirements

- Minecraft **1.21.1**
- Java **21**
- Fabric Loader **>=0.16.14**
  - [https://fabricmc.net/use/installer/](https://fabricmc.net/use/installer/)
- Fabric API
  - [https://modrinth.com/mod/fabric-api](https://modrinth.com/mod/fabric-api)

The mod needs to be installed on **both the server and every client**.

> Looking for the 1.20.1 version? It's still available in the older releases.

## Config

The `bannedUuids` list is **synced** - if your client's list doesn't match the server's, you'll be kicked when you join, and the kick screen will show you the list the server expects.

The config file is called `eliminateplayers.json` and lives in your config folder:

**Client (Minecraft Launcher)**
- Press `Win + R`, type `%appdata%\.minecraft\config` and hit enter.
- Open `eliminateplayers.json`.

**Server**
- Go to your server files and open the `config` folder.
- Open `eliminateplayers.json`.

If you're using the **Modrinth** launcher, click [here](https://github.com/Gabe-Real/eliminate-players/blob/master/Modrinth.mdx).

If you're using the **Prism** launcher, click [here](https://github.com/Gabe-Real/eliminate-players/blob/master/Prism.mdx).

**Restart your game (or server) after changing the config** - it's only read when the game starts.

### Options

```JSON
{
  "bannedUuids": [
    "d0815131-c51a-4831-b973-f69da01e6326"
  ],
  "hiddenLeaveNames": [
    "Mouthpiece"
  ]
}
```

| Option | What it does | Synced? |
|---|---|---|
| `bannedUuids` | The players who are eliminated. Must match on the server and every client. | ✅ Yes |
| `hiddenLeaveNames` | Players whose "X left the game" message is hidden. Eliminated players are hidden automatically once they've joined, so this is just a backup (for example if they changed their name). Server only. | ❌ No |

To find someone's UUID there are lots of websites, but I personally prefer [mcuuid.net](https://mcuuid.net).

### Adding more players

Put a comma after each entry except the last one:

```JSON
{
  "bannedUuids": [
    "d0815131-c51a-4831-b973-f69da01e6326",
    "069a79f4-44e9-4726-a5be-fca90e38aaf5"
  ],
  "hiddenLeaveNames": [
    "Mouthpiece",
    "Notch"
  ]
}
```

If your game crashes or the config resets after editing, you've probably got a missing or extra comma. Paste the file into [jsonlint.com](https://jsonlint.com) to check it.

## FAQ

**Q: Can I become the ghost and freak out my friends with my amazing, ominous powers?**

**A: Yes of course you can.** Just note that we do not pay your hospital bills :P

**Q: Does this work on Quilt?**

**A: Probably**, since Quilt can run most Fabric mods, but I don't test it there. If it breaks on Quilt, use Fabric.

**Q: Can I port this mod to [Loader]? Can I update this mod to [Newer version]?**

**A: Yes, feel free** - the GitHub repository is linked in this project. You can also contribute to the project if you'd like, it would be much appreciated.

**Q: Can you backport this mod to 1.x? When will you update to [Older version]?**

**A: No.** I mod Minecraft as a hobby with very limited time. Therefore, I will not backport this mod to older versions of Minecraft, and I will update it to future versions when I feel like it. If you want it updated to newer versions, feel free to contribute to the mod and make a pull request, it's appreciated! Otherwise, don't come begging.

**Q: Can I include this mod in a modpack?**

**A: Yes you can.** Please however provide credit and a link to the Modrinth project page.

**Got more questions?**

Send me an email, Gabe_Reals@hotmail.com, or ask in the [Discord](https://discord.gabereal.co.uk).

## Gallery

*More to come later*

<h6>Copyright (C) Gabe_Real 2025-2026</h6>
