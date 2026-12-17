package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import base.BaseTest;
import pages.DashboardPage;
import pages.LoginPageDemo;
import pages.RequestCreationPage;
import pages.RequestDetailsPage;
import utils.ExcelDataProvider;

public class DashboardTest extends BaseTest {

	@Test(description = "Verify that clicking the 'Create → Request' option on the dashboard navigates the user to the request creation form.", groups = "smoke", dataProvider = "loginData", dataProviderClass = ExcelDataProvider.class)
	public void testCreateRequestNavigationFromDashboard(String username, String password) {

		LoginPageDemo loginPage = new LoginPageDemo();
		loginPage.login(username, password);
		loginPage.FeedbackClose();

		DashboardPage dashboardPage = new DashboardPage();
		dashboardPage.clickCreateRequest();

		Assert.assertTrue(getDriver().getPageSource().contains("Create Request"),
				"Request creation page was not displayed after clicking 'Create → Request'");
	}

	@Test(description = "Failed test case for testing", groups = "smoke", dataProvider = "loginData", dataProviderClass = ExcelDataProvider.class)
	public void testforFailedTestcase(String username, String password) {

		LoginPageDemo loginPage = new LoginPageDemo();
		loginPage.login(username, password);
		loginPage.FeedbackClose();

		DashboardPage dashboardPage = new DashboardPage();
		dashboardPage.clickCreateRequest();

		Assert.assertTrue(getDriver().getPageSource().contains("Create Request1"),
				"Request creation page was not displayed after clicking 'Create → Request'");
	}

	@Test(dataProvider = "thirdPartyData", dataProviderClass = ExcelDataProvider.class, description = "Verify that Dashboard count is increased or not after create request", groups = "smoke")
	public void testDashboardCount(String username, String password, String contractType, String templateType,
			String selfParty, String otherParty, String responsibleUser, String groupType, String productType,
			String contractTag, String requestApprover, Boolean isNonStandard) throws InterruptedException {

		// Login
		LoginPageDemo loginPage = new LoginPageDemo();
		loginPage.login(username, password);
		loginPage.FeedbackClose();

		DashboardPage dashboardPage = new DashboardPage();
		dashboardPage.clickCreateRequest();

		RequestCreationPage form = new RequestCreationPage();
		form.fillContractRequestForm(contractType, templateType, selfParty, otherParty, responsibleUser, groupType,
				productType, contractTag, requestApprover, false);
		form.clickSave();
	
		RequestDetailsPage navigate = new RequestDetailsPage();
		navigate.gotoHomePage();
		System.out.println("Navigate to Dashbaord page");
		Thread.sleep(30);
		boolean increased = dashboardPage.verifyBoxCountIncreasedByOneAfterRefresh(10);
		Assert.assertTrue(increased, "Expected <p class='boxCount'> to increase by +1 after refresh.");
	}

}
