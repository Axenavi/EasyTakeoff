# EasyTakeoff

A Paper plugin that lets players launch into elytra flight from the ground with a firework rocket. No jumping off cliffs needed.

## How it works

Stand on the ground wearing an elytra and use a rocket while looking at the air. The plugin pushes you up, opens the elytra and boosts you with the rocket.

Using a rocket on a block still places it as normal. Nothing happens if the elytra is worn out or there is a ceiling less than four blocks above your feet.

## Requirements

- Paper 1.21.4 or newer (tested on 1.21.4, 26.3 and 26.4.1)
- Java 21 for Paper 1.21, or Java 25 for Paper 26

## Install

1. Download `EasyTakeoff-1.0.0.jar` from the [latest release](https://github.com/Axenavi/EasyTakeoff/releases/latest).
2. Copy it into your server's `plugins` folder.
3. Restart the server.

To build it yourself, run `mvn package`. The jar is created in `target`.

## Configuration

Edit `plugins/EasyTakeoff/config.yml`, then restart the server:

| Setting | Default | What it does |
| --- | --- | --- |
| `launch-power` | `0.8` | How hard the player is pushed off the ground, from `0.3` to `3.0`. |
| `require-sneaking` | `false` | Only take off while sneaking. |
| `use-rocket` | `true` | Whether taking off uses up the rocket. Creative mode never does. |
| `disabled-worlds` | none | Worlds where this is turned off. |

## Permission

`easytakeoff.use` lets a player take off from the ground. Everyone has it by default.

## License

[MIT](LICENSE)
