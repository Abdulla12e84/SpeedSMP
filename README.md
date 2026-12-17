![banner](https://cdn.modrinth.com/data/cached_images/90c0c7ef2100e33b301fbdd202e54534493bec24.png)

<p align="center">
  <!-- GitHub -->
  <a href="https://github.com/Abdulla12e84/SpeedSMP">
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/master/assets/github-source.svg" alt="GitHub Source Code" height="52">
  </a>
  <!-- Modrinth -->
  <a href="https://modrinth.com/plugin/speedsmp">
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/master/assets/modrinth.svg" alt="Available on Modrinth" height="52">
  </a>

  <!-- Version -->
  <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/refs/heads/master/assets/minecraft-version.svg" alt="Minecraft 26.1+" height="52">
</p>

<div align="center">


**This plugin gives your players skills and passives based on their granted Style, making them faster with each level up.**

</div>


## Requirements

<p align="center">
  <!-- Resource Pack -->
  <a href="https://modrinth.com/resourcepack/speedsmp-pack">
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/master/assets/resource-pack.svg" alt="Resource Pack Required" height="54">
  </a>
  <!-- Packet Events -->
  <a href="https://modrinth.com/plugin/packetevents">
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/master/assets/packetevents.svg" alt="PacketEvents Required" height="54">
  </a>
  <!-- Version -->
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/refs/heads/master/assets/recommended-version.svg" alt="Recommended Version 26.2+" height="54">
  </a>
</p>

> **[SpeedSMP Resource Pack](https://modrinth.com/resourcepack/speedsmp-pack)** — To experience the server as intended, you must have the pack installed.
> *Note: Required to view custom item textures and server-specific UI elements.*

> **[PacketEvents Plugin](https://modrinth.com/plugin/packetevents)** — Required to make some abilities run in this plugin.

> **Version `26.2+`** — While this plugin can run on `26.1`, it is recommended to run it on `26.2+` for some styles to function properly (as well as users' clients).

## Where i can use it?

<img src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fsupported%2Fpaper_vector.svg&amp;n=-1" alt="paper">

<img src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fsupported%2Fpurpur_vector.svg&amp;n=-1" alt="purpur">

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
`/speedsmp activateultimate` or by `sneak + offhand`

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

**Notice:**
if you are the server owner and you have combatlogger plugins for example CombatManager please add the command `/speedsmp activateultimate` to the allowed-in-combat-commands


## Styles

![Styles](https://cdn.modrinth.com/data/cached_images/787ad7b31652095134e1505f4c51a21689cfb17c.png)

## Commands & Permissions

Below is the list of available commands for **SpeedSMP**.

| Command | Description | Permission |
| :--- | :--- | :--- |
| `/speedsmp view [player]` | View your or another player's speed | `speedsmp.view` |
| `/speedsmp withdraw <amount>` | Withdraw speed levels into a Speed Jar | `None` |
| `/speedsmp recipe <type>` | View custom item recipes (GUI) | `None` |
| `/speedsmp info` | Open the menu (GUI) | `None` |
| `/speedsmp activateultimate` | Activate your ultimate combat ability | `None` |
| `/speedsmp setspeed <player> <amount>` | Set a specific speed level for a player | `speedsmp.set` |
| `/speedsmp setstyle <player> <style>` | Change a player's style | `speedsmp.set` |
| `/speedsmp give <player> <item>` | Give custom items (speed_jar, style_reroll) | `speedsmp.give` |
| `/speedsmp reload` | Reload configuration, messages, and sounds | `speedsmp.reload` |
| `/speedsmp debug <option>` | Debug plugin systems | `speedsmp.debug` |

---
> **Note:** Permissions can be managed through any standard permissions plugin (like LuckPerms).

## Highly Customizable
We designed this plugin to be fully configurable. You can modify game logic, messages, and sounds through our YAML files:


<details>
<summary>View Config.yml</summary>


```# ─── Speed Levels ────────────────────────────────────────
# Controls the speed system boundaries and progression.
#
#   max-level:     Maximum speed level a player can reach
#   min-level:     Minimum speed level (below this, no speed jar is dropped on death)
#   default-level: Speed level assigned to new players on first join
#   speed-per-level: Walk speed multiplier added per level (0.1 = 10% per level)
#   action-bar-update: per how many ticks does the action bar update (min = 1, max = 20) --- REQUIRES RESTARTING
#
max-level: 5
min-level: 0
default-level: 1
speed-per-level: 0.075
action-bar-update: 10

# ─── Abilities ───────────────────────────────────────────
# Controls ability activation requirements and settings.
#
#   ultimate-level-requirement:  Minimum level needed to activate ultimate ability
#   passive-level-requirement:   Minimum level needed for passive ability to trigger
#                                (don't set higher than ultimate-level-requirement,
#                                 it will cause action bar glitches)
#   count-entities-hit:          If true, abilities can be triggered on non-player
#                                entities (mobs). If false, only player hits count.
#
ultimate-level-requirement: 5
passive-level-requirement: 3
count-entities-hit: true

# The section for configuring variables used in abilities
#
# cooldown: The cooldown of the ability in ticks (20 ticks = 1 second) (Cap : 100-6000)
# enable : (values can be : true - false - force)
#     true - enables the style if available
#     false - disables style
#     force - force enables the style even if it's not available

abilities:
  storm:
    cooldown: 1200
    enabled: true
    # ability range (in blocks) (Cap : 5-25)
    range: 15
    # ability damage (in percentage of max health) (Cap : 0.05-0.5)
    damage: 0.25
    # chained ability damage (in percentage of max health) (Cap : 0.05-0.5)
    chained-damage: 0.15


    # slow duration (in ticks) ( 20 ticks = 1 second ) (Cap : 20-200)
    slow-duration: 60
    # slow amplifier (in scalar) (Cap : -0.01 - -0.1)
    slow-amplifier: -0.05

  phantom:
    cooldown: 1200
    enabled: true

    # duration of phantom ability (in ticks) (Cap: 40-400 )
    duration : 200
    # duration of glow after phantom ability ends (in ticks) (Cap: 12-120)
    glow-duration: 60
    # damage nerf phantom has while being invisible (percentage) (Cap: 0.1-0.9)
    damage-nerf-during-phantom: 0.5
    # the interval between each afterimage phantom ability spawns (in ticks) (Cap : 20-100)
    ping-interval: 50
    # duration of the auto dodge state (in ticks) (Cap: 20-400)
    passive-duration: 100
    # how many hits required by the passive to proc (Cap : 2-10)
    passive-hits-needed: 3
  ember:
    cooldown: 1200
    enabled: true

    # speed increase during ability activation (in percentage) (Cap: 0-0.5)
    speed-buff: 0.1
    # duration of ability (in ticks) (20-600)
    duration: 160
    # growth rate of explosion power (exponent of charge) (Cap: 0.3-1)
    growth-rate: 0.8
    # charge limit of the passive (Cap: 2-30)
    charge-limit: 5
    # charge limit of the passive during ability (Cap: 5-60)
    ability-charge-limit: 10
    # cause fire
    cause-fire: true
    # passive rate at which the player gains charge (Cap : 1-50)
    passive-rate: 20
    # passive rate at which the player gains charge during ability (Cap : 1-50)
    ability-passive-rate: 17
    # detonate delay when a player plants a bomb into someone (in ticks) (Cap: 1-200)
    detonate-delay: 60



  chrono:
    cooldown: 1200
    enabled: true

    # Ender Pearls cooldown when the player has the passive (in ticks) ( 10 ticks = 0.5 seconds ) (Cap : 1-20)
    ender-pearl-new-cooldown: 10
    # Wind Charges cooldown when the player has the passive (in ticks) ( 5 ticks = 0.25 seconds ) (Cap : 1-10)
    wind-charge-new-cooldown: 5
    # attack speed buff when the player has the passive (in percentage) (0.1 = 10%) ( Cap : 0-1 )
    attack-speed-buff: 0.1
    # mining speed buff when the player has the passive (in percentage (0.2 = 20%) ( Cap : 0-1 )
    mining-speed-buff: 0.2


    # duration of the ability (in ticks) ( 60 ticks = 3 seconds ) ( Cap : 40-1200 )
    duration: 220
    # range of the ability (in blocks) (Cap : 5-25)
    range: 12
    # the tick slowed players are updated to (in tick per second) (Cap : 1-19)
    slowed-ticks: 10


  bulwark:
    cooldown: 1200
    enabled: true
    # reduces incoming damage when sneaking by a percentage (0.2 = 20%) (Cap : 0.05 - 0.4)
    sneaking-resistance: 0.2
    # when is the passive is used it increases slowness (in ticks) (Cap : 0-40)
    sneaking-slowness-base-time: 10
    # how much slowness time is incremented per damage taken (in ticks) (Cap: 0-40)
    sneaking-slowness-increment-time: 3
    # what is the base percentage of slowness is applied to the player (Cap : 0.1-0.49)
    sneaking-slowness-percentage: 0.2
    # what is the incremental percentage of slowness interpoled is applied to the player (it takes incremenetal slowness) (Cap : 0.1-0.49)
    sneaking-slowness-increment-percentage: 0.2


    # ability duration (in ticks) (Cap : 20-600)
    duration: 300
    # ability's knockback resistance (in percentage) (Cap : 0.1-1)
    knockback-resistance: 1
    # ability's absorption hearts gained (2 hearts per level) (integer) (Cap : 1-10)
    absorption: 5
    # ability's downforce when activated (in blocks per tick) (Cap : -3 to -0.1)
    downforce: -2


  confuser:
    enabled: true
    cooldown: 1200
    # range of the swap ability (in Blocks) (Cap : 1-100)
    range: 15
    # if the swap ability requires a line of sight between user and target
    requires-sight: true
    # the percentage of air drag reduced by passive (in percentage) (Cap: -1 - 0)
    air-drag-reduction: -0.2
    # the percentage of vertical boost done by passive (in percentage)
    vertical-knockback-boost: 0.3

  slime:
    enabled: true
    cooldown: 1200

    # how much the player scale player is increased when they get the passive (in percentage) (Cap : 0.001-1)
    scale-base: 0.111
    # how much the player sneaking speed percentage is increased (flat amount) (Cap : 0.01-0.3)
    sneaking-speed: 0.1
    # how much the bounciness player is increased when they get the passive in percentage (Cap : 0-1)
    bounciness-base: 0.5

    digestible_slime:
      # item material (any valid item, default SLIME_BALL)
      material: SLIME_BALL
      # supports MiniMessage (<gradient:#B6F500:#3DDC84>Digestible Slimeball</gradient>) and is non-italic by default
      display-name: "Digestible Slimeball"
      # lore lines (MiniMessage), leave as [] for no lore
      lore: []
      # custom model data for resource packs (-1 = don't set)
      custom-model-data: 1
      # makes the item shine like an enchanted item
      glint: false

      # how much it takes to eat (in seconds) (Cap: 0.1-5)
      consume-seconds: 1
      # eating animation: EAT, DRINK, BLOCK, BOW, SPEAR, CROSSBOW, SPYGLASS, TOOT_HORN, BRUSH
      animation: EAT
      # show particles while eating
      consume-particles: true
      # hunger points restored (Cap: 0-20)
      nutrition: 4
      # saturation restored (Cap: 0-20)
      saturation: 4
      # can be eaten while the hunger bar is full
      can-always-eat: true

      # Crafting
      # how many slimeballs does it take to craft (Cap : 1-8)
      slimeball-count: 3
      # how many digestible slimeballs one craft gives (Cap: 1-64)
      result-amount: 1
      # if true only slime users with the passive unlocked can craft it
      only-slime-can-craft: true

      # Effects on slime users ──
      # duration of each slimeball's bonus (in ticks) (Cap : 20-72000)
      slimeball-duration: 900
      # limit for slimeballs eaten at once (Cap : 1-20)
      slimeball-limit: 4
      # scale increase per slimeball eaten (flat amount) (Cap : 0.01-1)
      scale-increase: 0.15
      # damage resistance per slimeball eaten (percentage) (Cap : 0-0.1)
      resistance-per-slimeball: 0.05
      # interaction reach per slimeball eaten (flat amount) (Cap: 0-0.5)
      reach-per-slimeball: 0.1
      # potion effects given to a slime user every time they eat one (use [] for none)
      # type = any potion effect name, duration in ticks, amplifier 0 = level I
      eat-effects:
        - type: regeneration
          duration: 40
          amplifier: 0
          particles: true

      # if false, non slime users eat it with no penalty
      non-slime-penalty: true
      non-slime-effects:
        - type: poison
          duration: 1200
          amplifier: 1
        - type: hunger
          duration: 300
          amplifier: 2
        - type: nausea
          duration: 300
          amplifier: 1

    # clones duration (in ticks) (Cap: 100-1200)
    duration: 400


  trickster:
    enabled: true
    cooldown: 1200


    # range (in blocks) (Cap : 5-30)
    range: 15
    # radius for a full shuffle (in blocks) (Cap : 1-7)
    full-shuffle-radius: 3
    # duration (in ticks) (Cap: 20-600)
    duration : 200
    # duration for the target has to be within full shuffle range to be full shuffled (in ticks) (cap: 20-300)
    full-shuffle-duration-required: 80


  leaper:
    enabled: true
    cooldown: 1200

    # how much to increase step height (in blocks) (Cap : 0.5-1.5)
    step-height-increase: 0.4
    # how much to increase safe fall distance (in blocks) (Cap : 1-100)
    safe-fall-increase: 15
    # launch power (Cap : 0.2-20)
    launch-power: 3


# ─── Storm Ultimate Tuning ───────────────────────────────
# Fine-tune the Storm style's ultimate ability targeting.
#
#   storm-ultimate-angle-tolerance:          Max angle (degrees) between player's look
#                                           direction and the target for the initial strike
#   storm-ultimate-chained-angle-tolerance:  Max angle (degrees) for chained lightning
#                                           to jump to nearby targets
#
storm-ultimate-angle-tolerance: 30
storm-ultimate-chained-angle-tolerance: 15

# ─── Crafting Recipes ────────────────────────────────────
# Define the 3x3 crafting grid for each custom item.
# Each row is a list of 3 Bukkit Material names (e.g. GOLD_BLOCK, DIAMOND_BLOCK).
# Rows are: first-row (top), second-row (middle), third-row (bottom).
#
recipes:
  speed-jar:
    first-row:
      - "DIAMOND_BLOCK"
      - "GOLD_BLOCK"
      - "DIAMOND_BLOCK"
    second-row:
      - "GOLD_BLOCK"
      - "NETHERITE_INGOT"
      - "GOLD_BLOCK"
    third-row:
      - "DIAMOND_BLOCK"
      - "GOLD_BLOCK"
      - "DIAMOND_BLOCK"
  style-reroll:
    first-row:
      - "TINTED_GLASS"
      - "TINTED_GLASS"
      - "TINTED_GLASS"
    second-row:
      - "TINTED_GLASS"
      - "BEACON"
      - "TINTED_GLASS"
    third-row:
      - "DIAMOND_BLOCK"
      - "DIAMOND_BLOCK"
      - "DIAMOND_BLOCK"

speed-jar-consumable: true

# ─── Info Menu ───────────────────────────────────────────
# Configure the items shown in the /speedsmp info menu.
# Each item key (e.g. "storm") is just a label, you can name it anything.
# You can add or remove items freely.
#
# Options per item:
#   material:          Bukkit Material name (e.g. DIAMOND, NETHER_STAR)
#   slot:              Inventory slot (0-53)
#   name:              Display name (supports MiniMessage & legacy &-color codes)
#   lore:              List of lore lines (supports MiniMessage & legacy &-color codes)
#   custom-model-data: Custom model data integer (optional, default: 0)
#   glowing:           true/false - adds enchant glow (optional, default: false)
#   amount:            Stack amount (optional, default: 1)
#
info_menu:
  items:
    storm:
      material: "NETHER_STAR"
      slot: 2
      name: "<gradient:#2f729e:#24465c>ѕᴛᴏʀᴍ</gradient>"
      lore:
        - ""
        - "<gradient:#2f729e:#24465c>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#1065C4>◆</#1065C4> <white>ʜɪᴛᴛɪɴɢ ᴛʜᴇ ᴇɴᴇᴍʏ ᴀᴘᴘʟɪᴇѕ ѕʟᴏᴡɴᴇѕѕ ꜰᴏʀ ᴀ sʜᴏʀᴛ ᴛɪᴍᴇ"
        - "<#1065C4>◆</#1065C4> <white>ᴇᴠᴇʀʏ ᴀᴅᴅɪᴛɪᴏɴᴀʟ ʜɪᴛ ᴏɴ ᴛʜᴇ ѕᴀᴍᴇ ᴛᴀʀɢᴇᴛ ɪɴᴄʀᴇᴀѕᴇѕ ᴛʜᴇ ѕʟᴏᴡɴᴇѕѕ ʟᴠʟ"
        - ""
        - "<gradient:#2f729e:#24465c>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#1065C4>◆</#1065C4> <white>ᴛᴇʟᴇᴘᴏʀᴛ ᴅɪʀᴇᴄᴛʟʏ ᴛᴏ ᴛʜᴇ ᴛᴀʀɢᴇᴛ ʏᴏᴜ ᴀʀᴇ ᴀɪᴍɪɴɢ ᴀᴛ"
        - "<#1065C4>◆</#1065C4> <white>ѕᴛʀɪᴋɪɴɢ ᴛʜᴇᴍ ᴡɪᴛʜ ʟɪɢʜᴛɴɪɴɢ ʙʟᴀѕᴛɪɴɢ ᴛʜᴇ ᴇɴᴇᴍʏ ᴀᴡᴀʏ"
        - "<#1065C4>◆</#1065C4> <white>ɪɴѕᴛᴀɴᴛʟʏ ᴅᴇᴀʟѕ ᴅᴀᴍᴀɢᴇ ᴇǫᴜᴀʟ ᴛᴏ ᴀ ᴘᴏʀᴛɪᴏɴ ᴏꜰ ᴍᴀх ʜᴇᴀʟᴛʜ"
        - ""
      custom-model-data: 5
      glowing: false
      amount: 1
    phantom:
      material: "NETHER_STAR"
      slot: 4
      name: "<gradient:#616e90:#3c455c>ᴘʜᴀɴᴛᴏᴍ</gradient>"
      lore:
        - ""
        - "<gradient:#616e90:#3c455c>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#616E90>◆</#616E90> <white>ʟᴀɴᴅ ᴀ ᴍᴜʟᴛɪᴘʟᴇ-ʜɪᴛ ᴄᴏᴍʙᴏ ᴏɴ ᴀɴʏ ᴛᴀʀɢᴇᴛ ᴛᴏ ɢᴇᴛ ᴛᴇᴍᴘᴏʀᴀʀʏ ᴅᴏᴅɢᴇ ᴘᴏɪɴᴛ"
        - ""
        - "<gradient:#616e90:#3c455c>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#616E90>◆</#616E90> <white>ʙᴇᴄᴀᴍᴇ ꜰᴜʟʟʏ ɪɴᴠɪѕɪʙʟᴇ ᴀɴᴅ ɪᴍᴍᴜɴᴇ ᴛᴏ ᴅᴀᴍᴀɢᴇ"
        - "<#616E90>◆</#616E90> <white>ʏᴏᴜʀ ɴᴏʀᴍᴀʟ ᴀᴛᴛᴀᴄᴋѕ ᴅᴇᴀʟ ʟᴇѕѕ ᴅᴀᴍᴀɢᴇ"
        - "<#616E90>◆</#616E90> <white>ᴀꜰᴛᴇʀ ᴛʜᴇ ᴇꜰꜰᴇᴄᴛ ᴇɴᴅѕ ʏᴏᴜ ᴡɪʟʟ ɢᴇᴛ ɢʟᴏᴡɪɴɢ ᴇꜰꜰᴇᴄᴛ"
        - ""
      custom-model-data: 4
      glowing: false
      amount: 1
    ember:
      material: "NETHER_STAR"
      slot: 6
      name: "<gradient:#d7af36:#93751d>ᴇᴍʙᴇʀ</gradient>"
      lore:
        - ""
        - "<gradient:#d7af36:#93751d>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#D7AF36>◆</#D7AF36> <white>ʏᴏᴜ ᴡɪʟʟ ʜᴀᴠᴇ ᴄʜᴀʀɢᴇ ᴍᴇᴛᴇʀ ᴛʜᴀᴛ ʜᴏʟᴅ ᴜᴘ ᴛᴏ ʟɪᴍɪᴛ"
        - "<#D7AF36>◆</#D7AF36> <white>ᴄʜᴀʀɢᴇ ɪᴛ ʙʏ ѕᴘʀɪɴᴛɪɴɢ ꜰʟʏɪɴɢ ᴏʀ ѕᴡɪᴍɪɴɢ"
        - "<#D7AF36>◆</#D7AF36> <white>ᴡʜᴇɴ ᴄʜᴀʀɢᴇᴅ ʏᴏᴜ ʜɪᴛ ᴡɪʟʟ ᴅᴇᴀʟ ᴇхᴛʀᴀ ᴅᴀᴍᴀɢᴇ"
        - ""
        - "<gradient:#d7af36:#93751d>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#D7AF36>◆</#D7AF36> <white>ɪɴᴄʀᴇᴀѕᴇѕ ʏᴏᴜʀ ѕᴘᴇᴇᴅ"
        - "<#D7AF36>◆</#D7AF36> <white>ɢᴇᴛ ᴀɴ ᴇxᴘʟᴏsɪᴠᴇ ᴄʜᴀʀɢᴇ"
        - "<#D7AF36>◆</#D7AF36> <white>ʜɪᴛ sᴏᴍᴇᴏɴᴇ ᴛᴏ ᴛᴇᴀʀ ᴛʜᴇᴍ ᴀᴘᴀʀᴛ"
        - ""
      custom-model-data: 3
      glowing: false
      amount: 1
    chrono:
      material: "NETHER_STAR"
      slot: 20
      name: "<gradient:#4db083:#278258>ᴄʜʀᴏɴᴏ</gradient>"
      lore:
        - ""
        - "<gradient:#4db083:#278258>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#4DB083>◆</#4DB083> <white>ʏᴏᴜʀ ᴀᴛᴛᴀᴄᴋ ѕᴘᴇᴇᴅ ᴀɴᴅ ʏᴏᴜʀ ᴍɪɴɪɴɢ ѕᴘᴇᴇᴅ ᴀʀᴇ ꜰᴀѕᴛᴇʀ"
        - "<#4DB083>◆</#4DB083> <white>ᴇɴᴅᴇʀ ᴘᴇᴀʀʟѕ ᴀɴᴅ ᴡɪɴᴅ ᴄʜᴀʀɢᴇѕ ʜᴀᴠᴇ ᴀ ᴍᴜᴄʜ ѕʜᴏʀᴛᴇʀ ᴄᴏᴏʟᴅᴏᴡɴ"
        - ""
        - "<gradient:#4db083:#278258>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#4DB083>◆</#4DB083> <white>ᴄʀᴇᴀᴛᴇ ᴀ ᴛɪᴍᴇ ꜰɪᴇʟᴅ ᴀʀᴏᴜɴᴅ ʏᴏᴜ ꜰᴏʀ ᴀ sʜᴏʀᴛ ᴛɪᴍᴇ"
        - "<#4DB083>◆</#4DB083> <white>ᴀɴʏ ᴇɴᴇᴍʏ ɪɴѕɪᴅᴇ ᴛʜᴇ ꜰɪᴇʟᴅ ɪѕ ѕʟᴏᴡᴇᴅ ᴅᴏᴡɴ ɪɴ ᴛɪᴍᴇ"
        - "<#4DB083>◆</#4DB083> <white>ʏᴏᴜ ʀᴇᴍᴀɪɴ ᴜɴᴀꜰꜰᴇᴄᴛᴇᴅ"
        - ""
      custom-model-data: 9
      glowing: false
      amount: 1
    bulwark:
      material: "NETHER_STAR"
      slot: 22
      name: "<gradient:#ab6f26:#7d5525>ʙᴜʟᴡᴀʀᴋ</gradient>"
      lore:
        - ""
        - "<gradient:#ab6f26:#7d5525>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#AB6F26>◆</#AB6F26> <white>ʀᴇᴄᴇɪᴠᴇ ʟᴇѕѕ ᴅᴀᴍᴀɢᴇ ᴡʜɪʟᴇ ѕɴᴇᴀᴋɪɴɢ"
        - "<#AB6F26>◆</#AB6F26> <white>ᴇᴀᴄʜ ʜɪᴛ ʏᴏᴜ ᴛᴀᴋᴇ ᴡʜɪʟᴇ ѕɴᴇᴀᴋɪɴɢ ѕʟᴏᴡѕ ʏᴏᴜ ᴅᴏᴡɴ, ᴍᴏʀᴇ ᴅᴀᴍᴀɢᴇ ᴍᴇᴀɴѕ ᴍᴏʀᴇ ѕʟᴏᴡɴᴇѕѕ"
        - ""
        - "<gradient:#ab6f26:#7d5525>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#AB6F26>◆</#AB6F26> <white>ѕʟᴀᴍ ᴅᴏᴡɴ ᴛᴏ ᴛʜᴇ ɢʀᴏᴜɴᴅ ᴀɴᴅ ɢᴀɪɴ ʙᴏɴᴜѕ ʜᴇᴀʀᴛѕ"
        - "<#AB6F26>◆</#AB6F26> <white>ʏᴏᴜ ᴛᴀᴋᴇ ɴᴏ ᴋɴᴏᴄᴋʙᴀᴄᴋ ꜰᴏʀ ᴀ sʜᴏʀᴛ ᴛɪᴍᴇ"
        - ""
      custom-model-data: 8
      glowing: false
      amount: 1
    confuser:
      material: "NETHER_STAR"
      slot: 24
      name: "<gradient:#cc49cc:#8a2f8a>ᴄᴏɴꜰᴜѕᴇʀ</gradient>"
      lore:
        - ""
        - "<gradient:#cc49cc:#8a2f8a>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#CC49CC>◆</#CC49CC> <white>ʏᴏᴜʀ ᴀɪʀ ᴅʀᴀɢ ɪѕ ʀᴇᴅᴜᴄᴇᴅ, ʏᴏᴜ ᴍᴏᴠᴇ ꜰᴀѕᴛᴇʀ ɪɴ ᴛʜᴇ ᴀɪʀ"
        - "<#CC49CC>◆</#CC49CC> <white>ʜɪᴛѕ ʏᴏᴜ ᴛᴀᴋᴇ ʟᴀᴜɴᴄʜ ʏᴏᴜ ʜɪɢʜᴇʀ"
        - ""
        - "<gradient:#cc49cc:#8a2f8a>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#CC49CC>◆</#CC49CC> <white>ʜɪᴛᴛɪɴɢ ᴀ ᴘʟᴀʏᴇʀ ᴍᴀʀᴋѕ ᴛʜᴇᴍ"
        - "<#CC49CC>◆</#CC49CC> <white>ѕᴡᴀᴘ ᴘᴏѕɪᴛɪᴏɴѕ ᴡɪᴛʜ ʏᴏᴜʀ ᴍᴀʀᴋᴇᴅ ᴛᴀʀɢᴇᴛ"
        - "<#CC49CC>◆</#CC49CC> <white>ᴛᴀʀɢᴇᴛ ᴍᴜѕᴛ ʙᴇ ᴡɪᴛʜɪɴ ʀᴀɴɢᴇ ᴀɴᴅ ɪɴ ʏᴏᴜʀ ʟɪɴᴇ ᴏꜰ ѕɪɢʜᴛ"
        - ""
      custom-model-data: 10
      glowing: false
      amount: 1
    slime:
      material: "NETHER_STAR"
      slot: 38
      name: "<gradient:#b6f500:#3ddc84>ѕʟɪᴍᴇ</gradient>"
      lore:
        - ""
        - "<gradient:#b6f500:#3ddc84>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#B6F500>◆</#B6F500> <white>ʏᴏᴜ ᴀʀᴇ ʙɪɢɢᴇʀ, ʙᴏᴜɴᴄɪᴇʀ ᴀɴᴅ ʏᴏᴜ ѕɴᴇᴀᴋ ꜰᴀѕᴛᴇʀ"
        - "<#B6F500>◆</#B6F500> <white>ᴄʀᴀꜰᴛ ᴅɪɢᴇѕᴛɪʙʟᴇ ѕʟɪᴍᴇѕ ᴡɪᴛʜ ѕʟɪᴍᴇʙᴀʟʟѕ ᴀɴᴅ ᴄᴏɴѕᴜᴍᴇ ᴛʜᴇᴍ"
        - "<#B6F500>◆</#B6F500> <white>ᴇᴀᴄʜ ᴅɪɢᴇѕᴛɪʙʟᴇ ѕʟɪᴍᴇ ɢɪᴠᴇѕ ʏᴏᴜ ᴍᴏʀᴇ ʀᴇᴀᴄʜ, ѕɪᴢᴇ ᴀɴᴅ ᴅᴀᴍᴀɢᴇ ʀᴇѕɪѕᴛᴀɴᴄᴇ"
        - ""
        - "<gradient:#b6f500:#3ddc84>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#B6F500>◆</#B6F500> <white>ᴇхᴘʟᴏᴅᴇ ɪɴᴛᴏ ᴍɪɴɪ ᴄʟᴏɴᴇѕ ᴏꜰ ʏᴏᴜʀѕᴇʟꜰ ꜰᴏʀ ᴀ sʜᴏʀᴛ ᴛɪᴍᴇ"
        - "<#B6F500>◆</#B6F500> <white>ᴄʟᴏɴᴇѕ ᴡᴇᴀʀ ʏᴏᴜʀ ɢᴇᴀʀ ᴀɴᴅ ᴀᴛᴛᴀᴄᴋ ʏᴏᴜʀ ʟᴀѕᴛ ᴛᴀʀɢᴇᴛ"
        - "<#B6F500>◆</#B6F500> <white>ᴇᴀᴄʜ ѕʟɪᴍᴇ ʏᴏᴜ ᴇᴀᴛ ᴀᴅᴅѕ ᴀɴᴏᴛʜᴇʀ ᴄʟᴏɴᴇ"
        - ""
      custom-model-data: 12
      glowing: false
      amount: 1
    trickster:
      material: "NETHER_STAR"
      slot: 40
      name: "<gradient:#7c3aed:#f472b6>ᴛʀɪᴄᴋѕᴛᴇʀ</gradient>"
      lore:
        - ""
        - "<gradient:#7c3aed:#f472b6>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#7C3AED>◆</#7C3AED> <white>ʏᴏᴜʀ ᴀʀᴍᴏʀ ɪѕ ɪɴᴠɪѕɪʙʟᴇ ᴛᴏ ᴇᴠᴇʀʏᴏɴᴇ ᴇʟѕᴇ"
        - "<#7C3AED>◆</#7C3AED> <white>ᴡᴏɴᴛ ᴡᴏʀᴋ ɪꜰ ʏᴏᴜ ᴀʀᴇ ᴜɴᴅᴇʀ ɪɴᴠɪѕɪʙɪʟɪᴛʏ ᴇꜰꜰᴇᴄᴛ"
        - ""
        - "<gradient:#7c3aed:#f472b6>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#7C3AED>◆</#7C3AED> <white>ѕʜᴜꜰꜰʟᴇ ᴛʜᴇ ʜᴏᴛʙᴀʀ ᴏꜰ ᴛʜᴇ ᴘʟᴀʏᴇʀ ʏᴏᴜ ᴀʀᴇ ʟᴏᴏᴋɪɴɢ ᴀᴛ"
        - "<#7C3AED>◆</#7C3AED> <white>ᴍᴜѕᴛ ʙᴇ ᴡɪᴛʜɪɴ ʀᴀɴɢᴇ"
        - ""
      custom-model-data: 13
      glowing: false
      amount: 1
    leaper:
      material: "NETHER_STAR"
      slot: 42
      name: "<gradient:#fde047:#ada26d>ʟᴇᴀᴘᴇʀ</gradient>"
      lore:
        - ""
        - "<gradient:#fde047:#ada26d>ᴘᴀѕѕɪᴠᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#FDE047>◆</#FDE047> <white>ʏᴏᴜ ᴄᴀɴ ᴡᴀʟᴋ ᴜᴘ ʜɪɢʜᴇʀ ʙʟᴏᴄᴋѕ ᴡɪᴛʜᴏᴜᴛ ᴊᴜᴍᴘɪɴɢ"
        - "<#FDE047>◆</#FDE047> <white>ʏᴏᴜ ᴄᴀɴ ꜰᴀʟʟ ᴀ ʟᴏᴛ ꜰᴀʀᴛʜᴇʀ ʙᴇꜰᴏʀᴇ ᴛᴀᴋɪɴɢ ꜰᴀʟʟ ᴅᴀᴍᴀɢᴇ"
        - ""
        - "<gradient:#fde047:#ada26d>ᴜʟᴛɪᴍᴀᴛᴇ ᴀʙɪʟɪᴛʏ:</gradient>"
        - "<#FDE047>◆</#FDE047> <white>ʟᴀᴜɴᴄʜ ʏᴏᴜʀѕᴇʟꜰ ꜰᴀʀ ɪɴ ᴛʜᴇ ᴅɪʀᴇᴄᴛɪᴏɴ ʏᴏᴜ ᴀʀᴇ ʟᴏᴏᴋɪɴɢ"
        - ""
      custom-model-data: 11
      glowing: false
      amount: 1

# ─── Cards Menu ──────────────────────────────────────────
# Configure the "Pick a Card" menu that opens when a player uses a Style Reroll.
# Every card hides a random style, the player picks one and all cards are revealed.
# All text supports MiniMessage & legacy &-color codes.
#
#   title:                   Title of the menu (you can use a resource pack glyph like "\uE001" here)
#   size:                    Inventory size: 9, 18, 27, 36, 45 or 54
#   card-slots:              Slots where the cards are placed, one card per slot (Cap : 0 - size-1)
#   reveal-ticks:            How long the revealed cards stay before the menu closes
#                            (in ticks, 20 ticks = 1 second) (Cap : 1-600)
#   close-after-reveal:      true/false - closes the menu after reveal-ticks
#                            (if false the player has to close it themselves)
#   fill-empty-slots:        true/false - fills every empty slot with the filler item
#                            e.g. [STORM, PHANTOM, EMBER]
#   allow-duplicate-styles:  true/false - if false, every card shows a different style
#                            (once all enabled styles are used it starts over)
#   allow-current-style:     true/false - if false, the player's current style can appear on other cards but cannot be picked
#   chosen-lore:             Lore line added to the card the player picked
#   not-picked-lore:         Lore line added to the other cards
#   chosen-glowing:          true/false - adds enchant glow to the picked card
#   not-picked-glowing:      true/false - adds enchant glow to the other cards
#   open-sound:              true/false - plays the open sound when the menu opens
#   pick-sound:              true/false - plays the jar sound when a card is picked
#
# Options per item (filler, hidden-card, decorations and items):
#   material:          Bukkit Material name (e.g. PAPER, NETHER_STAR)
#   name:              Display name
#   lore:              List of lore lines
#   custom-model-data: Custom model data integer (optional, default: 0)
#   glowing:           true/false - adds enchant glow (optional, default: false)
#   amount:            Stack amount (optional, default: 1)
#   slot:              Inventory slot (0-53) (only for decorations)
#
cards_menu:
  # !!!!!!!!!!!!!!!!!!!!!!! DO NOT CHANGE THE TITLE IF YOU DONT KNOW WHAT ARE YOU DOING !!!!!!!!!!!!!!!!!!!!!!!
  title: "<white>"
  size: 54
  card-slots: [12, 13, 14, 21, 22, 23, 30, 31, 32]
  reveal-ticks: 60
  close-after-reveal: true
  fill-empty-slots: false
  allow-duplicate-styles: false
  allow-current-style: false
  chosen-lore: "<aqua>◆ Your new style"
  not-picked-lore: "<gray>◆ Not picked"
  chosen-glowing: true
  not-picked-glowing: false
  open-sound: true
  pick-sound: true

  # The pane that fills every empty slot (when fill-empty-slots is true)
  filler:
    material: "GRAY_STAINED_GLASS_PANE"
    name: " "
    custom-model-data: 0
    glowing: false
    amount: 1

  # The face down card, shown on every card slot before a card is picked
  hidden-card:
    material: "NETHER_STAR"
    name: "<aqua><i:false>Mystery Card"
    lore:
      - "<gray><i:false>Click to reveal your new style"
    custom-model-data: 7
    glowing: false
    amount: 1

  # Extra items placed in the menu (not clickable), add as many as you want.
  # Example: a title banner or a hint item.
  decorations:
    info:
      material: "WRITABLE_BOOK"
      slot: 49
      name: "<aqua><bold>Choose wisely"
      lore:
        - "<gray>Pick one card to get a new style"
      custom-model-data: 0
      glowing: false
      amount: 1
  #  info:
  #    material: "BOOK"
  #    slot: 4
  #    name: "<aqua>Choose wisely"
  #    lore:
  #      - "<gray>Pick one card to get a new style"
  #    custom-model-data: 0
  #    glowing: false
  #    amount: 1

```


</details>

<details>
<summary>View Sounds.yml</summary>


```
# SpeedSMP Sounds Configuration
# Use standard minecraft sound names (e.g., ENTITY.BLAZE.SHOOT , entity.firework_rocket.launch)
# For custom resource pack sounds, use the namespace (e.g., custom:skills.ultimate_roar)
# isPrivate: true  -> only the executing player hears the sound
# isPrivate: false -> all nearby players hear the sound (default)
sounds:
  READY_ULTIMATE:
    id: "item.trident.hit"
    volume: 1.0
    pitch: 0.1
    isPrivate: true
  EMBER_ULTIMATE:
    id: "ITEM.TOTEM.USE"
    volume: 1.6
    pitch: 1.6
    isPrivate: false
  PHANTOM_ULTIMATE:
    id: "entity.wither.spawn"
    volume: 1.0
    pitch: 1.7
    isPrivate: false
  STORM_ULTIMATE:
    id: "ITEM.TRIDENT.THUNDER"
    volume: 1.4
    pitch: 1.0
    isPrivate: false
  CHRONO_ULTIMATE:
    id: "block.bell.use"
    volume: 1.5
    pitch: 0.8
    isPrivate: false
  CHRONO_SKILL_END:
    id: "BLOCK.RESPAWN_ANCHOR.DEPLETE"
    volume: 1.5
    pitch: 0.6
    isPrivate: false
  BULWARK_ULTIMATE:
    id: "block.anvil.place"
    volume: 1.0
    pitch: 1.0
    isPrivate: false
  CONFUSER_ULTIMATE:
    id: "entity.illusioner.mirror_move"
    volume: 1.0
    pitch: 1.0
    isPrivate: false
  SLIME_ULTIMATE:
    id: "entity.slime.death"
    volume: 1.0
    pitch: 1.0
    isPrivate: false
  TRICKSTER_ULTIMATE:
    id: "block.amethyst_block.resonate"
    volume: 1.0
    pitch: 1.0
    isPrivate: false
  LEAPER_ULTIMATE:
    id: "entity.breeze.jump"
    volume: 1.0
    pitch: 1.0
    isPrivate: false
  SUCCESS:
    id: "BLOCK.NOTE_BLOCK.PLING"
    volume: 0.4
    pitch: 1.2
    isPrivate: true
  ERROR:
    id: "ENTITY.VILLAGER.NO"
    volume: 0.4
    pitch: 2.0
    isPrivate: true
  JAR_USE:
    id: "ENTITY.PLAYER.LEVELUP"
    volume: 1.0
    pitch: 1.5
    isPrivate: false
  WITHDRAW:
    id: "BLOCK.ENCHANTMENT_TABLE.USE"
    volume: 1.0
    pitch: 1.4
    isPrivate: true
  OPEN:
    id: "BLOCK.BARREL.OPEN"
    volume: 1.0
    pitch: 1.4
    isPrivate: true
  PHANTOM_ULTIMATE_END:
    id: "ENTITY.ALLAY.AMBIENT_WITHOUT_ITEM"
    volume: 2
    pitch: 0.6
    isPrivate: false
  HOTKEY_ENABLED:
    id: "BLOCK.LEVER.CLICK"
    volume: 1.3
    pitch: 1.4
    isPrivate: true
  HOTKEY_DISABLED:
    id: "BLOCK.LEVER.CLICK"
    volume: 1.3
    pitch: 0.7
    isPrivate: true
  STILL_COOLDOWN:
    id: "ENTITY.VILLAGER.NO"
    volume: 0.4
    pitch: 1.0
    isPrivate: true
  CARD_OPEN:
    id: "BLOCK.ENDER_CHEST.OPEN"
    volume: 15
    pitch: 0.8
    isPrivate: true
  CARD_PICK:
    id: "BLOCK.ENCHANTMENT_TABLE.USE"
    volume: 15
    pitch: 0.7
    isPrivate: true
```


</details>


<details>
<summary>View Messages.yml</summary>


```
# This uses MiniMessage notation
# You can use MiniMessage tags here (e.g., <red>, <bold>, <gradient:blue:aqua>)

messages:
  # Triggered when a player runs '/speedsmp view' to check their own stats.
  # {level}: The player's current speed level | {style}: The player's active action bar style.
  VIEW: "<#555555>◆ <white>Speed Level:</white> <gradient:#12D1E2:#AEC4CA>{level}</gradient> <dark_gray>•</dark_gray> <white>Style:</white> <gradient:#12D1E2:#AEC4CA>{style}</gradient>"

  # Triggered when an admin/player checks someone else's stats using '/speedsmp view <player>'.
  # {target}: The target player's name | {targetLevel}: Their speed level | {targetStyle}: Their active style.
  VIEW_OTHER: "<#555555>◆ <gradient:#12D1E2:#AEC4CA>{target}</gradient><white>'s Speed</white> <dark_gray>•</dark_gray> <white>Level:</white> <gradient:#12D1E2:#AEC4CA>{targetLevel}</gradient> <dark_gray>•</dark_gray> <white>Style:</white> <gradient:#12D1E2:#AEC4CA>{targetStyle}</gradient>"

  # Triggered when an admin successfully changes a player's speed via '/speedsmp setspeed <player> <amount>'.
  # {target}: The target player's name | {targetLevel}: The new speed level assigned to them.
  SET_SPEED: "<#555555>◆ <white>Updated</white> <gradient:#12D1E2:#AEC4CA>{target}</gradient><white>'s speed to</white> <gradient:#12D1E2:#AEC4CA>{targetLevel}</gradient><white>.</white>"

  # Triggered when an admin successfully changes a player's style via '/speedsmp setstyle <player> <style>'.
  # {target}: The target player's name | {targetStyle}: The newly assigned style.
  SET_STYLE: "<#555555>◆ <white>Updated</white> <gradient:#12D1E2:#AEC4CA>{target}</gradient><white>'s style to</white> <gradient:#12D1E2:#AEC4CA>{targetStyle}</gradient><white>.</white>"

  # Triggered when a player successfully converts their speed into a Speed Jar using '/speedsmp withdraw <amount>'.
  # {level}: The player's remaining speed level after the withdrawal.
  WITHDRAW: "<#555555>◆ <white>Speed withdrawn.</white> <white>Current Level:</white> <gradient:#12D1E2:#AEC4CA>{level}</gradient>"

  # Triggered for the killer when they defeat another player and gain speed.
  # {level}: The killer's new speed level.
  KILL: "<#555555>◆ <green>Speed gained.</green> <white>Current Level:</white> <gradient:#12D1E2:#AEC4CA>{level}</gradient>"

  # Triggered for the victim when they die and lose speed.
  # {level}: The player's new speed level after death.
  DIE: "<#555555>◆ <red>Speed lost.</red> <white>Current Level:</white> <gradient:#12D1E2:#AEC4CA>{level}</gradient>"

  # Triggered when a player consumes a Speed Jar.
  # {level}: The player's new total speed level.
  USE_SPEED_JAR: "<#555555>◆ <white>Speed Jar consumed.</white> <white>Current Level:</white> <gradient:#12D1E2:#AEC4CA>{level}</gradient>"
  STORM_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#1065C4:#25A0B1>Storm Passive unlocked!</gradient> <gray>Every hit applies and stacks Slowness on the enemy.</gray>"
  STORM_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#1065C4:#25A0B1>Storm Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  PHANTOM_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#616e90:#3c455c>Phantom Passive unlocked!</gradient> <gray>Landing hits charges up an auto-dodge that blocks the next incoming hit.</gray>"
  PHANTOM_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#616e90:#3c455c>Phantom Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  EMBER_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#d7af36:#93751d>Ember Passive unlocked!</gradient> <gray>Sprinting builds up bonus damage for your next hit.</gray>"
  EMBER_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#d7af36:#93751d>Ember Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  CHRONO_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#4DB083:#278258>Chrono Passive unlocked!</gradient> <gray>Increases attack speed and mining speed, and halves Ender Pearl & Wind Charge cooldowns.</gray>"
  CHRONO_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#4DB083:#278258>Chrono Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  BULWARK_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#AB6F26:#7D5525>Bulwark Passive unlocked!</gradient> <gray>Sneaking reduces incoming damage, at the cost of slowing you down.</gray>"
  BULWARK_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#AB6F26:#7D5525>Bulwark Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  CONFUSER_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#CC49CC:#E35DE3>Confuser Passive unlocked!</gradient> <gray>Reduces air drag and increases the vertical knockback you take from hits.</gray>"
  CONFUSER_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#CC49CC:#E35DE3>Confuser Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  SLIME_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#B6F500:#3DDC84>Slime Passive unlocked!</gradient> <gray>Makes you a bit bigger, faster while sneaking, and bouncy when landing.</gray>"
  SLIME_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#B6F500:#3DDC84>Slime Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  TRICKSTER_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#7C3AED:#F472B6>Trickster Passive unlocked!</gradient> <gray>Hides your worn armor from other players (unless you have Invisibility).</gray>"
  TRICKSTER_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#7C3AED:#F472B6>Trickster Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"
  LEAPER_PASSIVE_UNLOCKED: "<#555555>◆ <gradient:#FDE047:#FFF3B0>Leaper Passive unlocked!</gradient> <gray>Increases your step height and safe fall distance.</gray>"
  LEAPER_ULTIMATE_UNLOCKED: "<#555555>◆ <gradient:#FDE047:#FFF3B0>Leaper Ultimate unlocked!</gradient> <gray>Press <white>{ultimate_shourtcut}</white> to use it.</gray>"

  # Triggered when a player consumes a Style Reroll.
  # {style}: The player's new style.
  USE_STYLE_REROLL: "<#555555>◆ <white>You have used a style reroll, your new style is</white> <gradient:#12D1E2:#AEC4CA>{style}</gradient><white>.</white>"

  # Triggered when a player joins the server for the first time.
  # {style}: The player's style.
  STARTER_STYLE: "<#555555>◆ <white>Your starter style is</white> <gradient:#12D1E2:#AEC4CA>{style}</gradient><white>.</white>"

  # for the ultimate abilitys
  ERROR_MESSAGE: "&c◆ Error &8» &f%message%"
  SUCCESS_MESSAGE: "&a◆ Success &8» &f%message%"
  INFO_MESSAGE: "&e◆ Info &8» &f%message%"
  MISSED_STORM_ULTIMATE: "<#555555>◆ <gradient:#1065C4:#25A0B1><bold>Your storm missed its target.</bold></gradient>"
  STORM_ULTIMATE: "<#555555>◆ <gradient:#1065C4:#25A0B1><bold>The storm answers your call.</bold></gradient>"
  PHANTOM_ULTIMATE: "<#555555>◆ <gradient:#616e90:#3c455c><bold>You step into the shadows.</bold></gradient>"
  EMBER_ULTIMATE: "<#555555>◆ <gradient:#d7af36:#93751d><bold>The flames awaken within you.</bold></gradient>"
  PHANTOM_ULTIMATE_END: "<#555555>◆ <gradient:#616e90:#3c455c><bold>Your location has been revealed.</bold></gradient>"
  ULTIMATE_COOLDOWN_ENDED: "<#555555>◆ <white>Your ultimate is </white><gradient:#28A061:#84EC87>ready</gradient>"

  CHRONO_ULTIMATE: "<#555555>◆ <gradient:#4DB083:#278258><bold>Spacetime fractures around you.</bold></gradient>"

  BULWARK_ULTIMATE: "<#555555>◆ <gradient:#AB6F26:#7D5525><bold>You plant your feet into the ground.</bold></gradient>"

  CONFUSER_ULTIMATE: "<#555555>◆ <gradient:#CC49CC:#E35DE3><bold>You have swapped.</bold></gradient>"
  CONFUSER_ULTIMATE_FAIL_PLAYER: "<#555555>◆ <gradient:#CC49CC:#E35DE3><bold>The marked player doesn't exist.</bold></gradient>"
  CONFUSER_ULTIMATE_FAIL_RANGE: "<#555555>◆ <gradient:#CC49CC:#E35DE3><bold>The marked player is not in range.</bold></gradient>"
  CONFUSER_ULTIMATE_FAIL_SIGHT: "<#555555>◆ <gradient:#CC49CC:#E35DE3><bold>The marked player is not in sight.</bold></gradient>"

  SLIME_ULTIMATE: "<#555555>◆ <gradient:#B6F500:#3DDC84><bold>You have exploded into many clones.</bold></gradient>"

  TRICKSTER_ULTIMATE: "<#555555>◆ <gradient:#7C3AED:#F472B6><bold>You are tracking {target}.</bold></gradient>"
  TRICKSTER_ULTIMATE_FAIL: "<#555555>◆ <gradient:#7C3AED:#F472B6><bold>There's no player nearby.</bold></gradient>"
  TRICKSTER_ULTIMATE_FAIL_OUT_OF_RANGE: "<#555555>◆ <gradient:#7C3AED:#F472B6><bold>{target} is out of reach.</bold></gradient>"
  TRICKSTER_ULTIMATE_SUCCESS: "<#555555>◆ <gradient:#7C3AED:#F472B6><bold>You have shuffled {target}'s hotbar.</bold></gradient>"
  TRICKSTER_ULTIMATE_SUCCESS_INVENTORY: "<#555555>◆ <gradient:#7C3AED:#F472B6><bold>You have shuffled {target}'s inventory.</bold></gradient>"

  LEAPER_ULTIMATE: "<#555555>◆ <gradient:#FDE047:#FFF3B0><bold>WOOSH!!</bold></gradient>"



  # Triggered when a player tries to use their ultimate while it's still on cooldown.
  # {time}: Seconds remaining until the ultimate is ready again.
  ULTIMATE_COOLDOWN: "<#555555><red><bold>◆ Ultimate is in cooldown :</bold> </red><gradient:#D14C4C:#E28A8A>{time}</gradient><red>s left</red>"

  # Triggered when a player runs '/speedsmp togglehotkey' and it becomes enabled.
  ULTIMATE_HOTKEY_ENABLED: "<#555555>◆ <white>Shift + F ultimate activation is now </white><gradient:#28A061:#84EC87>enabled</gradient><white>.</white>"

  # Triggered when a player runs '/speedsmp togglehotkey' and it becomes disabled.
  ULTIMATE_HOTKEY_DISABLED: "<#555555>◆ <white>Shift + F ultimate activation is now </white><gradient:#D14C4C:#E28A8A>disabled</gradient><white>. Use </white><gradient:#12D1E2:#AEC4CA>/speedsmp activateultimate</gradient><white> instead.</white>"
```


</details>


<details>
<summary>View Actionbar.yml</summary>


```
# ================================================================================================
#  SpeedSMP Action Bar Templates Configuration
#  You can use MiniMessage tags like <bold>, <italic>, <yellow>, <#HEX> ,<gradient:#HEX:#HEX>
#  Placeholders available per style:
#  - Phantom: %speed%, %dodge_time%, %passive_icon%, %cooldown_icons%, %ability_icon%
#  - Ember:   %speed%, %charge%, %passive_icon%, %cooldown_icons%, %ability_icon%
#  - Storm:   %speed%, %slowness%, %passive_icon%, %cooldown_icons%, %ability_icon%
# ================================================================================================

styles:
  #  NOTE: PLEASE DON'T CHANGE ANYTHING IN  icons and cooldown-animation IF YOU DON'T KNOW WHAT ARE YOU DOING !!!!
  phantom:
    icons:
      #the %passive_icon%
      passive_icon: "🛡"
      passive_icon_false: "❌"
      # dont miss with this if you don't know what are you doing
      active_ability: "\ue615"
      inactive_ability: "\ue618"
      inactive_cooldown: "\ue616"
      charged_cooldown: "\ue617"

    # the cooldown animation for the resource pack it start from down to up [ DON'T MISS WITH THIS IF YOU DON'T KNOW WHAT ARE YOU DOING ]
    cooldown-animation:
      - "\ue614"
      - "\ue600"
      - "\ue601"
      - "\ue602"
      - "\ue603"
      - "\ue604"
      - "\ue605"
      - "\ue606"
      - "\ue607"
      - "\ue608"
      - "\ue609"
      - "\ue610"
      - "\ue611"
      - "\ue612"
      - "\ue613"

    # the action bar that show when the player unlock the passive ability and the ability
    format: "<gradient:#616e90:#3c455c><bold>%speed% 🏃   |   %passive_num% %passive_icon%  |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    # the action bar that show when the player didnt unlock the passive ability
    inactive-passive-format: "<gradient:#616e90:#3c455c><bold>%speed% 🏃</bold></gradient>"
    # the action bar that show when the player unlocked the passive ability and not the ability
    inactive-ability-format: "<gradient:#616e90:#3c455c><bold>%speed% 🏃   |   %passive_num% %passive_icon%</bold></gradient>"

  ember:
    icons:
      passive_icon: "☄"
      passive_icon_false: "❌"
      active_ability: "\ue715"
      inactive_ability: "\ue718"
      inactive_cooldown: "\ue716"
      charged_cooldown: "\ue717"

    cooldown-animation:
      - "\ue714"
      - "\ue700"
      - "\ue701"
      - "\ue702"
      - "\ue703"
      - "\ue704"
      - "\ue705"
      - "\ue706"
      - "\ue707"
      - "\ue708"
      - "\ue709"
      - "\ue710"
      - "\ue711"
      - "\ue712"
      - "\ue713"
    format: "<gradient:#d7af36:#93751d><bold>%speed% 🏃   |   %passive_num% %passive_icon%  |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#d7af36:#93751d><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#d7af36:#93751d><bold>%speed% 🏃   |   %passive_num% %passive_icon%</bold></gradient>"

  storm:
    icons:
      passive_icon: "⚡"
      passive_icon_false: "❌"
      true_slowness_icon: "❄"
      false_slowness_icon: "❌"
      active_ability: "\ue815"
      inactive_ability: "\ue818"
      inactive_cooldown: "\ue816"
      charged_cooldown: "\ue817"

    cooldown-animation:
      - "\ue814"
      - "\ue800"
      - "\ue801"
      - "\ue802"
      - "\ue803"
      - "\ue804"
      - "\ue805"
      - "\ue806"
      - "\ue807"
      - "\ue808"
      - "\ue809"
      - "\ue810"
      - "\ue811"
      - "\ue812"
      - "\ue813"
    format: "<gradient:#2f729e:#24465c><bold>%speed% 🏃   |   %passive_num% %passive_icon%  |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#2f729e:#24465c><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#2f729e:#24465c><bold>%speed% 🏃   |   %passive_num% %passive_icon%</bold></gradient>"
  chrono:
    icons:
      passive_icon_true: "✔"
      passive_icon_false: "❌"
      active_ability: "\uee15"
      inactive_ability: "\uee18"
      inactive_cooldown: "\uee16"
      charged_cooldown: "\uee17"

    cooldown-animation:
      - "\uee14"
      - "\uee00"
      - "\uee01"
      - "\uee02"
      - "\uee03"
      - "\uee04"
      - "\uee05"
      - "\uee06"
      - "\uee07"
      - "\uee08"
      - "\uee09"
      - "\uee10"
      - "\uee11"
      - "\uee12"
      - "\uee13"
    format: "<gradient:#4DB083:#278258><bold>%speed% 🏃  |   %passive_icon%   |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#4DB083:#278258><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#4DB083:#278258><bold>%speed% 🏃   |   %passive_icon%</bold></gradient>"
  bulwark:
    icons:
      passive_icon: "♭"
      passive_icon_false: "❌"
      active_ability: "\ue915"
      inactive_ability: "\ue918"
      inactive_cooldown: "\ue916"
      charged_cooldown: "\ue917"

    cooldown-animation:
      - "\ue914"
      - "\ue900"
      - "\ue901"
      - "\ue902"
      - "\ue903"
      - "\ue904"
      - "\ue905"
      - "\ue906"
      - "\ue907"
      - "\ue908"
      - "\ue909"
      - "\ue910"
      - "\ue911"
      - "\ue912"
      - "\ue913"
    format: "<gradient:#AB6F26:#7D5525><bold>%speed% 🏃   |   %passive_num% %passive_icon%  |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#AB6F26:#7D5525><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#AB6F26:#7D5525><bold>%speed% 🏃   |   %passive_num% %passive_icon%</bold></gradient>"
  confuser:
    icons:
      passive_icon_true: "✔"
      passive_icon_false: "❌"
      active_ability: "\ued15"
      inactive_ability: "\ued18"
      inactive_cooldown: "\ued16"
      charged_cooldown: "\ued17"

    cooldown-animation:
      - "\ued14"
      - "\ued00"
      - "\ued01"
      - "\ued02"
      - "\ued03"
      - "\ued04"
      - "\ued05"
      - "\ued06"
      - "\ued07"
      - "\ued08"
      - "\ued09"
      - "\ued10"
      - "\ued11"
      - "\ued12"
      - "\ued13"
    format: "<gradient:#CC49CC:#a319a3><bold>%speed% 🏃   |   %passive_icon%   |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#CC49CC:#a319a3><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#CC49CC:#a319a3><bold>%speed% 🏃   |   %passive_icon%</bold></gradient>"
  slime:
    icons:
      passive_icon: "☣"
      passive_icon_false: "❌"
      active_ability: "\uea15"
      inactive_ability: "\uea18"
      inactive_cooldown: "\uea16"
      charged_cooldown: "\uea17"

    cooldown-animation:
      - "\uea14"
      - "\uea00"
      - "\uea01"
      - "\uea02"
      - "\uea03"
      - "\uea04"
      - "\uea05"
      - "\uea06"
      - "\uea07"
      - "\uea08"
      - "\uea09"
      - "\uea10"
      - "\uea11"
      - "\uea12"
      - "\uea13"
    format: "<gradient:#B6F500:#3DDC84><bold>%speed% 🏃   |   %passive_num% %passive_icon%  |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#B6F500:#3DDC84><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#B6F500:#3DDC84><bold>%speed% 🏃   |   %passive_num% %passive_icon%</bold></gradient>"
  trickster:
    icons:
      passive_icon_true: "✔"
      passive_icon_false: "❌"
      active_ability: "\uec15"
      inactive_ability: "\uec18"
      inactive_cooldown: "\uec16"
      charged_cooldown: "\uec17"

    cooldown-animation:
      - "\uec14"
      - "\uec00"
      - "\uec01"
      - "\uec02"
      - "\uec03"
      - "\uec04"
      - "\uec05"
      - "\uec06"
      - "\uec07"
      - "\uec08"
      - "\uec09"
      - "\uec10"
      - "\uec11"
      - "\uec12"
      - "\uec13"
    format: "<gradient:#7C3AED:#F472B6><bold>%speed% 🏃   |   %passive_icon%   |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#7C3AED:#F472B6><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#7C3AED:#F472B6><bold>%speed% 🏃   |   %passive_icon%</bold></gradient>"
  leaper:
    icons:
      passive_icon: "✔"
      passive_icon_false: "❌"
      active_ability: "\ueb15"
      inactive_ability: "\ueb18"
      inactive_cooldown: "\ueb16"
      charged_cooldown: "\ueb17"

    cooldown-animation:
      - "\ueb14"
      - "\ueb00"
      - "\ueb01"
      - "\ueb02"
      - "\ueb03"
      - "\ueb04"
      - "\ueb05"
      - "\ueb06"
      - "\ueb07"
      - "\ueb08"
      - "\ueb09"
      - "\ueb10"
      - "\ueb11"
      - "\ueb12"
      - "\ueb13"
    format: "<gradient:#FDE047:#FFF3B0><bold>%speed% 🏃   |   %passive_icon%   |</bold></gradient> <white>%cooldown_icons% %ability_icon%</white>"
    inactive-passive-format: "<gradient:#FDE047:#FFF3B0><bold>%speed% 🏃</bold></gradient>"
    inactive-ability-format: "<gradient:#FDE047:#FFF3B0><bold>%speed% 🏃   |   %passive_icon%</bold></gradient>"

```


</details>


## Extra stuff
### PlaceHolderAPI:
If you use **PlaceholderAPI** for scoreboards, tablists, holograms, or GUIs, you can expose SpeedSMP stats:
- `%speedsmp_level%` – Returns the player's current speed level.
- `%speedsmp_style%` – Returns the player's current style, including legacy color codes.
- `%speedsmp_style_minimessage%` – Returns the player's current style using MiniMessage formatting.
- `%speedsmp_uncolored_style%` – Returns the player's current style without color codes.
- `%speedsmp_ultimate_cooldown%` – Returns the number of seconds remaining until the player's Ultimate ability is ready (returns `0` if ready).

### WorldGuard
If you use **WorldGuard** for regions, protecting areas, or setting up safe zones (like a Spawn or Hub), we provide a few custom flags you can manage:

- `allow-speedsmp-actionbar` — If set to `deny`, the SpeedSMP action bar will stop displaying in that region.
- `allow-speedsmp-modified-speed` — If set to `deny`, the bonus speed from your speed level will be disabled in that region.
- `allow-speedsmp-passive` — If set to `deny`, your passive ability will stop working in that area.
- `allow-speedsmp-ultimate` — If set to `deny`, you cannot execute your ultimate ability in that area.

## Need Help?

<p align="center">
  <a href="https://discord.com/users/759699209787146272">
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/master/assets/discord-abdulla.svg" alt="Discord abdulla12e84" width="200">
  </a>
  <a href="https://discord.com/users/897527051714707476">
    <img src="https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/master/assets/discord-mc7dz.svg" alt="Discord mc7dz" width="200">
  </a>
  <br>
  <sub><em>(Click either card to open their Discord profile)</em></sub>
</p>

<p align="center">
  <strong>Have questions, suggestions, or want to contact the developers directly? Add us on Discord!</strong>
</p>

<hr style="border: none; border-top: 1px solid #30363d; margin: 20px 0;">








