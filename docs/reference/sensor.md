---
title: Entity sensor
description: Find and inspect players, mobs and items.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Entity sensor

The entity sensor finds players, mobs, dropped items and other entities. See
[the guide](../guide/scanner-and-sensor.md) for how positions work.

It reaches 16 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 32.

## sense

```lua
sense(): ScannedEntity[]
```

Get all entities nearby.

**Returns** [`ScannedEntity[]`](../reference/metadata-entities.md#scannedentity)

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

```lua
getMetaByID(id: string): EntityMeta|nil
```

Get metadata about a nearby entity, by its UUID.

**Parameters**

- `id` (`string`): The UUID of the entity. You get this from the `id` field of `sense`.

**Returns** [`EntityMeta`](../reference/metadata-entities.md#entitymeta) or `nil`

Returns `nil` if there is no such entity nearby (any more). Use this to follow one entity, as several can have the same
name.

## getMetaByName

```lua
getMetaByName(name: string): EntityMeta|nil
```

Get metadata about a nearby entity, by its name.

**Parameters**

- `name` (`string`): The name of a player, or the type of another entity: either its name (`"Sheep"`) or its ID (`"minecraft:sheep"`).

**Returns** [`EntityMeta`](../reference/metadata-entities.md#entitymeta) or `nil`

Returns one of them if there are several, or `nil` if there are none. Names given with a name tag do not work here: use
`sense` and look at `displayName` instead.
