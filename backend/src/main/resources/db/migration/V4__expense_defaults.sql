ALTER TABLE expenses
    ALTER COLUMN split_type SET DEFAULT 'CUSTOM';

UPDATE expenses
SET split_type = 'CUSTOM'
WHERE split_type IS NULL;

ALTER TABLE expenses
    ALTER COLUMN split_type SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_group_members_group_user
    ON group_members(group_id, user_id);
