package Mobile;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.aventstack.extentreports.Status;
import Winbull.trade.Main;

import java.util.ArrayList;
import java.util.List;

/**
 * MobileScreenValidator
 *
 * Runs a structured suite of responsive design checks on any loaded page.
 * Validates: viewport meta, horizontal overflow, hamburger nav, page body.
 * All results are logged to ExtentReport (PASS / WARNING) and console.
 */
public class MobileScreenValidator {

    /**
     * Runs the full responsive validation suite on the currently loaded page.
     *
     * @param driver   Active mobile-emulated WebDriver
     * @param device   Current DeviceProfile under test
     * @param pageName Human-readable page name for log context
     * @return true if all critical checks pass, false if any critical issue found
     */
    public static boolean validatePage(WebDriver driver, DeviceProfile device, String pageName) {
        System.out.println("\n[MobileScreenValidator] ── " + pageName
            + " | " + device.getSummary() + " ──");

        List<String> failures = new ArrayList<>();

        // ── Check 1: Viewport Meta Tag ────────────────────────────────────────
        boolean hasViewport = MobileViewUtil.hasViewportMetaTag(driver);
        MobileViewUtil.logCheck("Viewport Meta Tag [" + pageName + "]", hasViewport, device);
        if (!hasViewport) failures.add("Missing viewport meta tag");

        // ── Check 2: No Horizontal Overflow ───────────────────────────────────
        boolean noOverflow = !MobileViewUtil.hasHorizontalOverflow(driver);
        MobileViewUtil.logCheck("No Horizontal Overflow [" + pageName + "]", noOverflow, device);
        if (!noOverflow) failures.add("Horizontal overflow detected");

        // ── Check 3: Hamburger Menu (phones < 768px width only) ───────────────
        if (device.getWidth() < 768) {
            boolean hamburger = MobileViewUtil.isHamburgerMenuVisible(driver);
            MobileViewUtil.logCheck("Hamburger Menu Present [" + pageName + "]", hamburger, device);
            // Advisory only — not added to failures (may vary by site framework)
        }

        // ── Check 4: Page Title is Present ────────────────────────────────────
        String  title    = driver.getTitle();
        boolean hasTitle = title != null && !title.trim().isEmpty();
        MobileViewUtil.logCheck("Page Title Present [" + pageName + "]", hasTitle, device);

        // ── Check 5: Page Body is Loaded and Non-empty ────────────────────────
        try {
            WebElement body        = driver.findElement(By.tagName("body"));
            boolean    bodyLoaded  = body != null && !body.getText().trim().isEmpty();
            MobileViewUtil.logCheck("Page Body Loaded [" + pageName + "]", bodyLoaded, device);
            if (!bodyLoaded) failures.add("Page body appears empty");
        } catch (Exception e) {
            failures.add("Body element not found: " + e.getMessage());
        }

        // ── Check 6: No Duplicate Menus ──────────────────────────────────────
        verifyNoDuplicateMenus(driver, device, pageName);

        // ── Summary ───────────────────────────────────────────────────────────
        if (failures.isEmpty()) {
            if (Main.test != null)
                Main.test.log(Status.PASS,
                    "[" + device.getDisplayName() + "] All responsive checks PASSED -> " + pageName);
            return true;
        } else {
            if (Main.test != null)
                Main.test.log(Status.WARNING,
                    "[" + device.getDisplayName() + "] Responsive issues on " + pageName
                    + ": " + String.join(", ", failures));
            return false;
        }
    }

    /**
     * Verifies that side menu components are not duplicated in the DOM/UI.
     */
    public static void verifyNoDuplicateMenus(WebDriver driver, DeviceProfile device, String pageName) {
        String[] menuSelectors = {
            "//*[contains(@class,'navbar-nav')]",
            "//*[contains(@class,'side-menu')]",
            "//*[contains(@id,'sidebar')]",
            "//*[contains(@class,'main-menu')]"
        };

        for (String selector : menuSelectors) {
            List<WebElement> menus = driver.findElements(By.xpath(selector));
            int visibleCount = 0;
            for (WebElement m : menus) {
                if (m.isDisplayed()) visibleCount++;
            }
            
            boolean noDuplicates = visibleCount <= 1;
            if (visibleCount > 0) {
                MobileViewUtil.logCheck("No Duplicate Menus (" + selector + ")", noDuplicates, device);
            }
        }
    }

    /**
     * Verifies that clicking all side menu links allows redirection to another page.
     */
    public static void verifyMenuNavigation(WebDriver driver, DeviceProfile device, String pageName) {
        try {
            // Pre-interaction: close any blocking popups
            MobileViewUtil.handleCommonPopups(driver);

            if (MobileViewUtil.isHamburgerMenuVisible(driver)) {
                String originalUrl = driver.getCurrentUrl();
                
                // Get list of menu link texts first (to avoid stale elements after navigation)
                openHamburger(driver);
                List<WebElement> menuLinks = driver.findElements(By.xpath("//nav//a | //div[contains(@class,'menu')]//a | //*[contains(@class,'sidebar')]//a"));
                List<String> linkTexts = new ArrayList<>();
                for (WebElement link : menuLinks) {
                    if (link.isDisplayed() && !link.getText().trim().isEmpty() && !link.getAttribute("href").contains("#")) {
                        linkTexts.add(link.getText().trim());
                    }
                }
                
                System.out.println("[MobileScreenValidator] Found " + linkTexts.size() + " side menu links to verify.");

                for (String linkText : linkTexts) {
                    try {
                        // Re-open hamburger for each link (if it closed)
                        openHamburger(driver);
                        
                        // Find the link by text
                        WebElement link = driver.findElement(By.xpath("//a[normalize-space()='" + linkText + "']"));
                        System.out.println("[MobileScreenValidator] Clicking menu item: " + linkText);
                        
                        try {
                            link.click();
                        } catch (Exception e) {
                            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
                        }
                        
                        Thread.sleep(2000); // Wait for page load
                        
                        // Handle popup on the new page (e.g., Live Rates page)
                        MobileViewUtil.handleCommonPopups(driver);
                        
                        String newUrl = driver.getCurrentUrl();
                        boolean redirected = !originalUrl.equals(newUrl);
                        
                        MobileViewUtil.logCheck("Menu Redirection [" + linkText + "]", redirected, device);
                        
                        // Navigate back or to home if deeply nested
                        if (redirected) {
                            driver.navigate().back();
                            Thread.sleep(1500);
                        }
                    } catch (Exception e) {
                        System.out.println("[MobileScreenValidator] Failed to click menu item '" + linkText + "': " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("[MobileScreenValidator] Navigation check failed: " + e.getMessage());
        }
    }

    public static void openHamburger(WebDriver driver) {
        try {
            By hamburgerLoc = By.xpath("//*[contains(@class,'navbar-toggler') or contains(@class,'navbar-toggle') or contains(@class,'hamburger')]");
            WebElement hamburger = driver.findElement(hamburgerLoc);
            if (hamburger.isDisplayed() && !hamburger.getAttribute("class").contains("active") && !hamburger.getAttribute("class").contains("open")) {
                try {
                    hamburger.click();
                } catch (Exception e) {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", hamburger);
                }
                Thread.sleep(1000);
            }
        } catch (Exception ignored) {}
    }

    /**
     * Validates that a specific element's rendered width does not exceed the device viewport.
     * Helps catch elements that break the layout horizontally.
     *
     * @param driver       Active WebDriver
     * @param device       Current DeviceProfile
     * @param elementXpath XPath of the target element
     * @param elementLabel Human-readable label for logging
     */
    public static void validateElementFitsViewport(WebDriver driver, DeviceProfile device,
                                                    String elementXpath, String elementLabel) {
        try {
            WebElement el        = driver.findElement(By.xpath(elementXpath));
            int        elWidth   = el.getSize().getWidth();
            int        viewWidth = device.getWidth();
            boolean    fits      = elWidth <= viewWidth;
            MobileViewUtil.logCheck(
                elementLabel + " fits viewport (" + elWidth + "px ≤ " + viewWidth + "px)",
                fits, device
            );
        } catch (Exception e) {
            if (Main.test != null)
                Main.test.log(Status.WARNING,
                    "[" + device.getDisplayName() + "] Cannot validate element '" + elementLabel
                    + "': " + e.getMessage());
        }
    }
}
