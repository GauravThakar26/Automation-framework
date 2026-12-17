package pages;

import org.openqa.selenium.*;
import utils.DropdownUtils;
import utils.WaitUtils;
import driver.DriverManager;

public class RequestCreationPage {

	// Locators for the request creation page
	By contractTypeDropdown = By.id("react-select-2-input");
	By TemplateSelection = By.id("react-select-3-input"); // Template selection
	By templateTypeToggle = By.xpath("//label[2]//span[1]"); // non-standard document template type
	By selfPartyDropdown = By.xpath("//*[@id=\"react-select-9-input\"]");
	By otherPartyDropdown = By.xpath("//*[@id='react-select-10-input']");
	By responsibleUserDropdown = By.id("react-select-11-input");
	By groupTypeDropdown = By.id("react-select-12-input");
	By productTypeDropdown = By.id("react-select-13-input");
	By contractTitleInput = By.xpath("//input[@class='mandatory']");
	By contractTagDropdown = By.id("react-select-14-input");
	By documentUploadArea = By.xpath("//label[contains(text(), 'Contract Copy')]/following::input[@type='file'][1]");
	By firstOption = By.xpath("//label/input[@type='radio' and @value='Self Contract']");
	By secondOption = By.xpath("//label/input[@type='radio' and @value='Third Party Upload']");
	By createButton = By.xpath("//input[@value='Create']");
	By clickOk = By.cssSelector("input[value='Ok']");
	By documentUpload = By.xpath("//*[@id=\"root\"]/div/div[2]/div[2]/div[1]/div[3]/input");
	By FileUploadSuccessfullOkBtn = By.xpath("//input[@value='Ok']");
	By requestApprovername = By.cssSelector(
			"body > div:nth-child(2) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > div:nth-child(10) > div:nth-child(1) > div:nth-child(1) > div:nth-child(2) > div:nth-child(3) > div:nth-child(1) > div:nth-child(2)");

	// Helper to get driver from DriverManager
	private WebDriver getDriver() {
		return DriverManager.getDriver();
	}

	public void fillContractRequestForm(String contractType, String templateType, String selfParty, String otherParty,
			String responsibleUser, String groupType, String productType, String contractTag, String requestApprover,
			boolean isNonStandard) {

		String generatedTitle = contractType + " - " + otherParty;

		// Mandatory fields (fail fast if broken) → strict = true
		DropdownUtils.safeSelectDropdown(getDriver(), contractTypeDropdown, contractType, true);

		WebElement titleInput = getDriver().findElement(contractTitleInput);
		titleInput.clear();
		titleInput.sendKeys(generatedTitle);

		if (isNonStandard) {
			nonStandardDocument(); // Upload document and skip template selection
		} else {
			DropdownUtils.safeSelectDropdown(getDriver(), TemplateSelection, templateType, true);
		}

		DropdownUtils.safeSelectDropdown(getDriver(), selfPartyDropdown, selfParty, true);
		WaitUtils.fluentWaitForVisibility(getDriver(), otherPartyDropdown);
		DropdownUtils.safeSelectDropdown(getDriver(), otherPartyDropdown, otherParty, true);
		DropdownUtils.safeSelectDropdown(getDriver(), responsibleUserDropdown, responsibleUser, true);
		// Optional fields (should not break the flow) → strict = false
		DropdownUtils.safeSelectDropdown(getDriver(), requestApprovername, requestApprover, false);
		DropdownUtils.safeSelectDropdown(getDriver(), groupTypeDropdown, groupType, false);
		DropdownUtils.safeSelectDropdown(getDriver(), productTypeDropdown, productType, false);
		DropdownUtils.safeSelectDropdown(getDriver(), contractTagDropdown, contractTag, false);

	}

	public void clickSave() {
		getDriver().findElement(createButton).click();
		WaitUtils.fluentWaitForVisibility(getDriver(), clickOk);
		getDriver().findElement(clickOk).click();
	}

	private void nonStandardDocument() { // select template type Third party and upload document
		WebElement nonStandardToggle = getDriver().findElement(templateTypeToggle);
		nonStandardToggle.click();

		WebElement firstFileInput = getDriver().findElement(documentUpload);
		firstFileInput.sendKeys(
				"D:\\Gaurav_Thakar\\Automation Backup folders\\04-02-2026 backup\\Razorsign\\TestData\\Service Provider Agreement SA.docx");

		WaitUtils.fluentWaitForVisibility(getDriver(), FileUploadSuccessfullOkBtn);
		getDriver().findElement(FileUploadSuccessfullOkBtn).click();
		System.out.println("File uploaded successfully.....");

		try {
			Thread.sleep(3000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

}