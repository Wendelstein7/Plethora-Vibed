[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Energy

# Energy

Some methods cost energy. This has nothing to do with the fuel of a turtle or the energy of other mods: it only limits how
often you can use them.

| Method | Cost |
| --- | --- |
| [`fire`](../items/laser.md#fire) | 10 for each unit of potency |
| [`launch`](../items/kinetic.md#launch) | 10 for each unit of power |
| [`scan`](../items/scanner.md#scan) | 50 for each level of the scanner |
| [`sense`](../items/sensor.md#sense) | 40 for each level of the sensor |

All others are free. That includes `scan` and `sense` without upgrades.

You start with 250 energy, which is also the most you can have, and get back 10 each tick (200 each second). Each
player, manipulator and turtle has its own energy. A neural interface or pocket computer uses the energy of its player.

If there is not enough, a method **waits** until there is. Your program does not get an error, but just takes longer:

```lua
local manipulator = peripheral.find("manipulator")
local start = os.epoch("utc")
for _ = 1, 10 do manipulator.fire(0, -90, 5) end -- This costs 500
print(("This took %.1f seconds"):format((os.epoch("utc") - start) / 1000))
```

Several calls can wait at the same time, by using `parallel`.

## Busy computers

ComputerCraft limits how much of the server's time each computer can use, and how much all of them can use together. This
is separate from energy. A computer that does a lot of work, such as scanning as often as it can, has to **wait** as
well. If many computers are busy, all of them become a bit slower instead of the whole server.

## Changing it

The owner of a server can change all of this in `config/plethora.hocon`, including the costs of each method. The numbers
in this documentation are the default ones.

---

[← Drawing with glasses](glasses.md) | [Index](../README.md) | [Examples →](../examples/README.md)
