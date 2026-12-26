
package mcpserver;

import org.springframework.stereotype.Service;
import utils.TestNGExecutor;

import java.util.*;
import java.util.concurrent.*;

@Service
public class TestExecutionService {

    private final TestCatalog catalog;
    private final TestNGExecutor executor;

    private final ExecutorService backgroundExecutor =
            Executors.newFixedThreadPool(2);

    private final Map<String, Map<String, Object>> executions =
            new ConcurrentHashMap<>();

    public TestExecutionService(
            TestCatalog catalog,
            TestNGExecutor executor) {

        this.catalog = catalog;
        this.executor = executor;
    }

    // Load available test cases
    public Map<String, List<String>> getTests() {
        return catalog.getAllTests();
    }

    // Execute selected test methods
    public Map<String, Object> startSelectedTests(
            List<Map<String, String>> selectedTests,
            int threadCount) {

        if (selectedTests == null || selectedTests.isEmpty()) {
            throw new IllegalArgumentException(
                    "Select at least one test.");
        }

        if (threadCount < 1 || threadCount > 10) {
            throw new IllegalArgumentException(
                    "Thread count must be between 1 and 10.");
        }

        for (Map<String, String> test : selectedTests) {

            if (test == null ||
                    !catalog.isValid(
                            test.get("className"),
                            test.get("methodName"))) {

                throw new IllegalArgumentException(
                        "Invalid test selection: " + test);
            }
        }

        String runId = UUID.randomUUID().toString();

        Map<String, Object> state =
                createState(runId, selectedTests.size());

        executions.put(runId, state);

        backgroundExecutor.submit(() -> {

            updateStatus(state, "RUNNING", "Tests are executing");

            try {

                executor.runSelectedTests(
                        selectedTests,
                        threadCount,
                        state
                );

                int failed = getCount(state, "failed");

                state.put(
                        "status",
                        failed > 0 ? "FAILED" : "COMPLETED"
                );

                state.put(
                        "message",
                        failed > 0
                                ? "Execution completed with failures"
                                : "Execution completed successfully"
                );

            } catch (RuntimeException e) {
                boolean failed = e instanceof
                        TestNGExecutor.TestNGExecutionException;

                state.put("status", failed ? "FAILED" : "ERROR");
                state.put(
                        "message",
                        e.getMessage() == null
                                ? e.getClass().getSimpleName()
                                : e.getMessage()
                );

            } finally {

                state.put(
                        "finishedAt",
                        System.currentTimeMillis()
                );
            }
        });

        return snapshot(state);
    }

    // Execute XML suite
    public Map<String, Object> startSuite(String suiteName) {

        Set<String> allowedSuites = Set.of(
                "testng-regression.xml",
                "testng-smoke.xml"
        );

        if (!allowedSuites.contains(suiteName)) {
            throw new IllegalArgumentException(
                    "Invalid suite name");
        }

        String runId = UUID.randomUUID().toString();

        Map<String, Object> state = createState(runId, 0);

        executions.put(runId, state);

        backgroundExecutor.submit(() -> {

            updateStatus(state, "RUNNING", "Suite execution started");

            try {

                String result = executor.runTestSuite(
                        "src/test/resources/" + suiteName
                );

                state.put("status", "COMPLETED");
                state.put("message", result);

            } catch (RuntimeException e) {
                boolean failed = e instanceof
                        TestNGExecutor.TestNGExecutionException;

                state.put("status", failed ? "FAILED" : "ERROR");
                state.put(
                        "message",
                        e.getMessage() == null
                                ? e.getClass().getSimpleName()
                                : e.getMessage()
                );

            } finally {

                state.put(
                        "finishedAt",
                        System.currentTimeMillis()
                );
            }
        });

        return snapshot(state);
    }

    // Retrieve execution status
    public Map<String, Object> getExecution(String runId) {

        Map<String, Object> state = executions.get(runId);

        if (state == null) {

            Map<String, Object> error = new LinkedHashMap<>();

            error.put("runId", runId);
            error.put("status", "NOT_FOUND");
            error.put("total", 0);
            error.put("passed", 0);
            error.put("failed", 0);
            error.put("skipped", 0);
            error.put("message", "Execution ID not found");

            return error;
        }

        return snapshot(state);
    }

    // Execution history
    public Collection<Map<String, Object>> getHistory() {

        List<Map<String, Object>> history = new ArrayList<>();

        for (Map<String, Object> state : executions.values()) {
            history.add(snapshot(state));
        }

        return history;
    }

    public Map<String, Object> getSummary() {
        int total = 0;
        int passed = 0;
        int failed = 0;
        int skipped = 0;

        for (Map<String, Object> state : executions.values()) {
            total += getCount(state, "total");
            passed += getCount(state, "passed");
            failed += getCount(state, "failed");
            skipped += getCount(state, "skipped");
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", total);
        summary.put("passed", passed);
        summary.put("failed", failed);
        summary.put("skipped", skipped);
        summary.put("runs", executions.size());
        return summary;
    }

    // Create execution state
    private Map<String, Object> createState(
            String runId,
            int total) {

        Map<String, Object> state = new ConcurrentHashMap<>();

        state.put("runId", runId);
        state.put("status", "QUEUED");
        state.put("total", total);
        state.put("passed", 0);
        state.put("failed", 0);
        state.put("skipped", 0);
        state.put("message", "Waiting for execution");
        state.put("startedAt", System.currentTimeMillis());

        return state;
    }

    // Return safe JSON-compatible snapshot
    private Map<String, Object> snapshot(
            Map<String, Object> state) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("runId", state.get("runId"));
        response.put("status", state.get("status"));
        response.put("total", state.getOrDefault("total", 0));
        response.put("passed", state.getOrDefault("passed", 0));
        response.put("failed", state.getOrDefault("failed", 0));
        response.put("skipped", state.getOrDefault("skipped", 0));
        response.put("message", state.getOrDefault("message", ""));
        response.put("startedAt", state.get("startedAt"));
        response.put("finishedAt", state.get("finishedAt"));

        return response;
    }

    private void updateStatus(
            Map<String, Object> state,
            String status,
            String message) {

        state.put("status", status);
        state.put("message", message);
    }

    private int getCount(
            Map<String, Object> state,
            String key) {

        return ((Number) state.get(key)).intValue();
    }

    // Gracefully shut down background execution threads
    @jakarta.annotation.PreDestroy
    public void shutdown() {
        backgroundExecutor.shutdown();
    }
}
