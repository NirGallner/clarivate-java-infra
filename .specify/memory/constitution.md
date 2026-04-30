<!--
  SYNC IMPACT REPORT
  Version change: 1.0.0 → 1.1.0
  Modified technologies:
    - Test Runner: JUnit 5 (Jupiter) → TestNG
    - Assertions: AssertJ → TestNG built-in assertions (Assert / SoftAssert)
  Added technologies:
    - Lombok (boilerplate reduction)
  Templates updated:
    ✅ plan-template.md — Constitution Check gates updated for TestNG and Lombok
  Deferred TODOs: none
-->

# Clarivate Java Infra — Test Automation Constitution

## Core Principles

### I. Page Object & Component Object Model (NON-NEGOTIABLE)

Every UI interaction MUST be encapsulated in a Page Object or Component Object class.
No raw `driver.findElement()` calls are permitted outside of these encapsulation layers.
Page Objects represent full pages; Component Objects represent reusable UI sub-components
(e.g., navigation bars, modals, data tables). Both MUST expose intent-revealing method
names that describe user actions, not technical selectors.

**Rationale**: Keeps tests readable, reduces selector duplication, and isolates the impact
of UI changes to a single class.

### II. SOLID Principles (NON-NEGOTIABLE)

All production code MUST adhere to SOLID principles:

- **S** — Single Responsibility: each class has one reason to change.
- **O** — Open/Closed: extend behaviour via inheritance/composition, not modification.
- **L** — Liskov Substitution: subtypes must be substitutable for their base types.
- **I** — Interface Segregation: no class SHOULD be forced to implement methods it does
  not use; prefer narrow, focused interfaces (e.g., `Clickable`, `Fillable`).
- **D** — Dependency Inversion: depend on abstractions (interfaces), not concrete
  implementations. WebDriver, API clients, and loggers MUST be injected.

**Rationale**: Ensures maintainability, testability, and extensibility as the suite grows.

### III. Browser Agnostic Design (NON-NEGOTIABLE)

The framework MUST NOT hard-code any browser-specific logic in test or Page Object code.
Browser selection MUST be driven solely by configuration (Maven property, environment
variable, or CI parameter). A `DriverFactory` abstraction MUST be the single point where
browser instantiation occurs. Supported browsers: Chrome, Firefox, Edge (minimum).

**Rationale**: Enables cross-browser coverage without code changes; CI pipelines can
matrix over browsers freely.

### IV. Structured Logging (NON-NEGOTIABLE)

All logging MUST use SLF4J with Logback as the binding. Log levels MUST be used
consistently: `DEBUG` for step-level detail, `INFO` for test lifecycle events,
`WARN` for recoverable anomalies, `ERROR` for failures. Sensitive data (credentials,
PII) MUST NOT appear in logs. Log configuration MUST be externalised in
`src/test/resources/logback-test.xml` and be overridable via system properties.

**Rationale**: Structured, level-controlled logs are essential for diagnosing failures
in headless CI environments where interactive debugging is unavailable.

### V. REST API Testing via Rest Assured

All HTTP/REST interactions in tests MUST use Rest Assured. API clients MUST be
encapsulated in dedicated service-layer classes (analogous to Page Objects for the API
layer). Hard-coded base URLs, credentials, or endpoints MUST NOT appear in test classes;
they MUST be externalised in configuration files or environment variables.

**Rationale**: Consistent API interaction patterns reduce duplication and make contract
changes easy to locate and fix.

### VI. Maven as Build & Execution Tool

Maven MUST be the sole build, dependency management, and test execution tool.
`pom.xml` is the canonical source of truth for dependencies and plugin versions.
Tests MUST be executable via:

- IDE: standard TestNG run configurations (no additional setup required).
- CLI: `mvn test` with optional `-D` overrides (browser, environment, suite).
- CI (Jenkins): `mvn test` invoked from a `Jenkinsfile` Declarative Pipeline;
  no manual steps outside Maven goals.

All dependency versions MUST be pinned; use `<dependencyManagement>` for shared
version governance. SNAPSHOT dependencies are prohibited in the `main` branch.
Lombok MAY be used only for boilerplate reduction (`@Getter`, `@Setter`, `@Builder`,
`@RequiredArgsConstructor`, `@Slf4j`) and MUST NOT be used to obscure control flow or
domain logic.

**Rationale**: A single, consistent execution path removes "works on my machine"
failures and simplifies Jenkins pipeline authoring.

### VII. Simplicity & YAGNI

No speculative abstractions. Every layer of indirection MUST be justified by an
existing, demonstrable need. Utility classes, helpers, and base classes MUST serve
at least two distinct callers before being extracted. Tests MUST remain readable
without navigating more than two levels of abstraction from the test method.

**Rationale**: Prevents framework bloat that slows onboarding and increases maintenance
cost.

## Technology Stack

| Concern | Technology | Version Policy |
|---|---|---|
| Language | Java 17 (LTS) | Pin in `maven.compiler.source/target` |
| Build & Dependency | Maven 3.9+ | Pin plugin versions in `<pluginManagement>` |
| UI Automation | Selenium WebDriver 4.x | Pin in `dependencyManagement` |
| API Testing | Rest Assured 5.x | Pin in `dependencyManagement` |
| Test Runner | JUnit 5 (Jupiter) | Pin in `dependencyManagement` |
| Test Runner | TestNG 7.x | Pin in `dependencyManagement` |
| Assertions | TestNG built-in (`Assert` / `SoftAssert`) | Bundled with TestNG |
| Logging API | SLF4J 2.x | Pin in `dependencyManagement` |
| Logging Impl | Logback Classic | Pin in `dependencyManagement` |
| Driver Management | WebDriverManager (Bonigarcia) | Pin in `dependencyManagement` |
| Code Generation | Lombok | Pin in `dependencyManagement`; annotation processor in `maven-compiler-plugin` |
| CI | Jenkins (Declarative Pipeline) | `Jenkinsfile` at repo root |
| Reporting | Allure or Surefire HTML | Configured via Maven Surefire plugin |

Third-party libraries not listed above require a constitution amendment before adoption.

## Development Workflow

### Branching
Feature work MUST occur on short-lived feature branches (`feature/<ticket>-description`).
`main` MUST always be green (all tests passing on CI).

### CI (Jenkins)
The `Jenkinsfile` at the repository root MUST define at minimum:

1. **Build** stage: `mvn clean compile test-compile`
2. **Test** stage: `mvn test -Dbrowser=${BROWSER} -Denv=${ENV}` (parameterised build)
3. **Report** stage: publish Surefire/Allure HTML report as a build artifact

Browser and environment MUST be Jenkins build parameters with sensible defaults
(`chrome`, `staging`). No credentials MUST be stored in `Jenkinsfile`; use
Jenkins Credentials Binding.

### Quality Gates
A pull request MUST NOT be merged if:

- Any test in the suite fails on CI.
- New test code introduces raw `driver.findElement()` calls outside Page/Component objects.
- A new dependency is added without a corresponding version pin in `<dependencyManagement>`.
- Logging uses `System.out` / `System.err` instead of SLF4J.
- Assertions bypass TestNG built-in assertions without prior constitution amendment.

## Governance

This constitution supersedes all other coding conventions and architectural decisions
within this repository. Amendments require:

1. A written rationale explaining the change and its impact.
2. Update of this file with a version bump following semantic versioning:
   - MAJOR: removal or redefinition of a NON-NEGOTIABLE principle.
   - MINOR: addition of a new principle or mandatory technology.
   - PATCH: clarification, wording, or non-semantic refinement.
3. Review and approval via pull request (at least one peer reviewer).
4. Propagation of changes to affected templates in `.specify/templates/`.

All code reviews MUST verify compliance with the principles above. Non-compliant code
MUST be rejected regardless of test coverage.

**Version**: 1.0.0 | **Ratified**: 2026-04-30 | **Last Amended**: 2026-04-30
**Version**: 1.1.0 | **Ratified**: 2026-04-30 | **Last Amended**: 2026-04-30
