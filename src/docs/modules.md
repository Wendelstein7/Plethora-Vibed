> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Methods of all modules](../../docs/reference/modules.md).

These methods are available on everything that has modules: a [neural interface](../../docs/guide/neural-interface.md), a
manipulator, and turtles and pocket computers with a module.

## listModules
Returns names such as `"plethora:scanner"`.

```lua
for _, module in ipairs(peripheral.wrap("back").listModules()) do
  print(module)
end
```

## hasModule
- `module`: The name of the module, such as `"plethora:scanner"`.

Use this to give a clear message if something is missing, rather than failing halfway through your program:

```lua
local neuralInterface = peripheral.wrap("back")
if not neuralInterface or not neuralInterface.hasModule("plethora:scanner") then
  error("This program needs a block scanner", 0)
end
```

## filterModules
- `names`: The names of the modules to keep.

Returns `nil` if none of these modules are available.

## getDocs
- `name`: The name of a method. Leave it out to get all of them.

Works on every object of Plethora, also on a canvas or a rectangle. Gives the error "No such method" if there is none with
that name.

```lua
print(peripheral.wrap("back").getDocs("scan"))
```

## getMetadata
Available on objects which stand for something else, such as an item in the metadata of an entity:

```lua
local owner = peripheral.wrap("back").getMetaOwner()
if owner.heldItem then
  print("Holding " .. owner.heldItem.getMetadata().displayName)
end
```
