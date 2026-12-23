-- Checks that all code in the documentation is valid. "snippets" is a list of { name, code }.
local errors = {}
for _, snippet in ipairs(snippets) do
  local ok, err = load(snippet[2], "=" .. snippet[1])
  if not ok then errors[#errors + 1] = err end
end
if #errors > 0 then error(table.concat(errors, "\n"), 0) end
