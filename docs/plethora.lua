---@meta
-- Type definitions for Plethora: Vibed, for use with the Lua language server (such as in Visual Studio Code).
--
-- Tell your editor what a peripheral is, and it knows the rest:
--   local neuralInterface = peripheral.wrap("back") --[[@as plethora.NeuralInterface]]
--
-- Generated from the code. Run ./gradlew generateDocs after changing a method.

--- Anything which has modules.
---@class plethora.Modules
local Modules = {}

--- Get a copy of this object with only the methods of these modules.
---@param ... string The names of the modules to keep.
---@return table|nil
function Modules.filterModules(...) end

--- Get the description of a method, or a table with those of all methods.
---@param name? string The name of a method. Leave it out to get all of them.
---@return string|table
function Modules.getDocs(name) end

--- Get metadata about this object.
---@return table
function Modules.getMetadata() end

--- Check whether a module is available.
---@param module string The name of the module, such as `"plethora:scanner"`.
---@return boolean
function Modules.hasModule(module) end

--- Get the modules which are available.
---@return string[]
function Modules.listModules() end

--- A block scanner.
---@class plethora.Scanner: plethora.Modules
local Scanner = {}

--- Get metadata about a single block nearby.
---@param x integer How many blocks to the east, or to the west if negative.
---@param y integer How many blocks up, or down if negative.
---@param z integer How many blocks to the south, or to the north if negative.
---@return plethora.BlockMeta
function Scanner.getBlockMeta(x, y, z) end

--- Get all blocks nearby. Those in chunks which are not loaded are `minecraft:void_air`.
---@return plethora.ScannedBlock[]
function Scanner.scan() end

--- An entity sensor.
---@class plethora.Sensor: plethora.Modules
local Sensor = {}

--- Get metadata about a nearby entity, by its UUID.
---@param id string The UUID of the entity. You get this from the `id` field of `sense`.
---@return plethora.EntityMeta|nil
function Sensor.getMetaByID(id) end

--- Get metadata about a nearby entity, by its name.
---@param name string The name of a player, or the type of another entity: either its name (`"Sheep"`) or its ID (`"minecraft:sheep"`).
---@return plethora.EntityMeta|nil
function Sensor.getMetaByName(name) end

--- Get all entities nearby.
---@return plethora.ScannedEntity[]
function Sensor.sense() end

--- An introspection module.
---@class plethora.Introspection: plethora.Modules
local Introspection = {}

--- Get your ender chest.
---@return plethora.Inventory
function Introspection.getEnder() end

--- Get the items you are holding and wearing.
---@return plethora.Inventory
function Introspection.getEquipment() end

--- Get your UUID, or that of the player the module is bound to.
---@return string
function Introspection.getID() end

--- Get your inventory, including the hotbar.
---@return plethora.Inventory
function Introspection.getInventory() end

--- Get metadata about yourself, or the player the module is bound to.
---@return plethora.EntityMeta
function Introspection.getMetaOwner() end

--- Get your name, or that of the player the module is bound to.
---@return string
function Introspection.getName() end

--- A frickin' laser beam.
---@class plethora.Laser: plethora.Modules
local Laser = {}

--- Fire a laser in a direction.
---@param yaw number The horizontal direction in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
---@param pitch number The vertical direction in degrees: -90 is up, 0 is straight ahead and 90 is down.
---@param potency number How strong the laser is, from 0.5 to 5.
function Laser.fire(yaw, pitch, potency) end

--- A kinetic augment in a neural interface.
---@class plethora.Kinetic: plethora.Modules
local Kinetic = {}

--- Launch yourself in a direction.
---@param yaw number The horizontal direction in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
---@param pitch number The vertical direction in degrees: -90 is up, 0 is straight ahead and 90 is down.
---@param power number How hard to launch, from 0 to 4.
function Kinetic.launch(yaw, pitch, power) end

--- Look in a direction.
---@param yaw number The horizontal direction in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
---@param pitch number The vertical direction in degrees: -90 is up, 0 is straight ahead and 90 is down.
function Kinetic.look(yaw, pitch) end

--- Left click with the item in your main hand. Returns whether this did something, and what it was used on.
---@return boolean
---@return string|nil
function Kinetic.swing() end

--- Right click with the item you are holding. Returns whether this did something, and what it was used on.
---@param duration? integer How long to hold the button, in ticks (1/20 of a second). This is needed for things such as bows. 0 by default.
---@param hand? string Either `"main"` or `"off"`. The main hand by default. Turtles do not have this argument, and always use the selected slot.
---@return boolean
---@return string|nil
function Kinetic.use(duration, hand) end

--- A kinetic augment in a turtle.
---@class plethora.TurtleKinetic: plethora.Modules
local TurtleKinetic = {}

--- Left click with the item in the selected slot. Returns whether this did something, and what it was used on.
---@return boolean
---@return string|nil
function TurtleKinetic.swing() end

--- Right click with the item in the selected slot. Returns whether this did something, and what it was used on.
---@param duration? integer How long to hold the button, in ticks (1/20 of a second). This is needed for things such as bows. 0 by default.
---@return boolean
---@return string|nil
function TurtleKinetic.use(duration) end

--- Overlay glasses.
---@class plethora.Glasses: plethora.Modules
local Glasses = {}

--- Get the 2D canvas, which is drawn on your screen.
---@return plethora.Canvas2d
function Glasses.canvas() end

--- Get the 3D canvas, which is drawn in the world.
---@return plethora.Canvas3d
function Glasses.canvas3d() end

--- A clock.
---@class plethora.Clock: plethora.Modules
local Clock = {}

--- Get the angle of the sun in degrees. It is 0 when right above you.
---@return number
function Clock.getCelestialAngle() end

--- Get the number of days that have passed in this world.
---@return integer
function Clock.getDay() end

--- Get the phase of the moon, from 0 to 7.
---@return integer
function Clock.getMoonPhase() end

--- Get the time of the day, in ticks.
---@return integer
function Clock.getTime() end

--- A daylight sensor, as a module or as a block.
---@class plethora.DaylightSensor: plethora.Modules
local DaylightSensor = {}

--- Get the light level from blocks nearby.
---@return integer
function DaylightSensor.getBlockLight() end

--- Get the light level from the sky.
---@return integer
function DaylightSensor.getSkyLight() end

--- Get the weather: "clear", "rain" or "thunder".
---@return string
function DaylightSensor.getWeather() end

--- Check whether this world has a sky.
---@return boolean
function DaylightSensor.hasSky() end

--- A note block, as a module or as a block.
---@class plethora.NoteBlock: plethora.Modules
local NoteBlock = {}

--- Play a note, like a note block does.
---@param instrument string|integer The name of an instrument, or its number starting at 0.
---@param pitch integer From 0 to 24. Each step is a semitone, so 12 steps are an octave. 0 is a low F sharp.
---@param volume? number From 0.1 to 5. 3 by default, which is as loud as a normal note block. Higher volumes can be heard from further away.
function NoteBlock.playNote(instrument, pitch, volume) end

--- Play any sound of the game.
---@param sound string The name of a sound, such as `"minecraft:entity.cow.ambient"`. These are the same as for the `/playsound` command.
---@param pitch? number How fast and high it sounds, from 0 to 2. 1 by default, which is the normal speed.
---@param volume? number From 0.1 to 5. 1 by default. Higher volumes can be heard from further away.
function NoteBlock.playSound(sound, pitch, volume) end

--- All modules of a neural interface. Only the methods of the modules in it are available.
---@class plethora.NeuralInterface: plethora.Scanner, plethora.Sensor, plethora.Introspection, plethora.Laser, plethora.Kinetic, plethora.Glasses, plethora.Clock, plethora.DaylightSensor, plethora.NoteBlock

--- All modules of a manipulator. Only the methods of the modules in it are available.
---@class plethora.Manipulator: plethora.Scanner, plethora.Sensor, plethora.Introspection, plethora.Laser, plethora.Clock, plethora.DaylightSensor, plethora.NoteBlock

--- The inventory of a player.
---@class plethora.Inventory
local Inventory = {}

--- Eat or drink an item. Returns whether this is possible.
---@param slot integer The number of the slot, starting at 1.
---@return boolean
function Inventory.consume(slot) end

--- Drop an item on the ground. Returns the number of items dropped.
---@param slot integer The number of the slot, starting at 1.
---@param limit? integer The largest number of items to move. The whole stack by default.
---@param direction? string Where to drop it: `"forward"`, `"backward"`, or a side such as `"up"` or `"north"`. By default it is dropped on the spot.
---@return integer
function Inventory.drop(slot, limit, direction) end

--- Get detailed information about an item.
---@param slot integer The number of the slot, starting at 1.
---@return plethora.ItemDetails|nil
function Inventory.getItemDetail(slot) end

--- Get the maximum number of items which fit in a slot.
---@param slot integer The number of the slot, starting at 1.
---@return integer
function Inventory.getItemLimit(slot) end

--- Get all items in this inventory, as a table with an entry for each slot which is not empty.
---@return table
function Inventory.list() end

--- Move items from another inventory into this one. Returns the number of items moved.
---@param fromName string The name of the inventory to take the items from. This has to be a peripheral which is attached to the same computer.
---@param fromSlot integer The slot to take the items from.
---@param limit? integer The largest number of items to move. The whole stack by default.
---@param toSlot? integer The slot to put the items in. Any slot by default.
---@return integer
function Inventory.pullItems(fromName, fromSlot, limit, toSlot) end

--- Move items to another inventory. Returns the number of items moved.
---@param toName string The name of the inventory to move the items to. This has to be a peripheral which is attached to the same computer.
---@param fromSlot integer The slot to take the items from.
---@param limit? integer The largest number of items to move. The whole stack by default.
---@param toSlot? integer The slot to put the items in. Any slot by default.
---@return integer
function Inventory.pushItems(toName, fromSlot, limit, toSlot) end

--- Get the number of slots in this inventory.
---@return integer
function Inventory.size() end

--- Part of a 2D canvas.
---@class plethora.Canvas2d
local Canvas2d = {}

--- Create a new dot, which is a square centred on its position.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@param size? number How large it is. 1 by default.
---@return plethora.Dot2d
function Canvas2d.addDot(position, colour, size) end

--- Create a new group, which moves everything in it.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@return plethora.Group2d
function Canvas2d.addGroup(position) end

--- Create a new item icon.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@param item string The name of an item, such as `"minecraft:diamond"`.
---@param scale? number How large it is, which has to be more than 0. 1 by default.
---@return plethora.Item2d
function Canvas2d.addItem(position, item, scale) end

--- Create a new line.
---@param start table Where the line starts, as `{ x, y }`.
---@param finish table Where the line ends, as `{ x, y }`.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@param thickness? number How thick the lines are. 1 by default.
---@return plethora.Line2d
function Canvas2d.addLine(start, finish, colour, thickness) end

--- Create lines between many points, and back to the first one.
---@param ... table|number Each point, as `{ x, y }`. There can be at most 255 of them.
---@return plethora.Lines2d
function Canvas2d.addLines(...) end

--- Create a new polygon, composed of many points.
---@param ... table|number Each point, as `{ x, y }`. There can be at most 255 of them.
---@return plethora.Polygon2d
function Canvas2d.addPolygon(...) end

--- Create a new rectangle.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
---@param width number How wide it is.
---@param height number How high it is.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@return plethora.Rectangle2d
function Canvas2d.addRectangle(x, y, width, height, colour) end

--- Create a new text object.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@param contents string The text, of at most 512 characters.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@param size? number The scale of the text. At a size of 1, letters are 7 high.
---@return plethora.Text2d
function Canvas2d.addText(position, contents, colour, size) end

--- Create a new triangle, composed of three points.
---@param p1 table The first point, as `{ x, y }`.
---@param p2 table The second point.
---@param p3 table The third point.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@return plethora.Triangle2d
function Canvas2d.addTriangle(p1, p2, p3, colour) end

--- Remove all objects from this group.
function Canvas2d.clear() end

--- Get the width and height of this canvas.
---@return integer
---@return integer
function Canvas2d.getSize() end

--- Part of a 2D canvas.
---@class plethora.Group2d
local Group2d = {}

--- Create a new dot, which is a square centred on its position.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@param size? number How large it is. 1 by default.
---@return plethora.Dot2d
function Group2d.addDot(position, colour, size) end

--- Create a new group, which moves everything in it.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@return plethora.Group2d
function Group2d.addGroup(position) end

--- Create a new item icon.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@param item string The name of an item, such as `"minecraft:diamond"`.
---@param scale? number How large it is, which has to be more than 0. 1 by default.
---@return plethora.Item2d
function Group2d.addItem(position, item, scale) end

--- Create a new line.
---@param start table Where the line starts, as `{ x, y }`.
---@param finish table Where the line ends, as `{ x, y }`.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@param thickness? number How thick the lines are. 1 by default.
---@return plethora.Line2d
function Group2d.addLine(start, finish, colour, thickness) end

--- Create lines between many points, and back to the first one.
---@param ... table|number Each point, as `{ x, y }`. There can be at most 255 of them.
---@return plethora.Lines2d
function Group2d.addLines(...) end

--- Create a new polygon, composed of many points.
---@param ... table|number Each point, as `{ x, y }`. There can be at most 255 of them.
---@return plethora.Polygon2d
function Group2d.addPolygon(...) end

--- Create a new rectangle.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
---@param width number How wide it is.
---@param height number How high it is.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@return plethora.Rectangle2d
function Group2d.addRectangle(x, y, width, height, colour) end

--- Create a new text object.
---@param position table The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
---@param contents string The text, of at most 512 characters.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@param size? number The scale of the text. At a size of 1, letters are 7 high.
---@return plethora.Text2d
function Group2d.addText(position, contents, colour, size) end

--- Create a new triangle, composed of three points.
---@param p1 table The first point, as `{ x, y }`.
---@param p2 table The second point.
---@param p3 table The third point.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@return plethora.Triangle2d
function Group2d.addTriangle(p1, p2, p3, colour) end

--- Remove all objects from this group.
function Group2d.clear() end

--- Get the position of this object.
---@return number
---@return number
function Group2d.getPosition() end

--- Remove this object, and everything in it, from the canvas.
function Group2d.remove() end

--- Set the position of this object.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Group2d.setPosition(x, y) end

--- Part of a 2D canvas.
---@class plethora.Rectangle2d
local Rectangle2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Rectangle2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Rectangle2d.getColor() end

--- Get the colour of this object.
---@return integer
function Rectangle2d.getColour() end

--- Get the position of this object.
---@return number
---@return number
function Rectangle2d.getPosition() end

--- Get the width and height of this rectangle.
---@return number
---@return number
function Rectangle2d.getSize() end

--- Remove this object, and everything in it, from the canvas.
function Rectangle2d.remove() end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Rectangle2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Rectangle2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Rectangle2d.setColour(colour) end

--- Set the position of this object.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Rectangle2d.setPosition(x, y) end

--- Set the size of this rectangle.
---@param width number How wide it is.
---@param height number How high it is.
function Rectangle2d.setSize(width, height) end

--- Part of a 2D canvas.
---@class plethora.Line2d
local Line2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Line2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Line2d.getColor() end

--- Get the colour of this object.
---@return integer
function Line2d.getColour() end

--- Get the position of one of the points.
---@param index integer The number of the point, starting at 1.
---@return number
---@return number
function Line2d.getPoint(index) end

--- Get the scale of this object, or the thickness of a line.
---@return number
function Line2d.getScale() end

--- Remove this object, and everything in it, from the canvas.
function Line2d.remove() end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Line2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Line2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Line2d.setColour(colour) end

--- Move one of the points.
---@param index integer The number of the point, starting at 1.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Line2d.setPoint(index, x, y) end

--- Set the scale of this object, or the thickness of a line.
---@param scale number The new scale, which has to be more than 0.
function Line2d.setScale(scale) end

--- Part of a 2D canvas.
---@class plethora.Lines2d
local Lines2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Lines2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Lines2d.getColor() end

--- Get the colour of this object.
---@return integer
function Lines2d.getColour() end

--- Get the position of one of the points.
---@param index integer The number of the point, starting at 1.
---@return number
---@return number
function Lines2d.getPoint(index) end

--- Get the number of points.
---@return integer
function Lines2d.getPointCount() end

--- Get the scale of this object, or the thickness of a line.
---@return number
function Lines2d.getScale() end

--- Add a point, at the end unless an index is given.
---@overload fun(index: integer, x: number, y: number)
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Lines2d.insertPoint(x, y) end

--- Remove this object, and everything in it, from the canvas.
function Lines2d.remove() end

--- Remove one of the points.
---@param index integer The number of the point, starting at 1.
function Lines2d.removePoint(index) end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Lines2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Lines2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Lines2d.setColour(colour) end

--- Move one of the points.
---@param index integer The number of the point, starting at 1.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Lines2d.setPoint(index, x, y) end

--- Set the scale of this object, or the thickness of a line.
---@param scale number The new scale, which has to be more than 0.
function Lines2d.setScale(scale) end

--- Part of a 2D canvas.
---@class plethora.Dot2d
local Dot2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Dot2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Dot2d.getColor() end

--- Get the colour of this object.
---@return integer
function Dot2d.getColour() end

--- Get the position of this object.
---@return number
---@return number
function Dot2d.getPosition() end

--- Get the scale of this object, or the thickness of a line.
---@return number
function Dot2d.getScale() end

--- Remove this object, and everything in it, from the canvas.
function Dot2d.remove() end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Dot2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Dot2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Dot2d.setColour(colour) end

--- Set the position of this object.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Dot2d.setPosition(x, y) end

--- Set the scale of this object, or the thickness of a line.
---@param scale number The new scale, which has to be more than 0.
function Dot2d.setScale(scale) end

--- Part of a 2D canvas.
---@class plethora.Triangle2d
local Triangle2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Triangle2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Triangle2d.getColor() end

--- Get the colour of this object.
---@return integer
function Triangle2d.getColour() end

--- Get the position of one of the points.
---@param index integer The number of the point, starting at 1.
---@return number
---@return number
function Triangle2d.getPoint(index) end

--- Remove this object, and everything in it, from the canvas.
function Triangle2d.remove() end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Triangle2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Triangle2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Triangle2d.setColour(colour) end

--- Move one of the points.
---@param index integer The number of the point, starting at 1.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Triangle2d.setPoint(index, x, y) end

--- Part of a 2D canvas.
---@class plethora.Polygon2d
local Polygon2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Polygon2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Polygon2d.getColor() end

--- Get the colour of this object.
---@return integer
function Polygon2d.getColour() end

--- Get the position of one of the points.
---@param index integer The number of the point, starting at 1.
---@return number
---@return number
function Polygon2d.getPoint(index) end

--- Get the number of points.
---@return integer
function Polygon2d.getPointCount() end

--- Add a point, at the end unless an index is given.
---@overload fun(index: integer, x: number, y: number)
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Polygon2d.insertPoint(x, y) end

--- Remove this object, and everything in it, from the canvas.
function Polygon2d.remove() end

--- Remove one of the points.
---@param index integer The number of the point, starting at 1.
function Polygon2d.removePoint(index) end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Polygon2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Polygon2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Polygon2d.setColour(colour) end

--- Move one of the points.
---@param index integer The number of the point, starting at 1.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Polygon2d.setPoint(index, x, y) end

--- Part of a 2D canvas.
---@class plethora.Text2d
local Text2d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Text2d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Text2d.getColor() end

--- Get the colour of this object.
---@return integer
function Text2d.getColour() end

--- Get the distance between two lines of text.
---@return integer
function Text2d.getLineHeight() end

--- Get the position of this object.
---@return number
---@return number
function Text2d.getPosition() end

--- Get the scale of this object, or the thickness of a line.
---@return number
function Text2d.getScale() end

--- Get the text of this object.
---@return string
function Text2d.getText() end

--- Check whether the text has a shadow.
---@return boolean
function Text2d.hasShadow() end

--- Remove this object, and everything in it, from the canvas.
function Text2d.remove() end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Text2d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Text2d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Text2d.setColour(colour) end

--- Set the distance between two lines of text.
---@param height integer How high it is.
function Text2d.setLineHeight(height) end

--- Set the position of this object.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Text2d.setPosition(x, y) end

--- Set the scale of this object, or the thickness of a line.
---@param scale number The new scale, which has to be more than 0.
function Text2d.setScale(scale) end

--- Set whether the text has a shadow.
---@param shadow boolean Whether the text has a shadow, which makes it easier to read.
function Text2d.setShadow(shadow) end

--- Set the text of this object.
---@param contents string The text, of at most 512 characters. See `addText`.
function Text2d.setText(contents) end

--- Part of a 2D canvas.
---@class plethora.Item2d
local Item2d = {}

--- Get the name of the item which is shown.
---@return string
function Item2d.getItem() end

--- Get the position of this object.
---@return number
---@return number
function Item2d.getPosition() end

--- Get the scale of this object, or the thickness of a line.
---@return number
function Item2d.getScale() end

--- Remove this object, and everything in it, from the canvas.
function Item2d.remove() end

--- Set the item to show.
---@param item string The name of an item, such as `"minecraft:diamond"`.
function Item2d.setItem(item) end

--- Set the position of this object.
---@param x number The position from left to right.
---@param y number The position from top to bottom.
function Item2d.setPosition(x, y) end

--- Set the scale of this object, or the thickness of a line.
---@param scale number The new scale, which has to be more than 0.
function Item2d.setScale(scale) end

--- Part of a 3D canvas.
---@class plethora.Canvas3d
local Canvas3d = {}

--- Remove all objects from this group.
function Canvas3d.clear() end

--- Create a new origin to put 3D objects in, relative to your current position.
---@param offset? table Where to put the origin relative to your eyes, as `{ x, y, z }`. Exactly at your eyes by default.
---@return plethora.Origin3d
function Canvas3d.create(offset) end

--- Part of a 3D canvas.
---@class plethora.Origin3d
local Origin3d = {}

--- Create a new box.
---@param x number The position of the western side.
---@param y number The position of the bottom.
---@param z number The position of the northern side.
---@param width? number The size from west to east. 1 by default.
---@param height? number The size from bottom to top. 1 by default.
---@param depth? number The size from north to south. 1 by default.
---@param colour? integer The colour, as `0xRRGGBBAA`. White by default.
---@return plethora.Box3d
function Origin3d.addBox(x, y, z, width, height, depth, colour) end

--- Create a new frame, which shows 2D objects in the world.
---@param position table The position, as `{ x, y, z }` or `{ x = 1, y = 2, z = 3 }`.
---@return plethora.Frame3d
function Origin3d.addFrame(position) end

--- Create a new item model.
---@param position table The position, as `{ x, y, z }` or `{ x = 1, y = 2, z = 3 }`.
---@param item string The name of an item, such as `"minecraft:diamond"`.
---@param scale? number How large it is, which has to be more than 0. 1 by default.
---@return plethora.Item3d
function Origin3d.addItem(position, item, scale) end

--- Remove all objects from this group.
function Origin3d.clear() end

--- Move this origin to your current position, plus an offset.
---@param offsetX? number How far to the east of your eyes. 0 by default.
---@param offsetY? number How far above your eyes. 0 by default.
---@param offsetZ? number How far to the south of your eyes. 0 by default.
function Origin3d.recenter(offsetX, offsetY, offsetZ) end

--- Remove this object, and everything in it, from the canvas.
function Origin3d.remove() end

--- Part of a 3D canvas.
---@class plethora.Box3d
local Box3d = {}

--- Get the alpha (opacity) of this object.
---@return integer
function Box3d.getAlpha() end

--- Get the colour of this object.
---@return integer
function Box3d.getColor() end

--- Get the colour of this object.
---@return integer
function Box3d.getColour() end

--- Get the position of this object.
---@return number
---@return number
---@return number
function Box3d.getPosition() end

--- Get the width, height and depth of this box.
---@return number
---@return number
---@return number
function Box3d.getSize() end

--- Check whether blocks can hide this object.
---@return boolean
function Box3d.isDepthTested() end

--- Remove this object, and everything in it, from the canvas.
function Box3d.remove() end

--- Set the alpha (opacity) of this object, leaving the rest of its colour as it is.
---@param alpha integer The opacity, from 0 (invisible) to 255.
function Box3d.setAlpha(alpha) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The colour, as `0xRRGGBBAA`. White by default.
function Box3d.setColor(colour) end

--- Set the colour of this object.
---@overload fun(r: integer, g: integer, b: integer, alpha?: integer)
---@param colour integer The new colour, as `0xRRGGBBAA`.
function Box3d.setColour(colour) end

--- Choose whether blocks can hide this object. Use `false` to see it through walls.
---@param depthTested boolean `true` to hide the object behind blocks, or `false` to see it through walls.
function Box3d.setDepthTested(depthTested) end

--- Set the position of this object.
---@param x number The position from west to east.
---@param y number The position from bottom to top.
---@param z number The position from north to south.
function Box3d.setPosition(x, y, z) end

--- Set the size of this box.
---@param width number How wide it is.
---@param height number How high it is.
---@param depth number How deep it is, from north to south.
function Box3d.setSize(width, height, depth) end

--- Part of a 3D canvas.
---@class plethora.Item3d
local Item3d = {}

--- Get the name of the item which is shown.
---@return string
function Item3d.getItem() end

--- Get the position of this object.
---@return number
---@return number
---@return number
function Item3d.getPosition() end

--- Get the rotation of this object in degrees, or nil if it always faces the player.
---@return number|nil
---@return number|nil
---@return number|nil
function Item3d.getRotation() end

--- Get the scale of this object, or the thickness of a line.
---@return number
function Item3d.getScale() end

--- Check whether blocks can hide this object.
---@return boolean
function Item3d.isDepthTested() end

--- Remove this object, and everything in it, from the canvas.
function Item3d.remove() end

--- Choose whether blocks can hide this object. Use `false` to see it through walls.
---@param depthTested boolean `true` to hide the object behind blocks, or `false` to see it through walls.
function Item3d.setDepthTested(depthTested) end

--- Set the item to show.
---@param item string The name of an item, such as `"minecraft:diamond"`.
function Item3d.setItem(item) end

--- Set the position of this object.
---@param x number The position from west to east.
---@param y number The position from bottom to top.
---@param z number The position from north to south.
function Item3d.setPosition(x, y, z) end

--- Set the rotation of this object in degrees. Without arguments it always faces the player.
---@param x? number Tilts it forwards or backwards.
---@param y? number Turns it to the left or right.
---@param z? number Turns it like the hands of a clock.
function Item3d.setRotation(x, y, z) end

--- Set the scale of this object, or the thickness of a line.
---@param scale number The new scale, which has to be more than 0.
function Item3d.setScale(scale) end

--- Part of a 3D canvas.
---@class plethora.Frame3d: plethora.Canvas2d
local Frame3d = {}

--- Get the position of this object.
---@return number
---@return number
---@return number
function Frame3d.getPosition() end

--- Get the rotation of this object in degrees, or nil if it always faces the player.
---@return number|nil
---@return number|nil
---@return number|nil
function Frame3d.getRotation() end

--- Check whether blocks can hide this object.
---@return boolean
function Frame3d.isDepthTested() end

--- Remove this object, and everything in it, from the canvas.
function Frame3d.remove() end

--- Choose whether blocks can hide this object. Use `false` to see it through walls.
---@param depthTested boolean `true` to hide the object behind blocks, or `false` to see it through walls.
function Frame3d.setDepthTested(depthTested) end

--- Set the position of this object.
---@param x number The position from west to east.
---@param y number The position from bottom to top.
---@param z number The position from north to south.
function Frame3d.setPosition(x, y, z) end

--- Set the rotation of this object in degrees. Without arguments it always faces the player.
---@param x? number Tilts it forwards or backwards.
---@param y? number Turns it to the left or right.
---@param z? number Turns it like the hands of a clock.
function Frame3d.setRotation(x, y, z) end

--- A redstone integrator.
---@class plethora.RedstoneIntegrator
local RedstoneIntegrator = {}

--- Get the strength of the redstone signal a side receives.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return integer
function RedstoneIntegrator.getAnalogInput(side) end

--- Get the strength of the redstone signal that the integrator gives on a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return integer
function RedstoneIntegrator.getAnalogOutput(side) end

--- Get the strength of the redstone signal a side receives.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return integer
function RedstoneIntegrator.getAnalogueInput(side) end

--- Get the strength of the redstone signal that the integrator gives on a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return integer
function RedstoneIntegrator.getAnalogueOutput(side) end

--- Get the bundled cable signal a side receives.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return integer
function RedstoneIntegrator.getBundledInput(side) end

--- Get the bundled cable signal that the integrator gives on a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return integer
function RedstoneIntegrator.getBundledOutput(side) end

--- Check whether a side receives a redstone signal.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return boolean
function RedstoneIntegrator.getInput(side) end

--- Check whether the integrator gives a redstone signal on a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@return boolean
function RedstoneIntegrator.getOutput(side) end

--- Get the names of all sides.
---@return string[]
function RedstoneIntegrator.getSides() end

--- Set the strength of the redstone signal of a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@param strength integer The strength of the signal, from 0 to 15.
function RedstoneIntegrator.setAnalogOutput(side, strength) end

--- Set the strength of the redstone signal of a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@param strength integer The strength of the signal, from 0 to 15.
function RedstoneIntegrator.setAnalogueOutput(side, strength) end

--- Set the bundled cable signal of a side.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@param colours integer The colours which are on, as used by `colours`.
function RedstoneIntegrator.setBundledOutput(side, colours) end

--- Turn the redstone signal of a side on (at full strength) or off.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@param on boolean Whether to give a signal.
function RedstoneIntegrator.setOutput(side, on) end

--- Check whether a side receives all of the given colours of a bundled cable signal.
---@param side string A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
---@param colours integer The colours to check. All of them have to be on.
---@return boolean
function RedstoneIntegrator.testBundledInput(side, colours) end

--- Methods Plethora adds to a block.
---@class plethora.Furnace
local Furnace = {}

--- Get how many ticks the current fuel burns in total.
---@return integer
function Furnace.getBurnTime() end

--- Get how many ticks the current item has been cooking for.
---@return integer
function Furnace.getCookTime() end

--- Get how many ticks the current fuel will keep burning.
---@return integer
function Furnace.getRemainingBurnTime() end

--- Methods Plethora adds to a block.
---@class plethora.BrewingStand
local BrewingStand = {}

--- Get how many ticks are left until the potions are done.
---@return integer
function BrewingStand.getBrewTime() end

--- Methods Plethora adds to a block.
---@class plethora.Sign
local Sign = {}

--- Get all lines of text: four on the front, and then four on the back.
---@return string[]
function Sign.getSignText() end

--- Set all lines of text: four on the front, and then four on the back.
---@param ... string At most eight lines, of at most 384 characters each. Lines which are left out become empty.
function Sign.setSignText(...) end

--- An item which is part of something else, such as the equipment of an entity.
---@class plethora.Item
local Item = {}

--- Get the details of this item.
---@return plethora.ItemDetails
function Item.getMetadata() end

---@class plethora.ScannedEntity
---@field id string Its UUID, which is different for every entity.
---@field key string The ID of its type, such as `"minecraft:sheep"`.
---@field name string The name of its type, such as `"Sheep"`, or the name of a player.
---@field displayName string The name given with a name tag, or otherwise the same as `name`.
---@field x number How far to the east its eyes are, seen from the sensor.
---@field y number How far up its eyes are, seen from the sensor.
---@field z number How far to the south its eyes are, seen from the sensor.
---@field yaw number The horizontal direction it looks in, from -180 to 180.
---@field pitch number The vertical direction it looks in, from -90 (up) to 90 (down).
---@field motionX number Its speed. For players, this does not include walking, so use `deltaPosX` for them.
---@field motionY number See `motionX`.
---@field motionZ number See `motionX`.
---@field deltaPosX number How far it really moved in the last tick. Use this for players, as it includes walking.
---@field deltaPosY number See `deltaPosX`.
---@field deltaPosZ number See `deltaPosX`.

---@class plethora.EntityMeta.withinBlock
---@field x? number Where in its block the entity's eyes are, from 0 to 1.
---@field y? number See `withinBlock.x`.
---@field z? number See `withinBlock.x`.

---@class plethora.EntityMeta.armor
---@field helmet? plethora.Item What it wears on its head. This can also be a neural interface.
---@field chestplate? plethora.Item What it wears on its body.
---@field leggings? plethora.Item What it wears on its legs.
---@field boots? plethora.Item What it wears on its feet.

---@class plethora.EntityMeta.food
---@field hunger? integer How much food they have, from 0 to 20.
---@field saturation? number A hidden reserve. Players lose this first, and only then food.
---@field hungry? boolean Whether they can eat.

---@class plethora.EntityMeta: plethora.ScannedEntity
---@field health? number Its health. A heart is 2.
---@field maxHealth? number The highest health it can have.
---@field absorption? number Its extra (yellow) hearts.
---@field heldItem? plethora.Item What it holds in its main hand.
---@field offhandItem? plethora.Item What it holds in its other hand.
---@field trinkets? table What it wears in the slots of Trinkets Updated, by group, slot and number. For example, `trinkets.head.face[1]` is a neural interface. Without that mod, this table is empty.
---@field potionEffects? string[] The names of its effects, such as `"Speed"`.
---@field isAirborne? boolean Whether it is off the ground.
---@field isAlive? boolean Whether it is alive.
---@field isBurning? boolean Whether it is on fire.
---@field isChild? boolean Whether it is a baby.
---@field isDead? boolean Whether it is dying.
---@field isElytraFlying? boolean Whether it is flying with elytra.
---@field isInWater? boolean Whether it is in water.
---@field isOnLadder? boolean Whether it is on a ladder or something else it can climb.
---@field isRiding? boolean Whether it is riding something.
---@field isSleeping? boolean Whether it is asleep.
---@field isSneaking? boolean Whether it is sneaking.
---@field isSprinting? boolean Whether it is sprinting.
---@field isWet? boolean Whether it is in water or in the rain.
---@field heldItemSlot? integer The selected slot of the hotbar, from 0 to 8. Add 1 to use it with an inventory.
---@field item? plethora.ItemDetails The details of the item.
---@field woolColour? string The colour of its wool, such as `"light_blue"`. Also available as `woolColor`.
---@field woolColor? string See `woolColour`.
---@field withinBlock? plethora.EntityMeta.withinBlock
---@field armor? plethora.EntityMeta.armor
---@field food? plethora.EntityMeta.food

---@class plethora.ScannedBlock
---@field x integer How many blocks to the east, seen from the scanner.
---@field y integer How many blocks up, seen from the scanner.
---@field z integer How many blocks to the south, seen from the scanner.
---@field name string Its ID, such as `"minecraft:furnace"`.
---@field state table Its properties, such as `{ facing = "north", lit = false }`. These are the same as in the F3 screen.

---@class plethora.BlockMeta.light
---@field block? integer The light level from blocks nearby, from 0 to 15.
---@field sky? integer The light level from the sky, from 0 to 15. Missing in worlds without a sky.

---@class plethora.BlockMeta
---@field name? string Its ID, such as `"minecraft:furnace"`.
---@field displayName? string Its name, such as `"Furnace"`.
---@field translationKey? string The key of its name, such as `"block.minecraft.furnace"`.
---@field state? table Its properties, such as `{ facing = "north", lit = false }`. These are the same as in the F3 screen.
---@field hardness? number How hard it is to break. -1 for blocks which cannot be broken, such as bedrock.
---@field colour? integer Its colour on a map, as `0xRRGGBB`. Also available as `color`.
---@field color? integer See `colour`.
---@field lines? string[] All lines of text: four on the front, and then four on the back.
---@field beeCount? integer How many bees are inside.
---@field honeyLevel? integer How much honey there is, from 0 to 5.
---@field light? plethora.BlockMeta.light

---@class plethora.ItemDetails.armor
---@field armorType? string Where it is worn: `"head"`, `"chest"`, `"legs"` or `"feet"`.
---@field colour? integer The colour of leather armour, as `0xRRGGBB`. Also available as `armor.color`.
---@field color? integer See `armor.colour`.

---@class plethora.ItemDetails.computer
---@field id? integer The ID of the computer, turtle, pocket computer or neural interface.
---@field label? string Its label.
---@field family? string `"normal"`, `"advanced"` or `"command"`.

---@class plethora.ItemDetails.turtle
---@field fuel? integer How much fuel a turtle has.
---@field colour? integer The colour of a turtle, as `0xRRGGBB`. Also available as `turtle.color`.
---@field color? integer See `turtle.colour`.
---@field left? table The upgrade on the left of a turtle, with an `id`, `adjective` and `type`.
---@field right? table The upgrade on the right of a turtle.

---@class plethora.ItemDetails.pocket
---@field colour? integer The colour of a pocket computer, as `0xRRGGBB`. Also available as `pocket.color`.
---@field color? integer See `pocket.colour`.
---@field back? table The upgrade on the back of a pocket computer, with an `id` and `adjective`.
---@field top? table The upgrade on the top of a pocket computer.

---@class plethora.ItemDetails.media
---@field label? string The label of a disk, or the title of a song.
---@field recordTitle? string The title of the song on a music disc.
---@field recordName? string The ID of the song on a music disc.

---@class plethora.ItemDetails.printout
---@field title? string The title of printed pages.
---@field type? string `"page"`, `"pages"` or `"book"`.
---@field pages? integer How many pages there are.
---@field lines? string[] Every line of text.

---@class plethora.ItemDetails.bound
---@field id? string The UUID of the player an introspection module is bound to.
---@field name? string The name of that player.

---@class plethora.ItemDetails
---@field name? string Its ID, such as `"minecraft:diamond_sword"`.
---@field displayName? string Its name, including one given with an anvil.
---@field count? integer How many there are.
---@field maxCount? integer How many fit in a stack.
---@field damage? integer How much a tool has been used. Only for things which can break.
---@field maxDamage? integer How much a tool can be used before it breaks.
---@field durability? number How much is left of a tool, from 0 to 1.
---@field enchantments? table A list of enchantments, each with a `name`, `level` and `displayName`.
---@field rawName? string The key of its name, such as `"item.minecraft.diamond_sword"`.
---@field material? string What it is made of, such as `"diamond"`.
---@field hunger? integer How much food it restores.
---@field saturation? number How filling it is: 0.6 for bread, and 1.2 for a golden carrot.
---@field potion? string The ID of the potion, such as `"minecraft:swiftness"`.
---@field potionType? string `"normal"`, `"splash"` or `"lingering"`.
---@field splash? boolean Whether it is a splash potion.
---@field effects? table A list of effects, each with a `name`, `amplifier`, `duration` in seconds, `color`, and whether it is `instant`.
---@field pages? string[] The text on each page.
---@field author? string Who signed it.
---@field generation? integer 0 for an original, 1 for a copy and 2 for a copy of a copy.
---@field opened? boolean Whether it has been opened since it was made.
---@field banner? table A list of at most six patterns, each with an `id` and a `colour`.
---@field armor? plethora.ItemDetails.armor
---@field computer? plethora.ItemDetails.computer
---@field turtle? plethora.ItemDetails.turtle
---@field pocket? plethora.ItemDetails.pocket
---@field media? plethora.ItemDetails.media
---@field printout? plethora.ItemDetails.printout
---@field bound? plethora.ItemDetails.bound
