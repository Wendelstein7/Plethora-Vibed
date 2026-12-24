-- Puts junk from your inventory in a chest, and gives you new torches when you run out.
-- Needs a manipulator with an introspection module which is bound to you, and a chest on top of the computer.
local CHEST = "top"
local JUNK = { ["minecraft:cobblestone"] = true, ["minecraft:dirt"] = true, ["minecraft:rotten_flesh"] = true }
local WANTED, AMOUNT = "minecraft:torch", 32

local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)
local chest = peripheral.wrap(CHEST) or error("There is no chest", 0)

local function restock()
  local inventory = manipulator.getInventory()
  local count = 0
  for slot, item in pairs(inventory.list()) do
    if JUNK[item.name] then inventory.pushItems(CHEST, slot) end
    if item.name == WANTED then count = count + item.count end
  end

  for slot, item in pairs(chest.list()) do
    if item.name == WANTED and count < AMOUNT then
      count = count + inventory.pullItems(CHEST, slot, AMOUNT - count)
    end
  end
end

while true do
  -- This fails while you're not on the server, so just try again later
  local ok, message = pcall(restock)
  if not ok then print(message) end
  sleep(5)
end
