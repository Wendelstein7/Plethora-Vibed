-- Eats something when you're hungry, starting with the best food you have.
-- Needs an introspection module and an entity sensor.

-- All modules of a neural interface are together on the "back" of its computer
local neuralInterface = peripheral.wrap("back")
local inventory = neuralInterface.getInventory()

-- Finds the food in your inventory that fills you the most.
-- Output: a table with the slot, hunger and name of the food, or nil if you have no food.
local function findFood()
  local best
  -- list() has an entry for each slot with an item. We only need the number of the slot here.
  for slot in pairs(inventory.list()) do
    -- getItemDetail tells more about an item than list(). Only food has the field "hunger".
    local item = inventory.getItemDetail(slot)
    if item and item.hunger and (not best or item.hunger > best.hunger) then
      best = { slot = slot, hunger = item.hunger, name = item.displayName }
    end
  end
  return best
end

while true do
  -- Your food level goes from 0 to 20, so this is how much you can still eat
  local missing = 20 - neuralInterface.getMetaOwner().food.hunger
  -- Only search for food if you are hungry. If you are not, "food" is false.
  local food = missing > 0 and findFood()
  -- Wait until nothing goes to waste: the food must not give more than you can eat
  if food and food.hunger <= missing then
    print("Eating " .. food.name)
    inventory.consume(food.slot)
  end
  sleep(1)
end
