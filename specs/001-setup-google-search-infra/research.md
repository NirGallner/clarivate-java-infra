# Phase 0 Research: Google Search Infra Setup

## Decision 1: Use Maven + TestNG as the single execution path
- Decision: Execute all tests through Maven Surefire with TestNG (`mvn test`) and pass runtime configuration using `-D` system properties.
- Rationale: Meets constitution requirements for CLI-first and TestNG-driven execution while keeping local and CI workflows identical.
- Alternatives considered: Running tests directly from IDE-only launchers was rejected because it violates CLI-first execution and creates environment drift.

## Decision 2: Adopt DriverFactory with runtime browser property
- Decision: Implement a centralized `DriverFactory` that reads `browser` from system properties, supports at least Chrome/Firefox/Edge, and fails fast on unsupported values.
- Rationale: Satisfies browser-agnostic principle and removes browser branching from test/page classes.
- Alternatives considered: Browser choice embedded in tests was rejected due to constitution violations and poor scalability.

## Decision 3: Enforce Page Object-only UI interactions
- Decision: Encapsulate all Google search interactions and result retrieval in `GoogleSearchPage`; test classes consume intent-level methods only.
- Rationale: Reduces locator duplication and keeps tests resilient to page markup changes.
- Alternatives considered: Direct locator calls in tests were rejected because they violate non-negotiable POM/COM rules.

## Decision 4: Use explicit waits with clear timeout failures
- Decision: Use explicit wait patterns around search input, submission, and result summary retrieval; include actionable assertion/failure text when results are unavailable.
- Rationale: Improves reliability against dynamic page loading while making failures diagnosable in CI.
- Alternatives considered: Fixed sleeps were rejected because they are flaky and increase runtime unpredictably.

## Decision 5: Parse numeric result counts from rendered summary text
- Decision: Normalize result-stat text and extract numeric count using locale-tolerant parsing rules before assertion.
- Rationale: Google result text varies by locale/format; parser normalization keeps the assertion stable.
- Alternatives considered: Asserting exact text strings was rejected because UI phrasing and localization vary frequently.

## Decision 6: Standardize logging with SLF4J + Logback
- Decision: Use SLF4J API with Logback test configuration (`src/test/resources/logback-test.xml`) and prohibit console print statements.
- Rationale: Structured logs are mandatory by constitution and required for CI troubleshooting.
- Alternatives considered: Relying on default console output was rejected because it lacks level control and structured diagnostics.

## Decision 7: Include Rest Assured dependency baseline without implementing API tests yet
- Decision: Add pinned Rest Assured dependency in dependency management as part of framework baseline; defer API service classes to future stories.
- Rationale: Maintains constitution-aligned stack while keeping current scope focused on the first UI scenario.
- Alternatives considered: Omitting Rest Assured entirely was rejected because the constitution mandates it for API interactions in this framework.
