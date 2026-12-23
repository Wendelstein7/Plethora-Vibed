-- Is turned off and on again in the middle of a call.
local stage = fs.exists("stage") and tonumber(fs.open("stage", "r").readAll()) or 0
local function setStage(n) local f = fs.open("stage", "w") f.write(tostring(n)) f.close() end
local p = peripheral.find("manipulator")
expect(p.hasModule("plethora:laser"), true, "stage " .. stage)

if stage == 0 then
  setStage(1)
  parallel.waitForAll(function() while true do p.fire(0, -90, 5) end end, function() sleep(2) os.reboot() end)
elseif stage == 1 then
  setStage(2)
  test.put("turnOff", true)
  while true do p.fire(0, -90, 5) end
else
  p.fire(0, -90, 5)
  test.put("lastStage", true)
end
