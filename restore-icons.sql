-- Restore category emoji icons using hex literals (utf8mb4-safe)
SET NAMES utf8mb4;

-- Food & Dining = 🍔  U+1F354 = F0 9F 8D 94
UPDATE categories SET icon = CONVERT(UNHEX('F09F8D94') USING utf8mb4) WHERE name = 'Food & Dining';

-- Transportation = 🚗  U+1F697 = F0 9F 9A 97
UPDATE categories SET icon = CONVERT(UNHEX('F09F9A97') USING utf8mb4) WHERE name = 'Transportation';

-- Shopping = 🛍️  U+1F6CD = F0 9F 9B 8D
UPDATE categories SET icon = CONVERT(UNHEX('F09F9B8D') USING utf8mb4) WHERE name = 'Shopping';

-- Entertainment = 🎬  U+1F3AC = F0 9F 8E AC
UPDATE categories SET icon = CONVERT(UNHEX('F09F8EAC') USING utf8mb4) WHERE name = 'Entertainment';

-- Health & Medical = 💊  U+1F48A = F0 9F 92 8A
UPDATE categories SET icon = CONVERT(UNHEX('F09F928A') USING utf8mb4) WHERE name = 'Health & Medical';

-- Education = 📚  U+1F4DA = F0 9F 93 9A
UPDATE categories SET icon = CONVERT(UNHEX('F09F939A') USING utf8mb4) WHERE name = 'Education';

-- Utilities = 💡  U+1F4A1 = F0 9F 92 A1
UPDATE categories SET icon = CONVERT(UNHEX('F09F92A1') USING utf8mb4) WHERE name = 'Utilities';

-- Travel = ✈️  U+2708 = E2 9C 88
UPDATE categories SET icon = CONVERT(UNHEX('E29C88') USING utf8mb4) WHERE name = 'Travel';

-- Personal Care = 💆  U+1F486 = F0 9F 92 86
UPDATE categories SET icon = CONVERT(UNHEX('F09F9286') USING utf8mb4) WHERE name = 'Personal Care';

-- Investment = 📈  U+1F4C8 = F0 9F 93 88
UPDATE categories SET icon = CONVERT(UNHEX('F09F9388') USING utf8mb4) WHERE name = 'Investment';

-- Verify
SELECT name, icon, CHAR_LENGTH(icon) AS icon_len FROM categories ORDER BY name;
