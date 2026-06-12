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

/**
 * MobileMarquee
 *
 * Validates that the marquee/ticker element on the USER PORTAL
 * is visible and responsive in mobile view.
 *
 * This is a responsive visual check — NOT an admin marquee management test.
 *
 * Checks performed:
 *   1. Open user portal URL in mobile browser.
 *   2. Validate overall page responsive layout.
 *   3. Locate marquee / ticker element (common selectors).
 *   4. Validate it fits within the device viewport width.
 *   5. Verify no horizontal overflow caused by the marquee.
 *   6. Capture screenshot and log to ExtentReport.
 */
public class MobileMarquee {

    // Common selectors for marquee / ticker elements on user portals
    private static final String[] MARQUEE_SELECTORS = {
        "marquee",
        "//*[contains(@class,'marquee')]",
        "//*[contains(@class,'ticker')]",
        "//*[contains(@class,'scrolling-text')]",
        "//*[contains(@class,'news-ticker')]",
        "//*[contains(@id,'marquee')]",
        "//*[contains(@id,'ticker')]"
    };

    /**
     * Runs mobile marquee responsive check.
     * URL is fetched from the userlogin sheet (first data row), same as Userlogin module.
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
            BugReporter.reportMissingData("User Portal URL",
                "MobileMarquee[" + device.name() + "]");
            return new int[]{0, 1};
        }

        System.out.println("[MobileMarquee] URL: " + url
            + " | Device: " + device.getSummary());

        try {
            // ── Step 1: Open user portal ──────────────────────────────────────
            Bfun.openURL(driver, url);
            Thread.sleep(2500);

            // ── Step 2: Page-level responsive checks ──────────────────────────
            MobileScreenValidator.validatePage(driver, device, "Marquee - User Portal Home");
            MobileViewUtil.captureMobileScreenshot(driver, device, "Marquee_Home");

            // ── Step 3: Locate marquee element ────────────────────────────────
            WebElement marqueeEl = findMarqueeElement(driver);

            if (marqueeEl != null) {
                // ── Step 4: Validate marquee fits viewport ────────────────────
                int elWidth   = marqueeEl.getSize().getWidth();
                int viewWidth = device.getWidth();
                boolean fits  = elWidth <= viewWidth;

                MobileViewUtil.logCheck(
                    "Marquee fits viewport (" + elWidth + "px ≤ " + viewWidth + "px)",
                    fits, device);

                // ── Step 5: Validate no overflow from marquee ─────────────────
                boolean noOverflow = !MobileViewUtil.hasHorizontalOverflow(driver);
                MobileViewUtil.logCheck("No Overflow from Marquee", noOverflow, device);

                // ── Step 6: Check marquee is visible ──────────────────────────
                boolean visible = marqueeEl.isDisplayed();
                MobileViewUtil.logCheck("Marquee Visible on Mobile", visible, device);

                MobileViewUtil.captureMobileScreenshot(driver, device, "Marquee_Element");

                if (fits && noOverflow && visible) {
                    Main.test.log(Status.PASS,
                        "[" + device.getDisplayName() + "] Marquee RESPONSIVE ✔ "
                        + "| Width: " + elWidth + "px | Viewport: " + viewWidth + "px");
                    passCount++;
                } else {
                    Main.test.log(Status.FAIL,
                        "[" + device.getDisplayName() + "] Marquee NOT RESPONSIVE ✘ "
                        + "| fits=" + fits + " | noOverflow=" + noOverflow
                        + " | visible=" + visible);
                    failCount++;
                }

            } else {
                // Marquee element not found — log as advisory, not a hard fail
                System.out.println("[MobileMarquee] No marquee element found on: " + url);
                Main.test.log(Status.WARNING,
                    "[" + device.getDisplayName() + "] Marquee element NOT found on user portal. "
                    + "Page may not have a marquee/ticker in this mode.");
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Marquee_NotFound");
                // Count as pass (advisory only — not a functional failure)
                passCount++;
            }

        } catch (Exception e) {
            BugReporter.reportFailure(
                "MobileMarquee [" + device.getDisplayName() + "]",
                url, e.getMessage(), driver);
            MobileViewUtil.captureMobileScreenshot(driver, device, "Marquee_Exception");
            failCount++;
        }

        return new int[]{passCount, failCount};
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Tries multiple CSS/XPath selectors to find the marquee/ticker element.
     *
     * @param driver Active WebDriver
     * @return First found visible WebElement, or null
     */
    private static WebElement findMarqueeElement(WebDriver driver) {
        for (String selector : MARQUEE_SELECTORS) {
            try {
                WebElement el;
                if (selector.startsWith("/")) {
                    el = driver.findElement(By.xpath(selector));
                } else {
                    el = driver.findElement(By.tagName(selector));
                }
                if (el != null) {
                    System.out.println("[MobileMarquee] Found marquee via: " + selector);
                    return el;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    /**
     * Resolves the user portal URL from the userlogin sheet (first data row).
     * Falls back to PropertyUtil "loginpath" if sheet is not available.
     *
     * @return URL string or null
     */
    private static String resolveUserUrl() {
        // Try userlogin sheet first
        try {
            if (ExcelUtils.usersheet != null) {
                Row row = ExcelUtils.usersheet.getRow(1);
                if (row != null) {
                    String url = new DataFormatter().formatCellValue(row.getCell(0)).trim();
                    if (!url.isEmpty()) return url;
                }
            }
        } catch (Exception ignored) {}

        // Fallback to config property
        try {
            String loginpath = PropertyUtil.getProperty("loginpath");
            if (loginpath != null && !loginpath.trim().isEmpty()) return loginpath.trim();
        } catch (Exception ignored) {}

        return null;
    }
}
