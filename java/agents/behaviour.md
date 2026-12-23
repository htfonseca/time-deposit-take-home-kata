# Behaviour

- The original Java calculator is the source of truth. If words and code disagree, the code wins.
- Never change the calculator's results. Keep the calculation in `double`, because `BigDecimal` gives
  different results for some balances.
- The API has exactly two endpoints. Never add a third.
- `src/main/resources/static/openapi.yaml` is the contract. Change it first, then the code.
- Table, column and response field names are fixed by [the brief](../docs/BRIEF.md).
- Handling invalid input is not required, so do not add it.
