<!-- Generated from the code and src/docs/blocks.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Reference](README.md) › Furnaces, brewing stands and signs

# Furnaces, brewing stands and signs

Plethora adds methods to some blocks of Minecraft. Put them next to a computer, or on a wired network, to use them as a
peripheral. Those with an inventory also have [the methods of CC: Tweaked](https://tweaked.cc/generic_peripheral/inventory.html).

[Note blocks](../items/note-block.md) and [daylight sensors](../items/daylight-detector.md) are a peripheral as well.
These have a page of their own, as you can also use them as a module.

## Furnace

Also works for blast furnaces and smokers. Their types are `minecraft:furnace`, `minecraft:blast_furnace` and
`minecraft:smoker`.

Methods: [`getBurnTime`](#furnacegetburntime), [`getCookTime`](#furnacegetcooktime), [`getRemainingBurnTime`](#furnacegetremainingburntime)

### Furnace.getRemainingBurnTime

```lua
getRemainingBurnTime(): integer
```

Get how many ticks the current fuel will keep burning.

**Returns** `integer`

A second is 20 ticks. Returns 0 if the furnace is not burning.

```lua
local furnace = peripheral.find("minecraft:furnace")
if furnace.getRemainingBurnTime() == 0 then
  print("Not burning")
end
```

### Furnace.getBurnTime

```lua
getBurnTime(): integer
```

Get how many ticks the current fuel burns in total.

**Returns** `integer`

Coal burns for 1600 ticks, for instance. Together with `getRemainingBurnTime` this tells you how much of it is left.

### Furnace.getCookTime

```lua
getCookTime(): integer
```

Get how many ticks the current item has been cooking for.

**Returns** `integer`

A furnace needs 200 ticks for most items. Blast furnaces and smokers are twice as fast.

## BrewingStand

Its type is `minecraft:brewing_stand`.

Methods: [`getBrewTime`](#brewingstandgetbrewtime)

### BrewingStand.getBrewTime

```lua
getBrewTime(): integer
```

Get how many ticks are left until the potions are done.

**Returns** `integer`

Brewing takes 400 ticks. Returns 0 if nothing is being brewed.

## Sign

All kinds of signs. Their type is `minecraft:sign`, or `minecraft:hanging_sign` for hanging signs.

Methods: [`getSignText`](#signgetsigntext), [`setSignText`](#signsetsigntext)

### Sign.getSignText

```lua
getSignText(): string[]
```

Get all lines of text: four on the front, and then four on the back.

**Returns** `string[]`

The list always has eight lines. Empty ones are an empty string. The text is UTF-8, so `é` is two characters in Lua. You
can give it to `setSignText` without changes.

### Sign.setSignText

```lua
setSignText(lines...: string)
```

Set all lines of text: four on the front, and then four on the back.

**Parameters**

- `lines` (`string`, repeated): At most eight lines, of at most 384 characters each. Lines which are left out become empty.

This has to be UTF-8.

```lua
local sign = peripheral.find("minecraft:sign")
sign.setSignText("Shop", "", "Open from", "8 to 20")
```

---

[← 3D canvas](canvas-3d.md) | [Index](../README.md) | [Entity metadata →](metadata-entities.md)
