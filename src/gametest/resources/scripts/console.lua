-- Runs any code the test sends us, and keeps track of the events a program would receive in the meantime.
local env, events = setmetatable({}, { __index = _ENV }), {}

function env.modules() return peripheral.wrap("back") end

-- Get the events since the previous call.
function env.takeEvents()
  local out = table.concat(events, "|")
  events = {}
  return out
end

local function run()
  while true do
    local _, id, code = os.pullEvent("run")
    local f, err = load(code, "=test", "t", env)
    local ok, value = false, err
    if f then ok, value = pcall(f) end
    test.put(id, { ok = ok, value = value })
  end
end

local recorded = { key = true, key_up = true, char = true, paste = true, mouse_click = true, peripheral = true, peripheral_detach = true }
local function record()
  while true do
    local e = table.pack(os.pullEventRaw())
    if recorded[e[1]] then
      for i = 1, e.n do e[i] = tostring(e[i]) end
      events[#events + 1] = table.concat(e, " ", 1, e.n)
    end
  end
end

test.put("ready", true)
parallel.waitForAny(run, record)
