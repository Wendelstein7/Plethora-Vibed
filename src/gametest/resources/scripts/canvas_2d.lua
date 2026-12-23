-- Calls every method of every object on a 2D canvas.
local canvas = peripheral.wrap("back").canvas()
expectAll("getSize", { 512, 288 }, canvas.getSize())
expect(keys(canvas), "addDot addGroup addItem addLine addLines addPolygon addRectangle addText addTriangle clear getDocs getSize", "canvas methods")

local function colour(object, default)
  expect(object.getColour(), default, "getColour")
  object.setColour(0x11223344)
  expect(object.getColor(), 0x11223344, "getColor")
  expect(object.getAlpha(), 0x44, "getAlpha")
  object.setAlpha(255)
  expect(object.getColour(), 0x112233FF, "setAlpha")
  object.setColor(1, 2, 3)
  expect(object.getColour(), 0x010203FF, "setColor(r, g, b)")
  object.setColour(255, 254, 253, 252)
  expect(object.getColour(), 0xFFFEFDFC, "setColour(r, g, b, a)")
end

local function position(object, x, y)
  expectAll("getPosition", { x, y }, object.getPosition())
  object.setPosition(-12.5, 34.25)
  expectAll("setPosition", { -12.5, 34.25 }, object.getPosition())
end

local function scale(object, default)
  expect(object.getScale(), default, "getScale")
  object.setScale(2.5)
  expect(object.getScale(), 2.5, "setScale")
  expectError("Scale must be > 0", object.setScale, 0)
  expectError("Scale must be > 0", object.setScale, -1)
  expect(object.getScale(), 2.5, "scale after errors")
end

local rectangle = canvas.addRectangle(1, 2, 3, 4)
expect(keys(rectangle), "getAlpha getColor getColour getDocs getPosition getSize remove setAlpha setColor setColour setPosition setSize", "rectangle")
colour(rectangle, 0xFFFFFFFF) position(rectangle, 1, 2)
expectAll("getSize", { 3, 4 }, rectangle.getSize())
rectangle.setSize(5, 6)
expectAll("setSize", { 5, 6 }, rectangle.getSize())
expectError("number expected", canvas.addRectangle, 1, 2)

local dot = canvas.addDot({ 5, 6 }, 0xFF0000FF, 3)
colour(dot, 0xFF0000FF) position(dot, 5, 6) scale(dot, 3)

local line = canvas.addLine({ x = 1, y = 2 }, { 3, 4 }, 0x00FF00FF, 2)
colour(line, 0x00FF00FF) scale(line, 2)
expectAll("point 1", { 1, 2 }, line.getPoint(1))
expectAll("point 2", { 3, 4 }, line.getPoint(2))
line.setPoint(2, 30, 40)
expectAll("setPoint", { 30, 40 }, line.getPoint(2))
expectError("Index out of range (between 1 and 2)", line.getPoint, 3)
expectError("Index out of range (between 1 and 2)", line.setPoint, 0, 1, 1)
expectError("Expected number for key 2.0, got nil", canvas.addLine, { 1 }, { 2 })

local triangle = canvas.addTriangle({ 1, 2 }, { 3, 4 }, { 5, 6 }, 0x0000FFFF)
colour(triangle, 0x0000FFFF)
expectAll("point 3", { 5, 6 }, triangle.getPoint(3))
triangle.setPoint(1, 9, 8)
expectAll("setPoint", { 9, 8 }, triangle.getPoint(1))

local function points(object)
  expect(object.getPointCount(), 3, "getPointCount")
  object.insertPoint(10, 11) -- At the end
  expectAll("last point", { 10, 11 }, object.getPoint(4))
  object.insertPoint(2, 20, 21)
  expect(object.getPointCount(), 5, "getPointCount")
  expectAll("inserted point", { 20, 21 }, object.getPoint(2))
  expectAll("point after it", { 3, 4 }, object.getPoint(3))
  object.removePoint(1)
  expectAll("point after removing", { 20, 21 }, object.getPoint(1))
  object.setPoint(4, 0, 0)
  expectAll("setPoint", { 0, 0 }, object.getPoint(4))
  expectError("Index out of range (between 1 and 4)", object.removePoint, 5)
  while object.getPointCount() < 255 do object.insertPoint(1, 1) end
  expectError("Too many vertices", object.insertPoint, 1, 1)
  while object.getPointCount() > 0 do object.removePoint(1) end
  expectError("Index out of range", object.getPoint, 1)
end
local polygon = canvas.addPolygon({ 1, 2 }, { 3, 4 }, { 5, 6 }, 0xAABBCCDD)
colour(polygon, 0xAABBCCDD) points(polygon)
local lines = canvas.addLines({ 1, 2 }, { 3, 4 }, { 5, 6 }, 0xAABBCCDD, 4)
colour(lines, 0xAABBCCDD) scale(lines, 4) points(lines)
local many = {}
for i = 1, 256 do many[i] = { i, i } end
expectError("Too many vertices", canvas.addPolygon, table.unpack(many))
expect(canvas.addPolygon(table.unpack(many, 1, 255)).getPointCount(), 255, "largest polygon")

local text = canvas.addText({ 1, 2 }, "Hello\nworld", 0xFFFFFFFF, 2)
colour(text, 0xFFFFFFFF) position(text, 1, 2) scale(text, 2)
expect(text.getText(), "Hello\nworld", "getText")
text.setText("\1674Red\tand \160 \233")
expect(text.getText(), "\1674Red\tand \160 \233", "setText")
expect(text.hasShadow(), false, "hasShadow")
text.setShadow(true)
expect(text.hasShadow(), true, "setShadow")
expect(text.getLineHeight(), 9, "getLineHeight")
text.setLineHeight(12)
expect(text.getLineHeight(), 12, "setLineHeight")
text.setText(("x"):rep(512))
expectError("string length out of bounds (between 0 and 512)", text.setText, ("x"):rep(513))

local item = canvas.addItem({ 1, 2 }, "minecraft:stone", 3)
position(item, 1, 2) scale(item, 3)
expect(item.getItem(), "minecraft:stone", "getItem")
item.setItem("plethora:neural_interface")
expect(item.getItem(), "plethora:neural_interface", "setItem")
expectError("Unknown item 'minecraft:nope'", item.setItem, "minecraft:nope")
expectError("Unknown item 'Not valid!'", canvas.addItem, { 1, 2 }, "Not valid!")

-- Removing a group removes everything in it
local group = canvas.addGroup({ 10, 20 })
position(group, 10, 20)
expect(keys(group), "addDot addGroup addItem addLine addLines addPolygon addRectangle addText addTriangle clear getDocs getPosition remove setPosition", "group")
local inner = group.addGroup({ 1, 1 })
local child = inner.addText({ 0, 0 }, "child")
group.remove()
expectError("", child.getText)
expectError("", inner.addDot, { 0, 0 })
expectError("", group.remove)

expect(type(rectangle.getDocs()), "table", "getDocs")
expect(rectangle.getDocs("setSize"):find("^function") ~= nil, true, "getDocs(name)")
expectError("No such method", rectangle.getDocs, "nope")

canvas.clear()
expectError("", rectangle.getSize)
canvas.addDot({ 0, 0 }) -- The canvas itself still works
test.put("canvas", true)
sleep(0.2)
