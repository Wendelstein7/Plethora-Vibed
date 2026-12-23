-- Hold space to fly in the direction you're looking, and never take fall damage.
-- Needs a kinetic augment, a keyboard, a sensor and an introspection module.
local ni = peripheral.wrap("back")
local flying = false

parallel.waitForAny(function()
  while true do
    local event, key = os.pullEvent()
    if event == "key" and key == keys.space then flying = true
    elseif event == "key_up" and key == keys.space then flying = false end
  end
end, function()
  while true do
    local me = ni.getMetaOwner()
    if flying then
      ni.launch(me.yaw, math.min(me.pitch, -30), 1.5)
    elseif me.isAirborne and me.motionY < -0.6 then
      ni.launch(0, -90, 1) -- Slow down
    end
    sleep(0.1)
  end
end)
