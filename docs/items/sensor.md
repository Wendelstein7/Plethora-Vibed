<!-- Generated from the code and src/docs/sensor.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Entity sensor

# Entity sensor

<img src="../images/items/module_sensor.png" alt="Entity sensor" width="96">

The entity sensor finds players, mobs, dropped items and other entities. See
[the guide](../guide/scanner-and-sensor.md) for how positions work.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_sensor` | `plethora:sensor` | 16 |

- It reaches 16 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 32.
- **Hold it in either hand** to see nearby players and mobs through walls, without any computer.
- Together with an [introspection module](../items/introspection.md), it also tells you everything about yourself.

![Coloured lights show mobs behind a wall, while holding a sensor](../images/pages/sensor.png)

## Crafting

![Recipe: Eye of Ender, Rotten Flesh, Iron Ingot, Observer](../images/recipes/module_sensor.png)

The rows of the crafting grid, from top to bottom:

1. Eye of Ender, Rotten Flesh, Eye of Ender
2. Iron Ingot, Observer, Iron Ingot
3. Iron Ingot, Iron Ingot, Iron Ingot

![Recipe: Entity sensor, Nether Star, Netherite Ingot](../images/recipes/sensor_module_upgrade.png)

Anywhere in the crafting grid:

- Entity sensor
- Nether Star
- Netherite Ingot

The second recipe increases the level of the sensor by one, until it reaches 32 blocks.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |
| Turtle | Left or right upgrade | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |
| Pocket computer | Back or top upgrade | [`getMetaByID`](#getmetabyid), [`getMetaByName`](#getmetabyname), [`sense`](#sense) |

Turtles and pocket computers cannot hold a sensor with a higher level.

## Example

Tells you which players and mobs come and go. This works wherever the sensor is.

```lua
-- Tells you which players and mobs come and go.
-- Needs an entity sensor, in anything it fits in.

-- Look for the sensor in a manipulator, then in a turtle or pocket computer, and then in a neural interface
local sensor = peripheral.find("manipulator") or peripheral.find("plethora:sensor") or peripheral.wrap("back")
if not sensor or not sensor.sense then error("This program needs an entity sensor", 0) end

local RANGE = 5 -- In blocks

-- Everybody who was here the last time we looked. The key is the ID of the entity, and the value is its name.
local present = {}

while true do
  local seen = {} -- The same as "present", but for this time

  -- sense() returns a list of all entities nearby. These are players and mobs, but also items on the ground.
  for _, entity in ipairs(sensor.sense()) do
    -- x, y and z tell how far away the entity is in each direction. Together, they give the distance in a straight line.
    local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
    if distance <= RANGE and entity.key ~= "minecraft:item" then
      -- Two cows have the same name, but never the same ID. So use the ID to recognise them.
      seen[entity.id] = entity.displayName
      if not present[entity.id] then print(entity.displayName .. " is here") end
    end
  end

  -- Who was here the last time, but is not here now?
  for id, name in pairs(present) do
    if not seen[id] then print(name .. " has left") end
  end

  present = seen -- Remember this for the next time
  sleep(0.5)
end
```

[Open this program as a file](../examples/doorbell.lua)

More programs with a sensor: [radar](../examples/README.md#radar), [laser turret](../examples/README.md#laser-turret) and
[a door for certain players](../examples/README.md#door-for-certain-players).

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

If there are several matches, you get only one. If there are none, you get `nil`. You cannot search for the name on a
name tag: use `sense` and look at `displayName` instead.

---

[← Block scanner](scanner.md) | [Index](../README.md) | [Introspection module →](introspection.md)
