# Assumptions

The brief states that the code is the source of truth and that Java is the reference
implementation: if a port disagrees with the Java numbers, Java is correct. This solution uses
the Java starter, so wherever the brief left a calculation detail open, I took the answer from
what the original Java calculator returns.

## Interest calculation

### Rounding of half-cent amounts

- **Unclear:** the brief describes half-up rounding to 2 decimals, but the Java code calculates
  with `double`, so some results differ from exact decimal arithmetic. A `basic` balance of 18.00
  earns 0.015 on paper, which rounds to 0.02, but the Java code adds 0.01.
- **Assumed:** the Java result is correct, so the calculation stays in `double`.
- **Why:** moving it to `BigDecimal` would change production balances.

### Running the update more than once

- **Unclear:** whether a second run for the same date, or in the same month, should add interest
  again.
- **Assumed:** it should. Every run adds one month of interest to each eligible deposit.
- **Why:** the Java code records `lastInterestAppliedDate` but never reads it back.

### Months without an update

- **Unclear:** whether an update should catch up on months in which none was run.
- **Assumed:** it should not. One update adds one month of interest, however long ago the last was.
- **Why:** the Java code uses the date only to work out the deposit's age.

### Dates in the past or future

- **Unclear:** whether an update may use a date other than today's, such as one before the last
  update.
- **Assumed:** any date is accepted. Interest is added if the deposit is eligible on that date,
  and `lastInterestAppliedDate` is set to it, even if that moves it back.
- **Why:** the Java code only compares the date with `openedDate`, and validating input is not
  required.

### Interest that rounds to 0.00

- **Unclear:** whether `lastInterestAppliedDate` should change when the balance does not.
- **Assumed:** it should. A `basic` balance of 1.00 stays at 1.00, but the date is recorded.
- **Why:** the Java code checks the interest before rounding it.

### Spelling of plan types

- **Unclear:** whether `Basic` and `basic` are the same plan.
- **Assumed:** they are not. Only the exact lower-case names earn interest, and anything else counts
  as an unknown plan.
- **Why:** the Java code compares the names exactly.

### The 30-day minimum for future plans

- **Unclear:** the brief says no plan earns anything up to 30 days, but not whether that also binds
  plans added later.
- **Assumed:** it describes the current plans. Each interest rule decides its own minimum age.
- **Why:** a future plan may need different terms, and the results of the current plans are the same.

### Negative balances

- **Unclear:** the brief does not say whether a balance can be negative.
- **Assumed:** no special handling. A `basic` balance of -1200.00 becomes -1201.00 and
  `lastInterestAppliedDate` is not changed.
- **Why:** this is what the Java code does, and handling invalid input is not required.

## Data

### Effect of withdrawals on the balance

- **Unclear:** whether withdrawals reduce the balance or the amount that earns interest.
- **Assumed:** `balance` already reflects them. They are stored and returned, but never
  subtracted.
- **Why:** the Java calculator knows nothing about withdrawals, and subtracting them could count
  them twice.

### Domains

- **Unclear:** the brief does not say which domains exist or who a time deposit belongs to.
- **Assumed:** there are two domains, time deposits and withdrawals. Customers and accounts are
  outside this service.
- **Why:** those are the two required tables, and neither the tables nor the response fields
  contain an owner.

### Precision of stored amounts

- **Unclear:** the brief asks for Decimal columns, while the calculator uses `double`.
- **Assumed:** amounts are stored with 2 decimals. Balances become `double` only for the
  calculation and are rounded back to whole cents when saved.
- **Why:** interest is already rounded to cents, so this only removes `double` noise such as
  0.30000000000000004.

### Currency

- **Unclear:** the brief does not mention a currency.
- **Assumed:** all amounts are in the same currency, so none is stored or returned.
- **Why:** the required tables have no currency column.

### Seed data

- **Unclear:** what the sample data should contain.
- **Assumed:** six deposits, two per plan, with opening dates relative to the day the database is
  created.
- **Why:** an update run on that day shows every plan both earning and not earning interest.
  Fixed dates would stop showing that as they age.

## Architecture

### Layers inside each domain instead of strict Hexagonal Architecture

- **Unclear:** the brief prefers Hexagonal Architecture but does not say how strictly to apply it.
- **Assumed:** the code is split by domain first, then into the usual Spring Boot layers:
  `controller`, `service` and `repository`. There are no separate port and adapter packages, and the
  models are also the JPA entities.
- **Why:** with two endpoints and two tables, separate ports, adapters and entities would mostly copy
  the same fields. The main benefits are kept: the interest rules do not use Spring, the controller
  only calls a service interface, and `ArchitectureTest` enforces the dependencies between packages.
- **When to change it:** if the service gained more ways in or out, such as Kafka, or if the tables
  stopped matching the business model.

## API

### Endpoint paths

- **Unclear:** the brief describes the two endpoints but does not name their paths.
- **Assumed:** `GET /time-deposits` and `POST /time-deposits/balance-updates`.
- **Why:** both are about the same resource, and the second path says what the call creates.

### Security and paging

- **Unclear:** who may call the API, and how many deposits the list may return.
- **Assumed:** no login is needed, and the list returns every deposit at once.
- **Why:** the brief asks for all deposits and mentions no users. A production service would need
  both.

### What "today" means

- **Unclear:** which time zone decides today's date when no date is given.
- **Assumed:** the time zone of the server running the application.
- **Why:** the brief names no zone, and the date can always be passed explicitly.

### Order of the deposits

- **Unclear:** the order in which deposits are returned.
- **Assumed:** by `id`.
- **Why:** without a fixed order, the database could return them differently on each call.

### Contents of `withdrawals`

- **Unclear:** the brief asks for `withdrawals` on each deposit, but not in what form.
- **Assumed:** a list with the `id`, `amount` and `date` of each withdrawal, oldest first. It is
  empty when there are none.
- **Why:** those are the table's columns, without the `timeDepositId` that the parent already
  shows.

### Response of the update endpoint

- **Unclear:** what the update should return.
- **Assumed:** `204 No Content`. The new balances are available from the retrieval endpoint.
- **Why:** it keeps each endpoint to one job. The update is a `POST` because repeating it adds
  interest again.

### Updates running at the same time

- **Unclear:** what happens when two updates overlap.
- **Assumed:** they run one after the other and both add interest.
- **Why:** without a lock, one update could overwrite the other and lose a month of interest.

### An update that fails halfway

- **Unclear:** whether some deposits may be updated if another one fails.
- **Assumed:** no. Either every deposit is updated or none is.
- **Why:** repeating a half-finished update would pay some deposits twice.
