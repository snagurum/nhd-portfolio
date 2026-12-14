# nhd-portfolio

Java 17 / Spring Boot 4.1.1 service with context path /pf and default port 8083.

## Run

Configure DB_HOST, DB_PORT, DB_DB, DB_USERNAME, and DB_PWD for PostgreSQL (defaults: localhost, 5432, nse, postgres, postgres). PORT overrides the HTTP port.

Run: mvn spring-boot:run

Build: mvn clean verify

Liquibase creates the pf schema and the strategy_runner, strategy_portfolio, and strategy_trade tables. Its tracking tables use the database default schema; the database user needs schema creation privileges. Hibernate validates the entity mappings on startup.

Strategy names are unique per username. Portfolio and trade rows reference a strategy through strategy_runner_id. Funds and prices use decimal values with four fractional digits; quantities allow six. Dates use LocalDate. rebalance_period is a text value (for example MONTHLY); no scheduling behavior is implemented.

## Strategy API

Base URL: http://localhost:8083/pf/api/v1/strategy-runner

- GET /api/v1/strategy-runner: list all strategies.
- GET /api/v1/strategy-runner/{id}: get one strategy.
- POST /api/v1/strategy-runner: create a strategy (201 with a Location header).
- PUT /api/v1/strategy-runner/{id}: replace all mutable fields of an existing strategy, including null values (200). The body id may be omitted; if supplied it must match the URL.

Request and response fields use camelCase: id, username, name, ruleName, initialFund, currentFund, rebalanceDate, rebalancePeriod, noOfStocks. Dates use YYYY-MM-DD. POST requires an absent/null id. Both writes require a nonblank username and name.

Errors return a message field: 400 for invalid input, 404 for an unknown strategy id, and 409 for database constraint conflicts, including duplicate (username, name) pairs.

## Portfolio and trade APIs

Use /pf/api/v1/strategy-portfolios for portfolio records and /pf/api/v1/strategy-trades for trade records.

Both resources support:
- GET /: list all records; optional ?strategyRunnerId=1 filters by strategy.
- GET /{id}: get a record by its own id.
- POST /: create (201 with Location).
- PUT /{id}: replace editable fields (200).

Example portfolio POST body:
{
  "stockName": "RELIANCE",
  "quantity": 10,
  "averagePrice": 1450.50,
  "rebalanceDate": "2026-11-16",
  "executionDate": "2026-11-16",
  "strategyRunnerId": 1
}

The trade payload uses the same fields except executionDate. Responses also contain the record id. POST requires an absent/null id. PUT allows an absent id or one matching the URL; optional fields omitted from PUT are cleared. strategyRunnerId is required and must reference an existing strategy. Updates can change the associated strategy.

Errors: 400 for missing strategyRunnerId or invalid record id usage, 404 for missing records or parent strategies, 409 for database constraint conflicts.

These operations persist records only; they do not execute trades or recalculate strategy funds or portfolio balances.

## Strategy runner

StrategyRunner maps to pf.strategy_runner. noOfStocks maps to the nullable INTEGER column no_of_stocks and is accepted by create/update and returned by GET.

Portfolio and trade records each have a unidirectional ManyToOne association to StrategyRunner via strategy_runner_id. StrategyRunner has no collections or parent-to-child mappings. Child API payloads and list filters use strategyRunnerId.

Liquibase creates the final schema directly from two SQL files under src/main/resources/db/changelog/strategyPortfolio. The master changelog includes 001-create-portfolio.sql before 003-create-strategy-portfolio-balance.sql. This baseline targets a fresh database schema.

The runner API remains at /pf/api/v1/strategy-runner (GET all, GET /{id}, POST, PUT /{id}). Portfolio and trade routes are unchanged.
## Strategy ownership

Create/update requests must include a nonblank username. The database enforces uniqueness of (username, name), allowing different users to reuse a strategy name.

username is NOT NULL in the initial schema. The composite unique constraint permits the same strategy name for different usernames.

This field records ownership only. Existing reads are not automatically filtered by username and no authentication or authorization is introduced.

## Bulk persistence

POST /pf/api/v1/strategy-portfolios/bulk and POST /pf/api/v1/strategy-trades/bulk accept JSON arrays and return saved arrays (HTTP 200). Rows without id are inserted; rows with id update an existing record. Every row requires strategyRunnerId. A missing record/runner fails the batch with 404, and invalid rows fail with 400. A batch runs in one transaction.

Trade JSON uses type for tradeType and date for executionDate. tradeType is also accepted as an input alias. Example trade batch:

[
  {"ticker":"TCS","quantity":10,"averagePrice":3500,"date":"2026-11-20","type":"BUY","strategyRunnerId":1},
  {"id":12,"ticker":"INFY","quantity":5,"averagePrice":1500,"date":"2026-11-20","type":"SELL","strategyRunnerId":1}
]

The processor uses these bulk endpoints when flushing strategy buffers. A buffer is cleared after the request succeeds; failed requests leave its rows pending. This is not an idempotent retry guarantee if the server commits but its response is lost.



## Delete a runner's portfolio and trade records

DELETE /pf/api/v1/strategy-runner/{id}/records deletes all strategy_portfolio and strategy_trade rows for the strategy runner id, including inactive portfolios. Both deletes execute in a single transaction; failure rolls back both. It preserves the strategy_runner row and its fields. Returns 204 on success (also when there are no child records), or 404 for a missing runner.

Portfolio requests and responses include optional inActiveDate (YYYY-MM-DD), mapped to pf.strategy_portfolio.in_active_date (DATE). Create, update, and bulk save persist the supplied value; null/omitted clears it on replacement updates. inActiveDate determines whether the portfolio is active. The initial portfolio table definition includes this nullable column.

## Portfolio balance API

003-create-strategy-portfolio-balance.sql creates pf.strategy_portfolio_balance with balance NUMERIC(19,4), execution_date DATE, incoming_tickers TEXT, outgoing_tickers TEXT, and a required foreign key strategy_runner_id. An index supports runner-based queries.

Base path: /pf/api/v1/strategy-portfolio-balances
- GET: list all; optional ?strategyRunnerId=1 filters to a runner.
- GET /{id}: get a balance record.
- POST: create (201 and Location).
- PUT /{id}: replace an existing record (200).
- POST /bulk: save an array atomically; missing ids insert, existing ids update (200).

Request/response fields: id, balance, executionDate (YYYY-MM-DD), incomingTickers, outgoingTickers, strategyRunnerId. strategyRunnerId must reference an existing runner; other fields are nullable. Ticker fields are plain text. Single create requires an absent/null id; update body id must match the path if supplied. Errors use 400 for invalid input, 404 for missing records/runners, and 409 for constraint conflicts.

Balance records store the supplied snapshot; they do not recalculate runner funds. Existing portfolio/trade record deletion does not delete balance snapshots.

The strategy_portfolio table has no active boolean column. Portfolio models, payloads and save mappings no longer expose active. The active-portfolios endpoint has been removed. Use GET /pf/api/v1/strategy-portfolios?strategyRunnerId=1 to retrieve portfolios for a runner. No dates are inferred from historical boolean values.

GET /pf/api/v1/strategy-portfolios?strategyRunnerId=1&executionDate=2026-11-23 retrieves portfolios matching both the runner and execution date. executionDate uses YYYY-MM-DD and requires strategyRunnerId. Returns [] when none match, 404 for an unknown runner, and 400 for an invalid date or missing runner id. Omitting executionDate preserves the existing list behavior. The response date field is still named date.

The strategy_runner table has no balance column. Runner models and create/update/GET payloads no longer include balance. The separate strategy_portfolio_balance table and API retain their balance field.

Both portfolio and portfolio-balance payloads include nullable rebalanceDate (YYYY-MM-DD), mapped to rebalance_date DATE. Create, update, bulk save and GET preserve this date independently of executionDate/date. Both CREATE TABLE definitions include this column. Matching processor models already expose rebalanceDate.

Portfolio balance requests and responses include optional sellValue and buyValue (BigDecimal), mapped to nullable sell_value and buy_value NUMERIC(19,4) columns in the CREATE TABLE baseline. Create, update and bulk save persist the supplied values, and GET returns them. The processor balance model includes matching fields. No ALTER migration is added.

## Portfolio valuation

The balance entity/API includes portfolioValue (database column pf.strategy_portfolio_balance.portfolio_value, numeric(19,4)). Apply changelog 004-add-portfolio-value through Liquibase on deployment. The processor calculates quantity × LTP for the completed holdings snapshot using prices on exactly its rebalance date; cash balance is separate. Missing required prices/quantities leave the persisted value null rather than writing a partial total. Both rebalanceStrategyPortfolios and rebalanceStrategyPortfoliosAllOps populate it.

For historical balances when portfolio and nse stock-price tables share a database, run ops/backfill-portfolio-value.sql after adding the column. It fills null values only, matches runner and rebalance date, and leaves incomplete/missing-date valuations null. Local schema/backfill were applied separately; the guarded migration remains safe for Liquibase to record normally. No historical changelogs were edited.
