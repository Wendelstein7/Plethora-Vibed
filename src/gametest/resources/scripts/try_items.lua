-- Uses every item which the test gives to the turtle, on a block and on nothing at all.
turtle.select(1) turtle.equipLeft()
turtle.select(5)
local kinetic = peripheral.wrap("left")
local problems, count = {}, 0
test.put("next", 0)
while true do
  local _, name = os.pullEvent("target")
  if name == "stop" then break end
  for _ = 1, 2 do
    local ok, err = pcall(kinetic.use, 1)
    if not ok then problems[#problems + 1] = "use " .. name .. ": " .. tostring(err) end
    turtle.turnRight()
  end
  local ok, err = pcall(kinetic.swing)
  if not ok then problems[#problems + 1] = "swing " .. name .. ": " .. tostring(err) end
  turtle.turnRight() turtle.turnRight()
  count = count + 1
  test.put("next", count)
end
if #problems > 0 then error(#problems .. " problems:\n" .. table.concat(problems, "\n"), 0) end
