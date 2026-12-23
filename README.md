<img src="assets/icon.png" width="128" alt="">

# EasyTakeoff

[![Build](https://github.com/Axenavi/EasyTakeoff/actions/workflows/build.yml/badge.svg)](https://github.com/Axenavi/EasyTakeoff/actions/workflows/build.yml)

A Paper plugin that lets players launch into elytra flight from the ground with a firework rocket. No jumping off cliffs needed.

## How it works

Stand on the ground wearing an elytra and use a rocket while looking at the air. The plugin pushes you up, opens the elytra and boosts you with the rocket.

Using a rocket on a block still places it as normal. Nothing happens if the elytra is worn out or there is a ceiling less than four blocks above your feet.

## Requirements

- Paper 1.21.4 or newer (tested on 1.21.4, 26.3 and 26.4.1)
- Java 21 for Paper 1.21, or Java 25 for Paper 26

## Install

1. Download the `EasyTakeoff` jar from the [latest release](https://github.com/Axenavi/EasyTakeoff/releases/latest).
2. Copy it into your server's `plugins` folder.
3. Restart the server.

To build and test it yourself, run `mvn package`. The jar is created in `target`.

## Configuration

Edit `plugins/EasyTakeoff/config.yml`, then run `/easytakeoff reload`:

| Setting | Default | What it does |
| --- | --- | --- |
| `launch-power` | `0.8` | How hard the player is pushed off the ground, from `0.3` to `3.0`. |
| `require-sneaking` | `false` | Only take off while sneaking. |
| `use-rocket` | `true` | Whether taking off uses up the rocket. Creative mode never does. |
| `disabled-worlds` | none | Worlds where this is turned off. |
| `check-for-updates` | `true` | Looks for a newer version when the server starts. |

## Permission

`easytakeoff.use` lets a player take off from the ground. Everyone has it by default.

## Command

| Command | Permission | Default | What it does |
| --- | --- | --- | --- |
| `/easytakeoff reload` | `easytakeoff.reload` | Operators | Applies changes to `config.yml` without a restart. If the file has a mistake, the old settings stay. |

## Update notices

On startup, the plugin looks at this repository's latest release page. If there is a newer version, it says so in the console and to players with `easytakeoff.update` (operators by default). It never downloads anything.

## Statistics

This plugin uses [bStats](https://bstats.org/plugin/bukkit/EasyTakeoff/36210) to count anonymously how many servers run it. To turn that off for all your plugins, set `enabled` to `false` in `plugins/bStats/config.yml`.

## License

[MIT](LICENSE)
