-- Controls a player: flicks a lever, shears a sheep, places a block, punches a cow and shoots a bow.
local ni = peripheral.wrap("back")

ni.look(0, 0) -- South
local ok, what = ni.use()
expectAll("lever", { true, "block" }, ok, what)
test.put("lever", true)

ni.look(90, 20) -- West
expectAll("shears", { true, "entity" }, ni.use())

ni.look(-90, 0) -- East
expectAll("place", { true, "block" }, ni.use(0, "off"))
expect(ni.getEquipment().list()[2].count, 4, "cobblestone")

ni.look(180, 20) -- North
expectAll("punch", { true, "entity" }, ni.swing())

test.put("bow", true)
while ni.getEquipment().list()[1].name ~= "minecraft:bow" do sleep(0) end
ni.look(0, -90)
local start = os.clock() -- This counts ticks
expectAll("bow", { true, "item" }, ni.use(20))
expect(os.clock() - start >= 0.9, true, "time spent drawing the bow")
expectAll("nothing", { false, "Nothing to do here" }, ni.swing())

expectError("Unknown hand 'foot'", ni.use, 0, "foot")
expectError("Power out of range (between 0.0 and 4.0)", ni.launch, 0, 0, 5)
