-- Turns on the lights for as long as there's a monster around. Everyone else is let through.
local sensor = peripheral.find("manipulator")
local integrator = peripheral.find("redstone_integrator")
local friendly = { ["minecraft:villager"] = true, ["minecraft:cat"] = true, ["minecraft:item"] = true }

local function update()
  local name
  for _, entity in pairs(sensor.sense()) do
    if not friendly[entity.key] and math.abs(entity.x) < 6 and math.abs(entity.z) < 6 then name = entity.name end
  end
  integrator.setOutput("up", name ~= nil)
  return name
end

local function waitFor(expected)
  while update() ~= expected do sleep(0.1) end
  sleep(0.5) -- Lamps take a while to turn off
end

waitFor(nil)
test.put("ready", true)
waitFor("Husk")
test.put("alarm", true)
waitFor(nil)
test.put("calm", true)
sleep(0.1)
