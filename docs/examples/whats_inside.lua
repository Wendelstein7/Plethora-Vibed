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
