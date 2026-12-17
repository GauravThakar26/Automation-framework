package pages;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.WaitUtils;
import driver.DriverManager;

public class DashboardPage {

	// Locators for dashboard page
	By createButton = By.xpath("//a[contains(text(),'Create')]"); // Create button
	By requestOption = By.xpath("//a[contains(text(),'Request')]"); // create request option from dropdown

	private WebDriver getDriver() {
		return DriverManager.getDriver();
	}

	// Action: Hover over "Create" and click "Request"
	public void clickCreateRequest() {
		Actions actions = new Actions(getDriver());
		WebElement createBtn = getDriver().findElement(createButton);
		actions.moveToElement(createBtn).perform();
		WaitUtils.waitForVisibility(getDriver(), requestOption);
		getDriver().findElement(requestOption).click();
	}

	/*
	 * @param timeoutSeconds Max time to wait after refresh attempts
	 * @return true if the count increases by +1 within the timeout; false otherwise
	 */
	public boolean verifyBoxCountIncreasedByOneAfterRefresh(int timeoutSeconds) {

		By boxCount = By.cssSelector(
				"div[class='mainContainer AfterLoginbody'] div div:nth-child(2) div:nth-child(1) div:nth-child(2) div:nth-child(1) p:nth-child(1)");
		By refreshIcon = By.xpath("//img[@title='Click to refresh']");

		long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;

		WebDriverWait waitShort = new WebDriverWait(getDriver(), Duration.ofSeconds(5));
		WebDriverWait waitInitial = new WebDriverWait(getDriver(), Duration.ofSeconds(Math.min(10, timeoutSeconds)));

		// Ensure count is visible and read BEFORE
		WebElement countEl = waitInitial.until(ExpectedConditions.visibilityOfElementLocated(boxCount));
		String beforeTxt = countEl.getText();

		int before1 = Integer.parseInt(beforeTxt);
		System.out.println("In Progress Dashboard Before refresh count = " + before1);

		Matcher m = Pattern.compile("(\\d+)").matcher(beforeTxt.replace(",", "").trim());
		int before = m.find() ? Integer.parseInt(m.group(1)) : 0;
		int target = before + 1;
		int lastSeen = before;

		// Poll until timeout
		while (System.currentTimeMillis() < deadline) {
			// Try to click refresh (if present/clickable)
			try {
				WebElement refresh = waitShort.until(ExpectedConditions.elementToBeClickable(refreshIcon));
				refresh.click();
			} catch (Exception ignored) {
				// If not clickable right now, we'll just re-check the value.
			}

			// Small settle time (API/DOM update)
			try {
				Thread.sleep(500);
			} catch (InterruptedException ignored) {
			}

			// Re-read value
			try {
				WebElement current = getDriver().findElement(boxCount);
				String txt = current.getText();
				int after = Integer.parseInt(txt);
				System.out.println("In Progress Dashboard after refresh count = " + after);
				Matcher mNow = Pattern.compile("(\\d+)").matcher(txt.replace(",", "").trim());
				int now = mNow.find() ? Integer.parseInt(mNow.group(1)) : lastSeen;
				lastSeen = now;

				if (now == target) {
					return true; // Success: increased by +1
				}
			} catch (NoSuchElementException | StaleElementReferenceException ignored) {
				// If element is temporarily stale after refresh, loop will retry.
			}

			// Backoff before next attempt
			try {
				Thread.sleep(400);
			} catch (InterruptedException ignored) {
			}
		}

		System.out.println(
				"BoxCount did not increase by +1. Before=" + before + ", LastSeen=" + lastSeen + ", Target=" + target);
		return false;
	}
}