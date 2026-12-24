-- Tells you when it is time to go to bed.
-- Needs a clock, in anything it fits in.
local clock = peripheral.find("manipulator") or peripheral.find("minecraft:clock") or peripheral.wrap("back")
if not clock or not clock.getTime then error("This program needs a clock", 0) end

local night
while true do
  -- You can sleep between these times, or whenever there is a thunderstorm
  local time = clock.getTime()
  local isNight = time >= 12542 and time <= 23459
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
