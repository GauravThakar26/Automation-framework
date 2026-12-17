
package mcpserver;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class TestCatalog {

    private final Map<String, List<String>> tests =
            new LinkedHashMap<>();

    public TestCatalog() {

        // LOGIN TEST CASES
        tests.put(
            "tests.LoginTestDemo",
            Arrays.asList(
                "testValidLoginLogout",
                "testBlankUsername",
                "testBlankPassword",
                "testInvalidUsername",
                "testInvalidPassword"
            )
        );

        // REQUEST CREATION TEST CASES
        tests.put(
            "tests.RequestCreationPageTest",
            Arrays.asList(
                "testforrequestCreationwithTemplate",
                "testforrequestCreationwithThirdParty"
            )
        );
        
        tests.put(
                "tests.ListPageTest",
                Arrays.asList(
                    "testDescendingOrderOnListPage",
                    "testDescendingOrderOnListPage"
                )
            );
        tests.put(
                "tests.RequestDetailsTest",
                Arrays.asList(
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
                    "testDeleteSupportingDocument"

                )
            );
        
        
        
    }

    public Map<String, List<String>> getAllTests() {
        return Collections.unmodifiableMap(tests);
    }

    public boolean isValid(String className, String methodName) {
        return tests.containsKey(className)
                && tests.get(className).contains(methodName);
    }
}
