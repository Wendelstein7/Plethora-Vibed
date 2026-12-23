-- Fires a shot whenever the test asks for it.
local p = peripheral.find("manipulator")
test.put("ready", true)
while true do
  local _, name, yaw, pitch, potency = os.pullEvent("shoot")
  if name == "stop" then break end
  p.fire(yaw, pitch, potency)
  sleep(1)
  test.put(name, true)
end
