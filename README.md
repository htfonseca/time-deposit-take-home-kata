# Time deposits API

A Spring Boot service that stores time deposits in PostgreSQL and updates their balances with
`TimeDepositCalculator`. The calculator was reorganised so that plans are easy to add, and its results
are the same as before.

This is my solution, in Java, to the [time deposit take-home assignment](java/docs/BRIEF.md).

| Where | What |
|-------|------|
| [java](java) | The service and its tests |
| [java/docs/ASSUMPTIONS.md](java/docs/ASSUMPTIONS.md) | What the brief left open and what I assumed |
| [java/docs/AI_USAGE.md](java/docs/AI_USAGE.md) | How AI was used, the model and the cost |
| [java/docs/BRIEF.md](java/docs/BRIEF.md) | The original assignment |
| [java/agents](java/agents) | The rules the AI agent follows in this repository |

The other language folders are the unchanged starters from the assignment.

## Run it

You need JDK 17 or later and Maven. Run the commands from the `java` folder:

```bash
cd java
```

### Quick demo, without Docker

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

This uses an in-memory H2 database, so all changes are lost when the application stops.

### With PostgreSQL

This is the default and needs Docker. Start the database:

```bash
docker compose up -d --wait
```

Then start the application:

```bash
mvn spring-boot:run
```

To use another database, set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`.

Either way, the tables and sample data are created on the first start.

## Call the endpoints from Swagger

1. Open <http://localhost:8080/swagger-ui.html>.
2. Expand **GET /time-deposits**, click **Try it out**, then **Execute** to see all deposits.
3. Expand **POST /time-deposits/balance-updates** and click **Try it out**. Enter a `date` such as
   `2026-12-31`, or leave it empty to use today, then click **Execute**. It returns `204`.
4. Run the `GET` again to see the new balances.

Each update adds another month of interest. Swagger shows the contract in
[openapi.yaml](java/src/main/resources/static/openapi.yaml), and the controller's interface is generated
from that file.

The same calls with curl:

```bash
curl http://localhost:8080/time-deposits
```

```bash
curl -X POST "http://localhost:8080/time-deposits/balance-updates?date=2026-12-31"
```

To delete the PostgreSQL database and start again with fresh sample data:

```bash
docker compose down -v
```

## Test it

Docker must be running, because the database tests start PostgreSQL with Testcontainers.

```bash
mvn test
```

| Test | What it shows |
|------|---------------|
| `TimeDepositCalculatorTest` | The calculator still gives the results recorded from the original code |
| `TimeDepositApiTest`, `OpenApiContractTest` | There are exactly two endpoints, and they match `openapi.yaml` |
| `TimeDepositRepositoryTest`, `WithdrawalRepositoryTest` | Data is stored and read correctly in PostgreSQL |
| `ConcurrentUpdateTest` | Overlapping updates do not lose interest |
| `FailedUpdateTest` | If one deposit cannot be saved, none are changed |
| `CustomInterestRuleTest` | A new plan works without changing the calculator |
| `ArchitectureTest` | The package structure below is respected |

## Structure

There are two domains, each in its own package:

| Package | `timedeposit` | `withdrawal` |
|---------|---------------|--------------|
| `controller` | The two endpoints, the JSON responses in `resource` and their mapper in `mapping`. The interface of the endpoints is generated from `openapi.yaml` | None, because the API has exactly two endpoints |
| `service` | `TimeDepositService`, the calculator and, in `interest`, one `InterestRule` per plan | `WithdrawalService`, which returns withdrawals by deposit |
| `repository` | `TimeDepositRepository`, a Spring Data JPA interface | `WithdrawalRepository`, the same |
| `dto` | A deposit together with its withdrawals | None needed |
| `util` | Converter that stores balances in whole cents | None needed |
| `model` | `TimeDeposit`, also the database entity | `Withdrawal`, also the database entity |

This is a layered architecture inside each domain, not strict Hexagonal Architecture. The ideas still
map: the service and repository interfaces act as ports, and the controller and the implementations
that Spring Data generates act as adapters. [ASSUMPTIONS.md](java/docs/ASSUMPTIONS.md#architecture) explains
the choice.

`timedeposit` calls `withdrawal` through `WithdrawalService`; `withdrawal` knows nothing about
`timedeposit`.

The Spring setup is outside the domains, in `config`. To add a plan, implement `InterestRule` and add
it to the list in `config.TimeDepositConfiguration`.
