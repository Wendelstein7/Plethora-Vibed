-- Reports the last few keys which were pressed.
local typed = {}
while true do
  local event, value = os.pullEvent()
  if event == "key" or event == "key_up" or event == "char" then
    typed[#typed + 1] = event .. " " .. value
    if #typed > 3 then table.remove(typed, 1) end
    test.put("typed", table.concat(typed, "|"))
  end
end
