-- Uses and hits whatever the test puts in front of the turtle. This may do nothing, but should never go wrong.
turtle.select(1) turtle.equipLeft()
turtle.select(2) turtle.equipRight()
turtle.select(3)
local kinetic, sensor = peripheral.wrap("left"), peripheral.wrap("right")
local problems = {}
local function try(what, f, ...)
  local ok, result = pcall(f, ...)
  if not ok then problems[#problems + 1] = what .. ": " .. tostring(result) end
  return result
end

local count, seen, missing = 0, 0, {}
test.put("next", 0)
while true do
  local _, name, id = os.pullEvent("target")
  if name == "stop" then break end
  if id then
    local entity = try(name, sensor.getMetaByID, id)
    -- Some entities remove themselves right away, such as items without an item
    if entity and entity.key ~= name then problems[#problems + 1] = name .. ": is " .. tostring(entity.key) end
    if entity then seen = seen + 1 else missing[#missing + 1] = name end
  end
  try("use " .. name, kinetic.use)
  try("swing " .. name, kinetic.swing)
  count = count + 1
  test.put("next", count)
end
test.put("seen", seen)
test.put("missing", table.concat(missing, ", "))
if #problems > 0 then error(#problems .. " problems:\n" .. table.concat(problems, "\n"), 0) end
