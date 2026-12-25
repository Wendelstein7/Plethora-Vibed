[Plethora: Vibed docs](../README.md) › Examples

# Examples

These are complete programs, which are tested with every version of Plethora. Copy them to a computer to use them, or
change them into something else.

## Dashboard

Shows your health and food, the time, a radar, nearby mobs and ores, and the names of Plethora's blocks.

- **Needs:** a [neural interface](../items/neural-interface.md) with [overlay glasses](../items/glasses.md), a
  [block scanner](../items/scanner.md), an [entity sensor](../items/sensor.md) and an
  [introspection module](../items/introspection.md). Add a [clock](../items/clock.md) to see the time.
- **Program:** [`dashboard.lua`](dashboard.lua)

![An overlay with panels, a radar, and coloured boxes around ores](../images/dashboard.png)

## Ore finder

Shows ores through walls, with a list of what is nearby.

- **Needs:** a [neural interface](../items/neural-interface.md) with [overlay glasses](../items/glasses.md), a
  [block scanner](../items/scanner.md), an [entity sensor](../items/sensor.md) and an
  [introspection module](../items/introspection.md)
- **Program:** [`ore_xray.lua`](ore_xray.lua)

![Coloured boxes show where ores are inside a mountain](../images/ore_xray.png)

## Radar

Shows mobs on a round map, and their names in the world.

- **Needs:** a [neural interface](../items/neural-interface.md) with [overlay glasses](../items/glasses.md), an
  [entity sensor](../items/sensor.md) and an [introspection module](../items/introspection.md)
- **Program:** [`radar.lua`](radar.lua)

![A radar at the top right of the screen](../images/radar.png)

## Status display

Shows your health, food, armour and what you are holding.

- **Needs:** a [neural interface](../items/neural-interface.md) with [overlay glasses](../items/glasses.md), an
  [entity sensor](../items/sensor.md) and an [introspection module](../items/introspection.md)
- **Program:** [`status_hud.lua`](status_hud.lua)

![A panel with health and food](../images/status_hud.png)

## Jetpack

Hold space to fly in the direction you are looking, without ever taking fall damage.

- **Needs:** a [neural interface](../items/neural-interface.md) with a [kinetic augment](../items/kinetic.md), a
  [keyboard](../items/keyboard.md), an [entity sensor](../items/sensor.md) and an
  [introspection module](../items/introspection.md)
- **Program:** [`jetpack.lua`](jetpack.lua)

## Automatic eating

Eats something when you are hungry, starting with the best food you have.

- **Needs:** a [neural interface](../items/neural-interface.md) with an [introspection module](../items/introspection.md)
  and an [entity sensor](../items/sensor.md)
- **Program:** [`auto_eat.lua`](auto_eat.lua)

## Laser turret

Shoots nearby monsters with a laser.

- **Needs:** a [manipulator](../items/manipulator-mark-2.md) with an [entity sensor](../items/sensor.md) and a
  [frickin' laser beam](../items/laser.md)
- **Program:** [`turret.lua`](turret.lua)

## Door for certain players

Opens a door when one of the players on your list is close.

- **Needs:** a [manipulator](../items/manipulator-mark-1.md) with an [entity sensor](../items/sensor.md), and a
  [redstone integrator](../items/redstone-integrator.md) next to an iron door
- **Program:** [`sensor_door.lua`](sensor_door.lua)

## Small programs

The page of each item has a shorter program to begin with:

| Program | For |
| --- | --- |
| [Nearest ore](../items/scanner.md#example) | Block scanner |
| [Who comes and goes](../items/sensor.md#example) | Entity sensor |
| [Restocking your inventory](../items/introspection.md#example) | Introspection module |
| [Laser drill](../items/laser.md#example) | Frickin' laser beam, in a turtle |
| [Wool farm](../items/kinetic.md#example) | Kinetic augment, in a turtle |
| [Clock](../items/glasses.md#example) | Overlay glasses |
| [Stopwatch](../items/keyboard.md#example) | Keyboard and overlay glasses |
| [Time for bed](../items/clock.md#example) | Clock |
| [Weather station](../items/daylight-detector.md#example) | Daylight sensor |
| [Ode to Joy](../items/note-block.md#example) | Note block |
| [Low health warning](../items/neural-interface.md#example) | Neural interface with a speaker |
| [What is inside](../items/neural-connector.md#example) | Any neural interface |
| [Ripe crops](../items/manipulator-mark-1.md#example) | Manipulator with a block scanner |
| [Ore blaster](../items/manipulator-mark-2.md#example) | Manipulator with a block scanner and a laser |
| [Traffic light](../items/redstone-integrator.md#example) | Redstone integrator |

---

[← Energy](../guide/energy.md) | [Index](../README.md) | [Coming from the original →](../guide/original.md)
