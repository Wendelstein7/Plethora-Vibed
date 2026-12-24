-- Tells you where the nearest ore is.
-- Needs a block scanner, in anything it fits in.
local scanner = peripheral.find("manipulator") or peripheral.find("plethora:scanner") or peripheral.wrap("back")
if not scanner or not scanner.scan then error("This program needs a block scanner", 0) end

local nearest, distance
for _, block in ipairs(scanner.scan()) do
  local steps = math.abs(block.x) + math.abs(block.y) + math.abs(block.z)
  if block.name:find("_ore$") and (not nearest or steps < distance) then
    nearest, distance = block, steps
  end
end

if nearest then
  print("Found " .. nearest.name)
  if nearest.x ~= 0 then print(math.abs(nearest.x) .. (nearest.x > 0 and " east" or " west")) end
  if nearest.y ~= 0 then print(math.abs(nearest.y) .. (nearest.y > 0 and " up" or " down")) end
  if nearest.z ~= 0 then print(math.abs(nearest.z) .. (nearest.z > 0 and " south" or " north")) end
else
  print("There are no ores nearby")
end
