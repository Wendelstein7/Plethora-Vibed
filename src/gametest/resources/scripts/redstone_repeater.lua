-- Repeats a signal as soon as it changes.
local integrator = peripheral.find("redstone_integrator")
test.put("start", true)
for _ = 1, 40 do
  local previous = integrator.getInput("north")
  while integrator.getInput("north") == previous do os.pullEvent("redstone") end
  integrator.setOutput("south", not previous)
end
sleep(0.3)
