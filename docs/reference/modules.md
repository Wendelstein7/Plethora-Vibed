<!-- Generated from the code and src/docs/modules.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Reference](README.md) › Methods of all modules

# Methods of all modules

These methods are available on everything that has modules: a [neural interface](../guide/neural-interface.md), a
manipulator, and turtles and pocket computers with a module.

## listModules

```lua
listModules(): string[]
```

Get the modules which are available.

**Returns** `string[]`

Returns names such as `"plethora:scanner"`.

```lua
for _, module in ipairs(peripheral.wrap("back").listModules()) do
  print(module)
end
```

## hasModule

```lua
hasModule(module: string): boolean
```

Check whether a module is available.

**Parameters**

- `module` (`string`): The name of the module, such as `"plethora:scanner"`.

**Returns** `boolean`

Use this to give a clear message if something is missing, rather than failing halfway through your program:

```lua
local neuralInterface = peripheral.wrap("back")
if not neuralInterface or not neuralInterface.hasModule("plethora:scanner") then
  error("This program needs a block scanner", 0)
end
```

## filterModules

```lua
filterModules(names...: string): table|nil
```

Get a copy of this object with only the methods of these modules.

**Parameters**

- `names` (`string`, repeated): The names of the modules to keep.

**Returns** `table` or `nil`

Returns `nil` if none of these modules are available.

## getDocs

```lua
getDocs([name: string]): string|table
```

Get the description of a method, or a table with those of all methods.

**Parameters**

- `name` (`string`, optional): The name of a method. Leave it out to get all of them.

**Returns** `string` or `table`

Works on every object of Plethora, also on a canvas or a rectangle. Gives the error "No such method" if there is none with
that name.

```lua
print(peripheral.wrap("back").getDocs("scan"))
```

## getMetadata

```lua
getMetadata(): table
```

Get metadata about this object.

**Returns** `table`

Available on objects which stand for something else, such as an item in the metadata of an entity:

```lua
local owner = peripheral.wrap("back").getMetaOwner()
if owner.heldItem then
  print("Holding " .. owner.heldItem.getMetadata().displayName)
end
```

---

[← Redstone integrator](../items/redstone-integrator.md) | [Index](../README.md) | [2D canvas →](canvas-2d.md)
