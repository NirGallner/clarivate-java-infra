# Contract: CLI Execution and Runtime Configuration

## Purpose
Define the external interface for running the baseline UI scenario from CLI in a browser-agnostic way.

## Command Contract
- Canonical command: `mvn test`
- Browser override: `mvn test -Dbrowser=<chrome|firefox|edge>`
- Optional query override (future-safe): `mvn test -Dsearch.query="selenium"`

## Input Parameters
- `browser`
- Type: string
- Required: no
- Default: `chrome`
- Allowed values: `chrome`, `firefox`, `edge`
- Failure behavior: unsupported values must terminate execution with message listing valid options.

- `search.query`
- Type: string
- Required: no for baseline (test can use default query)
- Default: `selenium webdriver`
- Validation: blank value is invalid for positive path and must fail with clear assertion/error.

## Behavioral Guarantees
- Same test logic must run regardless of browser parameter.
- Browser choice is resolved in one place (`DriverFactory`), not in test classes.
- Test output must include a numeric search result count assertion.
- Failures must include actionable context (missing results, timeout, invalid browser).

## Logging Contract
- Logging framework: SLF4J + Logback.
- Config file location: `src/test/resources/logback-test.xml`.
- Console print statements (`System.out`, `System.err`) are prohibited.

## Exit Behavior
- Exit code `0`: all tests pass and numeric result count assertion succeeds.
- Non-zero exit code: at least one failure occurred, with root cause emitted in test report/logs.

## Non-Functional Constraints
- Execution must be possible in local shell and Jenkins with no manual browser-specific code edits.
- Dependency versions must be pinned and resolved through Maven only.
