-- A traffic light with three lamps, which only works while a lever is on.
-- Needs a redstone integrator with lamps on three sides, and a block with a lever on top of it.
-- Do not put the lever on the integrator itself, as that turns on all lamps at once.
local integrator = peripheral.find("redstone_integrator") or error("No redstone integrator found", 0)
local RED, YELLOW, GREEN = "north", "east", "south"

local function show(lamp)
  for _, side in ipairs { RED, YELLOW, GREEN } do
    integrator.setOutput(side, side == lamp)
  end
end

while true do
  if integrator.getInput("up") then
    show(RED) sleep(3)
    show(GREEN) sleep(3)
    show(YELLOW) sleep(1)
  else
    show(nil)
    os.pullEvent("redstone") -- Wait until the lever changes
  end
end
