package Mobile;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;
import com.aventstack.extentreports.Status;
import Winbull.trade.Main;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MobileViewUtil - Core utility for mobile responsive automation.
 *
 * Responsibilities:
 *  1. Create Chrome WebDriver with CDP mobile emulation (accurate viewport + UA).
 *  2. Capture device-tagged screenshots into Screenshot/Mobile/<DEVICE>/.
 *  3. Provide shared responsive UI validation helpers (hamburger, overflow, viewport meta).
 */
public class MobileViewUtil {

    // ── Driver Creation ──────────────────────────────────────────────────────

    /**
     * Creates a ChromeDriver with full mobile emulation via Chrome DevTools Protocol.
     *
     * @param device DeviceProfile to emulate
     * @return Configured ChromeDriver ready for mobile tests
     */
    public static WebDriver createMobileDriver(DeviceProfile device) {
        Map<String, Object> deviceMetrics = new HashMap<>();
        deviceMetrics.put("width",       device.getWidth());
        deviceMetrics.put("height",      device.getHeight());
        deviceMetrics.put("pixelRatio",  device.getPixelRatio());
        deviceMetrics.put("touch",       true);

        Map<String, Object> mobileEmulation = new HashMap<>();
        mobileEmulation.put("deviceMetrics", deviceMetrics);
        mobileEmulation.put("userAgent",     device.getUserAgent());

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("mobileEmulation", mobileEmulation);
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver(options);
        // Instead of maximizing and leaving huge white space, resize the physical OS window to match the device
        driver.manage().window().setSize(new org.openqa.selenium.Dimension(device.getWidth() + 20, device.getHeight() + 135));
        System.out.println("[MobileViewUtil] Driver created & resized to " + device.getWidth() + "x" + device.getHeight() + " -> " + device.getSummary());
        return driver;
    }

    // ── Screenshot ───────────────────────────────────────────────────────────

    /**
     * Captures a screenshot tagged with device name, test name, and timestamp.
     * Saved to: Screenshot/Mobile/<DEVICE_ENUM_NAME>/<testName>_<timestamp>.png
     * Also attaches the image path to the active ExtentReport test node.
     *
     * @param driver   Active WebDriver (mobile emulated)
     * @param device   Current DeviceProfile
     * @param testName Descriptive step / test name
     */
    public static void captureMobileScreenshot(WebDriver driver, DeviceProfile device, String testName) {
        try {
            String safeTest = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            String time     = LocalDateTime.now().toString().replace(":", "-").replace(".", "-");
            String dir      = "Screenshot/Mobile/" + device.name();

            new File(dir).mkdirs();

            TakesScreenshot ts   = (TakesScreenshot) driver;
            File source          = ts.getScreenshotAs(OutputType.FILE);
            File dest            = new File(dir + "/" + safeTest + "_" + time + ".png");
            FileUtils.copyFile(source, dest);

            System.out.println("[MobileViewUtil] Screenshot saved -> " + dest.getPath());

            if (Main.test != null) {
                Main.test.addScreenCaptureFromPath(dest.getPath(),
                    device.getDisplayName() + " | " + testName);
            }
        } catch (IOException e) {
            System.out.println("[MobileViewUtil] Screenshot FAILED: " + e.getMessage());
        }
    }

    // ── Responsive UI Validators ─────────────────────────────────────────────

    /**
     * Checks whether a hamburger / navbar-toggler button is visible.
     * Indicates the navbar has correctly collapsed for mobile viewports.
     *
     * @param driver Active WebDriver
     * @return true if any hamburger selector is found and displayed
     */
    public static boolean isHamburgerMenuVisible(WebDriver driver) {
        String[] xpaths = {
            "//*[contains(@class,'navbar-toggle')]",
            "//*[contains(@class,'navbar-toggler')]",
            "//*[contains(@class,'hamburger')]",
            "//button[contains(@class,'toggle')]",
            "//button[@data-toggle='collapse']",
            "//button[@data-bs-toggle='collapse']"
        };
        for (String xpath : xpaths) {
            try {
                WebElement el = driver.findElement(By.xpath(xpath));
                if (el.isDisplayed()) {
                    System.out.println("[MobileViewUtil] Hamburger found at: " + xpath);
                    return true;
                }
            } catch (Exception ignored) {}
        }
        return false;
    }

    /**
     * Verifies the page has a responsive viewport meta tag
     * (content must include "width=device-width").
     *
     * @param driver Active WebDriver
     * @return true if viewport meta tag is present and valid
     */
    public static boolean hasViewportMetaTag(WebDriver driver) {
        try {
            WebElement meta    = driver.findElement(By.xpath("//meta[@name='viewport']"));
            String     content = meta.getAttribute("content");
            boolean    valid   = content != null && content.contains("width=device-width");
            System.out.println("[MobileViewUtil] Viewport meta -> " + content + " | Valid: " + valid);
            return valid;
        } catch (Exception e) {
            System.out.println("[MobileViewUtil] No viewport meta tag found.");
            return false;
        }
    }

    /**
     * Detects horizontal overflow (broken responsive layout).
     * A well-designed responsive page must NOT scroll horizontally.
     *
     * @param driver Active WebDriver
     * @return true if horizontal overflow is detected (FAIL condition)
     */
    public static boolean hasHorizontalOverflow(WebDriver driver) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            long scrollWidth = (Long) js.executeScript("return document.body.scrollWidth;");
            long clientWidth = (Long) js.executeScript("return document.documentElement.clientWidth;");
            boolean overflow = scrollWidth > clientWidth;
            System.out.println("[MobileViewUtil] scrollWidth=" + scrollWidth
                + " clientWidth=" + clientWidth + " | Overflow: " + overflow);
            return overflow;
        } catch (Exception e) {
            System.out.println("[MobileViewUtil] Overflow check error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Logs a named responsive check to ExtentReport and console.
     *
     * @param checkName Label for the check
     * @param passed    true = PASS, false = WARNING
     * @param device    Current DeviceProfile
     */
    // ANSI color codes
    private static final String ANSI_RESET  = "\u001B[0m";
    private static final String ANSI_GREEN  = "\u001B[32m";
    private static final String ANSI_RED    = "\u001B[31m";
    private static final String ANSI_ORANGE = "\u001B[38;5;208m";

    public static void logCheck(String checkName, boolean passed, DeviceProfile device) {
        String prefix = "[" + device.getDisplayName() + "] " + checkName;
        if (passed) {
            System.out.println(ANSI_GREEN + "[PASS] " + ANSI_RESET + prefix);
            if (Main.test != null) Main.test.log(Status.PASS, prefix + " -> PASS");
        } else {
            System.out.println(ANSI_ORANGE + "[WARN] " + ANSI_RESET + prefix + " -> NOT RESPONSIVE");
            if (Main.test != null) Main.test.log(Status.WARNING, prefix + " -> NOT RESPONSIVE");
        }
    }

    /**
     * Attempts to find and close any common auto-popups or overlays.
     * Waits to confirm the popup is actually gone before returning.
     */
    public static void handleCommonPopups(WebDriver driver) {
        String[] closeSelectors = {
            "/html/body/div[2]/div/div[1]/div/button",
            "//*[@id='common_popup_modal']//button[@class='close']",
            "//button[@class='close' and @data-dismiss='modal']",
            "//div[contains(@class,'mfp-close')]",
            "//button[@data-dismiss='modal']",
            "//button[contains(@class,'close')]",
            "//*[contains(@class,'modal')]//button[@class='close']",
            "//button[normalize-space()='×']",
            "//*[contains(@class,'popup')]//button"
        };

        boolean clicked = false;
        for (String selector : closeSelectors) {
            try {
                List<WebElement> buttons = driver.findElements(By.xpath(selector));
                for (WebElement btn : buttons) {
                    if (btn.isDisplayed()) {
                        System.out.println("[MobileViewUtil] Force-closing popup via: " + selector);
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        Thread.sleep(800);
                        clicked = true;
                        break;
                    }
                }
                if (clicked) break;
            } catch (Exception ignored) {}
        }

        // Wait up to 3s for popup/backdrop to disappear from DOM
        if (clicked) {
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                    List<WebElement> modals = d.findElements(
                        By.xpath("//*[contains(@class,'modal') and contains(@style,'display: block')] | " +
                                 "//*[contains(@class,'mfp-wrap')] | " +
                                 "//div[@id='common_popup_modal' and not(contains(@style,'none'))]"));
                    return modals.stream().noneMatch(WebElement::isDisplayed);
                });
            } catch (Exception ignored) {}
        }

        // Hard JS fallback — force-hide any remaining overlays/backdrops
        try {
            ((JavascriptExecutor) driver).executeScript(
                "var modals = document.querySelectorAll(" +
                "  '.modal.show, .modal.in, #common_popup_modal, .mfp-wrap, .mfp-overlay');" +
                "for(var i=0;i<modals.length;i++){" +
                "  modals[i].style.display='none';" +
                "  modals[i].classList.remove('show','in');" +
                "}" +
                "var bds = document.querySelectorAll('.modal-backdrop,.mfp-bg');" +
                "for(var j=0;j<bds.length;j++) bds[j].remove();" +
                "document.body.classList.remove('modal-open');" +
                "document.body.style.overflow='auto';"
            );
            Thread.sleep(400);
        } catch (Exception ignored) {}
    }


    /**
     * Waits up to {@code seconds} for an element to be visible.
     *
     * @param driver  Active WebDriver
     * @param locator Target locator
     * @param seconds Timeout
     * @return WebElement or null if timeout
     */
    public static WebElement waitForElement(WebDriver driver, By locator, int seconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            return null;
        }
    }
}
