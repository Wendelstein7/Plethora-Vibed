-- Answers questions from the base over a wireless modem.
expect(peripheral.getType("bottom"), "modem", "modem")
rednet.open("bottom")
local ni = peripheral.wrap("back")
local sender, message = rednet.receive("plethora_test", 10)
expect(message and message.command, "status", "command")

local owner, nearby, ore = ni.getMetaOwner(), {}, nil
for _, entity in pairs(ni.sense()) do nearby[entity.key] = (nearby[entity.key] or 0) + 1 end
local block = ni.getBlockMeta(0, -1, 2)
if block.name:find("_ore$") then ore = block.name end
rednet.send(sender, { name = owner.name, health = owner.health, nearby = nearby, ore = ore }, "plethora_test_reply")
