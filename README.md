# Finance Bot

Personal finance API for managing users, accounts, categories, payment methods, budgets, transactions and Telegram-based transaction entry.

## Features

- User management.
- Financial account management with balances.
- Income and expense categories.
- Payment methods linked to accounts.
- Transaction registration with automatic account balance updates.
- Transaction filters by user, type, category, account, month and year.
- Monthly budgets by category.
- Natural-language financial message parser.
- Message processing to create transactions automatically.
- Telegram user linking by code.
- Flyway database migrations.
- Docker environment with PostgreSQL.

## Tech Stack

- Java 17
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- Bean Validation
- PostgreSQL
- Flyway
- Docker and Docker Compose
- Telegram Bots API
- JUnit, Mockito, MockMvc and Testcontainers

## Quality

- Unit tests for message parsing and business rules.
- Integration tests with PostgreSQL through Testcontainers.
- Real schema validation with Flyway and JPA.
- Reproducible Docker environment for development, testing and deployment.

## Running With Docker

Create the environment file:

```bash
cp .env.example .env
```

Edit `.env` and configure at least:

```env
POSTGRES_PASSWORD=strong-password
TELEGRAM_BOT_ENABLED=false
```

Start the application:

```bash
docker compose up -d --build
```

The API will be available at:

```text
http://localhost:8080
```

Follow the logs:

```bash
docker compose logs -f finance-bot-api
```

Stop the containers:

```bash
docker compose down
```

## Tests

Run the test suite:

```bash
./mvnw test
```

On Windows:

```bat
mvnw.cmd test
```

The integration tests use Testcontainers, so Docker must be running.

## Environment Variables

| Variable | Description | Default |
| --- | --- | --- |
| `APP_PORT` | External API port | `8080` |
| `POSTGRES_HOST_PORT` | External PostgreSQL port | `5433` |
| `POSTGRES_DB` | Database name | `financebot` |
| `POSTGRES_USER` | Database user | `financebot` |
| `POSTGRES_PASSWORD` | Database password | `change-me` |
| `TELEGRAM_BOT_ENABLED` | Enables the Telegram bot | `false` |
| `TELEGRAM_BOT_USERNAME` | Telegram bot username | empty |
| `TELEGRAM_BOT_TOKEN` | Telegram bot token | empty |
| `TELEGRAM_DEFAULT_USER_ID` | Default user for internal commands | `1` |
| `APP_LOG_LEVEL` | Application log level | `INFO` |
| `SPRING_WEB_LOG_LEVEL` | Spring Web log level | `WARN` |
| `HIBERNATE_SQL_LOG_LEVEL` | Hibernate SQL log level | `WARN` |

## Logs

The application logs key operational events:

- HTTP method, path, status and duration.
- Resource creation and deletion.
- Transaction processing and account balance updates.
- Telegram link-code creation and chat linking.
- Validation and unexpected errors.

Request bodies, Telegram tokens and complete financial messages are not logged.

## Main Endpoints

### Users

```http
POST /users
GET /users
GET /users/{id}
DELETE /users/{id}
```

Example:

```json
{
  "name": "Leonardo",
  "email": "leonardo@example.com"
}
```

### Accounts

```http
POST /accounts
GET /accounts
GET /accounts/{id}
DELETE /accounts/{id}
```

Example:

```json
{
  "name": "Nubank",
  "initialBalance": 1000.00,
  "userId": 1
}
```

### Categories

```http
POST /categories
GET /categories
GET /categories/{id}
DELETE /categories/{id}
```

Accepted types:

```text
INCOME, EXPENSE
```

### Payment Methods

```http
POST /payment-methods
GET /payment-methods
GET /payment-methods/{id}
DELETE /payment-methods/{id}
```

Accepted types:

```text
CREDIT_CARD, DEBIT_CARD, PIX, CASH, BENEFIT_CARD
```

### Transactions

```http
POST /transactions
GET /transactions
GET /transactions/{id}
DELETE /transactions/{id}
```

Filters:

```http
GET /transactions?userId=1&type=EXPENSE&month=5&year=2026
```

Example:

```json
{
  "description": "Grocery",
  "amount": 238.70,
  "type": "EXPENSE",
  "transactionDate": "2026-05-10",
  "categoryId": 1,
  "accountId": 1,
  "paymentMethodId": 1,
  "userId": 1
}
```

### Budgets

```http
POST /budgets
GET /budgets
GET /budgets/{id}
DELETE /budgets/{id}
```

Example:

```json
{
  "name": "Food",
  "amountLimit": 1200.00,
  "month": 5,
  "year": 2026,
  "categoryId": 1,
  "userId": 1
}
```

### Messages

```http
POST /messages/parse
POST /messages/process
```

Example:

```json
{
  "userId": 1,
  "message": "spent 35 on groceries with nubank pix"
}
```

### Telegram

```http
POST /telegram/link-codes
```

Example:

```json
{
  "userId": 1
}
```

With the bot enabled, generate a link code and send it in Telegram:

```text
/link CODE
```

Available Telegram commands:

```text
/help
/balance
/transactions
/summary
/summary MONTH YEAR
/link CODE
```

## Deployment

This project can run locally for testing, as a study project, or in any environment that supports Docker Compose.

Common options:

- Run it directly with `docker compose up -d --build`.
- Change `APP_PORT` in `.env` when port `8080` is already in use.
- Publish a Docker image for the API and replace `build:` with `image:` in `docker-compose.yml`.
- Keep `.env` out of version control and configure environment variables according to each environment.

Example configuration to enable Telegram:

```env
TELEGRAM_BOT_ENABLED=true
TELEGRAM_BOT_USERNAME=your_bot
TELEGRAM_BOT_TOKEN=your_token
```

## Notes

- The `.env` file must not be committed.
- The `.env.example` file is only a template.
- The budget module already has CRUD and persistence. A natural improvement is adding category consumption reports and alerts when the monthly limit is reached.
