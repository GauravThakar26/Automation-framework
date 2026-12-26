# Razorsign Selenium Automation

Java and TestNG automation framework for the Razorsign QA website. It uses
Selenium WebDriver, the Page Object Model, Apache POI data-driven tests,
ExtentReports, Spring Boot, and a browser-based execution dashboard.

## What is included

- Selenium WebDriver automation with Chrome or Edge
- TestNG smoke and regression suites
- Page Object Model classes for login, dashboard, requests, lists, contracts,
  and e-signature flows
- Excel-based test data through Apache POI
- Extent HTML reports and screenshots on failure
- Spring Boot MCP-style REST integration for test discovery and execution
- Web dashboard for selecting tests, running suites, monitoring progress,
  viewing history, and opening reports
- GitHub Actions build validation

## Project structure

```text
src/main/java/
  base/         Shared Selenium setup and test helpers
  driver/       Thread-local WebDriver management
  listeners/    TestNG and ExtentReports listeners
  mcpserver/    Spring Boot MCP REST and execution services
  pages/        Page Object Model classes
  utils/        Configuration, Excel, wait, report, and execution utilities

src/main/resources/
  application.properties
  static/index.html
  static/css/style.css
  static/js/dashboard.js

src/test/java/tests/
  TestNG browser test classes

src/test/resources/
  config.properties
  testng.xml
  testng-smoke.xml
  testng-regression.xml
  TestData1.xls
  TestData5.xls

TestData/
  Service Provider Agreement SA.docx
```

## Prerequisites

- JDK 17 or newer
- Maven
- Chrome or Edge browser
- Access to the Razorsign QA environment
- A valid QA username and password
- The test data files listed above

## Configuration

The application URL and browser are configured in
[config.properties](src/test/resources/config.properties):

```properties
baseUrl=https://demorazorsign.practiceleague.com
browser=chrome
headless=false
```

Credentials are not stored in the repository. Set them as environment variables
before running tests:

```powershell
$env:RAZORSIGN_USERNAME = "your-test-user"
$env:RAZORSIGN_PASSWORD = "your-test-password"
```

The test workbooks contain placeholders in the username and password columns.
The framework replaces them with the environment variables at runtime.

The upload document is resolved from `TestData/Service Provider Agreement SA.docx`
by default. A different directory can be supplied with:

```powershell
$env:JAVA_TOOL_OPTIONS = "-Dtest.data.dir=C:\path\to\TestData"
```

## Run tests from Maven

Run the complete Maven TestNG suite:

```powershell
mvn test
```

The Surefire configuration uses
[testng.xml](src/test/resources/testng.xml).

Build and compile without running browser tests:

```powershell
mvn clean package -DskipTests
```

## Run tests from the UI website

The Spring Boot application serves a browser dashboard at
`http://localhost:8080`.

Start the server:

```powershell
$env:RAZORSIGN_USERNAME = "your-test-user"
$env:RAZORSIGN_PASSWORD = "your-test-password"

mvn org.springframework.boot:spring-boot-maven-plugin:3.2.0:run
```

Open:

```text
http://localhost:8080
```

The dashboard supports:

- Individual TestNG method selection
- Smoke or regression suite selection
- Configurable parallel thread count
- Real-time execution status and progress
- Passed, failed, and skipped counters
- In-session execution history
- Extent HTML report access

The server must remain running while tests are executed from the dashboard.

## MCP-style REST integration

The UI uses REST endpoints under `/mcp`. They can also be called directly by
HTTP clients.

| Method | Endpoint | Purpose |

| GET | `/mcp/hello` | Health check |
| GET | `/mcp/get-test-cases` | Load available test classes and methods |
| POST | `/mcp/run-selected` | Start selected test methods |
| POST | `/mcp/run-suite?suiteName=testng-smoke.xml` | Start a smoke suite |
| POST | `/mcp/run-suite?suiteName=testng-regression.xml` | Start a regression suite |
| GET | `/mcp/execution/{runId}` | Read execution status |
| GET | `/mcp/history` | Read current-session execution history |
| GET | `/mcp/get-summary` | Read aggregate execution counters |
| GET | `/mcp/get-report` | Get the latest report URL |
| GET | `/reports/latest` | Open the latest Extent HTML report |

Example selected-test request:

```json
{
  "tests": [
    {
      "className": "tests.LoginTestDemo",
      "methodName": "testValidLoginLogout"
    }
  ],
  "threadCount": 1
}
```

Example request:

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/mcp/run-selected" `
  -ContentType "application/json" `
  -Body '{"tests":[{"className":"tests.LoginTestDemo","methodName":"testValidLoginLogout"}],"threadCount":1}'
```

The API accepts only suites explicitly allowed by the server:
`testng-smoke.xml` and `testng-regression.xml`.

## Reports

ExtentReports are generated during test execution. The dashboard's
**Open Report** button opens `/reports/latest`.

The report is available only after a test run creates it. Test output and
generated reports are intentionally excluded from Git.

## GitHub Actions

[ci.yml](.github/workflows/ci.yml) runs on pushes and pull requests. It:

- Uses JDK 17
- Restores Maven dependencies
- Compiles main and test sources
- Creates the Maven package
- Skips live browser tests because QA credentials are not stored in CI

## Security and Git

- Never commit QA usernames or passwords.
- Rotate credentials if they were previously committed.
- Remove exposed credentials from Git history when necessary.
- Keep generated reports, screenshots, logs, and local IDE files out of Git.

## Author

Developed by Gaurav Thakar.
