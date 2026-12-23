# Architecture

- Split the code by domain first (`timedeposit`, `withdrawal`), then by layer: `controller`,
  `service`, `repository`, `model`.
- `timedeposit` may use `withdrawal`, but only through its service. `withdrawal` never uses
  `timedeposit`.
- Controllers call services and never repositories. All logic is in the services.
- One class is both the model and the JPA entity, and each domain has one repository.
- Services are an interface `XService` with an implementation `XServiceImpl`.
- Response classes in `controller.resource` only describe the JSON. Mapping is in
  `controller.mapping`.
- A new plan is a new `InterestRule` added to the list in `config.TimeDepositConfiguration`. The
  calculator does not change.
- Interest rules and the calculator do not use Spring.
- Prefer fewer classes. Do not add a layer that only copies data.
