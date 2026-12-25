DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'expense_splits'
          AND column_name = 'owed_amount'
    ) THEN
        ALTER TABLE expense_splits RENAME COLUMN owed_amount TO amount_owed;
    END IF;
END $$;
