-- Beeps when your health is low, faster as it gets worse.
-- Needs a speaker, an introspection module and an entity sensor.
local neuralInterface = peripheral.wrap("back") -- All modules together
local speaker = peripheral.find("speaker") or error("There is no speaker", 0)
local WARN_BELOW = 8 -- Four hearts, as a heart is 2 health

local warned = false -- Whether we already printed the message. Without this, it is printed again at every beep.
while true do
  local health = neuralInterface.getMetaOwner().health
  if health > 0 and health < WARN_BELOW then -- Do not beep when you are dead
    -- %.1f is replaced by a number with one digit after the point
    if not warned then print(("Careful, you only have %.1f hearts left!"):format(health / 2)) end
    warned = true

    -- The values are: instrument, volume and pitch. The pitch goes from 0 to 24, so it is higher at a lower health.
    speaker.playNote("bell", 3, 24 - health)
    -- The lower your health, the shorter the wait until the next beep
    sleep(0.2 + health / 10)
  else
    warned = false -- You are safe again, so print the message the next time
    sleep(0.5)
  end
end
