
package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import base.BaseTest;

import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import utils.ExtentReportManager;
import utils.ScreenshotUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ExtentTestNGListener implements ITestListener {

    private final ExtentReports extent =
            ExtentReportManager.getReportInstance();

    private static final ThreadLocal<ExtentTest> classLevelTest =
            new ThreadLocal<>();

    private static final ThreadLocal<ExtentTest> methodLevelTest =
            new ThreadLocal<>();

    private static final Map<String, ExtentTest> classTestMap =
            new ConcurrentHashMap<>();

    // Dashboard execution state
    private static volatile Map<String, Object> executionState;

    public static void setExecutionState(
            Map<String, Object> state) {

        executionState = state;
    }

    private void updateCounter(String key) {

        Map<String, Object> state = executionState;

        if (state == null) {
            return;
        }

        synchronized (state) {

            int count = ((Number)
                    state.getOrDefault(key, 0)).intValue();

            state.put(key, count + 1);
        }
    }

    @Override
    public void onTestStart(ITestResult result) {

        String className =
                result.getTestClass().getName();

        String methodName =
                result.getMethod().getMethodName();

        // Mask sensitive parameters
        Object[] originalParams = result.getParameters();
        Object[] maskedParams = new Object[originalParams.length];

        for (int i = 0; i < originalParams.length; i++) {

            String paramStr =
                    String.valueOf(originalParams[i]);

            if (i == 1 ||
                    paramStr.toLowerCase().contains("pass")) {

                maskedParams[i] = "*****";

            } else {

                maskedParams[i] = paramStr;
            }
        }

        String maskedParamStr =
                Arrays.toString(maskedParams);

        // Create class-level node
        ExtentTest classTest =
                classTestMap.computeIfAbsent(
                        className,
                        name -> extent.createTest(name)
                );

        classLevelTest.set(classTest);

        // Create method-level node
        ExtentTest methodTest =
                classTest.createNode(methodName);

        methodTest.info(
                "Parameters: " + maskedParamStr
        );

        methodLevelTest.set(methodTest);
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        ExtentTest test = methodLevelTest.get();

        if (test != null) {
            test.pass("Test Passed");
        }

        updateCounter("passed");

        cleanup();
    }

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = methodLevelTest.get();

        if (test != null) {

            test.fail(result.getThrowable());

            Object currentClass = result.getInstance();

            WebDriver driver = null;

            if (currentClass instanceof BaseTest) {
                driver = BaseTest.getDriver();
            }

            if (driver != null) {

                String screenshotPath =
                        ScreenshotUtils.captureScreenshot(
                                driver,
                                result.getMethod().getMethodName()
                        );

                test.addScreenCaptureFromPath(screenshotPath);

            } else {

                System.err.println(
                        "WebDriver is null — cannot capture screenshot."
                );
            }
        }

        updateCounter("failed");

        cleanup();
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        ExtentTest test = methodLevelTest.get();

        if (test != null) {
            test.skip("Test Skipped");
        }

        updateCounter("skipped");

        cleanup();
    }

    private void cleanup() {

        methodLevelTest.remove();
        classLevelTest.remove();
    }

    @Override
    public void onFinish(ITestContext context) {

        extent.flush();
    }
}
