# 🚀 Selenium Automation Framework with TestNG & Spring Boot

<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-orange?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Selenium-WebDriver-green?style=for-the-badge&logo=selenium&logoColor=white" />
  <img src="https://img.shields.io/badge/TestNG-Testing-red?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Spring%20Boot-Backend-brightgreen?style=for-the-badge&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/Maven-Build-blue?style=for-the-badge&logo=apachemaven&logoColor=white" />
</p>

A Java-based test automation framework built using **Selenium WebDriver, TestNG, Maven, and Spring Boot**.

The framework follows the **Page Object Model (POM)** design pattern and supports data-driven testing, automated reporting, REST-based test execution, and a browser-based execution dashboard.

## ✨ Key Features

- 🌐 **Browser Automation** – Selenium WebDriver support for Chrome and Edge.
- 🏗️ **Page Object Model** – Organized and reusable page classes.
- 🧪 **TestNG Suites** – Separate Smoke and Regression test execution.
- 📊 **Data-Driven Testing** – Excel-based test data management using Apache POI.
- 📑 **ExtentReports** – HTML test reports and failure screenshots.
- ⚙️ **Spring Boot Integration** – REST APIs for test discovery and execution.
- 🖥️ **Execution Dashboard** – Select tests, trigger execution, and monitor progress.
- 🔄 **Parallel Execution** – Configurable execution thread count with ThreadLocal WebDriver management.
- 📈 **Execution History** – View test execution status and summary counters.
- 🔗 **GitHub Actions** – Automated build validation.

## 🏛️ Architecture

```mermaid
flowchart TD
    A["QA Engineer"] --> B["Web Execution Dashboard"]
    B --> C["Spring Boot REST API"]
    C --> D["TestNG Execution Engine"]
    D --> E["Selenium WebDriver"]
    E --> F["Web Application"]

    G["Excel Test Data"] --> D
    D --> H["ExtentReports"]
    H --> B

    I["GitHub Actions"] --> J["Maven Build Validation"]
```

## 📂 Project Structure

```text
src/main/java/
│
├── base/         Shared Selenium setup and test helpers
├── driver/       Thread-local WebDriver management
├── listeners/    TestNG and ExtentReports listeners
├── mcpserver/    Spring Boot REST and execution services
├── pages/        Page Object Model classes
└── utils/        Configuration, Excel, waits and reporting utilities

src/main/resources/
│
├── application.properties
└── static/
    ├── index.html
    ├── css/
    │   └── style.css
    └── js/
        └── dashboard.js

src/test/java/tests/
└── TestNG browser test classes

src/test/resources/
│
├── config.properties
├── testng.xml
├── testng-smoke.xml
├── testng-regression.xml
└── Test data workbooks

TestData/
└── Sample test documents
```

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Programming language |
| Selenium WebDriver | Browser automation |
| TestNG | Test execution and suite management |
| Maven | Build and dependency management |
| Apache POI | Excel-based test data |
| ExtentReports | HTML reporting |
| Spring Boot | REST API and backend services |
| JavaScript / HTML / CSS | Execution dashboard |
| GitHub Actions | CI build validation |

## ⚙️ Prerequisites

Before running the project, ensure you have:

- JDK 17 or newer
- Maven installed and configured
- Chrome or Edge browser
- Access to an authorized test environment
- Valid test credentials
- Required test data files

## 🔧 Configuration

The application URL and browser settings are configured in:

`src/test/resources/config.properties`

Example configuration:

```properties
baseUrl=https://your-qa-environment-url.com
browser=chrome
headless=false
```

Replace the placeholder URL with an environment you are authorized to access.

### Credential Configuration

Credentials are not stored in the repository.

Set the following environment variables in PowerShell:

```powershell
$env:TEST_USERNAME = "your-test-user"
$env:TEST_PASSWORD = "your-test-password"
```

The framework reads these values at runtime.

### Test Document Configuration

Sample test documents are maintained separately from application credentials.

To configure a custom test data directory:

```powershell
$env:JAVA_TOOL_OPTIONS = "-Dtest.data.dir=C:\path\to\TestData"
```

Do not commit confidential business documents or real customer data.

## ▶️ Run Tests Using Maven

Run the complete TestNG suite:

```bash
mvn test
```

The Maven Surefire configuration uses the TestNG suite defined in `testng.xml`.

Build and compile without running browser tests:

```bash
mvn clean package -DskipTests
```

## 🖥️ Run Tests Using the Web Dashboard

The Spring Boot application provides a browser-based execution dashboard.

### Start the Application

Configure your test credentials first:

```powershell
$env:TEST_USERNAME = "your-test-user"
$env:TEST_PASSWORD = "your-test-password"
```

Start the Spring Boot application:

```bash
mvn org.springframework.boot:spring-boot-maven-plugin:3.2.0:run
```

Open the dashboard:

```text
http://localhost:8080
```

### Dashboard Capabilities

- Individual TestNG method selection.
- Smoke and Regression suite selection.
- Configurable parallel thread count.
- Real-time execution status and progress.
- Passed, Failed, and Skipped counters.
- In-session execution history.
- ExtentReports access.

The Spring Boot server must remain running while tests are executed through the dashboard.

## 🔌 REST-Based Test Execution Integration

The dashboard communicates with the Spring Boot backend using REST endpoints under `/mcp`.

These endpoints can also be accessed through HTTP clients.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/mcp/hello` | Health check |
| GET | `/mcp/get-test-cases` | Discover test classes and methods |
| POST | `/mcp/run-selected` | Execute selected test methods |
| POST | `/mcp/run-suite` | Execute an approved test suite |
| GET | `/mcp/execution/{runId}` | Retrieve execution status |
| GET | `/mcp/history` | Retrieve current-session history |
| GET | `/mcp/get-summary` | Retrieve execution counters |
| GET | `/mcp/get-report` | Retrieve the latest report URL |
| GET | `/reports/latest` | Open the latest HTML report |

### Example Selected-Test Request

```json
{
  "tests": [
    {
      "className": "your.test.LoginTest",
      "methodName": "testValidLogin"
    }
  ],
  "threadCount": 1
}
```

### Example PowerShell Request

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/mcp/run-selected" `
  -ContentType "application/json" `
  -Body '{"tests":[{"className":"your.test.LoginTest","methodName":"testValidLogin"}],"threadCount":1}'
```

The API restricts execution to suites explicitly allowed by the server configuration.

## 📊 Test Reports

The framework integrates ExtentReports to generate HTML test execution reports.

Reports provide information about:

- ✅ Passed test cases
- ❌ Failed test cases
- ⏭️ Skipped test cases
- 📸 Failure screenshots
- 📋 Execution details

The dashboard's **Open Report** option provides access to the latest generated report.

Reports are available after a test execution creates them.

## 🔄 GitHub Actions CI Integration

The repository includes a GitHub Actions workflow:

`.github/workflows/ci.yml`

The workflow:

- Uses JDK 17.
- Restores Maven dependencies.
- Compiles main and test sources.
- Creates the Maven package.
- Skips live browser tests because test credentials and environment access are not configured in CI.

This currently validates the build rather than executing the full browser automation suite.

## 🔐 Security Practices

- Never commit usernames, passwords, API keys, or authentication tokens.
- Keep environment-specific URLs and credentials out of public documentation.
- Do not publish confidential test data or business documents.
- Exclude generated reports, screenshots, logs, and local IDE files from Git.
- Rotate credentials if they have been exposed.
- Remove exposed credentials from Git history when necessary.
- Publish only code and documentation you are authorized to share.

## 🚧 Future Enhancements

- Automated browser execution through GitHub Actions.
- Enhanced execution analytics.
- Improved report management.
- Additional browser and environment configurations.

## 👨‍💻 Author

**Gaurav Thakar**

QA Automation Engineer | Selenium | Java | TestNG | Playwright

