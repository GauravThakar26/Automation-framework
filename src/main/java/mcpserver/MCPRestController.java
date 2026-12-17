
package mcpserver;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mcp")
public class MCPRestController {

	private final TestExecutionService executionService;

	// Spring dependency injection
	public MCPRestController(TestExecutionService executionService) {
		this.executionService = executionService;
	}

	// Check server
	@GetMapping("/hello")
	public Map<String, String> hello(@RequestParam(name = "name", defaultValue = "QA") String name) {

		Map<String, String> response = new HashMap<>();
		response.put("status", "UP");
		response.put("message", "MCP Server is running! Hello " + name);

		return response;
	}

	// Load available TestNG test cases
	@GetMapping("/get-test-cases")
	public Map<String, List<String>> getTestCases() {

		return executionService.getTests();
	}

	// Run selected test methods
	@PostMapping("/run-selected")
	public Map<String, Object> runSelected(@RequestBody Map<String, Object> request) {

		try {
			@SuppressWarnings("unchecked")
			List<Map<String, String>> tests = (List<Map<String, String>>) request.get("tests");

			int threadCount = request.get("threadCount") == null ? 3 : ((Number) request.get("threadCount")).intValue();

			return executionService.startSelectedTests(tests, threadCount);

		} catch (Exception e) {
			Map<String, Object> response = new HashMap<>();
			response.put("status", "ERROR");
			response.put("message", e.getMessage());
			return response;
		}
	}

	// Run complete TestNG suite
	@PostMapping("/run-suite")
	public Map<String, Object> runSuite(@RequestParam(name = "suiteName") String suiteName) {

		try {
			return executionService.startSuite(suiteName);

		} catch (Exception e) {
			Map<String, Object> response = new HashMap<>();
			response.put("status", "ERROR");
			response.put("message", e.getMessage());
			return response;
		}
	}

	// Check execution status

	@GetMapping("/execution/{runId}")
	public Map<String, Object> getExecution(
	        @PathVariable("runId") String runId) {

	    return executionService.getExecution(runId);
	}

	// Execution history
	@GetMapping("/history")
	public List<Map<String, Object>> getHistory() {

		return List.copyOf(executionService.getHistory());
	}

	// Get ExtentReport path
	@GetMapping("/get-report")
	public Map<String, String> getReport() {

	    Map<String, String> response = new HashMap<>();

	    response.put(
	        "report",
	        "/reports/latest"
	    );

	    return response;
	}
	// Test summary
	@GetMapping("/get-summary")
	public Map<String, Object> getSummary() {

		Map<String, Object> summary = new HashMap<>();

		summary.put("total", 12);
		summary.put("passed", 10);
		summary.put("failed", 2);
		summary.put("skipped", 0);

		return summary;
	}
}
