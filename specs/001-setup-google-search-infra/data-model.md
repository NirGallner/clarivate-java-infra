# Data Model: Google Search Infra Setup

## Entity: ExecutionConfig
- Purpose: Runtime configuration controlling browser selection and execution environment.
- Fields:
- `browser`: string, allowed values `chrome|firefox|edge`, default `chrome`.
- `baseUrl`: string, default `https://www.google.com`.
- `timeoutSeconds`: integer, default `10`, valid range `5..60`.
- Validation Rules:
- Browser value outside allowed set must fail fast with clear message.
- Timeout values outside range must revert to default or fail during startup.
- Relationships:
- Consumed by `DriverFactory` and base test bootstrap.

## Entity: SearchQuery
- Purpose: Input value submitted to Google search.
- Fields:
- `value`: string, trimmed query text.
- Validation Rules:
- Empty/blank values are invalid for positive-path test and must produce explicit test failure.
- Maximum practical length aligned with browser input behavior (no framework truncation).
- Relationships:
- Provided by test methods and consumed by `GoogleSearchPage.searchFor`.

## Entity: SearchResultSummary
- Purpose: Normalized representation of search results metadata for assertions.
- Fields:
- `rawText`: string captured from page summary element.
- `resultCount`: long parsed numeric count.
- `capturedAt`: timestamp for diagnostics.
- Validation Rules:
- Parsing must tolerate separators (`,` and `.`) and ignore non-numeric text.
- If no numeric count is detected, entity creation fails with actionable error.
- Relationships:
- Produced by page object method and consumed by test assertions/logging.

## Entity: DriverSession
- Purpose: Lifecycle container for WebDriver instance per test method/class.
- Fields:
- `browserName`: string
- `sessionId`: string
- `startedAt`: timestamp
- `state`: enum `CREATED|ACTIVE|TERMINATED`
- Validation Rules:
- Session must always transition `CREATED -> ACTIVE -> TERMINATED`.
- Failed startup must record terminal state and failure reason.
- Relationships:
- Created by `DriverFactory`, managed by base test hooks, used by page objects.
