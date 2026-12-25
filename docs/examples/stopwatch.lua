-- A stopwatch on your screen: press K to start and stop, and L to reset.
-- Needs a keyboard and overlay glasses.
local canvas = peripheral.wrap("back").canvas()
canvas.clear() -- Remove what other programs left on the screen
local text = canvas.addText({ 8, 8 }, "0.0", 0xFFFFFFFF, 2) -- Position, text, colour (white) and size

-- "total" is the time from before the last start, in seconds.
-- "started" is the moment of the last start, or nil if the stopwatch does not run.
local total, started = 0, nil

-- Calculates the time to show.
-- Output: the time in seconds. While the stopwatch runs, this includes the time since the last start.
local function elapsed()
  return total + (started and os.clock() - started or 0)
end

-- parallel runs both functions at the same time. While one of them waits, the other one continues.
parallel.waitForAny(function()
  -- The first function waits for keys
  while true do
    -- "held" is true if you keep a key pressed. Ignore that for K, or the stopwatch starts and stops all the time.
    local _, key, held = os.pullEvent("key")
    if key == keys.k and not held then
      total = elapsed() -- Save the time first, because "started" changes on the next line
      started = not started and os.clock() or nil -- Start if it was stopped, and stop if it was started
    elseif key == keys.l then
      total, started = 0, nil
    end
  end
end, function()
  -- The second function shows the time, ten times per second
  while true do
    text.setText(("%.1f"):format(elapsed())) -- %.1f gives one digit after the point
    text.setColour(started and 0x80FF80FF or 0xFFFFFFFF) -- Green while it runs, and white if not
    sleep(0.1)
  end
end)
