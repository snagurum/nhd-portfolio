--liquibase formatted sql
--changeset nhd:004-rename-strategy-runner-rebalance-value splitStatements:false
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'pf' AND table_name = 'strategy_runner' AND column_name = 'rebalance_date'
    ) THEN
        ALTER TABLE pf.strategy_runner RENAME COLUMN rebalance_date TO rebalance_value;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'pf' AND table_name = 'strategy_runner'
          AND column_name = 'rebalance_value' AND data_type = 'date'
    ) THEN
        ALTER TABLE pf.strategy_runner
            ALTER COLUMN rebalance_value TYPE INTEGER USING (
                CASE WHEN UPPER(TRIM(rebalance_period)) = 'WEEKLY'
                    THEN CAST(EXTRACT(DOW FROM rebalance_value) AS INTEGER) + 1
                    ELSE CAST(EXTRACT(DAY FROM rebalance_value) AS INTEGER)
                END
            );
    END IF;
END;
$$;
