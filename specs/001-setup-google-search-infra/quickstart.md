# Quickstart: Google Search Infra Baseline

## Prerequisites
- Java 17 installed and available on `PATH`
- Maven 3.9+
- Internet access to `https://www.google.com`
- One supported browser installed: Chrome, Firefox, or Edge

## 1) Resolve dependencies and run default test
```bash
mvn test
```
Expected result:
- Maven resolves pinned dependencies from `pom.xml`.
- TestNG executes baseline Google search test.
- Test asserts numeric result count and exits with status `0` on success.

## 2) Run against a specific browser
```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=edge
```
Expected result:
- Same scenario runs unchanged across browsers.
- Browser is selected by runtime property only.

## 3) Observe logs and reports
- Console logs show test lifecycle at INFO level and failures at ERROR.
- Structured log configuration is loaded from `src/test/resources/logback-test.xml`.
- Surefire output is available under `target/surefire-reports/`.

## 4) Failure diagnostics
- Invalid browser value should fail fast with allowed-value guidance.
- Timeout waiting for search results should fail with actionable message.
- Missing/invalid numeric count should fail assertion with captured raw summary text.

## 5) CI usage
- Jenkins test stage command:
```bash
mvn test -Dbrowser=${BROWSER} -Denv=${ENV}
```
- Recommended default parameters: `BROWSER=chrome`, `ENV=staging`.
