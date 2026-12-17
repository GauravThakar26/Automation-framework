package mcpserver;

import utils.TestNGExecutor;

public class MCPController {

    private TestNGExecutor executor = new TestNGExecutor();

    // Tool: Run Regression suite
    public String runRegressionSuite() {
        return executor.runTestSuite("src/test/resources/testng-regression.xml");
    }

    // Tool: Run smoke suite
    public String runLoginSuite() {
        return executor.runTestSuite("src/test/resources/testng-smoke.xml");
    }

    // Tool: Return latest report link
    public String getLatestReport() {
        return "reports/extent-report.html";
    }
 // Run any TestNG suite by file name
    public String runTestSuite(String suiteFileName) {
        return executor.runTestSuite("src/test/resources/" + suiteFileName);
    }

    // Run a specific test class (if your framework supports class-level XML)
    public String runTestClass(String className) {
        return executor.runTestSuite("src/test/resources/" + className + ".xml");
    }

    // Return a summary (total, passed, failed)
    public String getTestSummary() {
        // Optionally, parse ExtentReports or TestNG results
        return "Passed: 10, Failed: 2, Skipped: 0";
    }
}