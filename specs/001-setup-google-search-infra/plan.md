# Implementation Plan: Google Search Infra Setup

**Branch**: `001-setup-google-search-infra` | **Date**: 2026-04-30 | **Spec**: `/Users/gallner/code/clarivate-java-infra/specs/001-setup-google-search-infra/spec.md`
**Input**: Feature specification from `/Users/gallner/code/clarivate-java-infra/specs/001-setup-google-search-infra/spec.md`

## Summary

Establish a Maven-based Java 17 automation baseline that can run from CLI via `mvn test`, supports browser selection through runtime configuration, and demonstrates a complete Google Search scenario using Page Object encapsulation. The first implementation slice delivers a passing TestNG test that executes a query and verifies a numeric result count while conforming to constitution gates for logging, browser agnosticism, and maintainability.

## Technical Context

**Language/Version**: Java 17 (LTS)  
**Primary Dependencies**: Selenium WebDriver 4.x, TestNG 7.x, WebDriverManager, SLF4J API 2.x, Logback Classic, Lombok, Rest Assured (framework baseline)  
**Storage**: N/A (no persistent data store for this feature)  
**Testing**: TestNG executed by Maven Surefire (`mvn test`)  
**Target Platform**: Local developer machines and Jenkins agents (macOS/Linux/Windows)  
**Project Type**: Single-module Maven test automation framework  
**Performance Goals**: Baseline search scenario completes within 60 seconds p95 per browser in stable network conditions  
**Constraints**: CLI-first execution, browser-agnostic via `-Dbrowser`, no raw locator interaction in tests, no `System.out/err`, pinned dependency/plugin versions  
**Scale/Scope**: One representative UI flow (Google Search) and core framework scaffolding for expansion to additional UI/API suites

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Pre-Phase 0 Gate Review

- [x] **I. POM/COM** — Plan enforces page object methods for all user actions and assertions.
- [x] **II. SOLID** — Driver creation isolated in `DriverFactory`; tests depend on framework abstractions.
- [x] **III. Browser Agnostic** — Browser resolved from Maven/system property (`-Dbrowser`) with defaults.
- [x] **IV. Logging** — SLF4J + Logback in scope; log config externalized in test resources.
- [x] **V. Rest Assured** — Included as baseline dependency for constitution compliance; no direct REST calls in this feature.
- [x] **VI. Maven + TestNG** — Execution path is `mvn test`; TestNG suite configured through Surefire and `testng.xml`.
- [x] **VII. Simplicity** — Only required layers introduced: config, driver factory, page object, sample test.
- [x] **VIII. Lombok Discipline** — Lombok usage limited to boilerplate reduction in framework support classes.

### Post-Phase 1 Gate Review

- [x] **I. POM/COM** — `data-model.md` and contracts define page-object-only interaction contract.
- [x] **II. SOLID** — Design keeps responsibilities separated among config, driver, page, and test layers.
- [x] **III. Browser Agnostic** — Contract requires runtime browser selection and explicit unsupported-browser handling.
- [x] **IV. Logging** — Quickstart includes required Logback configuration and no console-print anti-pattern.
- [x] **V. Rest Assured** — Dependency remains present and isolated for future API tests.
- [x] **VI. Maven + TestNG** — Quickstart commands and contract pin to `mvn test` + TestNG.
- [x] **VII. Simplicity** — No speculative abstractions added beyond immediate feature needs.
- [x] **VIII. Lombok Discipline** — No hidden logic delegated to Lombok-generated code.

## Project Structure

### Documentation (this feature)

```text
/Users/gallner/code/clarivate-java-infra/specs/001-setup-google-search-infra/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── cli-execution-contract.md
└── tasks.md
```

### Source Code (repository root)

```text
/Users/gallner/code/clarivate-java-infra/
├── pom.xml
├── src/
│   └── test/
│       ├── java/
│       │   └── com/clarivate/infra/
│       │       ├── config/
│       │       │   └── ExecutionConfig.java
│       │       ├── driver/
│       │       │   └── DriverFactory.java
│       │       ├── pages/
│       │       │   └── GoogleSearchPage.java
│       │       ├── tests/
│       │       │   └── GoogleSearchResultCountTest.java
│       │       └── support/
│       │           ├── BaseUiTest.java
│       │           └── ResultCountParser.java
│       └── resources/
│           ├── logback-test.xml
│           └── testng.xml
└── Jenkinsfile
```

**Structure Decision**: Use a single-module Maven automation project centered on `src/test` because this feature delivers framework/test infrastructure rather than production application code. This minimizes complexity while satisfying CLI, browser-agnostic, and constitution constraints.

## Complexity Tracking

No constitution violations or extra complexity justifications are required for this plan.
