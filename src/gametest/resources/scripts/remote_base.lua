-- Asks a player's neural interface what is around them.
rednet.open("top")
local answer
for _ = 1, 20 do
  rednet.broadcast({ command = "status" }, "plethora_test")
  local _, message = rednet.receive("plethora_test_reply", 0.25)
  if message then answer = message break end
end
assert(answer, "No answer")
expect(answer.name, "test-mock-player", "name")
expect(answer.health, 20, "health")
expect(answer.nearby["minecraft:pig"] >= 1, true, "pigs")
expect(answer.ore, "minecraft:emerald_ore", "ore")
