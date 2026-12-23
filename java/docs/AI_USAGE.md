# AI usage

## Setup

I used a single agent, Claude Code, in one cloud session. The only
sub-agent was a helper that read the public list of forks in step 13.

- **The agent** read the brief, proposed a plan, wrote the code, tests and documents, and ran the
  tests.
- **I** set the direction and worked in increments: calculator tests, interest rules, database,
  API, then documentation. I reviewed each step before asking for the next.

The rules we agreed on along the way are in [`agents`](../agents). They were first given in
conversation and written down as files at the end. `CLAUDE.md` loads them, so any later session
in the `java` folder starts with the same rules.

## Steps

The calculator's behaviour was locked in first, then everything else was built around it, one
layer at a time.

1. **Protect the calculator:** replace the placeholder test with literal values recorded from the
   original code.
2. **Make it extensible:** move each plan's rule into its own `InterestRule` class, keeping
   `updateBalance` and its results the same.
3. **Store the data:** add Spring Boot, the two PostgreSQL tables, sample data and the repository.
4. **Build the API:** add the two endpoints and Swagger, and lock deposits during an update.
5. **Document and deliver:** write the instructions, test a clean clone on JDK 17 and merge.
6. **Review:** compare the result with the brief again, which added three missing assumptions.
7. **Restructure:** after my review, gather the domain in one package with explicit ports, switch to
   Spring Data JPA, make `openapi.yaml` the source of the API and add an H2 profile for demos.
8. **Split the domains:** at my direction, separate time deposits and withdrawals, each organised by
   controller, service, repository and model.
9. **Simplify:** at my direction, use one class as both model and entity, and one repository per
   domain.
10. **Refine:** at my direction, tidy names and packages for the services, interest rules, DTO,
    response mapper, configuration and tests, and add a test that enforces the package structure.
11. **Validate:** check the finished service against every rule in the brief.
12. **Organise:** at my direction, move the documents into `docs` and write the agreed rules down in
    `agents`.
13. **Compare:** at my direction, the agent compared 55 other public forks of this assignment to find
    gaps, mostly by searching them. No code was copied. It led to four more assumptions and `FailedUpdateTest`.

## How results were checked

- The calculator tests use literal values recorded from the original code before it was changed.
- The calculator was then deliberately broken in several ways to confirm that the tests fail. This
  exposed a missing rounding case, which was added.
- After the refactoring, the old and new calculators were compared on 2.56 million generated cases
  and gave identical results.
- The first concurrency test passed even without the database lock, so it was replaced by one that
  fails without it.
- In the final validation, 4,800 deposits were updated twice through the API on PostgreSQL. Every
  balance and date matched the original calculator.

## Model

Claude Opus 5.6 at medium effort, for both planning and implementation.

## Cost

The work was covered by a Claude subscription, with no separate API charge. Usage recorded by the
session at the end of step 7:

| Tokens | Approximate count |
|--------|-------------------|
| Input, read from cache | 18,800,000 |
| Input, written to cache | 394,000 |
| Input, not cached | 14,000 |
| Output | 95,000 |

At API prices this would have cost about 8.88 USD. Steps 8 to 13 came later and are not included, so
the total is higher.
