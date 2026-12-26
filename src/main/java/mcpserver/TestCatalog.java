
package mcpserver;

import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class TestCatalog {

    private final Map<String, List<String>> tests =
            new LinkedHashMap<>();

    public TestCatalog() {

        putTests("tests.LoginTestDemo",
                "testValidLoginLogout",
                "testBlankUsername",
                "testBlankPassword",
                "testInvalidUsername",
                "testInvalidPassword");

        putTests("tests.DashboardTest",
                "testCreateRequestNavigationFromDashboard",
                "testforFailedTestcase",
                "testDashboardCount");

        putTests("tests.RequestCreationPageTest",
                "testforrequestCreationwithTemplate",
                "testforrequestCreationwithThirdParty");

        putTests("tests.ListPageTest",
                "testDescendingOrderOnListPage");

        putTests("tests.RequestDetailsTest",
                "testSaveQuestionnaire",
                "testrequestDetailsSummary",
                "deleteVersion",
                "testLockUnlockVersion",
                "testcloseRequest",
                "testreopenRequest",
                "testapproveRequest",
                "testsignRecallTest",
                "testconditionalApproval",
                "teststageAdd",
                "teststageUpdate",
                "teststageDelete",
                "testgeneralDocument",
                "testAddSupportingDocument",
                "testViewSupportingDocument",
                "testDeleteSupportingDocument");

        putTests("tests.ContractCreationTest",
                "testcreateContract");
    }

    private void putTests(String className, String... methodNames) {
        tests.put(className, Arrays.asList(methodNames));
    }

    public Map<String, List<String>> getAllTests() {
        return Collections.unmodifiableMap(tests);
    }

    public boolean isValid(String className, String methodName) {
        return tests.containsKey(className)
                && tests.get(className).contains(methodName);
    }
}
