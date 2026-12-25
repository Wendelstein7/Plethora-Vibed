> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Entity sensor](../../docs/items/sensor.md).

The entity sensor finds players, mobs, dropped items and other entities. See
[the guide](../../docs/guide/scanner-and-sensor.md) for how positions work.

## Features
- It reaches 16 blocks in every direction. [Upgrading](../../docs/guide/scanner-and-sensor.md#upgrades) it increases this to at most 32.
- **Hold it in either hand** to see nearby players and mobs through walls, without any computer.
- Together with an [introspection module](../../docs/items/introspection.md), it also tells you everything about yourself.

![Coloured lights show mobs behind a wall, while holding a sensor](../../docs/images/pages/sensor.png)

## Crafting
The second recipe increases the level of the sensor by one, until it reaches 32 blocks.

## Where it fits
Turtles and pocket computers cannot hold a sensor with a higher level.

## Example
Tells you which players and mobs come and go. This works wherever the sensor is.

[doorbell.lua](../../docs/examples/doorbell.lua)

More programs with a sensor: [radar](../../docs/examples/README.md#radar), [laser turret](../../docs/examples/README.md#laser-turret) and
[a door for certain players](../../docs/examples/README.md#door-for-certain-players).

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## sense
Returns a list with a table for each entity, with its most important [metadata](../../docs/reference/metadata-entities.md). This
includes yourself, but not players in spectator mode.

This is free for a sensor without upgrades. Each level adds a cost of 40 [energy](../../docs/guide/energy.md).

```lua
local sensor = peripheral.find("manipulator")
for _, entity in ipairs(sensor.sense()) do
  print(entity.displayName, entity.x, entity.y, entity.z)
end
```

## getMetaByID
- `id`: The UUID of the entity. You get this from the `id` field of `sense`.

Returns `nil` if there is no such entity nearby (any more). Use this to follow one entity, as several can have the same
name.

## getMetaByName
- `name`: The name of a player, or the type of another entity: either its name (`"Sheep"`) or its ID (`"minecraft:sheep"`).

If there are several matches, you get only one. If there are none, you get `nil`. You cannot search for the name on a
name tag: use `sense` and look at `displayName` instead.
