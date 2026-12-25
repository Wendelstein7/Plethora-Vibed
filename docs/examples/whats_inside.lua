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
