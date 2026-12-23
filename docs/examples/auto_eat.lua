-- Eats something when you're hungry, starting with the best food you have.
-- Needs an introspection module and an entity sensor.
local ni = peripheral.wrap("back")
local inventory = ni.getInventory()

local function findFood()
  local best
  for slot in pairs(inventory.list()) do
    local item = inventory.getItemDetail(slot)
    if item and item.hunger and (not best or item.hunger > best.hunger) then
      best = { slot = slot, hunger = item.hunger, name = item.displayName }
    end
  end
  return best
end

while true do
  -- Wait until nothing goes to waste
  local missing = 20 - ni.getMetaOwner().food.hunger
  local food = missing > 0 and findFood()
  if food and food.hunger <= missing then
    print("Eating " .. food.name)
    inventory.consume(food.slot)
  end
  sleep(1)
end
