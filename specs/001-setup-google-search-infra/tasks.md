# Tasks: Google Search Infra Setup

**Feature**: `001-setup-google-search-infra`  
**Input**: Design documents from `specs/001-setup-google-search-infra/`  
**Prerequisites**: plan.md ✅ spec.md ✅ research.md ✅ data-model.md ✅ contracts/ ✅ quickstart.md ✅

## Format: `[ID] [P?] [Story?] Description with file path`

- **[P]**: Parallelizable — operates on different files with no dependency on in-progress tasks
- **[US#]**: User story this task directly satisfies
- Paths are relative to repository root `/Users/gallner/code/clarivate-java-infra/`

---

## Phase 1: Setup

**Purpose**: Create Maven project skeleton and pin every dependency/plugin version before any source code is written.

- [ ] T001 Create Maven standard directory tree: `src/test/java/com/clarivate/infra/{config,driver,pages,tests,support}/` and `src/test/resources/`
- [ ] T002 Create `pom.xml` at repo root with Java 17 compiler settings, `<dependencyManagement>` pinning Selenium WebDriver 4.x, TestNG 7.x, WebDriverManager, SLF4J API 2.x, Logback Classic 1.x, Lombok, Rest Assured 5.x, and `<pluginManagement>` pinning maven-surefire-plugin 3.x with `<browser>${browser}</browser>` system property pass-through; set `<browser>chrome</browser>` default property

**Checkpoint**: `mvn validate` and `mvn dependency:resolve` succeed with no SNAPSHOT or unpinned versions

---

## Phase 2: Foundational

**Purpose**: Framework infrastructure that ALL user stories depend on. Must be complete before any story work begins.

**⚠️ CRITICAL**: No user story implementation can begin until this phase is complete.

- [ ] T003 Create `src/test/resources/logback-test.xml` with CONSOLE + rolling FILE appenders, INFO root level, WARN for `org.openqa.selenium` and `org.apache.http`, no `System.out` usage anywhere
- [ ] T004 [P] Create `src/test/java/com/clarivate/infra/config/ExecutionConfig.java` reading `browser` (default `chrome`, allowed `chrome|firefox|edge`), `baseUrl` (default `https://www.google.com`), and `timeoutSeconds` (default `10`) from system properties; fail fast with allowed-value message on invalid browser
- [ ] T005 [P] Create `src/test/java/com/clarivate/infra/driver/DriverFactory.java` with a single `createDriver()` factory method delegating to WebDriverManager-managed `ChromeDriver`, `FirefoxDriver`, or `EdgeDriver` based on `ExecutionConfig`; annotate with `@Slf4j` for lifecycle logging; throw `IllegalArgumentException` on unsupported browser value
- [ ] T006 Create `src/test/java/com/clarivate/infra/support/BaseUiTest.java` as a TestNG base class with `@BeforeMethod` that creates and stores driver via `DriverFactory` and `@AfterMethod` that always quits the driver session; inject `ExecutionConfig`; use `@Slf4j` for lifecycle logging
- [ ] T007 [P] Create `src/test/resources/testng.xml` TestNG suite pointing to the `com.clarivate.infra.tests` package; ensure Surefire `pom.xml` references this suite file via `<suiteXmlFile>`

**Checkpoint**: `mvn test-compile` succeeds; no raw `driver.findElement` in base classes; no `System.out/err`

---

## Phase 3: User Story 1 — Execute Baseline Search Test From CLI (Priority: P1) 🎯 MVP

**Goal**: A fully passing `mvn test` run that submits a Google search and asserts a numeric result count.

**Independent Test**: Run `mvn test` from a clean checkout — one test passes and emits a numeric result count to logs.

- [ ] T008 [US1] Create `src/test/java/com/clarivate/infra/support/ResultCountParser.java` with a `parse(String rawText)` method that uses locale-tolerant regex to extract a `long` from Google result-stats text and throws `IllegalStateException` with the raw text when no numeric value is found
- [ ] T009 [US1] Create `src/test/java/com/clarivate/infra/pages/GoogleSearchPage.java` with constructor accepting `WebDriver` and `Duration` timeout; expose `searchFor(String query)` (types into search box, submits) and `getResultCount()` (returns `long` from `ResultCountParser`) using explicit `WebDriverWait`; all locators as private `static final By` constants; `@Slf4j` logging at DEBUG for steps
- [ ] T010 [US1] Create `src/test/java/com/clarivate/infra/tests/GoogleSearchResultCountTest.java` extending `BaseUiTest`; add `@Test` method `searchForSeleniumReturnsResults` that constructs `GoogleSearchPage`, calls `searchFor("selenium webdriver")`, retrieves count via `getResultCount()`, and asserts `count > 0` using `Assert.assertTrue` with an actionable failure message; `@Slf4j` for INFO-level result logging
- [ ] T011 [US1] Verify `mvn test` completes with exit code `0`, one test passing, and numeric result count visible in console/log output; fix any locator or wait issues until the test passes reliably

**Checkpoint**: US1 done — `mvn test` exits 0 with a passing search result count assertion

---

## Phase 4: User Story 2 — Maintain Browser-Agnostic Test Behavior (Priority: P2)

**Goal**: Same test logic passes unchanged when `-Dbrowser=firefox` or `-Dbrowser=edge` is passed; no browser-specific code in tests or page objects.

**Independent Test**: Run `mvn test -Dbrowser=firefox` and `mvn test -Dbrowser=chrome` — same test passes in both without code changes.

- [ ] T012 [US2] Verify `DriverFactory.java` already handles all three browsers (Chrome/Firefox/Edge) per T005; if any branch is missing or defaults to a hard-coded browser, complete the switch-case with WebDriverManager bootstrap for the missing browser
- [ ] T013 [US2] Verify `pom.xml` Surefire config passes `-Dbrowser` system property into the JVM test process (set in T002); if the property is not forwarded, add `<systemPropertyVariables><browser>${browser}</browser></systemPropertyVariables>` to the Surefire plugin configuration
- [ ] T014 [US2] Run `mvn test -Dbrowser=firefox` end-to-end and confirm the same `GoogleSearchResultCountTest` passes; fix any Firefox-specific wait or option issues until the test is green

**Checkpoint**: US2 done — `mvn test -Dbrowser=chrome` and `mvn test -Dbrowser=firefox` both pass; no browser name referenced in test or page code

---

## Phase 5: User Story 3 — Keep Interactions Encapsulated In Page Objects (Priority: P3)

**Goal**: Zero raw locator or driver interaction in test classes; all UI actions expressed through intent-revealing page object methods.

**Independent Test**: Review `GoogleSearchResultCountTest.java` — it contains no `driver.findElement`, `By.*`, or `WebDriverWait` references.

- [ ] T015 [US3] Audit `GoogleSearchResultCountTest.java` and `BaseUiTest.java` for any direct `driver.findElement`, `By.*`, `WebElement`, or `WebDriverWait` usage outside page objects; move any found usages into `GoogleSearchPage` or a new component object
- [ ] T016 [US3] Confirm `GoogleSearchPage` method names describe user intent (`searchFor`, `getResultCount`) and not technical actions (`clickButton`, `findInput`); rename any methods that expose implementation details

**Checkpoint**: US3 done — constitution gate I (POM/COM) verified; test code is readable without navigating more than two abstraction levels from the test method

---

## Final Phase: Polish & Cross-Cutting Concerns

**Purpose**: CI configuration, quality gate validation, and delivery readiness.

- [ ] T017 Create `Jenkinsfile` at repo root with Declarative Pipeline: `Build` stage (`mvn clean compile test-compile`), `Test` stage (`mvn test -Dbrowser=${BROWSER} -Denv=${ENV}`), `Report` stage (publish `target/surefire-reports`); declare `BROWSER` and `ENV` as string parameters with defaults `chrome` and `staging`
- [ ] T018 [P] Final constitution audit: confirm no `System.out`/`System.err` in any source file, all dependencies have version pins in `<dependencyManagement>`, no SNAPSHOT versions, all TestNG assertions use `Assert`/`SoftAssert` (not JUnit), Logback config present at `src/test/resources/logback-test.xml`

**Checkpoint**: All phases complete — `mvn test` is green, Jenkinsfile is present, all constitution gates pass

---

## Dependency Graph

```
T001 → T002
T002 → T003, T004, T005, T006, T007
T003, T004, T005, T006, T007 → T008
T008 → T009 → T010 → T011
T011 → T012 → T013 → T014
T014 → T015 → T016
T016 → T017, T018
```

**Parallel opportunities within Phase 2** (after T002):
- T003, T004, T005 can run in parallel (different files)
- T006, T007 can run in parallel once T004 and T005 are done

**Parallel opportunities within Final Phase** (after T016):
- T017 and T018 can run in parallel

---

## Implementation Strategy

**MVP = Phase 1 + Phase 2 + Phase 3 only (T001–T011)**

Completing through Phase 3 delivers the definition of done: a passing `mvn test` that searches Google and returns a numeric result count. Phases 4 and 5 extend and harden the foundation; the Final Phase adds CI delivery capability.

**Suggested order for first session**:
1. T001 → T002 (project skeleton + pom.xml)
2. T003–T007 in parallel where possible (framework layer)
3. T008 → T009 → T010 → T011 (page object + test + green run)
