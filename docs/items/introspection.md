<!-- Generated from the code and src/docs/introspection.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Introspection module

# Introspection module

<img src="../images/items/module_introspection.png" alt="Introspection module" width="96">

The introspection module gives access to the inventory of a player, including their ender chest and what they wear.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_introspection` | `plethora:introspection` | 16 |

- **Right-click** with it to open your ender chest, wherever you are.
- **Sneak and right-click** to bind it to yourself, which it needs in a manipulator. Sneak and right-click again
  to remove the binding. A bound module glows, and shows the name of its player.
- Together with an [entity sensor](../items/sensor.md), it also tells you your health, food and much more.

## Crafting

![Recipe: Gold Ingot, Ender Chest, Diamond Helmet](../images/recipes/module_introspection.png)

The rows of the crafting grid, from top to bottom:

1. Gold Ingot, Ender Chest, Gold Ingot
2. Ender Chest, Diamond Helmet, Ender Chest
3. Gold Ingot, Ender Chest, Gold Ingot

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`getEnder`](#getender), [`getEquipment`](#getequipment), [`getID`](#getid), [`getInventory`](#getinventory), [`getName`](#getname) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`getEnder`](#getender), [`getEquipment`](#getequipment), [`getID`](#getid), [`getInventory`](#getinventory), [`getName`](#getname) |
| Turtle | Left or right upgrade | Nothing |
| Pocket computer | Back or top upgrade | [`getEnder`](#getender), [`getEquipment`](#getequipment), [`getID`](#getid), [`getInventory`](#getinventory), [`getName`](#getname) |

- In a neural interface or pocket computer, it gives access to the player who has it.
- In a manipulator, it gives access to the player it is bound to. Without a binding, it does nothing there.
- Turtles and pocket computers cannot hold a bound module.
- `getMetaOwner` needs an entity sensor in the same place, so it does not work in a pocket computer.

If the module is bound to a player who is not on the server, `getInventory`, `getEquipment` and `getEnder` give the error
"Player is not online".

## Example

Moves junk out of your inventory while you play, and gives you new torches.

```lua
-- Puts junk from your inventory in a chest, and gives you new torches when you run out.
-- Needs a manipulator with an introspection module which is bound to you, and a chest on top of the computer.
local CHEST = "top" -- The side of the computer the chest is on
-- The items to put away. Add your own to this table.
local JUNK = { ["minecraft:cobblestone"] = true, ["minecraft:dirt"] = true, ["minecraft:rotten_flesh"] = true }
-- The item you always want to have, and how many of it
local WANTED, AMOUNT = "minecraft:torch", 32

local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)
local chest = peripheral.wrap(CHEST) or error("There is no chest", 0)

-- Moves items between your inventory and the chest, once.
local function restock()
  local inventory = manipulator.getInventory()

  -- First, put away the junk. Also count how many torches you have.
  local count = 0
  -- list() has the name and count of the item in each slot. It skips empty slots, so use pairs and not ipairs.
  for slot, item in pairs(inventory.list()) do
    if JUNK[item.name] then inventory.pushItems(CHEST, slot) end -- Moves the whole stack to the chest
    if item.name == WANTED then count = count + item.count end
  end

  -- Then look for torches in the chest, until you have enough
  for slot, item in pairs(chest.list()) do
    if item.name == WANTED and count < AMOUNT then
      -- The last number is the most items to move. pullItems returns how many it really moved, which can be less.
      count = count + inventory.pullItems(CHEST, slot, AMOUNT - count)
    end
  end
end

while true do
  -- This fails while you're not on the server, so just try again later.
  -- pcall runs the function, but an error does not stop the program. "ok" is false if there was an error.
  local ok, message = pcall(restock)
  if not ok then print(message) end
  sleep(5)
end
```

[Open this program as a file](../examples/restock.lua)

More programs with an introspection module: [status display](../examples/README.md#status-display) and
[automatic eating](../examples/README.md#automatic-eating).

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### getID

```lua
getID(): string
```

Get your UUID, or that of the player the module is bound to.

**Returns** `string`

The ID of entities returned by [`sense`](../items/sensor.md#sense) can be compared to this, for instance to ignore yourself.

### getName

```lua
getName(): string
```

Get your name, or that of the player the module is bound to.

**Returns** `string`

Returns the name of the player.

### getMetaOwner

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

### getInventory

```lua
getInventory(): Inventory
```

Get your inventory, including the hotbar.

**Returns** [`Inventory`](../items/introspection.md#inventory)

Slots 1 to 9 are the hotbar, and 10 to 36 the rest. Returns an [inventory](#inventory).

### getEquipment

```lua
getEquipment(): Inventory
```

Get the items you are holding and wearing.

**Returns** [`Inventory`](../items/introspection.md#inventory)

Returns an [inventory](#inventory) with these slots:

| Slot | Contains |
| --- | --- |
| 1 | Main hand |
| 2 | Off hand |
| 3 | Boots |
| 4 | Leggings |
| 5 | Chestplate |
| 6 | Helmet, or a neural interface in the helmet slot |

### getEnder

```lua
getEnder(): Inventory
```

Get your ender chest.

**Returns** [`Inventory`](../items/introspection.md#inventory)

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

Gives the error "Source '…' does not exist" if there is no such inventory.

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

---

[← Entity sensor](sensor.md) | [Index](../README.md) | [Frickin' laser beam →](laser.md)
