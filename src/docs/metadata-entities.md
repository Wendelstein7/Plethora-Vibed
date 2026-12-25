> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Entity metadata](../../docs/reference/metadata-entities.md).

This is what [`sense`](../../docs/items/sensor.md#sense), [`getMetaByID`](../../docs/items/sensor.md#getmetabyid),
[`getMetaByName`](../../docs/items/sensor.md#getmetabyname) and [`getMetaOwner`](../../docs/items/introspection.md#getmetaowner) return.

A field is missing if it does not apply to an entity, so always check for `nil`. Angles are in degrees and speeds in
blocks per tick.

`heldItem`, `offhandItem` and the pieces of armour are objects. Call `getMetadata()` on them to get their
[item details](../../docs/reference/metadata-items.md).

## ScannedEntity
Every entity. This is also everything that `sense` returns: use `getMetaByID` to get the rest.

- `id` (string): Its UUID, which is different for every entity.
- `key` (string): The ID of its type, such as `"minecraft:sheep"`.
- `name` (string): The name of its type, such as `"Sheep"`, or the name of a player.
- `displayName` (string): The name given with a name tag, or otherwise the same as `name`.
- `x` (number): How far to the east its eyes are, seen from the sensor.
- `y` (number): How far up its eyes are, seen from the sensor.
- `z` (number): How far to the south its eyes are, seen from the sensor.
- `yaw` (number): The horizontal direction it looks in, from -180 to 180.
- `pitch` (number): The vertical direction it looks in, from -90 (up) to 90 (down).
- `motionX` (number): Its speed. For players, this does not include walking, so use `deltaPosX` for them.
- `motionY` (number): See `motionX`.
- `motionZ` (number): See `motionX`.
- `deltaPosX` (number): How far it really moved in the last tick. Use this for players, as it includes walking.
- `deltaPosY` (number): See `deltaPosX`.
- `deltaPosZ` (number): See `deltaPosX`.

## EntityMeta
extends ScannedEntity

- `withinBlock.x` (number): Where in its block the entity's eyes are, from 0 to 1.
- `withinBlock.y` (number): See `withinBlock.x`.
- `withinBlock.z` (number): See `withinBlock.x`.

### Mobs and players
- `health` (number): Its health. A heart is 2.
- `maxHealth` (number): The highest health it can have.
- `absorption` (number): Its extra (yellow) hearts.
- `armor.helmet` (Item): What it wears on its head. This can also be a neural interface.
- `armor.chestplate` (Item): What it wears on its body.
- `armor.leggings` (Item): What it wears on its legs.
- `armor.boots` (Item): What it wears on its feet.
- `heldItem` (Item): What it holds in its main hand.
- `offhandItem` (Item): What it holds in its other hand.
- `trinkets` (table): What it wears in the slots of Trinkets Updated, by group, slot and number. For example, `trinkets.head.face[1]` is a neural interface. Without that mod, this table is empty.
- `potionEffects` (string[]): The names of its effects, such as `"Speed"`.
- `isAirborne` (boolean): Whether it is off the ground.
- `isAlive` (boolean): Whether it is alive.
- `isBurning` (boolean): Whether it is on fire.
- `isChild` (boolean): Whether it is a baby.
- `isDead` (boolean): Whether it is dying.
- `isElytraFlying` (boolean): Whether it is flying with elytra.
- `isInWater` (boolean): Whether it is in water.
- `isOnLadder` (boolean): Whether it is on a ladder or something else it can climb.
- `isRiding` (boolean): Whether it is riding something.
- `isSleeping` (boolean): Whether it is asleep.
- `isSneaking` (boolean): Whether it is sneaking.
- `isSprinting` (boolean): Whether it is sprinting.
- `isWet` (boolean): Whether it is in water or in the rain.

### Players
- `food.hunger` (integer): How much food they have, from 0 to 20.
- `food.saturation` (number): A hidden reserve. Players lose this first, and only then food.
- `food.hungry` (boolean): Whether they can eat.
- `heldItemSlot` (integer): The selected slot of the hotbar, from 0 to 8. Add 1 to use it with an inventory.

### Dropped items
- `item` (ItemDetails): The [details](../../docs/reference/metadata-items.md) of the item.

### Sheep
- `woolColour` (string): The colour of its wool, such as `"light_blue"`. Also available as `woolColor`.
- `woolColor` (string): See `woolColour`.
