-- Checks the details of all sorts of items. "items" is a table of names to slots.
local containers = { (peripheral.find("minecraft:barrel")), (peripheral.find("minecraft:chest")) }
local function get(name)
  local slot = items[name] - 1
  return containers[math.floor(slot / 27) + 1].getItemDetail(slot % 27 + 1) or error("No item " .. name)
end

for _, material in ipairs { "wood", "stone", "copper", "iron", "gold", "diamond", "netherite" } do
  expect(get("pickaxe_" .. material).material, material, "material")
end
expect(get("chainmail").material, "chainmail", "chainmail")
expect(get("chainmail").armor.armorType, "legs", "leggings")
expect(get("elytra").armor, nil, "elytra")
expect(get("shield").armor, nil, "shield")

local dyed = get("dyed")
expect(dyed.armor.colour, 255, "dyed.colour")
expect(dyed.armor.color, 255, "dyed.color")
expect(dyed.armor.armorType, "head", "dyed.armorType")

local book = get("written_book")
expect(book.author, "Someone", "author")
expect(book.generation, 1, "generation")
expect(#book.pages, 2, "pages")
expect(book.pages[1], "First page", "page 1")
expect(book.pages[2], "Second", "page 2")
expect(book.displayName, "Title", "title")
expect(get("writable_book").pages[2], "b", "writable pages")
expect(get("empty_book").pages, nil, "empty book")

local potion = get("splash_healing")
expect(potion.potionType, "splash", "potionType")
expect(potion.splash, true, "splash")
expect(potion.potion, "minecraft:healing", "potion")
expect(potion.effects[1].instant, true, "instant")
expect(potion.effects[1].name, "Instant Health", "effect")
expect(get("lingering").potionType, "lingering", "lingering")
expect(get("lingering").splash, false, "lingering splash")
local custom = get("custom_potion")
expect(custom.potion, "minecraft:empty", "custom potion")
expect(custom.potionType, "normal", "custom potion type")
expect(custom.effects[1].name, "Speed", "custom effect")
expect(custom.effects[1].amplifier, 2, "custom amplifier")
expect(custom.effects[1].duration, 20, "custom duration")
expect(get("water").effects, nil, "water")

expect(get("golden_apple").hunger, 4, "golden apple")
expectNear(get("golden_apple").saturation, 1.2, "golden apple saturation")
expect(get("stone").hunger, nil, "stone")

local banner = get("banner").banner
expect(#banner, 2, "patterns")
expect(banner[1].id, "cre", "creeper")
expect(banner[1].colour, "lime", "creeper colour")
expect(banner[2].id, "gra", "gradient")
expect(#get("plain_banner").banner, 0, "plain banner")

expect(get("disc").media.recordName, "minecraft:music_disc.cat", "recordName")
expect(get("disc").media.recordTitle, "C418 - cat", "recordTitle")
expect(get("disk").media.label, "Backup", "disk label")
expect(get("stone").media, nil, "stone media")

local computer = get("computer").computer
expect(computer.id, 12, "computer id")
expect(computer.label, "Server", "computer label")
expect(computer.family, "advanced", "computer family")

local turtle = get("turtle")
expect(turtle.computer.family, "normal", "turtle family")
expect(turtle.turtle.fuel, 123, "turtle fuel")
expect(turtle.turtle.colour, 65280, "turtle colour")
expect(turtle.turtle.left.id, "minecraft:diamond_pickaxe", "turtle left")
expect(turtle.turtle.right.id, "plethora:scanner", "turtle right")
expect(type(turtle.turtle.right.adjective), "string", "turtle adjective")

local pocket = get("pocket").pocket
expect(pocket.back.id, "plethora:sensor", "pocket back")
expect(pocket.top, nil, "pocket top")

local printout = get("printout").printout
expect(printout.title, "Report", "printout title")
expect(printout.type, "page", "printout type")
expect(printout.pages, 1, "printout pages")
expect(printout.lines[1], ("Hello"):rep(5), "printout line")

local bound = get("bound").bound
expect(bound.name, "Notch", "bound name")
expect(bound.id, "069a79f4-44e9-4726-a5be-fca90e38aaf5", "bound id")
expect(get("unbound").bound, nil, "not bound")

expect(get("arrow").rawName, "item.minecraft.tipped_arrow.effect.poison", "tipped arrow")
expect(turtle.rawName, "block.computercraft.turtle_normal", "turtle rawName")
expect(get("pocket").rawName, "item.computercraft.pocket_computer_normal", "pocket rawName")
expect(get("blue_shield").rawName, "item.minecraft.shield.blue", "shield rawName")
expect(get("compass").rawName, "item.minecraft.lodestone_compass", "compass rawName")
expect(get("named").displayName, "Excalibur", "displayName")
expect(get("named").rawName, "item.minecraft.golden_sword", "named rawName")
