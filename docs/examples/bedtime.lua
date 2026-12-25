-- Tells you when it is time to go to bed.
-- Needs a clock, in anything it fits in.

-- Look for the clock in a manipulator, then in a turtle or pocket computer, and then in a neural interface
local clock = peripheral.find("manipulator") or peripheral.find("minecraft:clock") or peripheral.wrap("back")
-- A manipulator without a clock has no method getTime. The 0 hides the line number in the error message.
if not clock or not clock.getTime then error("This program needs a clock", 0) end

-- Whether it was night the last time we looked. It is nil at first, so the program always starts with a message.
local night
while true do
  -- The time is in ticks: a day has 24000 of them, and starts at 0 in the morning.
  -- You can sleep between these times, or whenever there is a thunderstorm.
  local time = clock.getTime()
  local isNight = time >= 12542 and time <= 23459

  -- Only print something when night changes to day, or day to night
  if isNight ~= night then
    night = isNight
    if night then
      print("Time for bed!")
    else
      print("Good morning, it is day " .. clock.getDay())
    end
  end
  sleep(1)
end
