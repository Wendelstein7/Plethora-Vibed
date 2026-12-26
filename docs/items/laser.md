<!-- Generated from the code and src/docs/laser.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Frickin' laser beam

# Frickin' laser beam

<img src="../images/items/module_laser.png" alt="Frickin' laser beam" width="96">

The frickin' laser beam fires lasers, which hurt entities and break blocks.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_laser` | `plethora:laser` | 16 |

- **Hold right-click** to charge it, and let go to fire. After one and a half seconds it is at its strongest, and exactly
  on target. This needs no computer and no energy.
- Blocks which are broken by a laser drop their items.
- A laser lights TNT, and also nether portals if you hit the obsidian.
- Lasers do not break blocks on land where another mod does not allow you to, such as a claim of someone else.
- Blazes, magma cubes and zombified piglins like lasers: these heal them and make them stronger.

![A manipulator fires a laser at an ore](../images/pages/laser.png)

## Crafting

![Recipe: Iron Ingot, Any glass, Diamond, Book, weapon or tool with Flame or Fire Aspect](../images/recipes/module_laser.png)

The rows of the crafting grid, from top to bottom:

1. Iron Ingot, Iron Ingot, Iron Ingot
2. Any glass, Diamond, Book, weapon or tool with Flame or Fire Aspect
3. *empty*, *empty*, Iron Ingot

The book can also be any weapon or tool with Flame or Fire Aspect.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`fire`](#fire) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`fire`](#fire) |
| Turtle | Left or right upgrade | [`fire`](#fire) |
| Pocket computer | Back or top upgrade | [`fire`](#fire) |

## Example

Lets a turtle dig a tunnel, without needing a pickaxe.

```lua
-- Digs a tunnel in front of a turtle, and collects what it finds.
-- Needs a turtle with a frickin' laser beam and some fuel.
local LENGTH = 8 -- How many blocks to go forward
local YAW = 0 -- The direction the turtle looks in: 0 is south, 90 is west, 180 is north and 270 is east

-- In a turtle, each module is a peripheral with its own name
local laser = peripheral.find("plethora:laser") or error("This turtle has no laser", 0)

-- "dug" is how far we are, and "tries" is how often we shot at the block in front of us
local dug, tries = 0, 0
while dug < LENGTH do
  if turtle.detect() then
    -- There is a block in the way, so shoot at it. Some blocks never break, such as bedrock. Stop after 10 shots.
    tries = tries + 1
    if tries > 10 then error("This block is too hard", 0) end
    -- The numbers are: yaw, pitch (0 is straight ahead) and potency. 5 is the highest potency.
    laser.fire(YAW, 0, 5) -- Goes through three blocks of stone
    sleep(0.25) -- Give the laser some time to hit the block
  elseif turtle.forward() then
    dug, tries = dug + 1, 0
    -- The laser drops the blocks as items. Pick them up, until there is nothing left in front of us or below us.
    while turtle.suck() or turtle.suckDown() do end
  else
    -- There is no block, but the turtle did not move. Tell the player why.
    error("Can't move: " .. (turtle.getFuelLevel() == 0 and "out of fuel" or "something is in the way"), 0)
  end
end
print("Dug " .. dug .. " blocks")
```

[Open this program as a file](../examples/laser_drill.lua)

More programs with a laser: [laser turret](../examples/README.md#laser-turret) and
[ore blaster](../items/manipulator-mark-2.md#example).

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### fire

```lua
fire(yaw: number, pitch: number, potency: number)
```

Fire a laser in a direction.

**Parameters**

- `yaw` (`number`): The [horizontal direction](../guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch` (`number`): The [vertical direction](../guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.
- `potency` (`number`): How strong the laser is, from 0.5 to 5.

A laser does 4 damage (two hearts) for each unit of potency. A laser breaks a block if its potency is equal to
or higher than the [hardness](../reference/metadata-blocks.md) of the block. It then loses that much potency, and
continues with the rest. Stone has a hardness of 1.5, so a laser with a potency of 5 breaks three blocks of it.

This costs 10 [energy](../guide/energy.md) for each unit of potency.

```lua
-- Fire straight up
peripheral.find("manipulator").fire(0, -90, 1)
```

To aim at an entity, turn its position into angles:

```lua
local manipulator = peripheral.find("manipulator")
local target = manipulator.getMetaByName("Zombie")
if target then
  local x, y, z = target.x, target.y, target.z
  local yaw = math.deg(math.atan2(-x, z))
  local pitch = math.deg(-math.atan2(y, math.sqrt(x * x + z * z)))
  manipulator.fire(yaw, pitch, 2)
end
```

Gives the error "Potency out of range" if the potency is too low or high.

---

[← Introspection module](introspection.md) | [Index](../README.md) | [Kinetic augment →](kinetic.md)
