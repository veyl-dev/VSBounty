# VSBounty

A lightweight, configurable player bounty plugin for Paper.

**Author:** Veyl Studio  
**Version:** 1.0.0  
**Minecraft:** Paper 1.21.11+  
**Java:** 21  
**Required plugin:** Vault + a Vault-compatible economy provider

## Features
- Place and stack money bounties on other players.
- Claim the full active bounty by killing its target.
- Persistent bounty storage in `bounties.yml`.
- Configurable minimum amount, currency symbol, GUI title, layout, materials, lore, and messages.
- Paginated, read-only bounty GUI with player heads.
- Permission-controlled reload command.
- Uses standard Bukkit/Paper inventories and player profiles, so the GUI is usable by Java and Bedrock players connected through Geyser.

## Commands
| Command | Description |
|---|---|
| `/bounty` | Open the bounty list |
| `/bounty add <player> <amount>` | Place or increase a player's bounty |
| `/bounty reload` | Reload configuration |

## Permissions
- `vsbounty.use` — use bounty commands (default: true)
- `vsbounty.reload` — reload configuration (default: op)

## Installation
1. Install Vault and a Vault-compatible economy plugin.
2. Place `VSBounty-1.0.0.jar` in the server's `plugins` folder.
3. Restart the server.
4. Edit `plugins/VSBounty/config.yml` as needed.

## Build
Run `mvn clean package` with Java 21. The output is `target/VSBounty-1.0.0.jar`.

## Notes
- Bounties are stored by UUID, so name changes do not break them.
- Bounties are only removed after the reward deposit succeeds.
- This project is compiled against Paper API and uses Vault as a provided dependency; neither is bundled into the plugin.
- Compilation does not replace live in-game testing on your server.
