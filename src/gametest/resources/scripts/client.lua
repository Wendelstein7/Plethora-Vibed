local stages = {}

stages["2d"] = function(ni)
  local c = ni.canvas()
  c.clear()
  c.addRectangle(10, 10, 60, 30, 0xFF0000FF)
  c.addRectangle(50, 25, 60, 30, 0x00FF0080)
  c.addLine({ 10, 60 }, { 100, 90 }, 0xFFFF00FF, 3)
  c.addLine({ 10, 95 }, { 100, 95 }, 0x00FFFFFF, 2)
  c.addDot({ 130, 20 }, 0xFF00FFFF, 8)
  c.addText({ 150, 10 }, "Plethora text\nsecond line", 0xFFFFFFFF, 1)
  local t = c.addText({ 150, 40 }, "Shadowed x2", 0x55FF55FF, 2)
  t.setShadow(true)
  c.addTriangle({ 130, 60 }, { 110, 100 }, { 150, 100 }, 0x0000FFFF)
  c.addPolygon({ 180, 60 }, { 165, 80 }, { 175, 105 }, { 205, 105 }, { 215, 80 }, 0xFF8800FF)
  c.addLines({ 240, 60 }, { 230, 100 }, { 270, 100 }, { 260, 60 }, 0xFFFFFFFF, 2)
  c.addRectangle(380, 45, 125, 70, 0x000000FF)
  c.addLines({ 395, 60 }, { 395, 100 }, { 435, 100 }, { 435, 60 }, 0xFF000080, 10)
  c.addLines({ 460, 60 }, { 465, 105 }, { 470, 60 }, 0x00FF0080, 4)
  -- Shapes are drawn no matter the order of their points, or if their size is negative
  c.addTriangle({ 130, 120 }, { 150, 160 }, { 110, 160 }, 0x0000FFFF)
  c.addPolygon({ 180, 120 }, { 215, 140 }, { 205, 165 }, { 175, 165 }, { 165, 140 }, 0xFF8800FF)
  c.addLines({ 260, 120 }, { 270, 160 }, { 230, 160 }, { 240, 120 }, 0xFFFFFFFF, 2)
  c.addRectangle(100, 160, -60, -30, 0xFF0000FF)
  c.addItem({ 290, 10 }, "minecraft:diamond_sword", 1)
  c.addItem({ 320, 10 }, "minecraft:grass_block", 2)
  local g = c.addGroup({ 300, 60 })
  g.addRectangle(0, 0, 40, 40, 0x8800FFFF)
  g.addText({ 2, 2 }, "group", 0xFFFFFFFF)
  g.setPosition(310, 70)
end

stages["3d"] = function(ni)
  ni.canvas().clear()
  local c = ni.canvas3d()
  c.clear()
  local o = c.create({ 0, 0, 0 })
  o.addBox(-3, 0, 5, 1, 1, 1, 0xFF0000A0)
  o.addBox(-1.5, 0, 5, 0.5, 2, 0.5, 0x00FF00FF)
  local hidden = o.addBox(0, 0, 9, 1, 1, 1, 0x0000FFA0) hidden.setDepthTested(false)
  local hidden2 = o.addBox(2, 0, 9, 1, 1, 1, 0xFFFF00A0) hidden2.setDepthTested(true)
  o.addItem({ -2.5, 2, 5 }, "minecraft:diamond_sword", 1)
  local i2 = o.addItem({ -0.5, 2.2, 5 }, "minecraft:grass_block", 1) i2.setRotation(30, 45, 0)
  local f = o.addFrame({ 0.5, 3.2, 5 })
  f.setRotation(0, 0, 0)
  f.addRectangle(0, 0, 100, 60, 0x202020FF)
  f.addText({ 5, 5 }, "Frame text", 0xFFFFFFFF, 1.5)
  f.addDot({ 80, 40 }, 0xFF0000FF, 8)
  f.addLine({ 5, 50 }, { 60, 30 }, 0x00FFFFFF, 2)
  f.addItem({ 40, 25 }, "minecraft:apple", 1)
  local f2 = o.addFrame({ 4, 3, 5 })
  f2.addText({ 0, 0 }, "Facing frame", 0xFFFF00FF, 2)
end

stages.clear = function(ni) ni.canvas().clear() ni.canvas3d().clear() end

stages.fire = function(ni) for i = 1, 3 do ni.fire(-20, -5, 0.5) end end

-- Updates objects as fast as we can, in the same way as most programs do.
stages.hud = function(ni)
  local c = ni.canvas()
  c.clear()
  local bar, text, group = c.addRectangle(10, 200, 0, 10, 0xFF0000FF), c.addText({ 10, 215 }, "", 0xFFFFFFFF), c.addGroup({ 0, 240 })
  group.addDot({ 0, 0 }, 0x00FF00FF, 8)
  local temporary
  for i = 1, 100 do
    bar.setSize(i, 10)
    text.setText("Frame " .. i)
    group.setPosition(i * 2, 240)
    if temporary then temporary.remove() end
    temporary = c.addRectangle(150, 200, 10, 10, 0x0000FFFF)
    if i % 5 == 0 then sleep(0) end
  end
  temporary.remove()
end

-- Values which make no sense should not break the client.
stages.weird = function(ni)
  local c, c3 = ni.canvas(), ni.canvas3d()
  c.clear() c3.clear()
  local nan, inf = 0 / 0, 1 / 0
  local values = { nan, inf, -inf, 1e300, -1e300, 1e-300, 1e9, 0, -5 }
  for _, v in ipairs(values) do
    c.addRectangle(v, 10, 10, 10) c.addRectangle(10, 10, v, 10) c.addRectangle(10, v, v, v)
    for _, object in ipairs { c.addDot({ 1, 1 }), c.addText({ 1, 1 }, "text"), c.addItem({ 1, 1 }, "minecraft:stone"), c.addGroup({ 1, 1 }) } do
      object.setPosition(v, 50) object.setPosition(50, v)
      if object.setScale then pcall(object.setScale, v) end
      if object.addText then object.addText({ 1, 1 }, "nested") object.addItem({ 1, 1 }, "minecraft:stone") end
    end
    c.addLine({ 1, 1 }, { 2, 2 }).setPoint(1, v, v)
    c.addTriangle({ 1, 1 }, { 2, 2 }, { 3, 3 }).setPoint(2, v, 1)
    local lines = c.addLines({ 1, 1 }, { 2, 2 }, { 3, 3 }, 0xFFFFFFFF, 1)
    lines.setPoint(1, v, v) pcall(lines.setScale, v)
    c.addText({ 1, 1 }, "line height\nx").setLineHeight(-32768)
    local o = c3.create({ 0, 0, 0 })
    o.addBox(v, 0, 5, 1, 1, 1) o.addBox(0, 0, 5, v, 1, 1)
    local item, frame = o.addItem({ 0, 0, 5 }, "minecraft:stone"), o.addFrame({ 0, 0, 5 })
    item.setPosition(v, 1, 1) item.setRotation(v, v, v) pcall(item.setScale, v)
    frame.setPosition(v, 1, 1) frame.setRotation(v, 0, v) frame.addText({ 0, 0 }, "frame")
    c3.create({ 0, 0, 0 }).recenter(v, v, v)
  end
  c.addItem({ 1, 1 }, "minecraft:air")
  c.addText({ 1, 1 }, "") c.addText({ 1, 1 }, "\n\n\t\t\n") c.addText({ 1, 1 }, "\167") c.addText({ 1, 1 }, "\167kobf\167r \0\1\255")
  c.addPolygon() c.addPolygon({ 1, 1 }) c.addLines() c.addLines({ 1, 1 }) c.addLines({ 1, 1 }, { 1, 1 }, { 1, 1 })
  c.addLines({ 1, 1 }, { 9, 9 }, { 1, 1 }, { 9, 9 }, 0xFFFFFFFF, 3)
  local group = c
  for _ = 1, 200 do group = group.addGroup({ 0, 0 }) end
  group.addRectangle(400, 200, 20, 20, 0x00FF00FF)
  for _ = 1, 3000 do group = group.addGroup({ 0, 0 }) end
  group.addRectangle(400, 200, 20, 20, 0xFF0000FF) -- Too deep to be drawn
end

-- A lot of objects
stages.stress = function(ni)
  local c, c3 = ni.canvas(), ni.canvas3d()
  c.clear() c3.clear()
  for i = 0, 1999 do c.addRectangle(i % 50 * 10, math.floor(i / 50) * 7, 9, 6, 0x8000FF80) end
  for i = 0, 199 do c.addText({ i % 10 * 50, math.floor(i / 10) * 14 }, "Text " .. i, 0xFFFFFFFF) end
  for i = 0, 49 do c.addItem({ i * 10, 260 }, "minecraft:diamond_sword", 0.5) end
  local o = c3.create({ 0, 0, 0 })
  for i = 0, 499 do o.addBox(i % 20 - 10, math.floor(i / 20) - 5, 10, 0.8, 0.8, 0.8, 0xFF000040) end
  for i = 1, 20 do o.addFrame({ i, 3, 6 }).addText({ 0, 0 }, "Frame " .. i, 0xFFFFFFFF, 3) end
end

stages.look = function(ni) ni.look(-120, 35) end
stages.fly = function(ni) ni.launch(0, -90, 2) end

stages.keys = function()
  test.put("keys_ready", true)
  local out, timer = {}, os.startTimer(3)
  while true do
    local e = table.pack(os.pullEvent())
    if e[1] == "timer" and e[2] == timer then break end
    if e[1] == "key" then out[#out + 1] = ("key %d %s"):format(e[2], e[3])
    elseif e[1] == "char" or e[1] == "key_up" then out[#out + 1] = e[1] .. " " .. e[2] end
  end
  test.put("keys", table.concat(out, "|"))
end

-- Programs which keep running in the background. These are files which return a function, to be called repeatedly.
local update
for _, name in ipairs { "ore_xray", "radar", "status_hud" } do
  stages[name] = function() update = dofile("/" .. name .. ".lua") update() end
end
stages.stop = function(ni) update = nil stages.clear(ni) end

test.put("ready", true)
parallel.waitForAny(function()
  while true do
    local _, stage = os.pullEvent("stage")
    stages[stage](peripheral.wrap("back"))
    test.put("stage_" .. stage, true)
  end
end, function()
  while true do
    local current = update
    if current then
      local ok, err = pcall(current)
      if not ok and update == current then error(err, 0) end -- Ignore errors if we were stopped halfway through
    end
    sleep(0)
  end
end)
