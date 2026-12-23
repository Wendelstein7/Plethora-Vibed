-- Digs in every direction with a laser, and then a tunnel.
turtle.select(1) turtle.equipLeft()
local laser = peripheral.wrap("left")

local names = { [0] = "south", "west", "north", "east" }
for i = 0, 3 do
  laser.fire(i * 90, 0, 2)
  sleep(0.5)
  test.put(names[i], true)
end
laser.fire(0, -90, 2)
sleep(0.5)
test.put("up", true)
laser.fire(0, 90, 2)
sleep(0.5)
test.put("down", true)

-- Now follow the laser, collecting the drops
local steps = 0
while steps < 4 do
  if turtle.detect() then
    laser.fire(0, 0, 1.5)
    sleep(0.2)
  elseif turtle.forward() then
    steps = steps + 1
    while turtle.suck() do end
    while turtle.suckDown() do end
  end
end
local cobblestone = 0
for slot = 1, 16 do
  local item = turtle.getItemDetail(slot)
  if item and item.name == "minecraft:cobblestone" then cobblestone = cobblestone + item.count end
end
expect(cobblestone > 0, true, "cobblestone")
