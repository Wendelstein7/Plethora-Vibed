-- Helpers which are available to every script.
local function expect(actual, expected, what)
  if actual ~= expected then
    error((what or "value") .. ": expected " .. tostring(expected) .. ", got " .. tostring(actual), 2)
  end
end

local function expectNear(actual, expected, what, tolerance)
  if type(actual) ~= "number" or math.abs(actual - expected) > (tolerance or 0.001) then
    error((what or "value") .. ": expected about " .. tostring(expected) .. ", got " .. tostring(actual), 2)
  end
end

-- Check that a function returns some values
local function expectAll(what, expected, ...)
  local actual = table.pack(...)
  expect(actual.n, #expected, what .. " count")
  for i = 1, #expected do expect(actual[i], expected[i], what .. " #" .. i) end
end

local function expectError(message, f, ...)
  local ok, err = pcall(f, ...)
  if ok then error("Expected an error: " .. message, 2) end
  if not tostring(err):find(message, 1, true) then error("Expected error '" .. message .. "', got '" .. tostring(err) .. "'", 2) end
end

local function keys(t)
  local out = {}
  for k in pairs(t) do out[#out + 1] = tostring(k) end
  table.sort(out)
  return table.concat(out, " ")
end
