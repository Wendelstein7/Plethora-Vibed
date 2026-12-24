-- Shows the weather, and how light it is.
-- Needs a daylight sensor: as a module in anything it fits in, or as a block next to the computer.
local sensor = peripheral.find("manipulator") or peripheral.find("minecraft:daylight_detector") or peripheral.wrap("back")
if not sensor or not sensor.getWeather then error("This program needs a daylight sensor", 0) end

while true do
  local sky = sensor.hasSky() and sensor.getSkyLight() or 0
  local block = sensor.getBlockLight()

  term.clear()
  term.setCursorPos(1, 1)
  print("Weather: " .. sensor.getWeather())
  print("Light from the sky: " .. sky)
  print("Light from blocks: " .. block)
  if sky <= 7 and block == 0 then print("Watch out for monsters!") end
  sleep(1)
end
