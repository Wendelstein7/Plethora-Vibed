-- Beeps when your health is low, faster as it gets worse.
-- Needs a speaker, an introspection module and an entity sensor.
local ni = peripheral.wrap("back")
local speaker = peripheral.find("speaker") or error("There is no speaker", 0)
local WARN_BELOW = 8 -- Four hearts

local warned = false
while true do
  local health = ni.getMetaOwner().health
  if health > 0 and health < WARN_BELOW then
    if not warned then print(("Careful, you only have %.1f hearts left!"):format(health / 2)) end
    warned = true
    speaker.playNote("bell", 3, 24 - health)
    sleep(0.2 + health / 10)
  else
    warned = false
    sleep(0.5)
  end
end
