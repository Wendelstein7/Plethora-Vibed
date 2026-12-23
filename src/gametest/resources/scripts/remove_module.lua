-- A module is removed while it's in use.
local p = peripheral.find("manipulator")
expect(p.hasModule("plethora:laser"), true, "laser")
test.put("remove", true)
local ok, err
repeat ok, err = pcall(p.fire, 0, -90, 5) until not ok
test.put("error", err)
expect(err:find("removed") ~= nil or err:find("attached") ~= nil, true, err)

-- The other one still works
sleep(0.1)
p = peripheral.find("manipulator")
expect(p.fire, nil, "fire")
expect(p.hasModule("plethora:laser"), false, "laser")
expect(type(p.sense()), "table", "sense")

-- And it can be put back
test.put("insert", true)
while not peripheral.find("manipulator").fire do sleep(0) end
peripheral.find("manipulator").fire(0, -90, 1)
