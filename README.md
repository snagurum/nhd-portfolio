# nhd-portfolio

Java 17 / Spring Boot 4.1.1 service with context path /pf and default port 8083.

## Run

Configure DB_HOST, DB_PORT, DB_DB, DB_USERNAME, and DB_PWD for PostgreSQL (defaults: localhost, 5432, nse, postgres, postgres). PORT overrides the HTTP port.

Run: mvn spring-boot:run

Build: mvn clean verify

Liquibase creates the pf schema and the strategy_runner, strategy_portfolio, and strategy_trade tables. Its tracking tables use the database default schema; the database user needs schema creation privileges. Hibernate validates the entity mappings on startup.

Strategy names are unique per username. Portfolio and trade rows reference a strategy through strategy_runner_id. Funds and prices use decimal values with four fractional digits; quantities allow six. Dates use LocalDate. rebalance_period is a text value (for example MONTHLY); no scheduling behavior is implemented.

## Strategy API

Base URL: http://localhost:8083/pf/api/v1/strategy

- GET /api/v1/strategy: list all strategies.
- GET /api/v1/strategy/{id}: get one strategy.
- POST /api/v1/strategy: create a strategy (201 with a Location header).
- PUT /api/v1/strategy/{id}: replace all mutable fields of an existing strategy, including null values (200). The body id may be omitted; if supplied it must match the URL.

Request and response fields use camelCase: id, username, name, ruleName, initialFund, currentFund, rebalanceDate, rebalancePeriod, noOfStocks. Dates use YYYY-MM-DD. POST requires an absent/null id. Both writes require a nonblank username and name.

Errors return a message field: 400 for invalid input, 404 for an unknown strategy id, and 409 for database constraint conflicts, including duplicate (username, name) pairs.

## Portfolio and trade APIs

Use /pf/strategy-portfolios for portfolio records and /pf/strategy-trades for trade records.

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

Liquibase uses one initial SQL migration, 001-create-portfolio.sql, to create the final schema directly on startup. This baseline targets a fresh database schema.

The runner API remains at /pf/api/v1/strategy (GET all, GET /{id}, POST, PUT /{id}). Portfolio and trade routes are unchanged.
## Strategy ownership

Create/update requests must include a nonblank username. The database enforces uniqueness of (username, name), allowing different users to reuse a strategy name.

username is NOT NULL in the initial schema. The composite unique constraint permits the same strategy name for different usernames.

This field records ownership only. Existing reads are not automatically filtered by username and no authentication or authorization is introduced.
