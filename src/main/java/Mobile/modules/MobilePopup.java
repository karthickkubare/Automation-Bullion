package Mobile.modules;

import Mobile.DeviceProfile;
import Mobile.MobileScreenValidator;
import Mobile.MobileViewUtil;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.aventstack.extentreports.Status;

import Utils.BugReporter;
import Utils.PropertyUtil;
import Winbull.trade.Bfun;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;

import java.util.List;

/**
 * MobilePopup
 *
 * Validates that popup / modal elements on the USER PORTAL
 * are visible and responsive in mobile view.
 *
 * This is a responsive visual check — NOT an admin popup management test.
 *
 * Checks performed:
 *   1. Open user portal URL in mobile browser.
 *   2. Validate overall page responsive layout.
 *   3. Detect any auto-opened popup/modal on the home page.
 *   4. Validate popup fits within device viewport (no cropping).
 *   5. Validate popup can be closed (close button visible and clickable).
 *   6. Capture screenshots before and after close.
 *   7. Log results to ExtentReport.
 */
public class MobilePopup {

    // Common selectors for popup / modal elements on user portals
    private static final String[] POPUP_SELECTORS = {
        "//div[contains(@class,'modal') and contains(@class,'show')]",
        "//div[contains(@class,'popup') and not(contains(@style,'display: none'))]",
        "//div[contains(@class,'overlay') and not(contains(@style,'display: none'))]",
        "//div[@id='myModal']",
        "//div[contains(@class,'modal') and contains(@style,'display: block')]",
        "//div[contains(@class,'modal-content') and ancestor::div[not(contains(@style,'display: none'))]]",
        "//div[contains(@class,'lightbox')]",
        "//*[@role='dialog']",
        "//div[@id='popup']",
        "/html/body/div[2]"
    };

    // Common selectors for popup close buttons
    private static final String[] CLOSE_SELECTORS = {
        "/html/body/div[2]/div/div[1]/div/button",
        "//button[contains(@class,'close') or contains(@class,'btn-close')]",
        "//button[@data-dismiss='modal']",
        "//button[@data-bs-dismiss='modal']",
        "//*[contains(@class,'modal')]//span[text()='×' or text()='✕' or text()='X']",
        "//*[contains(@class,'popup')]//button",
        "//*[@aria-label='Close']"
    };

    /**
     * Runs mobile popup responsive check.
     * URL is fetched from the userlogin sheet (first data row).
     *
     * @param driver Active mobile-emulated WebDriver
     * @param device DeviceProfile under test
     * @return int[] {passCount, failCount}
     */
    public static int[] execute(WebDriver driver, DeviceProfile device) {
        int passCount = 0;
        int failCount = 0;

        // ── Resolve user portal URL ───────────────────────────────────────────
        String url = resolveUserUrl();
        if (url == null || url.trim().isEmpty()) {
            BugReporter.reportMissingData("User Portal URL", "MobilePopup[" + device.name() + "]");
            return new int[]{0, 1};
        }

        System.out.println("[MobilePopup] URL: " + url + " | Device: " + device.getSummary());

        try {
            // ── Step 1: Open user portal ──────────────────────────────────────
            Bfun.openURL(driver, url);
            Thread.sleep(3000);

            // ── Step 2: Navigate to Live Rate page via Menu ──────────────────
            System.out.println("[MobilePopup] Navigating to Live Rates page via hamburger menu...");
            MobileScreenValidator.openHamburger(driver);
            Thread.sleep(1000);

            // Click "Live Rate" or "Live Rates"
            String liveRateXpath = "//*[contains(text(),'Live Rate') or contains(text(),'Live Rates')]";
            try {
                WebElement liveRateLink = driver.findElement(By.xpath(liveRateXpath));
                Bfun.click(driver, By.xpath(liveRateXpath));
            } catch (Exception e) {
                System.out.println("[MobilePopup] Falling back to JS click for Live Rate link.");
                WebElement liveRateLink = driver.findElement(By.xpath(liveRateXpath));
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", liveRateLink);
            }

            Thread.sleep(5000); // Wait for Live Rate page and potential popup

            // ── Step 3: Page-level responsive checks ──────────────────────────
            MobileScreenValidator.validatePage(driver, device, "Popup - Live Rate Page");
            MobileViewUtil.captureMobileScreenshot(driver, device, "Popup_LiveRatePage");

            // ── Step 4: Detect popup / modal ──────────────────────────────────
            System.out.println("[MobilePopup] Checking for popup display...");
            WebElement popupEl = findPopupElement(driver);
            String userCloseXpath = "/html/body/div[2]/div/div[1]/div/button";
            boolean closeButtonExists = !driver.findElements(By.xpath(userCloseXpath)).isEmpty();

            if (popupEl != null || closeButtonExists) {
                System.out.println("[MobilePopup] SUCCESS: Popup detected on Live Rate page.");
                if (popupEl == null) {
                    try { popupEl = driver.findElement(By.xpath("/html/body/div[2]")); } catch (Exception ignored) {}
                }

                // ── Step 5: Validate popup fits viewport ──────────────────────
                int elWidth   = popupEl.getSize().getWidth();
                int elHeight  = popupEl.getSize().getHeight();
                int viewWidth = device.getWidth();
                int viewHeight= device.getHeight();

                boolean fitsWidth  = elWidth  <= viewWidth;
                boolean fitsHeight = elHeight <= viewHeight;

                MobileViewUtil.logCheck("Popup fits viewport width (" + elWidth + "px <= " + viewWidth + "px)", fitsWidth, device);
                MobileViewUtil.logCheck("Popup fits viewport height (" + elHeight + "px <= " + viewHeight + "px)", fitsHeight, device);

                // ── Step 6: Check overflow ────────────────────────────────────
                boolean noOverflow = !MobileViewUtil.hasHorizontalOverflow(driver);
                MobileViewUtil.logCheck("No Overflow from Popup", noOverflow, device);

                MobileViewUtil.captureMobileScreenshot(driver, device, "Popup_Open");

                // ── Step 7: Validate close button and close ───────────────────
                boolean closeable = tryClosePopup(driver, device);
                MobileViewUtil.logCheck("Popup Close Button Accessible", closeable, device);
                Thread.sleep(1500);

                Main.test.log(Status.PASS, "[" + device.getDisplayName() + "] Popup DISPLAYED and RESPONSIVE ✔");
                passCount++;

            } else {
                // ── Step 8: FAILURE - Popup not displayed ─────────────────────
                System.out.println("[MobilePopup] FAILURE: No popup found on Live Rate page.");
                Main.test.log(Status.FAIL, "[" + device.getDisplayName() + "] Popup NOT DISPLAYED on Live Rate page ✘");
                MobileViewUtil.captureMobileScreenshot(driver, device, "Popup_NOT_DISPLAYED");
                failCount++;
            }

        } catch (Exception e) {
            BugReporter.reportFailure("MobilePopup [" + device.getDisplayName() + "]", url, e.getMessage(), driver);
            MobileViewUtil.captureMobileScreenshot(driver, device, "Popup_Exception");
            failCount++;
        }

        return new int[]{passCount, failCount};
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Tries multiple XPath selectors to find the popup/modal element.
     *
     * @param driver Active WebDriver
     * @return First found visible WebElement, or null
     */
    private static WebElement findPopupElement(WebDriver driver) {
        for (String selector : POPUP_SELECTORS) {
            try {
                List<WebElement> elements = driver.findElements(By.xpath(selector));
                for (WebElement el : elements) {
                    if (el.isDisplayed()) {
                        System.out.println("[MobilePopup] Found popup via: " + selector);
                        return el;
                    }
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    /**
     * Tries to find and click the popup close button.
     *
     * @param driver Active WebDriver
     * @param device Current DeviceProfile (for logging)
     * @return true if close button was found and clicked, false otherwise
     */
    private static boolean tryClosePopup(WebDriver driver, DeviceProfile device) {
        for (String selector : CLOSE_SELECTORS) {
            try {
                List<WebElement> closeBtns = driver.findElements(By.xpath(selector));
                for (WebElement btn : closeBtns) {
                    if (btn.isDisplayed() && btn.isEnabled()) {
                        btn.click();
                        System.out.println("[MobilePopup] Close button clicked via: " + selector);
                        return true;
                    }
                }
            } catch (Exception ignored) {}
        }
        System.out.println("[MobilePopup] No close button found or clickable.");
        return false;
    }

    /**
     * Resolves user portal URL from userlogin sheet or config property.
     *
     * @return URL string or null
     */
    private static String resolveUserUrl() {
        try {
            if (ExcelUtils.usersheet != null) {
                Row row = ExcelUtils.usersheet.getRow(1);
                if (row != null) {
                    String url = new DataFormatter().formatCellValue(row.getCell(0)).trim();
                    if (!url.isEmpty()) return url;
                }
            }
        } catch (Exception ignored) {}

        try {
            String loginpath = PropertyUtil.getProperty("loginpath");
            if (loginpath != null && !loginpath.trim().isEmpty()) return loginpath.trim();
        } catch (Exception ignored) {}

        return null;
    }
}
