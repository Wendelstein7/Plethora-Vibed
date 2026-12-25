-- Tells you where the nearest ore is.
-- Needs a block scanner, in anything it fits in.

-- Look for the scanner in a manipulator, then in a turtle or pocket computer, and then in a neural interface
local scanner = peripheral.find("manipulator") or peripheral.find("plethora:scanner") or peripheral.wrap("back")
if not scanner or not scanner.scan then error("This program needs a block scanner", 0) end

-- The best ore until now, and how far away it is. Both are nil until we find the first one.
local nearest, distance

-- scan() returns a list of all blocks nearby. Go through all of them, and remember the nearest ore.
for _, block in ipairs(scanner.scan()) do
  -- x, y and z tell how far away the block is, and can be below 0. math.abs removes the minus sign.
  -- Together, they are the number of steps to get there, as you cannot dig diagonally.
  local steps = math.abs(block.x) + math.abs(block.y) + math.abs(block.z)
  -- The name of an ore ends with "_ore", such as "minecraft:iron_ore". The $ means: the end of the name.
  if block.name:find("_ore$") and (not nearest or steps < distance) then
    nearest, distance = block, steps
  end
end

if nearest then
  print("Found " .. nearest.name)
  -- x is above 0 to the east, y is above 0 when it is higher, and z is above 0 to the south.
  -- If a number is 0, you do not have to move in that direction.
  if nearest.x ~= 0 then print(math.abs(nearest.x) .. (nearest.x > 0 and " east" or " west")) end
  if nearest.y ~= 0 then print(math.abs(nearest.y) .. (nearest.y > 0 and " up" or " down")) end
  if nearest.z ~= 0 then print(math.abs(nearest.z) .. (nearest.z > 0 and " south" or " north")) end
else
  print("There are no ores nearby")
end
