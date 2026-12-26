package utils;

import org.testng.annotations.DataProvider;

public class ExcelDataProvider {
	private static final String USERNAME_ENV = "RAZORSIGN_USERNAME";
	private static final String PASSWORD_ENV = "RAZORSIGN_PASSWORD";

	// For most tests - reads from Sheet1

	@DataProvider(name = "dp")
	public static Object[][] getData() {
		return ExcelUtil.readDefaultSheet();
	}

	// For login tests only - reads from LoginData sheet
	@DataProvider(name = "loginData")
	public static Object[][] getLoginData1() {
		Object[][] data = withCredentials(
				ExcelUtil.readExcelData("src/test/resources/TestData1.xls", "login"));
		System.out.println("🧪 DataProvider: Number of rows from Excel = " + data.length);
		return data;
	}

	@DataProvider(name = "templateData") // for template based request creation
	public static Object[][] getTemplateData() {
		return withCredentials(
				ExcelUtil.readExcelData("src/test/resources/TestData5.xls", "templateData"));
	}

	@DataProvider(name = "thirdPartyData") // for third party based request creation
	public static Object[][] getThirdPartyData() {
		return withCredentials(
				ExcelUtil.readExcelData("src/test/resources/TestData5.xls", "thirdPartyData"));
	}

	@DataProvider(name = "autoapprovedContract") // for request creation without approval
	public static Object[][] getautoApprovedTemplateData() {
		return withCredentials(
				ExcelUtil.readExcelData("src/test/resources/TestData5.xls", "approverName"));
	}
	@DataProvider(name = "conditionalApproval") // for request creation without approval
	public static Object[][] getConditionalApprovalData() {
		return withCredentials(
				ExcelUtil.readExcelData("src/test/resources/TestData5.xls", "multilevelApproval"));
	}

	private static Object[][] withCredentials(Object[][] data) {
		String username = requiredEnvironmentVariable(USERNAME_ENV);
		String password = requiredEnvironmentVariable(PASSWORD_ENV);

		for (Object[] row : data) {
			if (row.length < 2) {
				throw new IllegalStateException(
						"Test data rows must contain username and password columns.");
			}
			row[0] = username;
			row[1] = password;
		}

		return data;
	}

	private static String requiredEnvironmentVariable(String name) {
		String value = System.getenv(name);
		if (value == null || value.isBlank()) {
			throw new IllegalStateException(
					"Missing required environment variable: " + name);
		}
		return value;
	}
}
