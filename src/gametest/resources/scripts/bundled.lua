-- A computer and a redstone integrator can exchange bundled signals, in both directions.
local integrator = peripheral.find("redstone_integrator")
local side = peripheral.getName(integrator)
local black, all = colours.black, 65535

for _, value in ipairs { colours.red, black, colours.combine(colours.lime, black), all, 0 } do
  integrator.setBundledOutput("west", value)
  sleep(0.2)
  expect(redstone.getBundledInput(side), value, "computer's input")

  redstone.setBundledOutput(side, value)
  sleep(0.2)
  expect(integrator.getBundledInput("west"), value, "integrator's input")
  for i = 0, 15 do
    expect(integrator.testBundledInput("west", 2 ^ i), colours.test(value, 2 ^ i), "testBundledInput " .. i)
  end
end
