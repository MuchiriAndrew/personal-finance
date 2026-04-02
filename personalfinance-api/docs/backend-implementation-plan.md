# Personal Finance Backend Implementation Plan

## Goal

Build the backend first for a personal finance application using Spring Boot, MySQL, JPA, Spring Security, and JWT authentication.

The frontend screenshots show a product with:

- a public auth experience (`Login`, later `Sign Up`)
- an authenticated app shell with a left sidebar
- `Overview`, `Transactions`, `Budgets`, `Pots`, and `Recurring Bills` modules

We will implement and test the API fully before building the frontend screens that consume it.

## What The Screenshots Tell Us

### 1. Auth is a separate entry point

The login screen is visually separate from the app shell, so the backend should treat authentication as its own module with:

- registration
- login
- current-user lookup
- token refresh
- logout / token revocation

### 2. Overview is an aggregate page

The overview screen is not a standalone table. It is a summary page built from other modules:

- current balance
- total income
- total expenses
- pots summary
- budgets summary
- recurring bills summary
- latest transactions

That means the backend needs a dedicated dashboard query service instead of forcing the frontend to assemble everything from many calls.

### 3. Transactions are the backbone of the app

The transactions page drives:

- balance calculations
- budget spending calculations
- recent activity on the overview page
- budget latest spending lists

This makes `Transaction` the most important business entity after `User`.

### 4. Budgets are category-based and month-based

The budgets screen shows:

- category budget limit
- amount spent
- amount remaining
- latest spending within that category
- an overall spending summary donut

This suggests one budget per category per month per user.

### 5. Pots are savings goals

The pots screen shows:

- name
- target amount
- current saved amount
- percentage progress
- add money
- withdraw

For MVP, `Pot.currentAmount` is enough. Later we can add a savings activity ledger if you want a full audit trail.

### 6. Recurring bills are planned obligations

The recurring bills screen shows:

- bill title
- amount
- frequency
- next due date
- due soon state
- paid / upcoming summary

This means recurring bills should be their own entity instead of only being inferred from transactions.

## Recommended Backend-First Build Strategy

We should build in this order:

1. Foundation and project setup
2. Authentication and security
3. Transactions
4. Budgets
5. Pots
6. Recurring bills
7. Dashboard aggregation endpoints
8. Postman verification and cleanup

This order keeps the hard dependencies correct:

- every domain object belongs to a user
- dashboard depends on all other modules
- budgets depend on transaction data

## Recommended Spring Boot Architecture

Use a feature-based package structure with internal layers. This keeps the code easy to navigate and still respects controller/service/repository separation.

```text
src/main/java/com/personalfinance/
  common/
    config/
    exception/
    response/
    util/
  security/
    config/
    jwt/
  auth/
    controller/
    dto/
    service/
  user/
    controller/
    dto/
    entity/
    repository/
    service/
  transaction/
    controller/
    dto/
    entity/
    mapper/
    repository/
    service/
    specification/
  budget/
    controller/
    dto/
    entity/
    mapper/
    repository/
    service/
  pot/
    controller/
    dto/
    entity/
    mapper/
    repository/
    service/
  recurringbill/
    controller/
    dto/
    entity/
    mapper/
    repository/
    service/
  dashboard/
    controller/
    dto/
    service/
```

## Core Architectural Rules

- Controllers only handle HTTP concerns.
- Services contain business logic.
- Repositories only handle persistence.
- Entities never go directly to the client.
- DTOs define request and response contracts.
- Use mapper classes or manual mapping methods for DTO conversion.
- Every protected query must be scoped to the authenticated user.
- All timestamps should be stored in UTC.
- Use `/api/v1` as the base path for versioned REST endpoints.

## Dependencies We Should Add Or Change

The API scaffold already includes MySQL, which matches the database we want for this project. We should keep that and add the remaining backend dependencies needed for security and maintainability.

### Keep

- Spring Web
- Spring Data JPA

### Add

- Spring Security
- Spring Validation
- Flyway for database migrations
- JWT library
- Lombok if you want less boilerplate
- Spring Boot Actuator optionally

### Keep / Confirm

- MySQL driver

### Remove / Replace

- no PostgreSQL driver is needed

## Domain Model

### Shared design decisions

- Use `UUID` identifiers.
- Use a base auditable entity for `id`, `createdAt`, and `updatedAt`.
- Use enums for fixed values such as transaction type, role, category, and recurring frequency.
- Keep money as `BigDecimal`.
- Store transaction amount as a positive number and use `type` to determine income vs expense.

### Entity: User

Purpose: owns all financial records and authenticates into the system.

Suggested fields:

- `id`
- `firstName`
- `lastName`
- `email` unique
- `passwordHash`
- `role` (`USER`)
- `createdAt`
- `updatedAt`

Relationships:

- `User` one-to-many `Transaction`
- `User` one-to-many `Budget`
- `User` one-to-many `Pot`
- `User` one-to-many `RecurringBill`

### Entity: Transaction

Purpose: represents money moving in or out.

Suggested fields:

- `id`
- `user`
- `type` (`INCOME`, `EXPENSE`)
- `amount`
- `category`
- `counterpartyName`
- `counterpartyAvatarUrl` nullable
- `note` nullable
- `transactionDate`
- `createdAt`
- `updatedAt`

Why these fields:

- the screenshots show sender/recipient names
- category and date are filterable
- amount powers dashboard and budget calculations

### Entity: Budget

Purpose: monthly spending limit for a category.

Suggested fields:

- `id`
- `user`
- `category`
- `monthlyLimit`
- `themeColor` nullable
- `monthStart` (`LocalDate`, first day of month)
- `createdAt`
- `updatedAt`

Important rule:

- unique constraint on `(user_id, category, month_start)`

Reason:

- one user should not have duplicate budgets for the same category and month

### Entity: Pot

Purpose: savings goal.

Suggested fields:

- `id`
- `user`
- `name`
- `targetAmount`
- `currentAmount`
- `themeColor` nullable
- `createdAt`
- `updatedAt`

For MVP:

- calculate percentage on the response DTO
- support add money and withdraw as service operations

### Entity: RecurringBill

Purpose: track repeating bills independently from one-off transactions.

Suggested fields:

- `id`
- `user`
- `name`
- `amount`
- `category`
- `frequency` (`WEEKLY`, `MONTHLY`, `QUARTERLY`, `YEARLY`)
- `nextDueDate`
- `lastPaidDate` nullable
- `active`
- `themeColor` nullable
- `createdAt`
- `updatedAt`

For MVP:

- "due soon" can be computed as bills due within the next 7 days
- "paid this month" can be inferred from `lastPaidDate`

### Supporting Auth Entity: RefreshToken

This is not part of the main finance domain, but it is useful for secure auth.

Suggested fields:

- `id`
- `user`
- `tokenHash`
- `expiresAt`
- `revoked`
- `createdAt`

If you want to keep auth simpler at first, you can start with access tokens only and add refresh tokens after login works. My recommendation is to include refresh tokens from the start because it matches your stated goal and mirrors real production flow better.

## Enums We Will Likely Need

- `Role`: `USER`
- `TransactionType`: `INCOME`, `EXPENSE`
- `TransactionCategory`:
  - `GENERAL`
  - `GROCERIES`
  - `DINING_OUT`
  - `BILLS`
  - `ENTERTAINMENT`
  - `PERSONAL_CARE`
  - `EDUCATION`
  - `TRANSPORTATION`
  - `LIFESTYLE`
  - `SAVINGS`
  - `OTHER`
- `RecurringFrequency`: `WEEKLY`, `MONTHLY`, `QUARTERLY`, `YEARLY`

## DTO Strategy

Use separate request and response DTOs.

### Auth DTOs

- `RegisterRequest`
- `LoginRequest`
- `RefreshTokenRequest`
- `AuthResponse`
- `CurrentUserResponse`

### Transaction DTOs

- `CreateTransactionRequest`
- `UpdateTransactionRequest`
- `TransactionResponse`
- `TransactionFilterRequest` or query params
- `PagedTransactionResponse`

### Budget DTOs

- `CreateBudgetRequest`
- `UpdateBudgetRequest`
- `BudgetResponse`
- `BudgetSummaryResponse`
- `BudgetSpendingItemResponse`

### Pot DTOs

- `CreatePotRequest`
- `UpdatePotRequest`
- `PotAdjustmentRequest`
- `PotResponse`
- `PotSummaryResponse`

### Recurring Bill DTOs

- `CreateRecurringBillRequest`
- `UpdateRecurringBillRequest`
- `MarkRecurringBillPaidRequest`
- `RecurringBillResponse`
- `RecurringBillSummaryResponse`

### Dashboard DTOs

- `DashboardOverviewResponse`
- `BalanceSummaryResponse`
- `RecentTransactionItemResponse`
- `DashboardBudgetSummaryResponse`
- `DashboardPotSummaryResponse`
- `DashboardRecurringBillSummaryResponse`

## Security Architecture

### Authentication flow

1. User registers or logs in.
2. Backend validates credentials.
3. Backend returns a short-lived access token.
4. Backend also issues a refresh token.
5. Protected endpoints require `Authorization: Bearer <token>`.
6. When access token expires, frontend calls refresh endpoint.
7. Logout revokes the refresh token.

### Recommended token policy

- access token: 15 minutes
- refresh token: 7 days
- rotate refresh tokens on refresh
- store refresh tokens hashed in the database

### Spring Security components

Suggested classes:

- `SecurityConfig`
- `JwtAuthenticationFilter`
- `JwtService`
- `CustomUserDetailsService`
- `AuthService`
- `RestAuthenticationEntryPoint`

### Protected routes

Everything except auth endpoints should require authentication.

Public:

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`

Protected:

- all other `/api/v1/**` business routes

## Database Notes

### MySQL

Use MySQL 8+ for the app database.

Recommended setup notes:

- use `utf8mb4` character set
- use InnoDB tables
- store money as `DECIMAL` via JPA `BigDecimal`
- keep timestamps in UTC
- if we use UUIDs, we can start with `CHAR(36)` for readability and later optimize to `BINARY(16)` if needed

### Flyway migrations

Create migrations from day one:

- `V1__create_users_table.sql`
- `V2__create_transactions_table.sql`
- `V3__create_budgets_table.sql`
- `V4__create_pots_table.sql`
- `V5__create_recurring_bills_table.sql`
- `V6__create_refresh_tokens_table.sql`

### Important indexes

- unique index on `users.email`
- index on `transactions.user_id`
- index on `transactions.transaction_date`
- index on `transactions.category`
- unique index on `budgets(user_id, category, month_start)`
- index on `pots.user_id`
- index on `recurring_bills.user_id`
- index on `recurring_bills.next_due_date`

## API Route Design

Base path: `/api/v1`

### 1. Auth Routes

| Method | Route | Purpose |
| --- | --- | --- |
| `POST` | `/auth/register` | Register a new user |
| `POST` | `/auth/login` | Login with email and password |
| `POST` | `/auth/refresh` | Issue a new access token using refresh token |
| `POST` | `/auth/logout` | Revoke refresh token / logout |
| `GET` | `/auth/me` | Return the authenticated user profile |

Suggested request bodies:

- `POST /auth/register`
  - `firstName`
  - `lastName`
  - `email`
  - `password`
- `POST /auth/login`
  - `email`
  - `password`
- `POST /auth/refresh`
  - `refreshToken`

Suggested `AuthResponse` fields:

- `accessToken`
- `refreshToken`
- `tokenType`
- `expiresIn`
- `user`

### 2. Dashboard Routes

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/dashboard/overview` | Full dashboard payload for the overview screen |

Suggested query params:

- `month=2026-03`
- optional `recentTransactionLimit=5`

Suggested response sections:

- balance summary
- pots summary
- budgets summary
- recurring bills summary
- recent transactions

### 3. Transaction Routes

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/transactions` | Paginated transaction list with search/filter/sort |
| `POST` | `/transactions` | Create a transaction |
| `GET` | `/transactions/{transactionId}` | Get a single transaction |
| `PATCH` | `/transactions/{transactionId}` | Update a transaction |
| `DELETE` | `/transactions/{transactionId}` | Delete a transaction |

Suggested query params for `GET /transactions`:

- `page`
- `size`
- `sort=transactionDate,desc`
- `search`
- `category`
- `type`
- `minAmount`
- `maxAmount`
- `startDate`
- `endDate`

Why these routes matter:

- powers the transactions table
- provides recent transactions for dashboard
- provides source data for budget calculations

### 4. Budget Routes

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/budgets` | List budgets for a month |
| `POST` | `/budgets` | Create a new budget |
| `GET` | `/budgets/{budgetId}` | Get budget details |
| `PATCH` | `/budgets/{budgetId}` | Update budget |
| `DELETE` | `/budgets/{budgetId}` | Delete budget |
| `GET` | `/budgets/summary` | Overall monthly budget summary |
| `GET` | `/budgets/{budgetId}/transactions` | Latest spending for one budget category |

Suggested query params:

- `month=2026-03`
- `limit=3` for latest spending preview

Budget summary response should include:

- total spent across budgets
- total budget limit
- per-category spent
- per-category remaining

Implementation note:

- `spent` should be computed from expense transactions for the same category and month
- do not persist `spent` directly in the budget table for MVP

### 5. Pot Routes

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/pots` | List all savings pots |
| `POST` | `/pots` | Create a new pot |
| `GET` | `/pots/{potId}` | Get a single pot |
| `PATCH` | `/pots/{potId}` | Update pot details |
| `DELETE` | `/pots/{potId}` | Delete a pot |
| `POST` | `/pots/{potId}/deposit` | Add money to a pot |
| `POST` | `/pots/{potId}/withdraw` | Withdraw money from a pot |
| `GET` | `/pots/summary` | Aggregate pots summary for dashboard |

Suggested request body for deposit / withdraw:

- `amount`
- optional `note`

Recommended business rule:

- do not allow withdraw if `amount > currentAmount`

Optional but recommended later:

- when money moves in or out of a pot, also create a matching transaction record for consistency in balances

### 6. Recurring Bill Routes

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/recurring-bills` | Paginated recurring bill list |
| `POST` | `/recurring-bills` | Create a recurring bill |
| `GET` | `/recurring-bills/{billId}` | Get recurring bill details |
| `PATCH` | `/recurring-bills/{billId}` | Update recurring bill |
| `DELETE` | `/recurring-bills/{billId}` | Delete recurring bill |
| `POST` | `/recurring-bills/{billId}/mark-paid` | Mark a bill as paid and roll the next due date forward |
| `GET` | `/recurring-bills/summary` | Return paid, upcoming, and due soon totals |

Suggested query params for list route:

- `page`
- `size`
- `search`
- `frequency`
- `status`
- `dueFrom`
- `dueTo`
- `sort=nextDueDate,asc`

Recommended `mark-paid` behavior:

- set `lastPaidDate`
- calculate next due date based on frequency
- optionally create an expense transaction

### 7. Supporting Lookup Routes

These are not mandatory on day one, but they keep the frontend from hardcoding enum values.

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/lookups/categories` | Return supported transaction/budget categories |
| `GET` | `/lookups/recurring-frequencies` | Return recurring bill frequencies |

## Service Layer Responsibilities

### AuthService

- register user
- validate login
- issue tokens
- refresh tokens
- revoke logout tokens

### TransactionService

- create, update, delete transactions
- fetch paginated filtered transactions
- calculate totals for dashboard and budgets

### BudgetService

- create budget
- enforce one budget per category per month per user
- compute spent and remaining values from transactions
- fetch latest spending items

### PotService

- create and manage savings pots
- deposit and withdraw
- calculate progress percentage

### RecurringBillService

- CRUD recurring bills
- compute recurring bill summary
- mark bill paid
- calculate next due date

### DashboardService

- compose overview response from transaction, budget, pot, and recurring bill services

## Validation Rules

### User

- email must be valid and unique
- password minimum length, for example 8 characters

### Transaction

- amount must be greater than zero
- transaction date is required
- category is required
- type is required
- counterparty name is required

### Budget

- monthly limit must be greater than zero
- category is required
- month is required

### Pot

- name is required
- target amount must be greater than zero
- current amount cannot be negative

### Recurring Bill

- name is required
- amount must be greater than zero
- frequency is required
- next due date is required

## Error Handling

Add a global exception handler using `@RestControllerAdvice`.

Suggested custom exceptions:

- `ResourceNotFoundException`
- `DuplicateResourceException`
- `InvalidOperationException`
- `UnauthorizedOperationException`

Return a consistent error response shape:

- `timestamp`
- `status`
- `error`
- `message`
- `path`

## Suggested Implementation Phases

### Phase 0. Foundation

- keep MySQL as the database dependency
- add security, validation, JWT, and Flyway dependencies
- create base package structure
- configure `application.properties`
- add database connection profiles

### Phase 1. Authentication

- `User` entity
- password hashing with BCrypt
- register route
- login route
- JWT generation and validation
- current user route
- refresh token flow
- logout

### Phase 2. Transactions

- `Transaction` entity
- CRUD endpoints
- filtering, search, pagination, sorting
- user scoping

### Phase 3. Budgets

- `Budget` entity
- CRUD endpoints
- monthly summary endpoint
- latest budget spending endpoint

### Phase 4. Pots

- `Pot` entity
- CRUD endpoints
- deposit and withdraw endpoints
- pots summary endpoint

### Phase 5. Recurring Bills

- `RecurringBill` entity
- CRUD endpoints
- mark-paid logic
- recurring bills summary endpoint

### Phase 6. Dashboard

- compose overview endpoint from existing services
- confirm response matches screenshot needs

### Phase 7. QA And API Verification

- Postman collection
- happy path tests
- auth failure tests
- ownership/security tests
- validation tests

## Postman Testing Order

Recommended collection order:

1. Register
2. Login
3. Get current user
4. Create transaction
5. List transactions with filters
6. Create budget
7. Get budget summary
8. Create pot
9. Deposit into pot
10. Create recurring bill
11. Mark recurring bill paid
12. Get dashboard overview

## Recommended MVP Assumptions

To keep the first version focused and realistic:

- single currency only
- one role only: `USER`
- one owner per record
- balance is derived from transactions
- budgets are monthly
- pots do not need a full activity ledger yet
- recurring bills can optionally create transactions when paid

## Notes Specific To This Repo

- `personalfinance-api` is currently a clean Spring Boot scaffold
- `application.properties` is almost empty right now
- the generated API dependency list already uses MySQL, which matches the target database choice
- `personalfinance-client` is also essentially blank, which is fine because we are intentionally going backend-first

## Recommended Next Step

Before writing business code, the best next backend task is:

1. align `pom.xml` with MySQL, Security, Validation, Flyway, and JWT dependencies
2. create the package structure for `auth`, `transaction`, `budget`, `pot`, `recurringbill`, `dashboard`, `security`, and `common`
3. configure MySQL connection properties and the first Flyway migration for `users`

Once that is done, we should implement authentication first and verify it in Postman before touching any finance module.
