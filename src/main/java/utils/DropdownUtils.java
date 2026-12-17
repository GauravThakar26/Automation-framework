package utils;

import org.openqa.selenium.*;
import org.testng.Reporter;

public class DropdownUtils {

    // ... keep your other two methods as-is (selectDropdownOption, selectByTypingAndKeyboard)

    /**
     * Fast + safe dropdown selection:
     * - Tries immediate interaction (no waits) if element is already interactable (fast path).
     * - Falls back to WaitUtils only if needed (slow path).
     * - Uses shorter waits automatically for optional fields (strict=false).
     */
    public static void safeSelectDropdown(WebDriver driver, By dropdownLocator, String value, boolean strict) {
        if (value == null || value.trim().isEmpty()) {
            Reporter.log("Dropdown value not provided. Skipping step.", true);
            return;
        }

        // 1) FAST PATH — no explicit wait if already interactable
        try {
            WebElement fast = tryGetInteractable(driver, dropdownLocator);
            if (fast != null) {
                interact(driver, fast, value);
                System.out.println("✅ Dropdown selected: " + value);
                return;
            }
        } catch (Exception ignored) {
            // fall back to slow path
        }

        // 2) SLOW PATH — use WaitUtils with tuned timeout
        // Use shorter timeout for optional fields to avoid wasting time
        final int timeout = strict ? Constants.EXPLICIT_WAIT : Math.max(1, Math.min(Constants.EXPLICIT_WAIT, 2));

        try {
            // If not present at all, skip quickly for optional; fail for mandatory
            if (driver.findElements(dropdownLocator).isEmpty()) {
                handle("Dropdown not present. Skipping step.", null, strict);
                return;
            }

            // Single consolidated wait (visibility + clickable + overlay)
            WaitUtils.waitForVisibilityAndClickable(driver, dropdownLocator, timeout);

            // Fetch AFTER wait to avoid staleness
            WebElement dropdown = driver.findElement(dropdownLocator);

            if (!isEnabledConsideringAttributes(dropdown)) {
                handle("Dropdown not enabled. Skipping step.", null, strict);
                return;
            }

            interact(driver, dropdown, value);
            System.out.println("✅ Dropdown selected: " + value + " (slow-path)");

        } catch (TimeoutException e) {
            handle("Dropdown did not become visible/clickable in time. Skipping step.", e, strict);
        } catch (StaleElementReferenceException e) {
            handle("Dropdown turned stale during interaction. Skipping step.", e, strict);
        } catch (ElementNotInteractableException e) {
            handle("Dropdown not interactable. Skipping step.", e, strict);
        } catch (NoSuchElementException e) {
            handle("Dropdown/option not found. Skipping step.", e, strict);
        } catch (Exception e) {
            handle("Unexpected error while selecting dropdown. Skipping step.", e, strict);
        }
    }

    // ---------- internal helpers (fast & lean) ----------

    private static WebElement tryGetInteractable(WebDriver driver, By locator) {
        // quick presence without blocking
        java.util.List<WebElement> els = driver.findElements(locator);
        if (els.isEmpty()) return null;

        WebElement el = els.get(0);
        if (!el.isDisplayed()) return null;

        // enabled + aria/disabled check
        return isEnabledConsideringAttributes(el) ? el : null;
    }

    private static boolean isEnabledConsideringAttributes(WebElement el) {
        String ariaDisabled = el.getDomAttribute("aria-disabled");
        String disabledAttr = el.getDomAttribute("disabled");
        return el.isEnabled()
                && !"true".equalsIgnoreCase(ariaDisabled)
                && disabledAttr == null;
    }

    private static void interact(WebDriver driver, WebElement dropdown, String value) {
        scrollIntoView(driver, dropdown);

        dropdown.click();

        // Robust clear + type (React-friendly)
        try { dropdown.clear(); } catch (Exception ignored) {}
        dropdown.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        dropdown.sendKeys(value);

        // Try confirming selection
        dropdown.sendKeys(Keys.ENTER);

        // Quick verification & minimal fallback (no long sleeps)
        String v = null;
        try { v = dropdown.getDomAttribute("value"); } catch (Exception ignored) {}
        if (v == null || (!v.equals(value) && !v.contains(value))) {
            // one small retry without blocking the whole test
            try { Thread.sleep(120); } catch (InterruptedException ignored) {}
            dropdown.sendKeys(Keys.ENTER);
        }
    }

    private static void scrollIntoView(WebDriver driver, WebElement el) {
        try {
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", el);
        } catch (Exception ignored) {}
    }

    private static void handle(String msg, Exception e, boolean strict) {
        if (strict) {
            if (e != null) throw new RuntimeException(msg, e);
            throw new RuntimeException(msg);
        } else {
            Reporter.log(msg + (e != null ? " (" + e.getClass().getSimpleName() + ")" : ""), true);
        }
    }
}