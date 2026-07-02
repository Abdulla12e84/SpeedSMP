![banner](https://cdn.modrinth.com/data/cached_images/90c0c7ef2100e33b301fbdd202e54534493bec24.png)
<p align="center">
  <!-- GitHub -->
  <a href="https://github.com/Abdulla12e84/SpeedSMP">
    <img src="https://img.shields.io/badge/GitHub-Source_Code-black?style=for-the-badge&logo=github&logoColor=white" alt="GitHub">
  </a>

  <!-- Modrinth -->
  <a href="https://modrinth.com/plugin/speedsmp">
    <img src="https://img.shields.io/badge/Modrinth-Download-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white" alt="Modrinth">
  </a>

  <!-- Resource Pack -->
  <a href="https://modrinth.com/resourcepack/speedsmp-pack">
    <img src="https://img.shields.io/badge/Resource_Pack-Required-red?style=for-the-badge&logo=minecraft&logoColor=white&logo=modrinth" alt="Resource Pack Required">
  </a>

  <!-- Version -->
  <img src="https://img.shields.io/badge/Minecraft-1.21.11+-blue?style=for-the-badge&logo=minecraft&logoColor=white" alt="Version 1.21.11">
</p>

# SpeedSMP Project

The official repository for SpeedSMP, featuring our custom plugin and required resource pack.

## Requirements

To experience the server as intended, you must have the **[SpeedSMP Resource Pack](https://modrinth.com/resourcepack/speedsmp-pack)** installed. 
*Note: This pack is required to view custom item textures and server-specific UI elements.*

---

## Plugin Features
- **Leveling System:** Everyone starts at Level 1. Gain levels by killing players; lose one level upon death.
- **Speed Progression:** Your movement speed scales automatically with every level gained.
- **Abilities:** Unlock three unique combat abilities once you reach Level 5.
- **Speed Jar Crafting:** Craft powerful items using:
    - 4x Diamond Blocks (Corners)
    - 4x Gold Blocks (Sides)
    - 1x Netherite Ingot (Center)
- **Reroll Style Crafting:** Craft powerful items using:
    - 4x Diamond Blocks (Corners)
    - 4x Gold Blocks (Sides)
    - 1x Netherite Ingot (Center)
## How to use the Ultimate Ability

You can activate your ultimate ability by using this command:
`/speedsmp activateultimate` or by `shift + f`

---

### Keybind Setup

To trigger this ability quickly during combat, you can bind the command to a key using mods like CommandKeys.

**Recommended Mods:**
* **[CommandKeys](https://modrinth.com/mod/commandkeys)**
* Any other mod that supports command keybindings.

**Quick Setup Guide:**
1. Install your preferred keybind mod.
2. Go to the mod's configuration menu.
3. Create a new keybind.
4. Set the command to: `/speedsmp activateultimate`


## Styles

![Ember](https://cdn.modrinth.com/data/cached_images/0b64438550284f510d124ac62a465dbca5c4bd41.png)

![Phantom](https://cdn.modrinth.com/data/cached_images/bd15abf66ed1e5873bd1a8e394b86ddb58342dff.png)

![Storm](https://cdn.modrinth.com/data/cached_images/3a05d53208f052b196a8a1f3ecfa67127cf5d650.png)

## Commands & Permissions

Below is the list of available commands for **SpeedSMP**.

| Command | Description | Permission |
| :--- | :--- | :--- |
| `/speedsmp view [player]` | View your or another player's speed | `speedSMP.view` |
| `/speedsmp withdraw <amount>` | Withdraw speed levels into a Speed Jar | `None` |
| `/speedsmp recipe <type>` | View custom item recipes (GUI) | `None` |
| `/speedsmp info` | Open the menu (GUI) | `None` |
| `/speedsmp activateultimate` | Activate your ultimate combat ability | `None` |
| `/speedsmp setspeed <player> <amount>` | Set a specific speed level for a player | `speedSMP.set` |
| `/speedsmp setstyle <player> <style>` | Change a player's style | `speedSMP.set` |
| `/speedsmp give <player> <item>` | Give custom items (speed_jar, style_reroll) | `speedSMP.give` |
| `/speedsmp reload` | Reload configuration, messages, and sounds | `speedSMP.reload` |
| `/speedsmp debug <option>` | Debug plugin systems | `speedSMP.debug` |

---
> **Note:** Permissions can be managed through any standard permissions plugin (like LuckPerms).

## Highly Customizable
We designed this plugin to be fully configurable. You can modify game logic, messages, and sounds through our YAML files:

<details>
<summary>View Config.yml</summary>



</details>

<details>
<summary>View Messages.yml</summary>



</details>

<details>
<summary>View Sounds.yml</summary>



</details>

<details>
<summary>View Actionbar.yml</summary>



</details>







