--liquibase formatted sql

--changeset nhd:004-add-portfolio-value
ALTER TABLE pf.strategy_portfolio_balance
    ADD COLUMN IF NOT EXISTS portfolio_value NUMERIC(19, 4);
