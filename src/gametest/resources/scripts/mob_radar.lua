-- Shows the closest mob. The pocket computer is moved around while this runs.
local function radar()
  local sensor = peripheral.wrap("back")
  if not sensor then return "no sensor" end
  local ok, entities = pcall(sensor.sense)
  if not ok then return entities end
  for _, entity in pairs(entities) do
    if entity.id == target then return ("%d %d"):format(math.floor(entity.x + 0.5), math.floor(entity.z + 0.5)) end
  end
  return "nothing"
end

-- Errors are fine while moving, but it should soon work again
local function waitFor(step, expected)
  test.put(step, true)
  if step == "start" then assert(pocket.equipBack()) end
  if step == "unequip" then assert(pocket.unequipBack()) end
  local seen
  for _ = 1, 40 do
    seen = radar()
    if seen == expected then return end
    sleep(0.05)
  end
  error(step .. ": expected " .. expected .. ", got " .. tostring(seen), 0)
end

for _, step in ipairs(steps) do waitFor(step[1], step[2]) end
