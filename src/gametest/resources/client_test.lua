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

test.put("ready", true)
while true do
  local _, stage = os.pullEvent("stage")
  stages[stage](peripheral.wrap("back"))
  test.put("stage_" .. stage, true)
end
