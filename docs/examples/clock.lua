-- Shows the time at the top of your screen, with a bar for how much of the day is left.
-- Needs overlay glasses.
local canvas = peripheral.wrap("back").canvas()
canvas.clear()

local clock = canvas.addGroup({ 226, 6 })
clock.addRectangle(0, 0, 60, 20, 0x101010C0)
local text = clock.addText({ 8, 4 }, "", 0xFFFFFFFF)
clock.addRectangle(4, 15, 52, 2, 0x404040FF)
local bar = clock.addRectangle(4, 15, 0, 2, 0xFFC020FF)

while true do
  local time = os.time() -- From 0 to 24
  local isDay = time >= 6 and time < 18.5
  text.setText(textutils.formatTime(time, true))
  text.setColour(isDay and 0xFFFFFFFF or 0x8090FFFF)
  bar.setSize(isDay and 52 * (18.5 - time) / 12.5 or 0, 2)
  sleep(0.5)
end
