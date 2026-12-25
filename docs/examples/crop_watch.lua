-- Shows how many of the crops around a manipulator are ripe.
-- Needs a manipulator with a block scanner. Also works on a monitor: monitor top crop_watch

-- Crops have an age, which goes up when they grow. These are the ages at which they are ripe.
local RIPE = {
  ["minecraft:wheat"] = 7, ["minecraft:carrots"] = 7, ["minecraft:potatoes"] = 7, ["minecraft:beetroots"] = 3
}

local scanner = peripheral.find("manipulator") or error("No manipulator found", 0)

while true do
  -- Two tables that count crops. The key is the name of the crop, and the value is how many there are.
  local ripe, total = {}, {}

  -- scan() returns a list of all blocks nearby. Each block has a name, a position and a state.
  for _, block in ipairs(scanner.scan()) do
    local age = RIPE[block.name] -- This is nil for all blocks that are not a crop
    if age then
      -- A crop that we did not see before is not in the table yet, so start at 0
      total[block.name] = (total[block.name] or 0) + 1
      if block.state.age == age then ripe[block.name] = (ripe[block.name] or 0) + 1 end
    end
  end

  -- Start again at the top left of an empty screen
  term.clear()
  term.setCursorPos(1, 1)

  if not next(total) then print("There are no crops nearby") end -- next() returns nil for an empty table
  for name, count in pairs(total) do
    -- %s is replaced by a text, and %d by a whole number. gsub removes "minecraft:" from the name.
    print(("%s: %d of %d are ripe"):format(name:gsub("minecraft:", ""), ripe[name] or 0, count))
  end
  sleep(10) -- Crops grow slowly, so there is no need to scan more often
end
