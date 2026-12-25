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
