The entity sensor finds players, mobs, dropped items and other entities. See
[the guide](../guide/scanner-and-sensor.md) for how positions work.

It reaches 16 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 32.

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
