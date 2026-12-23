-- Checks the metadata of all sorts of blocks.
local p = peripheral.find("manipulator")

local sign = p.getBlockMeta(1, 0, 0)
expect(sign.name, "minecraft:oak_sign", "sign")
expect(sign.displayName, "Oak Sign", "displayName")
expect(sign.lines[1], "Hello", "line 1")
expect(sign.lines[2], "", "line 2")
expect(sign.lines[5], "Back", "line 5")
expect(sign.state.rotation, 8, "rotation")
expect(sign.state.waterlogged, false, "waterlogged")

local hive = p.getBlockMeta(2, 0, 0)
expect(hive.name, "minecraft:beehive", "beehive")
expect(hive.honeyLevel, 3, "honeyLevel")
expect(hive.beeCount, 1, "beeCount")

local bedrock = p.getBlockMeta(3, 0, 0)
expect(bedrock.hardness, -1, "hardness")
expect(bedrock.colour, 0x707070, "colour")
expect(bedrock.color, 0x707070, "color")

local wire = p.getBlockMeta(4, 0, 0)
expect(wire.state.power, 15, "power")
expect(p.getBlockMeta(0, 5, 0).name, "minecraft:air", "air")
expect(p.getBlockMeta(0, 0, 0).name, "plethora:manipulator_mark_2", "manipulator")

local blocks, count = {}, 0
for _, block in pairs(p.scan()) do
  blocks[block.x .. "," .. block.y .. "," .. block.z] = block
  count = count + 1
end
expect(count, 17 ^ 3, "scanned blocks")
expect(blocks["3,0,0"].name, "minecraft:bedrock", "scan")
expect(blocks["2,0,0"].state.honey_level, 3, "scan state")
expect(blocks["8,8,8"] ~= nil and blocks["-8,-8,-8"] ~= nil, true, "corners")

p.getBlockMeta(8, -8, 8)
expectError("X coordinate out of bounds (between -8 and 8)", p.getBlockMeta, 9, 0, 0)
expectError("Y coordinate out of bounds (between -8 and 8)", p.getBlockMeta, 0, -9, 0)
expectError("Z coordinate out of bounds (between -8 and 8)", p.getBlockMeta, 0, 0, 100)
expectError("number expected", p.getBlockMeta, "a", 0, 0)

-- Modules
local modules = p.listModules()
table.sort(modules)
expect(table.concat(modules, " "), "plethora:laser plethora:scanner plethora:sensor", "listModules")
expect(p.hasModule("plethora:laser"), true, "hasModule")
expect(p.hasModule("plethora:glasses"), false, "hasModule")
expect(p.hasModule("Not valid!"), false, "hasModule with an invalid name")
expect(p.filterModules("Not valid!"), nil, "filterModules with an invalid name")
local filtered = p.filterModules("plethora:scanner")
expect(keys(filtered), "filterModules getBlockMeta getDocs hasModule listModules scan", "filterModules")
expect(#filtered.listModules(), 1, "filtered.listModules")
expect(filtered.getBlockMeta(3, 0, 0).name, "minecraft:bedrock", "filtered.getBlockMeta")
expect(p.filterModules("plethora:glasses"), nil, "filterModules with a missing module")
expect(p.filterModules(), nil, "filterModules without modules")
for name, doc in pairs(p.getDocs()) do expect(p.getDocs(name), doc, name) end

-- Lasers
expectError("Potency out of range (between 0.5 and 5.0)", p.fire, 0, 0, 0.1)
expectError("Potency out of range (between 0.5 and 5.0)", p.fire, 0, 0, 6)
expectError("number expected", p.fire, 0, 0)
expectError("number expected, got nan", p.fire, 0 / 0, 0, 1)
