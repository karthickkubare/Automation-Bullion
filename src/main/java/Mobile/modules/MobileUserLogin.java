package Mobile.modules;

import Mobile.DeviceProfile;
import Mobile.MobileScreenValidator;
import Mobile.MobileViewUtil;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.aventstack.extentreports.Status;

import Utils.BugReporter;
import Winbull.trade.Bfun;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;

/**
 * MobileUserLogin
 *
 * Executes the user login flow in mobile responsive view.
 * Data source: 'userlogin' sheet from Bullion Excel (same as desktop).
 *
 * Flow per row:
 *   1. Navigate to user URL in mobile emulated browser
 *   2. Validate page responsive layout (MobileScreenValidator)
 *   3. Attempt login → check for success / error toast / dashboard
 *   4. Capture screenshot and log result to ExtentReport
 */
public class MobileUserLogin {

    /**
     * Runs mobile login test for all rows in the userlogin sheet.
     *
     * @param driver Active mobile-emulated WebDriver
     * @param device DeviceProfile under test
     * @return int[] {passCount, failCount}
     */
    public static int[] execute(WebDriver driver, DeviceProfile device) {
        int passCount = 0;
        int failCount = 0;

        if (ExcelUtils.usersheet == null) {
            BugReporter.reportMissingData("userlogin sheet", "MobileUserLogin[" + device.name() + "]");
            return new int[]{0, 1};
        }

        int           lastRow   = ExcelUtils.usersheet.getLastRowNum();
        DataFormatter formatter = new DataFormatter();
        System.out.println("[MobileUserLogin] Rows: " + lastRow + " | Device: " + device.getSummary());

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.usersheet.getRow(i);
                if (row == null) continue;

                String url  = formatter.formatCellValue(row.getCell(0));
                String user = formatter.formatCellValue(row.getCell(1));
                String pwd  = formatter.formatCellValue(row.getCell(2));

                if (url == null || url.trim().isEmpty()) continue;

                System.out.println("[MobileUserLogin] Row " + i
                    + " | URL: " + url + " | User: " + user
                    + " | Device: " + device.getDisplayName());

                // ── Step 1: Open URL ──────────────────────────────────────
                Bfun.openURL(driver, url);
                Thread.sleep(2500);
                MobileViewUtil.handleCommonPopups(driver);

                // ── Step 2: Validate Home Page Responsive Layout ──────────
                MobileScreenValidator.validatePage(driver, device, "Home Page");
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "UserLogin_Home_Row" + i);

                // ── Step 3: Click Login button (mobile nav may need hamburger) ──
                try {
                    MobileViewUtil.handleCommonPopups(driver);
                    Thread.sleep(500);
                    if (MobileViewUtil.isHamburgerMenuVisible(driver)) {
                        Bfun.click(driver, By.xpath(
                            "//*[contains(@class,'navbar-toggler') or contains(@class,'navbar-toggle') or contains(@class,'hamburger')]"));
                        Thread.sleep(800);
                    }
                } catch (Exception ignored) {}

                boolean loginLinkClicked = false;
                String[] loginLinkXpaths = {
                    "//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]",
                    "//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'sign in')]",
                    "//a[contains(@href,'login') or contains(@href,'client_login')]",
                    "/html/body/div[6]/div/div/div[2]/div[1]/a"
                };
                for (String lx : loginLinkXpaths) {
                    try {
                        java.util.List<org.openqa.selenium.WebElement> els =
                            driver.findElements(By.xpath(lx));
                        if (!els.isEmpty()) {
                            ((org.openqa.selenium.JavascriptExecutor) driver)
                                .executeScript("arguments[0].click();", els.get(0));
                            loginLinkClicked = true;
                            Thread.sleep(1500);
                            break;
                        }
                    } catch (Exception ignored) {}
                }
                if (!loginLinkClicked) {
                    System.out.println("[MobileUserLogin] Login link not found — navigating directly.");
                    String loginUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
                    Bfun.openURL(driver, loginUrl + "/index.php/C_client_main/index");
                    Thread.sleep(1500);
                }

                Thread.sleep(1500);

                // ── Step 4: Validate Login Page Responsive Layout ──
                MobileScreenValidator.validatePage(driver, device, "Login Page");
                MobileViewUtil.captureMobileScreenshot(driver, device, "UserLogin_LoginPage_Row" + i);

                // ── Step 5: Fill username (multi-fallback) ──
                String[] userFields = {"user_name", "username", "mobile_no", "email", "mobile"};
                boolean userTyped = false;
                for (String fid : userFields) {
                    try {
                        if (!driver.findElements(By.id(fid)).isEmpty()) {
                            Bfun.type(driver, By.id(fid), user); userTyped = true; break;
                        }
                        if (!driver.findElements(By.name(fid)).isEmpty()) {
                            Bfun.type(driver, By.name(fid), user); userTyped = true; break;
                        }
                    } catch (Exception ignored) {}
                }
                if (!userTyped) System.out.println("[MobileUserLogin] Username field not found.");

                // ── Fill password (multi-fallback) ──
                String[] pwdFields = {"password", "pwd", "pass"};
                boolean pwdTyped = false;
                for (String fid : pwdFields) {
                    try {
                        if (!driver.findElements(By.id(fid)).isEmpty()) {
                            Bfun.type(driver, By.id(fid), pwd); pwdTyped = true; break;
                        }
                        if (!driver.findElements(By.name(fid)).isEmpty()) {
                            Bfun.type(driver, By.name(fid), pwd); pwdTyped = true; break;
                        }
                    } catch (Exception ignored) {}
                }
                if (!pwdTyped) System.out.println("[MobileUserLogin] Password field not found.");

                // ── Click submit (multi-fallback) ──
                String[] submitXpaths = {
                    "//*[@id='login']//button[@type='submit']",
                    "//button[@type='submit']",
                    "//input[@type='submit']",
                    "//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]"
                };
                for (String sx : submitXpaths) {
                    try {
                        java.util.List<org.openqa.selenium.WebElement> sels =
                            driver.findElements(By.xpath(sx));
                        if (!sels.isEmpty()) {
                            ((org.openqa.selenium.JavascriptExecutor) driver)
                                .executeScript("arguments[0].click();", sels.get(0));
                            break;
                        }
                    } catch (Exception ignored) {}
                }
                Thread.sleep(2000);

                // ── Step 6: Validate Result ───────────────────────────────
                String  toastMsg  = Bfun.getToastMessageIfPresent(driver);
                boolean isSuccess = false;
                String  resultMsg = "";

                if (!toastMsg.isEmpty()) {
                    System.out.println("[MobileUserLogin] Toast: " + toastMsg);
                    isSuccess = toastMsg.toLowerCase().contains("success")
                        || toastMsg.toLowerCase().contains("welcome")
                        || toastMsg.toLowerCase().contains("logged");
                    resultMsg = toastMsg;
                } else {
                    boolean isDash = !driver.findElements(By.xpath(
                        "//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'dashboard')"
                        + " or contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'trade')]"
                    )).isEmpty();
                    isSuccess = isDash;
                    resultMsg = isDash ? "Dashboard visible — login success" : "No dashboard found";
                }

                // ── Step 7: Post-Login Responsive Validation ──────────────
                if (isSuccess) {
                    MobileScreenValidator.validatePage(driver, device, "Dashboard/Trade Page");
                    MobileViewUtil.captureMobileScreenshot(driver, device,
                        "UserLogin_Dashboard_Row" + i);

                    Main.test.log(Status.PASS,
                        "[" + device.getDisplayName() + "] Mobile Login PASS | User: "
                        + user + " | " + resultMsg);
                    passCount++;
                } else {
                    MobileViewUtil.captureMobileScreenshot(driver, device,
                        "UserLogin_FAIL_Row" + i);
                    Main.test.log(Status.FAIL,
                        "[" + device.getDisplayName() + "] Mobile Login FAIL | User: "
                        + user + " | " + resultMsg);
                    failCount++;
                }

            } catch (Exception e) {
                BugReporter.reportFailure(
                    "MobileUserLogin Row " + i + " [" + device.getDisplayName() + "]",
                    "userlogin sheet", e.getMessage(), driver);
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "UserLogin_Exception_Row" + i);
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }
}
