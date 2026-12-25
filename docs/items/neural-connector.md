<!-- Generated from the code and src/docs/neural-connector.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Neural connector

# Neural connector

<img src="../images/items/neural_connector.png" alt="Neural connector" width="96">

The neural connector opens the screen of the [neural interface](../items/neural-interface.md) you are wearing.

## Features

| Name of the item | Stacks up to |
| --- | --- |
| `plethora:neural_connector` | 1 |

- **Right-click** while holding it to open the screen. This also turns on the computer if it is off.
- The screen shows the terminal, along with the slots for modules, speakers and modems.
- You do not need it to keep programs running, so you can leave it at home afterwards.

![The screen of a neural interface, after running the program below](../images/pages/neural-connector.png)

## Crafting

![Recipe: Redstone Dust, Iron Ingot, Ender Pearl](../images/recipes/neural_connector.png)

The rows of the crafting grid, from top to bottom:

1. *empty*, *empty*, Redstone Dust
2. Iron Ingot, Iron Ingot, Redstone Dust
3. Iron Ingot, Ender Pearl, Iron Ingot

## Where it fits

Hold it in either hand. It does nothing if you are not wearing a neural interface.

## Example

A good first program after opening your neural interface: it shows everything that is in it.

```lua
-- Shows which modules and peripherals are in your neural interface, and what you can do with them.

-- All modules together are one peripheral, on the back. This is nil if there are no modules.
local neuralInterface = peripheral.wrap("back")

print("Computer " .. os.getComputerID())

-- Speakers and modems have their own side, such as "left" or "top". Skip the back, as the modules come later.
for _, side in ipairs(peripheral.getNames()) do
  if side ~= "back" then print(side .. ": " .. peripheral.getType(side)) end
end

if not neuralInterface then
  print("There are no modules. Click the button below the slots to insert some.")
  return -- Stop the program here
end

-- listModules() returns a list of names, such as "plethora:scanner"
for _, module in ipairs(neuralInterface.listModules()) do print("module: " .. module) end

-- getDocs() returns a table with the name of each method, and a description of it.
-- We only need the names here. Put them in a list, because only a list can be sorted.
local methods = {}
for name in pairs(neuralInterface.getDocs()) do methods[#methods + 1] = name end
table.sort(methods)
print("Methods: " .. table.concat(methods, ", ")) -- Puts all names in one text, with commas between them
```

[Open this program as a file](../examples/whats_inside.lua)

## Lua methods

The neural connector itself cannot be used by programs. See the
[neural interface](../items/neural-interface.md#lua-methods) for what its computer can do.

---

[← Neural interface](neural-interface.md) | [Index](../README.md) | [Manipulator Mk I →](manipulator-mark-1.md)
