-- The monitor in the picture on our front page. It shows what the manipulators next to this computer can sense.
local monitor = peripheral.find("monitor")
monitor.setTextScale(0.5)
monitor.setPaletteColour(colours.black, 0x08121E)
monitor.setPaletteColour(colours.grey, 0x1C3040)
monitor.setPaletteColour(colours.cyan, 0x35D6F0)
local width, height = monitor.getSize()
local window = window.create(monitor, 1, 1, width, height)

local modules = {}
peripheral.find("manipulator", function(_, manipulator)
  for name, method in pairs(manipulator) do modules[name] = method end
end)

local ores = {
  { "diamond", colours.cyan }, { "emerald", colours.lime }, { "gold", colours.yellow }, { "redstone", colours.red },
  { "lapis", colours.blue }, { "iron", colours.white }, { "copper", colours.orange }, { "coal", colours.lightGrey },
}

local function write(x, y, text, colour, back)
  window.setCursorPos(x, y)
  window.setTextColour(colour)
  window.setBackgroundColour(back or colours.black)
  window.write(text)
end

while true do
  local counts, mobs = {}, 0
  for _, block in pairs(modules.scan()) do
    local ore = block.name:match("([^:_]+)_ore$")
    if ore then counts[ore] = (counts[ore] or 0) + 1 end
  end
  for _, entity in pairs(modules.sense()) do
    if entity.key == "minecraft:zombie" then mobs = mobs + 1 end
  end
  local time = (modules.getTime() + 6000) % 24000

  window.setVisible(false)
  window.setBackgroundColour(colours.black)
  window.clear()
  write(1, 1, (" "):rep(width), colours.black, colours.cyan)
  write(2, 1, "BASE STATUS", colours.black, colours.cyan)
  write(width - 5, 1, ("%02d:%02d"):format(time / 1000, time % 1000 * 0.06), colours.black, colours.cyan)

  write(2, 3, "Ores in range", colours.cyan)
  for i, ore in ipairs(ores) do
    local count, y = counts[ore[1]] or 0, 3 + i * 2
    write(2, y, ore[1], ore[2])
    write(12, y, (" "):rep(16), colours.white, colours.grey)
    write(12, y, (" "):rep(math.min(count * 2, 16)), colours.white, ore[2])
    write(29, y, tostring(count), colours.white)
  end

  local x = 35
  write(x, 3, "Outside", colours.cyan)
  write(x, 5, "Weather  " .. modules.getWeather(), colours.white)
  write(x, 7, "Light    " .. modules.getSkyLight(), colours.white)
  write(x, 9, "Zombies  " .. mobs, mobs > 0 and colours.red or colours.white)
  if mobs > 0 then
    write(x, 12, (" "):rep(16), colours.white, colours.red)
    write(x, 13, "  TURRET ARMED  ", colours.white, colours.red)
    write(x, 14, (" "):rep(16), colours.white, colours.red)
  end
  window.setVisible(true)
  sleep(0.5)
end
