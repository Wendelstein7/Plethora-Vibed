-- Fills the canvas with as much text as possible, all in one go.
local canvas = peripheral.wrap("back").canvas()
local text = ("x"):rep(512)
for i = 1, 4000 do canvas.addText({ i % 500, i % 280 }, text) end
test.put("filled", true)
sleep(0.5)
