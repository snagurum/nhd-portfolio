ALTER TABLE pf.strategy_runner
    ADD COLUMN IF NOT EXISTS ticker_list_name VARCHAR(255);
