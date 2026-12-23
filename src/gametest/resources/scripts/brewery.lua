-- Brews potions, showing the progress on a sign.
sleep(0.5) -- Wait for the network to be connected
local stand = peripheral.find("minecraft:brewing_stand")
local chest = peripheral.find("minecraft:chest")
local sign = peripheral.find("minecraft:oak_sign") or peripheral.find("minecraft:sign")
local name = peripheral.getName(stand)

for slot = 1, 3 do expect(chest.pushItems(name, slot, 1, slot), 1, "bottle") end
expect(chest.pushItems(name, 5, 1, 5), 1, "fuel")
expect(chest.pushItems(name, 4, 1, 4), 1, "ingredient")
while stand.getBrewTime() == 0 do sleep(0) end

local previous, updates = 401, 0
while stand.getBrewTime() > 0 do
  local time = stand.getBrewTime()
  expect(time <= previous and time <= 400, true, "brew time " .. time)
  if time > 0 then
    sign.setSignText("Brewing", math.ceil(time / 20) .. "s", ("\6"):rep(math.floor((400 - time) / 40)), "\xc3\xa9\xe2\x82\xac")
    updates = updates + 1
    expect(sign.getSignText()[2], math.ceil(time / 20) .. "s", "sign")
  end
  previous = time
  sleep(0.25)
end
expect(updates > 30, true, "updates")
sign.setSignText("Done", nil, nil, nil, "Back")
local text = sign.getSignText()
expectAll("sign", { "Done", "", "", "", "Back", "", "", "" }, table.unpack(text))

for slot = 1, 3 do
  local potion = stand.getItemDetail(slot)
  expect(potion.potion, "minecraft:swiftness", "potion")
  expect(potion.effects[1].name, "Speed", "effect")
  expect(chest.pullItems(name, slot), 1, "pull")
end
