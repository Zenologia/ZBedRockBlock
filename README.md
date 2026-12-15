# 🌐 ZBedRockBlock

Blocks **Bedrock** players (identified by a **name prefix**) from joining a **Paper or Spigot** backend behind Velocity.  
ZBedRockBlock checks the name the backend receives from the proxy. It doesn't need Floodgate.

## What it does (and doesn’t) do

- ✅ **Blocks** players whose Java username **starts with** the configured prefix (case-insensitive).
- ✅ **Kick reason** supports **MiniMessage** (e.g., `<red>…</red>`) **and** legacy `&` color codes.
- ✅ **Bypass** permission for exceptions (trusted players, staff alts, etc).
- ✅ **Admin commands** for reload and test.
- ❌ Doesn’t talk to Floodgate/Geyser APIs or Mojang auth; it’s lightweight and proxy-agnostic.
- ❌ Doesn’t manage your queue; if you use a queue plugin (e.g., ajQueue), configure it to **remove** players on this kick reason.

---

## Requirements

| Paper or Spigot | Java |
|---|---|
| 1.21.x | 21 |
| 26.1.1, 26.1.2, 26.2, 26.3 | 25 |

---

Paper sends the formatted kick message directly. On Spigot, kicks and player previews use Minecraft color and style codes. Interactive MiniMessage tags such as hover and click events won’t carry over.

## Optional dependencies
- LuckPerms (or any permissions plugin)

---

## Installation

1. Place the JAR in the backend server’s `plugins/` folder. If you build from source, run `mvn package` and use the JAR without `original-` in its name. The `original-` JAR lacks the message libraries Spigot needs.
2. Start the server once to generate `plugins/ZBedRockBlock/config.yml`.
3. Edit `config.yml` (see below), then `/zbedrockblock reload`.

> **Backend requirements:**  
> - Server is **behind Velocity** and typically **offline mode**.  
> - Match Velocity’s forwarding mode to your backend. Use modern forwarding with Paper.

---

## Configuration (`config.yml`)

Keep your existing `config.yml` when updating. On startup and on `/zbedrockblock reload`, ZBedRockBlock adds missing settings and messages, including `messages.reload-failed` and `messages.test-offline`. It keeps your prefix, kick message and other settings.

To restore the default offline preview, delete just `test-offline` under `messages` and reload. Setting it to `""` keeps it blank.

```yaml
enabled: true

# Ops are *not* automatically exempt; they must have the bypass permission.
ignore-ops: true

# Single, exact prefix (case-insensitive). Example: "." or "bedrock_"
bedrock-prefix: "."

# Kick message supports MiniMessage and legacy & codes.
kick-message: "<red>Bedrock accounts aren’t allowed on this server.</red>"

# Logs match decisions to console if true.
debug: false

messages:
  reload-success: "&aZBedRockBlock config reloaded."
  reload-failed: "&cCould not load config.yml. Previous settings kept."
  no-permission: "&cYou don't have permission."
  usage-test: "&cUsage: /zbedrockblock test <name>"
  test-header: "&7Kick preview (as seen by player/proxy):"
  test-allowed: "&eTest for &f%name%&e: &aALLOWED"
  test-blocked: "&eTest for &f%name%&e: &cBLOCKED (would be kicked)"
  test-offline: "&eTest for &f%name%&e: Prefix matches. Player is offline, so exemptions are unknown."
```

### Tips
- **Choosing the prefix:**  
  Use the same prefix your Bedrock players receive on Java (e.g., `"."`, `"BD_"`, or `"bedrock_"`).
- **MiniMessage example:**  
  `kick-message: "<red><bold>No Bedrock accounts on this server.</bold></red>"`
- **Legacy example:**  
  `kick-message: "&c&lNo Bedrock accounts on this server."`
- **Mixing both:** `kick-message: "<bold>&cNo Bedrock accounts on this server.</bold>"`

> **YAML gotcha:** Keep MiniMessage tags **inside** the quotes.  
> ✅ `"<red>text</red>"`  
> ❌ `"<red>text"</red>`

---

## Commands

| Command | Description | Permission |
|---|---|---|
| `/zbedrockblock reload` | Reloads the plugin configuration | `zbedrockblock.admin` |
| `/zbedrockblock test <name>` | Shows whether a name would be blocked; previews the kick message | `zbedrockblock.admin` |

For online players, `test` checks the same exemptions as the login listener. If an offline name matches the prefix, you'll see the kick preview with a note that the player's exemptions are unknown.

Anyone can see the command name. Only admins get subcommand suggestions or can run `reload` and `test`. Other players see `messages.no-permission`.

---

## Permissions

| Node | Who should get it | Effect |
|---|---|---|
| `zbedrockblock.admin` | Admins/staff | Access to `/zbedrockblock reload` and `/zbedrockblock test` |
| `zbedrockblock.bypass` | Specific players | Allows joining even if their name matches the Bedrock prefix |

> To **whitelist** a specific Bedrock player, grant them `zbedrockblock.bypass`.

---

## ajQueue / Queue plugin note (important)

If you use **ajQueue** (or similar), make sure it **removes** players from the queue when they’re kicked by this backend.  
A simple way is to include a keyword in your kick message (e.g., “Bedrock”) and configure ajQueue’s “kick reasons” list to **match** that word. ajQueue will then pop them out of the queue instead of looping them.

Example approach:
- Keep the default kick message (`"Bedrock …"`) or any message containing a consistent keyword.
- Add that keyword to your queue plugin’s configuration where it looks for **contains** matches in backend kick messages.

---

## Compatibility

- **Paper and Spigot:** The same JAR runs on the versions listed under [Requirements](#requirements).
- **Velocity:** Install ZBedRockBlock on the backend. The proxy doesn't need a companion plugin.

---

## Common scenarios

**Block all Bedrock users across one backend:**
```yaml
bedrock-prefix: "."
kick-message: "<red>No Bedrock accounts on this server.</red>"
```

**Allow a specific Bedrock user (staff alt):**
- Grant them `zbedrockblock.bypass` via your permissions plugin.

**Temporarily disable the plugin without removing it:**
```yaml
enabled: false
```
Then `/zbedrockblock reload`.

---

## Troubleshooting

- **YAML error on reload:**  
  The previous settings stay in effect. Check the console for the error, fix `config.yml` and run `/zbedrockblock reload` again.

- **Players looping in queue:**  
  The queue plugin isn’t configured to drop them on this kick reason. Add a **keyword** from your kick message to the queue plugin’s “kick reasons” list (or equivalent).

- **“429” Mojang warnings on startup:**  
  That’s Mojang rate-limiting for **profile lookups** (skins), usually triggered by skins/heads/cosmetics/tablist plugins—not this plugin. Consider enabling caches or disabling startup fetches in those plugins.

- **Ops getting blocked:**  
  This is by design. If you want ops exempt, either set `ignore-ops: false` (lets ops in even if they match) or grant ops `zbedrockblock.bypass`.

---

## Uninstall

1. Remove the JAR from `plugins/`.
2. (Optional) Delete `plugins/ZBedRockBlock/` if you don’t need the config anymore.
3. Restart the server.

---

## 🧑‍💻 Author

- **Zenologia**
- [GitHub Repository](https://github.com/Zenologia/ZBedRockBlock)
- [License](https://github.com/Zenologia/ZBedRockBlock/blob/main/LICENSE)
