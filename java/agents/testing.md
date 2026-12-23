# Testing

- Run `mvn test` before every commit. Docker must be running.
- Assert literal expected values. Never repeat the calculation in a test.
- Take expected calculator values from the original code, not from an estimate.
- Use Testcontainers with PostgreSQL for anything that touches the database.
- Check that a new test can fail: break the code in a scratch copy and run it.
- Test packages match the main packages. Tests of files in `src/main/resources` are in `resources`.
