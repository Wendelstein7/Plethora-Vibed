[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Scanner and sensor

# Scanner and sensor

The [block scanner](../items/scanner.md) and [entity sensor](../items/sensor.md) tell you what is around you. This guide
explains the numbers they give you.

## Positions

All positions are **relative**: they tell you how far away something is, and not its coordinates in the world.

- `x` is the distance to the **east**, or to the west if it is negative.
- `y` is the distance **up**, or down if it is negative.
- `z` is the distance to the **south**, or to the north if it is negative.

```lua
local manipulator = peripheral.find("manipulator")
local above = manipulator.getBlockMeta(0, 1, 0)
print("Above the manipulator is " .. above.displayName)
```

What they are relative to depends on what you use:

| | Blocks | Entities |
| --- | --- | --- |
| Manipulator or turtle | The block itself | The middle of the block |
| Neural interface | The block your **eyes** are in | Your eyes |
| Pocket computer | The block your **feet** are in | Your feet |

So the block you are standing on is at `0, -2, 0` with a neural interface, and at `0, -1, 0` with a pocket computer.

The position of an entity is also that of its eyes.

## Directions

Directions are two angles, in degrees:

- **Yaw** is the horizontal direction: 0 is south, 90 is west, 180 is north and -90 is east.
- **Pitch** is the vertical direction: -90 is straight up, 0 is level and 90 is straight down.

These are the same as in Minecraft's F3 screen. To look or shoot at something, turn its position into angles:

```lua
local function aim(x, y, z)
  local yaw = math.deg(math.atan2(-x, z))
  local pitch = math.deg(-math.atan2(y, math.sqrt(x * x + z * z)))
  return yaw, pitch
end

-- Look at the closest sheep
local ni = peripheral.wrap("back")
local sheep = ni.getMetaByName("Sheep")
if sheep then ni.look(aim(sheep.x, sheep.y, sheep.z)) end
```

## Following an entity

`sense` gives a new list each time. Remember the `id` of an entity to find it again:

```lua
local sensor = peripheral.find("manipulator")
local target = sensor.sense()[1]

while target do
  target = sensor.getMetaByID(target.id)
  if target then print(target.name, target.health) end
  sleep(0.5)
end
print("It is gone")
```

## Range

| | Without upgrades | At most |
| --- | --- | --- |
| Block scanner | 8 blocks | 16 blocks |
| Entity sensor | 16 blocks | 32 blocks |

This is the distance in each direction, so the area is a cube.

## Upgrades

Combine a scanner or sensor with a nether star and a netherite ingot to increase its level. Each level adds half of what
is left until the largest range: a scanner reaches 12 blocks at level 1, 14 at level 2 and 15 at level 3.

Using `scan` or `sense` then costs [energy](../guide/energy.md), which limits how often you can do so. Turtles and pocket
computers can not hold a scanner or sensor with a higher level.

## Doing this quickly

- Don't call `getBlockMeta` for every block. A single `scan` is much faster, and has the name and state of all blocks.
- The number of blocks grows quickly with the range: 4913 for 8 blocks, but 35937 for 16.
- Each call takes at least one tick (1/20th of a second), so more than 20 per second is not possible one after another.

---

[← Getting started](getting-started.md) | [Index](../README.md) | [Using a neural interface →](neural-interface.md)
