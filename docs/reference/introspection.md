---
title: Introspection module
description: Read and change the inventory of a player.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Introspection module

The introspection module gives access to the inventory of a player.

- In a neural interface or pocket computer, that is the player who has it.
- In a manipulator, the module has to be bound to a player first: sneak and right-click while holding it. Do so again to
  remove the binding.

If the module is bound to a player who isn't on the server, `getInventory`, `getEquipment` and `getEnder` error with
"Player is not online".

## getID

```lua
getID(): string
```

Get your UUID, or that of the player the module is bound to.

**Returns** `string`

The ID of entities returned by [`sense`](../reference/sensor.md#sense) can be compared to this, for instance to ignore yourself.

## getName

```lua
getName(): string
```

Get your name, or that of the player the module is bound to.

**Returns** `string`

Returns the name of the player.

## getMetaOwner

```lua
getMetaOwner(): EntityMeta
```

Get metadata about yourself, or the player the module is bound to.

**Returns** [`EntityMeta`](../reference/metadata-entities.md#entitymeta)

Needs an **entity sensor as well** as an introspection module. See [entity metadata](../reference/metadata-entities.md) for
everything it returns.

```lua
local me = peripheral.wrap("back").getMetaOwner()
print(("Health: %d/%d"):format(me.health, me.maxHealth))
print("Food: " .. me.food.hunger)
```

## getInventory

```lua
getInventory(): Inventory
```

Get your inventory, including the hotbar.

**Returns** [`Inventory`](../reference/introspection.md#inventory)

Slots 1 to 9 are the hotbar, and 10 to 36 the rest. Returns an [inventory](#inventory).

## getEquipment

```lua
getEquipment(): Inventory
```

Get the items you are holding and wearing.

**Returns** [`Inventory`](../reference/introspection.md#inventory)

Returns an [inventory](#inventory) with these slots:

| Slot | Contains |
| --- | --- |
| 1 | Main hand |
| 2 | Off hand |
| 3 | Boots |
| 4 | Leggings |
| 5 | Chestplate |
| 6 | Helmet |

## getEnder

```lua
getEnder(): Inventory
```

Get your ender chest.

**Returns** [`Inventory`](../reference/introspection.md#inventory)

Returns an [inventory](#inventory) with 27 slots.

## Inventory

These methods are the same as those of a [chest in CC: Tweaked](https://tweaked.cc/generic_peripheral/inventory.html),
with the addition of `consume` and `drop`.

Methods: [`consume`](#inventoryconsume), [`drop`](#inventorydrop), [`getItemDetail`](#inventorygetitemdetail), [`getItemLimit`](#inventorygetitemlimit), [`list`](#inventorylist), [`pullItems`](#inventorypullitems), [`pushItems`](#inventorypushitems), [`size`](#inventorysize)

### Inventory.size

```lua
size(): integer
```

Get the number of slots in this inventory.

**Returns** `integer`

Returns 36 for the inventory of a player, 27 for their ender chest and 6 for their equipment.

### Inventory.list

```lua
list(): table
```

Get all items in this inventory, as a table with an entry for each slot which is not empty.

**Returns** `table`

Each entry has a `name` and a `count`. As empty slots are skipped, use `pairs` rather than `ipairs`:

```lua
local inventory = peripheral.wrap("back").getInventory()
for slot, item in pairs(inventory.list()) do
  print(slot, item.count, item.name)
end
```

### Inventory.getItemDetail

```lua
getItemDetail(slot: integer): ItemDetails|nil
```

Get detailed information about an item.

**Parameters**

- `slot` (`integer`): The number of the slot, starting at 1.

**Returns** [`ItemDetails`](../reference/metadata-items.md#itemdetails) or `nil`

Returns `nil` if the slot is empty. See [item details](../reference/metadata-items.md) for everything it returns.

### Inventory.getItemLimit

```lua
getItemLimit(slot: integer): integer
```

Get the maximum number of items which fit in a slot.

**Parameters**

- `slot` (`integer`): The number of the slot, starting at 1.

**Returns** `integer`

This depends on the item in the slot: a sword has a limit of 1.

### Inventory.pushItems

```lua
pushItems(toName: string, fromSlot: integer[, limit: integer[, toSlot: integer]]): integer
```

Move items to another inventory. Returns the number of items moved.

**Parameters**

- `toName` (`string`): The name of the inventory to move the items to. This has to be a peripheral which is attached to the same computer.
- `fromSlot` (`integer`): The slot to take the items from.
- `limit` (`integer`, optional): The largest number of items to move. The whole stack by default.
- `toSlot` (`integer`, optional): The slot to put the items in. Any slot by default.

**Returns** `integer`

Errors with "Target '…' does not exist" if there is no such inventory.

```lua
-- Put all cobblestone in the chest on top of the computer
local inventory = peripheral.find("manipulator").getInventory()
for slot, item in pairs(inventory.list()) do
  if item.name == "minecraft:cobblestone" then
    inventory.pushItems("top", slot)
  end
end
```

### Inventory.pullItems

```lua
pullItems(fromName: string, fromSlot: integer[, limit: integer[, toSlot: integer]]): integer
```

Move items from another inventory into this one. Returns the number of items moved.

**Parameters**

- `fromName` (`string`): The name of the inventory to take the items from. This has to be a peripheral which is attached to the same computer.
- `fromSlot` (`integer`): The slot to take the items from.
- `limit` (`integer`, optional): The largest number of items to move. The whole stack by default.
- `toSlot` (`integer`, optional): The slot to put the items in. Any slot by default.

**Returns** `integer`

Errors with "Source '…' does not exist" if there is no such inventory.

### Inventory.consume

```lua
consume(slot: integer): boolean
```

Eat or drink an item. Returns whether this is possible.

**Parameters**

- `slot` (`integer`): The number of the slot, starting at 1.

**Returns** `boolean`

Returns `false` if this is not something you can eat or drink. This happens at once, without the usual waiting. Not
available for equipment.

### Inventory.drop

```lua
drop(slot: integer[, limit: integer[, direction: string]]): integer
```

Drop an item on the ground. Returns the number of items dropped.

**Parameters**

- `slot` (`integer`): The number of the slot, starting at 1.
- `limit` (`integer`, optional): The largest number of items to move. The whole stack by default.
- `direction` (`string`, optional): Where to drop it: `"forward"`, `"backward"`, or a side such as `"up"` or `"north"`. By default it is dropped on the spot.

**Returns** `integer`

Items are dropped at the player or manipulator which the module is in. Returns 0 if the slot is empty. Not available for
equipment.
