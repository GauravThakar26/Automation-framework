
const API = "/mcp";

let testCatalog = {};
let currentRunId = null;
let pollTimer = null;
let isRunning = false;

const $ = id => document.getElementById(id);

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

// API HELPER
async function api(url, options = {}) {

    const response = await fetch(API + url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        }
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(
            data.message || data.error ||
            "HTTP Error: " + response.status
        );
    }

    return data;
}

// SERVER HEALTH
async function checkServer() {

    try {
        const result = await api("/hello");

        $("serverStatus").textContent =
            result.status === "UP"
                ? "Server Online"
                : "Server Issue";

    } catch (error) {

        $("serverStatus").textContent = "Server Offline";
        console.error(error);
    }
}

// LOAD TEST CASES
async function loadTests() {

    try {

        testCatalog = await api("/get-test-cases");

        renderTests();

    } catch (error) {

        $("testList").textContent =
            "Unable to load test cases: " + error.message;
    }
}

// RENDER TEST CASES
function renderTests() {

    const container = $("testList");

    container.innerHTML = "";

    Object.entries(testCatalog).forEach(
        ([className, methods]) => {

        const classBox = document.createElement("div");
        classBox.className = "test-class";

        const title = document.createElement("div");
        title.className = "test-class-title";
        title.textContent = className;

        classBox.appendChild(title);

        methods.forEach(method => {

            const label = document.createElement("label");
            label.className = "test-item";

            const checkbox = document.createElement("input");

            checkbox.type = "checkbox";
            checkbox.className = "test-checkbox";
            checkbox.dataset.className = className;
            checkbox.dataset.methodName = method;

            const text = document.createElement("span");
            text.textContent = method;

            label.appendChild(checkbox);
            label.appendChild(text);

            classBox.appendChild(label);
        });

        container.appendChild(classBox);
    });
}

// SEARCH
function filterTests() {

    const query = $("searchTest").value.toLowerCase();

    document.querySelectorAll(".test-class").forEach(box => {

        box.style.display =
            box.textContent.toLowerCase().includes(query)
                ? ""
                : "none";
    });
}

// SELECT ALL
function selectAllTests() {

    document.querySelectorAll(".test-checkbox").forEach(box => {

        if (box.closest(".test-class").style.display !== "none") {
            box.checked = true;
        }
    });
}

// EXECUTION TYPE
function toggleExecutionType() {

    const suiteMode = $("executionType").value === "suite";

    $("suiteSection").classList.toggle("hidden", !suiteMode);
    $("testSection").classList.toggle("hidden", suiteMode);
}

// START EXECUTION
async function startExecution() {

    if (isRunning) {
        alert("An execution is already in progress.");
        return;
    }

    const suiteMode = $("executionType").value === "suite";

    try {

        let result;
        let selected = [];

        if (suiteMode) {

            const suiteName = $("suiteName").value;

            result = await api(
                "/run-suite?suiteName=" +
                encodeURIComponent(suiteName),
                { method: "POST" }
            );

        } else {

            selected = Array.from(
                document.querySelectorAll(".test-checkbox:checked")
            ).map(box => ({
                className: box.dataset.className,
                methodName: box.dataset.methodName
            }));

            if (selected.length === 0) {
                alert("Please select at least one test case.");
                return;
            }

            result = await api("/run-selected", {
                method: "POST",
                body: JSON.stringify({
                    tests: selected,
                    threadCount: Number($("threadCount").value)
                })
            });
        }

        if (result.status === "ERROR") {
            throw new Error(result.message);
        }

        currentRunId = result.runId;

        if (!currentRunId) {
            throw new Error("Backend did not return an execution ID.");
        }

        isRunning = true;

        $("runButton").disabled = true;
        $("runButton").textContent = "EXECUTION STARTED...";

        $("runId").textContent = currentRunId;
        $("startedAt").textContent = new Date().toLocaleTimeString();

        updateDashboard(result);

        $("executionMessage").textContent =
            "Execution submitted successfully.";

        startPolling();

    } catch (error) {

        console.error("Execution submission failed:", error);

        $("executionMessage").textContent = error.message;

        resetButton();
    }
}

// POLLING
function startPolling() {

    clearInterval(pollTimer);

    pollExecution();

    pollTimer = setInterval(pollExecution, 1500);
}

async function pollExecution() {

    if (!currentRunId) return;

    try {

        const data = await api(
            "/execution/" + encodeURIComponent(currentRunId)
        );

        console.log("Execution status:", data);

        updateDashboard(data);

        const terminalStates = [
            "COMPLETED",
            "FAILED",
            "ERROR",
            "CANCELLED",
            "NOT_FOUND"
        ];

        if (terminalStates.includes(data.status)) {

            clearInterval(pollTimer);
            pollTimer = null;

            isRunning = false;

            resetButton();

            loadHistory();
        }

    } catch (error) {

        console.error("Status polling failed:", error);

        $("executionMessage").textContent =
            "Status retrieval error: " + error.message;

        clearInterval(pollTimer);
        pollTimer = null;

        isRunning = false;

        resetButton();
    }
}

// UPDATE DASHBOARD
function updateDashboard(data) {

    $("runId").textContent = data.runId || currentRunId || "-";

    $("executionStatus").textContent =
        data.status || "UNKNOWN";

    $("total").textContent = data.total ?? 0;
    $("passed").textContent = data.passed ?? 0;
    $("failed").textContent = data.failed ?? 0;
    $("skipped").textContent = data.skipped ?? 0;

    $("executionMessage").textContent =
        data.message || "Execution in progress.";

    const total = Number(data.total || 0);

    const completed =
        Number(data.passed || 0) +
        Number(data.failed || 0) +
        Number(data.skipped || 0);

    const percent = total > 0
        ? Math.min(100, Math.round(completed / total * 100))
        : 0;

    $("progressBar").style.width = percent + "%";
    $("progressPercent").textContent = percent + "%";

    renderActivity(data);
}

// EXECUTION ACTIVITY
function renderActivity(data) {

    const container = $("activityList");

    if (!container) return;

    container.innerHTML = `
        <div class="activity-row">
            <span>Execution ID</span>
            <strong>${escapeHTML(data.runId || currentRunId)}</strong>
        </div>

        <div class="activity-row">
            <span>Status</span>
            <strong>${escapeHTML(data.status || "UNKNOWN")}</strong>
        </div>

        <div class="activity-row">
            <span>Total Tests</span>
            <strong>${Number(data.total || 0)}</strong>
        </div>

        <div class="activity-row">
            <span>Passed</span>
            <strong>${Number(data.passed || 0)}</strong>
        </div>

        <div class="activity-row">
            <span>Failed</span>
            <strong>${Number(data.failed || 0)}</strong>
        </div>

        <div class="activity-row">
            <span>Skipped</span>
            <strong>${Number(data.skipped || 0)}</strong>
        </div>

        <div class="activity-row">
            <span>Message</span>
            <strong>${escapeHTML(data.message || "-")}</strong>
        </div>
    `;
}

// RESET BUTTON
function resetButton() {

    $("runButton").disabled = false;
    $("runButton").textContent = "▶ RUN SELECTED TESTS";
}

// HISTORY
async function loadHistory() {

    try {

        const history = await api("/history");

        const container = $("historyList");

        if (!history.length) {
            container.textContent = "No previous executions.";
            return;
        }

        container.innerHTML = history.map(item => `
            <div class="history-row">
                <span>${escapeHTML(item.runId)}</span>
                <strong>${escapeHTML(item.status)}</strong>
            </div>
        `).join("");

    } catch (error) {

        console.error("History error:", error);
        $("historyList").textContent = error.message;
    }
}

// REPORT

async function openReport() {

    try {

        const result = await api("/get-report");

        if (!result.report) {
            alert("No report generated yet.");
            return;
        }

        const reportUrl = result.report.startsWith("http")
            ? result.report
            : window.location.origin + result.report;

        // Open report in a new browser tab
        window.open(
            reportUrl,
            "_blank",
            "noopener"
        );

    } catch (error) {

        alert("Unable to open report: " + error.message);
    }
}


// INITIALIZE
document.addEventListener("DOMContentLoaded", () => {

    checkServer();
    loadTests();
    loadHistory();

    setInterval(checkServer, 15000);
});
