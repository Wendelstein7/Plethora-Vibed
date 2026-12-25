-- Shows the weather, and how light it is.
-- Needs a daylight sensor: as a module in anything it fits in, or as a block next to the computer.

-- Look for a manipulator, then for a daylight sensor (also in a turtle or pocket computer), and then in a neural
-- interface
local sensor = peripheral.find("manipulator") or peripheral.find("minecraft:daylight_detector") or peripheral.wrap("back")
if not sensor or not sensor.getWeather then error("This program needs a daylight sensor", 0) end

while true do
  -- Light levels go from 0 (dark) to 15 (bright).
  -- getSkyLight gives an error in worlds without a sky, such as the Nether. So check that first, and use 0 there.
  local sky = sensor.hasSky() and sensor.getSkyLight() or 0
  local block = sensor.getBlockLight() -- The light of torches, lava and other blocks

  -- Start again at the top left of an empty screen
  term.clear()
  term.setCursorPos(1, 1)
  print("Weather: " .. sensor.getWeather()) -- "clear", "rain" or "thunder"
  print("Light from the sky: " .. sky)
  print("Light from blocks: " .. block)
  -- Monsters only appear in places without light from blocks, and with little light from the sky
  if sky <= 7 and block == 0 then print("Watch out for monsters!") end
  sleep(1)
end
