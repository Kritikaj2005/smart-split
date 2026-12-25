ALTER TABLE group_members
    ADD COLUMN IF NOT EXISTS id BIGSERIAL;

ALTER TABLE group_members
    DROP CONSTRAINT IF EXISTS group_members_pkey;

ALTER TABLE group_members
    ADD PRIMARY KEY (id);
