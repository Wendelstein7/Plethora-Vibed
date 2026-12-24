---
title: Entity sensor
description: Find and inspect players, mobs and items.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Entity sensor

![Entity sensor](../public/images/items/module_sensor.png)

The entity sensor finds players, mobs, dropped items and other entities. See
[the guide](../guide/scanner-and-sensor.md) for how positions work.

## Features

| | |
| --- | --- |
| Name of the item | `plethora:module_sensor` |
| Name of the module | `plethora:sensor` |
| Stacks up to | 16 |

- It reaches 16 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 32.
- **Hold it in either hand** to see nearby players and mobs through walls, without any computer.
- Together with an [introspection module](../items/introspection.md), it also tells you everything about yourself.

![Coloured lights show mobs behind a wall, while holding a sensor](../public/images/pages/sensor.png)

## Crafting

![Recipe: Eye of Ender, Rotten Flesh, Iron Ingot, Observer](../public/images/recipes/module_sensor.png)

| | | |
| :---: | :---: | :---: |
| Eye of Ender | Rotten Flesh | Eye of Ender |
| Iron Ingot | Observer | Iron Ingot |
| Iron Ingot | Iron Ingot | Iron Ingot |

Anywhere in the grid:

- Entity sensor
- Nether Star
- Netherite Ingot

![Recipe: Entity sensor, Nether Star, Netherite Ingot](../public/images/recipes/sensor_module_upgrade.png)

The second recipe increases the level of the sensor by one, until it reaches 32 blocks.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |
| Turtle | Left or right upgrade | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |
| Pocket computer | Back or top upgrade | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |

Turtles and pocket computers can not hold a sensor with a higher level.

## Example

Tells you which players and mobs come and go. This works wherever the sensor is.

```lua
-- Tells you which players and mobs come and go.
-- Needs an entity sensor, in anything it fits in.
local sensor = peripheral.find("manipulator") or peripheral.find("plethora:sensor") or peripheral.wrap("back")
if not sensor or not sensor.sense then error("This program needs an entity sensor", 0) end

local RANGE = 5
local present = {}

while true do
  local seen = {}
  for _, entity in ipairs(sensor.sense()) do
    local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
    if distance <= RANGE and entity.key ~= "minecraft:item" then
      seen[entity.id] = entity.displayName
      if not present[entity.id] then print(entity.displayName .. " is here") end
    end
  end

  for id, name in pairs(present) do
    if not seen[id] then print(name .. " has left") end
  end
  present = seen
  sleep(0.5)
end
```

[Download this program](../examples/doorbell.lua)

More programs with a sensor: [radar](../guide/examples.md#radar), [laser turret](../guide/examples.md#laser-turret) and
[a door for certain players](../guide/examples.md#door-for-certain-players).

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### sense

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

### getMetaByID

```lua
getMetaByID(id: string): EntityMeta|nil
```

Get metadata about a nearby entity, by its UUID.

**Parameters**

- `id` (`string`): The UUID of the entity. You get this from the `id` field of `sense`.

**Returns** [`EntityMeta`](../reference/metadata-entities.md#entitymeta) or `nil`

Returns `nil` if there is no such entity nearby (any more). Use this to follow one entity, as several can have the same
name.

### getMetaByName

```lua
getMetaByName(name: string): EntityMeta|nil
```

Get metadata about a nearby entity, by its name.

**Parameters**

- `name` (`string`): The name of a player, or the type of another entity: either its name (`"Sheep"`) or its ID (`"minecraft:sheep"`).

**Returns** [`EntityMeta`](../reference/metadata-entities.md#entitymeta) or `nil`

Returns one of them if there are several, or `nil` if there are none. Names given with a name tag do not work here: use
`sense` and look at `displayName` instead.
