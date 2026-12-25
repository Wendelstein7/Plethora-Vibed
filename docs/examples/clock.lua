-- Shows the time at the top of your screen, with a bar for how much of the day is left.
-- Needs overlay glasses.

-- The canvas is what you draw on. It keeps old drawings, so clear it first.
local canvas = peripheral.wrap("back").canvas()
canvas.clear()

-- A group keeps objects together. Positions in it start at the top left corner of the group.
-- The canvas is always 512 wide, so a group of 60 wide is in the middle at (512 - 60) / 2 = 226.
local clock = canvas.addGroup({ 226, 6 })

-- The numbers of a rectangle are: x, y, width, height and colour.
-- A colour is 0xRRGGBBAA: red, green, blue, and alpha. A lower alpha is more transparent.
clock.addRectangle(0, 0, 60, 20, 0x101010C0) -- The background
local text = clock.addText({ 8, 4 }, "", 0xFFFFFFFF)
clock.addRectangle(4, 15, 52, 2, 0x404040FF) -- The empty part of the bar
local bar = clock.addRectangle(4, 15, 0, 2, 0xFFC020FF) -- The full part, which has no width yet

while true do
  local time = os.time() -- From 0 to 24
  local isDay = time >= 6 and time < 18.5

  -- Change the objects that we already have. This is faster than drawing them again.
  text.setText(textutils.formatTime(time, true)) -- "true" is for a 24-hour clock
  text.setColour(isDay and 0xFFFFFFFF or 0x8090FFFF) -- White by day, and blue at night

  -- The day takes 12.5 hours, from 6 to 18.5. A full bar is 52 wide. At night, the bar is empty.
  bar.setSize(isDay and 52 * (18.5 - time) / 12.5 or 0, 2)
  sleep(0.5)
end
