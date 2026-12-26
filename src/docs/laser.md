> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Frickin' laser beam](../../docs/items/laser.md).

The frickin' laser beam fires lasers, which hurt entities and break blocks.

## Features
- **Hold right-click** to charge it, and let go to fire. After one and a half seconds it is at its strongest, and exactly
  on target. This needs no computer and no energy.
- Blocks which are broken by a laser drop their items.
- A laser lights TNT, and also nether portals if you hit the obsidian.
- Lasers do not break blocks on land where another mod does not allow you to, such as a claim of someone else.
- Blazes, magma cubes and zombified piglins like lasers: these heal them and make them stronger.

![A manipulator fires a laser at an ore](../../docs/images/pages/laser.png)

## Crafting
The book can also be any weapon or tool with Flame or Fire Aspect.

## Where it fits

## Example
Lets a turtle dig a tunnel, without needing a pickaxe.

[laser_drill.lua](../../docs/examples/laser_drill.lua)

More programs with a laser: [laser turret](../../docs/examples/README.md#laser-turret) and
[ore blaster](../../docs/items/manipulator-mark-2.md#example).

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## fire
- `potency`: How strong the laser is, from 0.5 to 5.

A laser does 4 damage (two hearts) for each unit of potency. A laser breaks a block if its potency is equal to
or higher than the [hardness](../../docs/reference/metadata-blocks.md) of the block. It then loses that much potency, and
continues with the rest. Stone has a hardness of 1.5, so a laser with a potency of 5 breaks three blocks of it.

This costs 10 [energy](../../docs/guide/energy.md) for each unit of potency.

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
