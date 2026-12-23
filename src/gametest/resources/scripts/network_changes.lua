-- Keeps track of which peripherals are connected to a network, while these change.
sleep(0.5) -- Wait for the network to be connected
local function wait(event)
  local _, name = os.pullEvent(event)
  return name
end
local function names(kind)
  local out = {}
  for _, p in ipairs { peripheral.find(kind) } do out[#out + 1] = peripheral.getName(p) end
  return out
end

test.put("connect", true)
local name = wait("peripheral")
expect(peripheral.getType(name), "manipulator", "type")
local manipulator = peripheral.wrap(name)
expect(#manipulator.scan(), 17 ^ 3, "scan")
expect(names("manipulator")[1], name, "find")

-- Changing the modules reconnects the manipulator under the same name
test.put("module", true)
expect(wait("peripheral_detach"), name, "detached")
expect(wait("peripheral"), name, "attached")
expect(peripheral.call(name, "hasModule", "plethora:sensor"), true, "sensor")
expect(type(peripheral.call(name, "sense")), "table", "sense")

-- The integrator tells us which side of the network a signal comes from
local integrator = peripheral.find("redstone_integrator")
test.put("redstone", true)
local source = wait("redstone")
expect(source, peripheral.getName(integrator), "redstone")
expect(integrator.getInput("south"), true, "input")

-- Calls which are in progress when the network is disconnected fail, rather than wait forever
test.put("disconnect", true)
local ok, result
repeat ok, result = pcall(peripheral.call, name, "sense") until not ok or not result
expect(peripheral.isPresent(name), false, "isPresent")
expect(pcall(manipulator.sense), false, "call after disconnecting")
