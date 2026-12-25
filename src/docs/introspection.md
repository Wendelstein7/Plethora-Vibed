> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Introspection module](../../docs/items/introspection.md).

The introspection module gives access to the inventory of a player, including their ender chest and what they wear.

## Features
- **Right-click** with it to open your ender chest, wherever you are.
- **Sneak and right-click** to bind it to yourself, which it needs in a manipulator. Sneak and right-click again
  to remove the binding. A bound module glows, and shows the name of its player.
- Together with an [entity sensor](../../docs/items/sensor.md), it also tells you your health, food and much more.

## Crafting

## Where it fits
- In a neural interface or pocket computer, it gives access to the player who has it.
- In a manipulator, it gives access to the player it is bound to. Without a binding, it does nothing there.
- Turtles and pocket computers cannot hold a bound module.
- `getMetaOwner` needs an entity sensor in the same place, so it does not work in a pocket computer.

If the module is bound to a player who is not on the server, `getInventory`, `getEquipment` and `getEnder` give the error
"Player is not online".

## Example
Moves junk out of your inventory while you play, and gives you new torches.

[restock.lua](../../docs/examples/restock.lua)

More programs with an introspection module: [status display](../../docs/examples/README.md#status-display) and
[automatic eating](../../docs/examples/README.md#automatic-eating).

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## getID
The ID of entities returned by [`sense`](../../docs/items/sensor.md#sense) can be compared to this, for instance to ignore yourself.

## getName
Returns the name of the player.

## getMetaOwner
Needs an **entity sensor as well** as an introspection module. See [entity metadata](../../docs/reference/metadata-entities.md) for
everything it returns.

```lua
local me = peripheral.wrap("back").getMetaOwner()
print(("Health: %d/%d"):format(me.health, me.maxHealth))
print("Food: " .. me.food.hunger)
```

## getInventory
Slots 1 to 9 are the hotbar, and 10 to 36 the rest. Returns an [inventory](#inventory).

## getEquipment
Returns an [inventory](#inventory) with these slots:

| Slot | Contains |
| --- | --- |
| 1 | Main hand |
| 2 | Off hand |
| 3 | Boots |
| 4 | Leggings |
| 5 | Chestplate |
| 6 | Helmet, or a neural interface in the helmet slot |

## getEnder
Returns an [inventory](#inventory) with 27 slots.

## Inventory
These methods are the same as those of a [chest in CC: Tweaked](https://tweaked.cc/generic_peripheral/inventory.html),
with the addition of `consume` and `drop`.

## Inventory.size
Returns 36 for the inventory of a player, 27 for their ender chest and 6 for their equipment.

## Inventory.list
Each entry has a `name` and a `count`. As empty slots are skipped, use `pairs` rather than `ipairs`:

```lua
local inventory = peripheral.wrap("back").getInventory()
for slot, item in pairs(inventory.list()) do
  print(slot, item.count, item.name)
end
```

## Inventory.getItemDetail
Returns `nil` if the slot is empty. See [item details](../../docs/reference/metadata-items.md) for everything it returns.

## Inventory.getItemLimit
This depends on the item in the slot: a sword has a limit of 1.

## Inventory.pushItems
- `toName`: The name of the inventory to move the items to. This has to be a peripheral which is attached to the same computer.
- `fromSlot`: The slot to take the items from.
- `toSlot`: The slot to put the items in. Any slot by default.

Gives the error "Target '…' does not exist" if there is no such inventory.

```lua
-- Put all cobblestone in the chest on top of the computer
local inventory = peripheral.find("manipulator").getInventory()
for slot, item in pairs(inventory.list()) do
  if item.name == "minecraft:cobblestone" then
    inventory.pushItems("top", slot)
  end
end
```

## Inventory.pullItems
- `fromName`: The name of the inventory to take the items from. This has to be a peripheral which is attached to the same computer.
- `fromSlot`: The slot to take the items from.
- `toSlot`: The slot to put the items in. Any slot by default.

Gives the error "Source '…' does not exist" if there is no such inventory.

## Inventory.consume
Returns `false` if this is not something you can eat or drink. This happens at once, without the usual waiting. Not
available for equipment.

## Inventory.drop
- `direction`: Where to drop it: `"forward"`, `"backward"`, or a side such as `"up"` or `"north"`. By default it is dropped on the spot.

Items are dropped at the player or manipulator which the module is in. Returns 0 if the slot is empty. Not available for
equipment.
