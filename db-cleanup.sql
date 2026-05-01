-- ============================================================
-- Smart Expense Tracker - Database Encoding Cleanup Script
-- Run this once in MySQL Workbench or CLI to fix corrupted data
-- ============================================================

USE expense_tracker_database;

-- ============================================================
-- STEP 1: Upgrade database default charset to utf8mb4
-- ============================================================
ALTER DATABASE expense_tracker_database
    CHARACTER SET = utf8mb4
    COLLATE = utf8mb4_unicode_ci;

-- ============================================================
-- STEP 2: Convert all tables to utf8mb4
-- ============================================================
ALTER TABLE users           CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE categories      CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE expenses        CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE incomes         CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE budgets         CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE savings         CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE ai_insights     CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE notifications   CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE user_activities CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ============================================================
-- STEP 3: Delete all old corrupted AI insight messages
--         (they will be regenerated fresh on next login)
-- ============================================================
DELETE FROM ai_insights WHERE message LIKE '%ð%'
    OR message LIKE '%â€%'
    OR message LIKE '%?%'
    OR message LIKE '%°%'
    OR message LIKE '%Ã%';

-- ============================================================
-- STEP 4: Delete all corrupted notification messages
-- ============================================================
DELETE FROM notifications WHERE message LIKE '%ð%'
    OR message LIKE '%â€%'
    OR message LIKE '%?%'
    OR message LIKE '%Ã%';

-- ============================================================
-- STEP 5: Clean category icons - replace emoji icons with text
-- ============================================================
UPDATE categories SET icon = 'F'   WHERE icon LIKE '%ð%' AND name = 'Food & Dining';
UPDATE categories SET icon = 'T'   WHERE icon LIKE '%ð%' AND name = 'Transportation';
UPDATE categories SET icon = 'S'   WHERE icon LIKE '%ð%' AND name = 'Shopping';
UPDATE categories SET icon = 'E'   WHERE icon LIKE '%ð%' AND name = 'Entertainment';
UPDATE categories SET icon = 'H'   WHERE icon LIKE '%ð%' AND name = 'Health & Medical';
UPDATE categories SET icon = 'Ed'  WHERE icon LIKE '%ð%' AND name = 'Education';
UPDATE categories SET icon = 'U'   WHERE icon LIKE '%ð%' AND name = 'Utilities';
UPDATE categories SET icon = 'Tr'  WHERE icon LIKE '%ð%' AND name = 'Travel';
UPDATE categories SET icon = 'P'   WHERE icon LIKE '%ð%' AND name = 'Personal Care';
UPDATE categories SET icon = 'Inv' WHERE icon LIKE '%ð%' AND name = 'Investment';

-- Also clean any corrupted custom category icons
UPDATE categories SET icon = 'Cat' WHERE icon LIKE '%ð%' OR icon LIKE '%â%';

-- ============================================================
-- STEP 6: Clean activity log descriptions
-- ============================================================
UPDATE user_activities SET description = REGEXP_REPLACE(description, '[^\\x00-\\x7F]', '') 
    WHERE description LIKE '%ð%' OR description LIKE '%â%';

-- ============================================================
-- STEP 7: Verify cleanup
-- ============================================================
SELECT 'ai_insights corrupted remaining:' AS check_name, COUNT(*) AS count 
    FROM ai_insights WHERE message LIKE '%ð%';
SELECT 'notifications corrupted remaining:' AS check_name, COUNT(*) AS count 
    FROM notifications WHERE message LIKE '%ð%';
SELECT 'categories corrupted remaining:' AS check_name, COUNT(*) AS count 
    FROM categories WHERE icon LIKE '%ð%';

SELECT 'Database cleanup complete!' AS status;
