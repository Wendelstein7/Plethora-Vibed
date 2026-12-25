-- Asks a player's neural interface what is around them.
rednet.open("top")
local answer
while not answer do -- The other computer may not be listening yet
  rednet.broadcast({ command = "status" }, "plethora_test")
  local _, message = rednet.receive("plethora_test_reply", 0.25)
  answer = message
end
expect(answer.name, "test-mock-player", "name")
expect(answer.health, 20, "health")
expect(answer.nearby["minecraft:pig"] >= 1, true, "pigs")
expect(answer.ore, "minecraft:emerald_ore", "ore")
