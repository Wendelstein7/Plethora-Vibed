---
title: Frickin' laser beam
description: Fire lasers at entities and blocks.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Frickin' laser beam

The frickin' laser beam. It fires lasers, which hurt entities and break blocks.

## fire

```lua
fire(yaw: number, pitch: number, potency: number)
```

Fire a laser in a direction.

**Parameters**

- `yaw` (`number`): The [horizontal direction](../guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch` (`number`): The [vertical direction](../guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.
- `potency` (`number`): How strong the laser is, from 0.5 to 5.

A laser does 4 damage (two hearts) for each unit of potency. It breaks a block if its potency is at least the
[hardness](../reference/metadata-blocks.md) of that block, and then goes on with that much less potency. Stone has a hardness
of 1.5, so a laser with a potency of 5 breaks three blocks of it.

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

Errors with "Potency out of range" if the potency is too low or high.
