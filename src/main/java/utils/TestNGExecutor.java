
package utils;

import java.util.*;

import org.springframework.stereotype.Component;
import org.testng.TestNG;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;
import org.testng.xml.XmlClass;
import org.testng.xml.XmlInclude;

import listeners.ExtentTestNGListener;

@Component
public class TestNGExecutor {

    private Map<String, Integer> lastSummary =
            new HashMap<>();

    // Run complete TestNG suite
    public String runTestSuite(String suitePath) {

        TestNG testng = new TestNG();

        testng.setTestSuites(
                Collections.singletonList(suitePath)
        );

        testng.run();

        if (testng.hasFailure()) {
            throw new TestNGExecutionException(
                    "Test suite failed: " + suitePath);
        }

        return "Suite executed: " + suitePath;
    }

    // Run TestNG group
    public String runTestGroup(String groupName) {

        TestNG testng = new TestNG();

        testng.setGroups(groupName);

        testng.setTestSuites(
                Collections.singletonList(
                        "src/test/resources/testng-smoke.xml"
                )
        );

        testng.run();

        return "Group executed: " + groupName;
    }

    // Run individually selected TestNG methods
    public void runSelectedTests(
            List<Map<String, String>> selectedTests,
            int threadCount,
            Map<String, Object> state) {

        XmlSuite suite = new XmlSuite();

        suite.setName("Razorsign_Selected_Tests");

        suite.setParallel(
                XmlSuite.ParallelMode.METHODS
        );

        suite.setThreadCount(threadCount);

        XmlTest xmlTest = new XmlTest(suite);

        xmlTest.setName("Selected Test Cases");

        Map<String, XmlClass> classMap =
                new LinkedHashMap<>();

        for (Map<String, String> item : selectedTests) {

            String className = item.get("className");

            String methodName = item.get("methodName");

            XmlClass xmlClass = classMap.computeIfAbsent(
                    className,
                    XmlClass::new
            );

            xmlClass.getIncludedMethods().add(
                    new XmlInclude(methodName)
            );
        }

        xmlTest.setXmlClasses(
                new ArrayList<>(classMap.values())
        );

        TestNG testng = new TestNG();

        testng.setXmlSuites(
                Collections.singletonList(suite)
        );

        testng.setOutputDirectory(
                "target/razorsign-test-output"
        );

        // Initialize dashboard counters
        state.put("passed", 0);
        state.put("failed", 0);
        state.put("skipped", 0);

        // Connect existing listener to dashboard
        ExtentTestNGListener.setExecutionState(state);

        try {

            // Do not add ExtentTestNGListener again.
            // Your test classes already use @Listeners.

            testng.run();

        } finally {

            // Ensure report is flushed
            ExtentReportManager
                    .getReportInstance()
                    .flush();

            // Release dashboard state
            ExtentTestNGListener.setExecutionState(null);
        }

        lastSummary.put(
                "passed",
                (int) state.get("passed")
        );

        lastSummary.put(
                "failed",
                (int) state.get("failed")
        );

        lastSummary.put(
                "skipped",
                (int) state.get("skipped")
        );
    }

    public Map<String, Integer> getTestSummary() {

        return lastSummary;
    }

    public String getLatestExtentReport() {

        return ExtentReportManager.getReportFilePath();
    }

    public static class TestNGExecutionException extends RuntimeException {
        public TestNGExecutionException(String message) {
            super(message);
        }
    }
}
