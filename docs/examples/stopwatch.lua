-- A stopwatch on your screen: press K to start and stop, and L to reset.
-- Needs a keyboard and overlay glasses.
local canvas = peripheral.wrap("back").canvas()
canvas.clear()
local text = canvas.addText({ 8, 8 }, "0.0", 0xFFFFFFFF, 2)

local total, started = 0, nil

local function elapsed()
  return total + (started and os.clock() - started or 0)
end

parallel.waitForAny(function()
  while true do
    local _, key, held = os.pullEvent("key")
    if key == keys.k and not held then
      total = elapsed()
      started = not started and os.clock() or nil
    elseif key == keys.l then
      total, started = 0, nil
    end
  end
end, function()
  while true do
    text.setText(("%.1f"):format(elapsed()))
    text.setColour(started and 0x80FF80FF or 0xFFFFFFFF)
    sleep(0.1)
  end
end)
