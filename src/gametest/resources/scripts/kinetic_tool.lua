-- The kinetic augment also works as a normal tool, which uses the selected item.
turtle.select(1) turtle.equipLeft()
turtle.select(9)
expectAll("dig without a block", { false, "Nothing to do here" }, turtle.dig())
expect(turtle.detectDown(), true, "block below")

local function dig(name, digWith, detect)
  local tries = 0
  while detect() do
    local ok, what = digWith()
    expect(ok, true, "dig " .. name .. " " .. tostring(what))
    tries = tries + 1
    expect(tries < 40, true, "tries for " .. name)
  end
  return tries
end
local fast = dig("up", turtle.digUp, turtle.detectUp)
expect(turtle.getItemDetail(9, true).damage, 1, "pickaxe damage")
dig("down", turtle.digDown, turtle.detectDown)
expect(turtle.getItemDetail(9, true).damage, 2, "pickaxe damage")

turtle.turnRight()
turtle.select(2) -- With our fists this takes longer
local slow = dig("with hands", turtle.dig, turtle.detect)
expect(slow > fast, true, "speed: " .. slow .. " and " .. fast)

turtle.turnRight()
turtle.select(10)
expect(turtle.attack(), true, "attack")
expect(turtle.getItemDetail(10, true).damage, 1, "sword damage")
expect(turtle.getItemCount(16), 64, "other items")
