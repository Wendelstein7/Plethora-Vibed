<!-- Generated from the code and src/docs/metadata-items.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Reference](README.md) › Item details

# Item details

This is what [`getItemDetail`](../items/introspection.md#inventorygetitemdetail) returns. The same goes for that of any
other inventory, such as a chest, and for `turtle.getItemDetail(slot, true)`: Plethora adds its fields to those of
CC: Tweaked.

A field is missing if it does not apply to an item, so always check for `nil`.

## ItemDetails

These come from CC: Tweaked itself, which also has [some others](https://tweaked.cc/generic_peripheral/inventory.html):

| Field | Type | Description |
| --- | --- | --- |
| `name` | `string` | Its ID, such as `"minecraft:diamond_sword"`. |
| `displayName` | `string` | Its name, including one given with an anvil. |
| `count` | `integer` | How many there are. |
| `maxCount` | `integer` | How many fit in a stack. |
| `damage` | `integer` | How much a tool has been used. Only for things which can break. |
| `maxDamage` | `integer` | How much a tool can be used before it breaks. |
| `durability` | `number` | How much is left of a tool, from 0 to 1. |
| `enchantments` | `table` | A list of enchantments, each with a `name`, `level` and `displayName`. |

These are added by Plethora:

| Field | Type | Description |
| --- | --- | --- |
| `rawName` | `string` | The key of its name, such as `"item.minecraft.diamond_sword"`. |

### Tools and armour
| Field | Type | Description |
| --- | --- | --- |
| `material` | `string` | What it is made of, such as `"diamond"`. |
| `armor.armorType` | `string` | Where it is worn: `"head"`, `"chest"`, `"legs"` or `"feet"`. |
| `armor.colour` | `integer` | The colour of leather armour, as `0xRRGGBB`. Also available as `armor.color`. |
| `armor.color` | `integer` | See `armor.colour`. |

### Food
| Field | Type | Description |
| --- | --- | --- |
| `hunger` | `integer` | How much food it restores. |
| `saturation` | `number` | How filling it is: 0.6 for bread, and 1.2 for a golden carrot. |

### Potions
| Field | Type | Description |
| --- | --- | --- |
| `potion` | `string` | The ID of the potion, such as `"minecraft:swiftness"`. |
| `potionType` | `string` | `"normal"`, `"splash"` or `"lingering"`. |
| `splash` | `boolean` | Whether it is a splash potion. |
| `effects` | `table` | A list of effects, each with a `name`, `amplifier`, `duration` in seconds, `color`, and whether it is `instant`. |

### Books
| Field | Type | Description |
| --- | --- | --- |
| `pages` | `string[]` | The text on each page. |
| `author` | `string` | Who signed it. |
| `generation` | `integer` | 0 for an original, 1 for a copy and 2 for a copy of a copy. |
| `opened` | `boolean` | Whether it has been opened since it was made. |

### Banners
| Field | Type | Description |
| --- | --- | --- |
| `banner` | `table` | A list of at most six patterns, each with an `id` and a `colour`. |

### Computers
| Field | Type | Description |
| --- | --- | --- |
| `computer.id` | `integer` | The ID of the computer, turtle, pocket computer or neural interface. |
| `computer.label` | `string` | Its label. |
| `computer.family` | `string` | `"normal"`, `"advanced"` or `"command"`. |
| `turtle.fuel` | `integer` | How much fuel a turtle has. |
| `turtle.colour` | `integer` | The colour of a turtle, as `0xRRGGBB`. Also available as `turtle.color`. |
| `turtle.color` | `integer` | See `turtle.colour`. |
| `turtle.left` | `table` | The upgrade on the left of a turtle, with an `id`, `adjective` and `type`. |
| `turtle.right` | `table` | The upgrade on the right of a turtle. |
| `pocket.colour` | `integer` | The colour of a pocket computer, as `0xRRGGBB`. Also available as `pocket.color`. |
| `pocket.color` | `integer` | See `pocket.colour`. |
| `pocket.back` | `table` | The upgrade on the back of a pocket computer, with an `id` and `adjective`. |
| `pocket.top` | `table` | The upgrade on the top of a pocket computer. |

### Disks and printouts
| Field | Type | Description |
| --- | --- | --- |
| `media.label` | `string` | The label of a disk, or the title of a song. |
| `media.recordTitle` | `string` | The title of the song on a music disc. |
| `media.recordName` | `string` | The ID of the song on a music disc. |
| `printout.title` | `string` | The title of printed pages. |
| `printout.type` | `string` | `"page"`, `"pages"` or `"book"`. |
| `printout.pages` | `integer` | How many pages there are. |
| `printout.lines` | `string[]` | Every line of text. |

### Modules
| Field | Type | Description |
| --- | --- | --- |
| `bound.id` | `string` | The UUID of the player an introspection module is bound to. |
| `bound.name` | `string` | The name of that player. |

## Examples

A sword with an enchantment:

```lua
{
  count = 1,
  damage = 10,
  displayName = "Slicer",
  durability = 1,
  enchantments = {
    { displayName = "Sharpness III", level = 3, name = "minecraft:sharpness" },
  },
  material = "diamond",
  maxCount = 1,
  maxDamage = 1561,
  name = "minecraft:diamond_sword",
  rawName = "item.minecraft.diamond_sword",
}
```

A potion:

```lua
{
  count = 1,
  displayName = "Splash Potion of Healing",
  effects = {
    {
      amplifier = 0,
      color = 16262179,
      duration = 0,
      instant = true,
      name = "Instant Health",
    },
  },
  maxCount = 1,
  name = "minecraft:splash_potion",
  potion = "minecraft:healing",
  potionEffects = { { displayName = "Instant Health", name = "minecraft:instant_health" } },
  potionType = "splash",
  rawName = "item.minecraft.splash_potion.effect.healing",
  splash = true,
}
```

---

[← Block metadata](metadata-blocks.md) | [Index](../README.md)
