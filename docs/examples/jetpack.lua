-- Hold space to fly in the direction you're looking, and never take fall damage.
-- Needs a kinetic augment, a keyboard, a sensor and an introspection module.
local neuralInterface = peripheral.wrap("back")
local flying = false -- Whether you hold space. The first function below changes this, and the second one uses it.

-- parallel runs both functions at the same time. While one of them waits, the other one continues.
parallel.waitForAny(function()
  -- The first function waits for keys. The keyboard module sends an event when you press or release one.
  while true do
    local event, key = os.pullEvent()
    if event == "key" and key == keys.space then flying = true
    elseif event == "key_up" and key == keys.space then flying = false end
  end
end, function()
  -- The second function moves you, ten times per second
  while true do
    local me = neuralInterface.getMetaOwner() -- Information about you, such as where you look and how fast you move
    if flying then
      -- The numbers are: yaw (the direction around you), pitch (up or down) and power.
      -- A pitch of -90 is straight up. With math.min, you always go up by at least 30 degrees.
      neuralInterface.launch(me.yaw, math.min(me.pitch, -30), 1.5)
    elseif me.isAirborne and me.motionY < -0.6 then
      -- motionY is below 0 when you fall. If you fall too fast, a small push upwards slows you down.
      neuralInterface.launch(0, -90, 1)
    end
    sleep(0.1)
  end
end)
