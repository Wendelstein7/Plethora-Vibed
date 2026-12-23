-- Opens a door for as long as there's a signal, by waiting for events rather than polling.
local integrator = peripheral.find("redstone_integrator")
expect(table.concat(integrator.getSides(), " "):lower(), "down up north south west east", "sides")

local function waitFor(signal)
  while integrator.getInput("north") ~= signal do
    local _, name = os.pullEvent("redstone")
    test.put("event", tostring(name))
  end
end

expect(integrator.getInput("north"), false, "initial input")
test.put("press", true)
waitFor(true)
expect(integrator.getAnalogueInput("north"), 15, "getAnalogueInput")
integrator.setOutput("south", true)
expect(integrator.getOutput("south"), true, "getOutput")
expect(integrator.getAnalogOutput("south"), 15, "getAnalogOutput")
sleep(0.2)
test.put("opened", true)
waitFor(false)
integrator.setOutput("south", false)
sleep(0.5) -- Lamps take a while to turn off
test.put("closed", true)
expect(integrator.getInput("south"), false, "our own signal, through the lamp")
sleep(0.2)

-- Redstone dust gets exactly the power we set
integrator.setAnalogueOutput("east", 5)
expect(integrator.getAnalogueOutput("east"), 5, "getAnalogueOutput")
sleep(0.2)
test.put("dust", true)
sleep(0.2)

-- "top" and "bottom" work as well, as does another case
integrator.setOutput("top", true)
expect(integrator.getOutput("UP"), true, "top")
integrator.setOutput("bottom", true)
expect(integrator.getOutput("down"), true, "bottom")

integrator.setBundledOutput("up", colours.red + colours.black)
expect(integrator.getBundledOutput("up"), colours.red + colours.black, "getBundledOutput")

expectError("Bad name 'left'", integrator.getInput, "left")
expectError("Power out of range (between 0 and 15)", integrator.setAnalogOutput, "up", 16)
