The entity sensor finds players, mobs, dropped items and other entities. See
[the guide](../guide/scanner-and-sensor.md) for how positions work.

## Features
- It reaches 16 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 32.
- **Hold it in either hand** to see nearby players and mobs through walls, without any computer.
- Together with an [introspection module](../items/introspection.md), it also tells you everything about yourself.

![Coloured lights show mobs behind a wall, while holding a sensor](../public/images/pages/sensor.png)

## Crafting
The second recipe increases the level of the sensor by one, until it reaches 32 blocks.

## Where it fits
Turtles and pocket computers can not hold a sensor with a higher level.

## Example
Tells you which players and mobs come and go. This works wherever the sensor is.

<<< @/examples/doorbell.lua

More programs with a sensor: [radar](../guide/examples.md#radar), [laser turret](../guide/examples.md#laser-turret) and
[a door for certain players](../guide/examples.md#door-for-certain-players).

## Lua methods
The [methods of all modules](../reference/modules.md) are available as well.

## sense
Returns a list with a table for each entity, with its most important [metadata](../reference/metadata-entities.md). This
includes yourself, but not players in spectator mode.

This is free for a sensor without upgrades. Each level adds a cost of 40 [energy](../guide/energy.md).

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

Returns one of them if there are several, or `nil` if there are none. Names given with a name tag do not work here: use
`sense` and look at `displayName` instead.
