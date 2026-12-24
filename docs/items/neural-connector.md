---
title: Neural connector
description: Opens the screen of your neural interface.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Neural connector

![Neural connector](../public/images/items/neural_connector.png)

The neural connector opens the screen of the [neural interface](../items/neural-interface.md) you are wearing.

## Features

| | |
| --- | --- |
| Name of the item | `plethora:neural_connector` |
| Stacks up to | 1 |

- **Right-click** while holding it to open the screen. This also turns on the computer if it is off.
- The screen shows the terminal, along with the slots for modules, speakers and modems.
- You don't need it to keep programs running, so you can leave it at home afterwards.

![The screen of a neural interface, after running the program below](../public/images/pages/neural-connector.png)

## Crafting

![Recipe: Redstone Dust, Iron Ingot, Ender Pearl](../public/images/recipes/neural_connector.png)

| | | |
| :---: | :---: | :---: |
| | | Redstone Dust |
| Iron Ingot | Iron Ingot | Redstone Dust |
| Iron Ingot | Ender Pearl | Iron Ingot |

## Where it fits

Hold it in either hand. It does nothing if you are not wearing a neural interface.

## Example

A good first program after opening your neural interface: it shows everything that is in it.

```lua
-- Shows which modules and peripherals are in your neural interface, and what you can do with them.
local ni = peripheral.wrap("back")

print("Computer " .. os.getComputerID())
for _, side in ipairs(peripheral.getNames()) do
  if side ~= "back" then print(side .. ": " .. peripheral.getType(side)) end
end

if not ni then
  print("There are no modules. Click the button below the slots to insert some.")
  return
end

for _, module in ipairs(ni.listModules()) do print("module: " .. module) end

local methods = {}
for name in pairs(ni.getDocs()) do methods[#methods + 1] = name end
table.sort(methods)
print("Methods: " .. table.concat(methods, ", "))
```

[Download this program](../examples/whats_inside.lua)

## Lua methods

The neural connector itself can not be used by programs. See the
[neural interface](../items/neural-interface.md#lua-methods) for what its computer can do.
