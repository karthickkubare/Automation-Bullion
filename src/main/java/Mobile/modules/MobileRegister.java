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
import Utils.PropertyUtil;
import Winbull.trade.Bfun;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;

/**
 * MobileRegister
 *
 * Executes the user registration flow in mobile responsive view.
 * Data source: 'register' sheet from Bullion Excel (same as desktop).
 *
 * Flow per row:
 *   1. Navigate to user site URL in mobile emulated browser
 *   2. Validate home page responsive layout
 *   3. Navigate to the Register form
 *   4. Fill all registration fields
 *   5. Submit and validate OTP toast / OTP field visibility
 *   6. Capture screenshot and log to ExtentReport
 */
public class MobileRegister {

    /**
     * Runs mobile registration test for all rows in the register sheet.
     *
     * @param driver Active mobile-emulated WebDriver
     * @param device DeviceProfile under test
     * @return int[] {passCount, failCount}
     */
    public static int[] execute(WebDriver driver, DeviceProfile device) {
        int passCount = 0;
        int failCount = 0;

        if (ExcelUtils.regissheet == null) {
            BugReporter.reportMissingData("register sheet", "MobileRegister[" + device.name() + "]");
            return new int[]{0, 1};
        }

        int           lastRow   = ExcelUtils.regissheet.getLastRowNum();
        DataFormatter formatter = new DataFormatter();
        System.out.println("[MobileRegister] Rows: " + lastRow + " | Device: " + device.getSummary());

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.regissheet.getRow(i);
                if (row == null) continue;

                // Read registration fields (same column mapping as Register.java)
                String name    = formatter.formatCellValue(row.getCell(1));
                String cname   = formatter.formatCellValue(row.getCell(2));
                String addre   = formatter.formatCellValue(row.getCell(3));
                String mail    = formatter.formatCellValue(row.getCell(4));
                String whatno  = formatter.formatCellValue(row.getCell(5));
                String gst     = formatter.formatCellValue(row.getCell(6));
                String mob     = formatter.formatCellValue(row.getCell(7));
                String pass    = formatter.formatCellValue(row.getCell(8));
                String repass  = formatter.formatCellValue(row.getCell(9));
                String agre    = formatter.formatCellValue(row.getCell(10));
                String exec    = formatter.formatCellValue(row.getCell(11));

                if (!"yes".equalsIgnoreCase(exec)) {
                    System.out.println("[MobileRegister] Row " + i + " skipped (exec='" + exec + "')");
                    continue;
                }

                String userpath = "";
                try {
                    if (ExcelUtils.usersheet != null) {
                        Row userRow = ExcelUtils.usersheet.getRow(1);
                        if (userRow != null) {
                            userpath = formatter.formatCellValue(userRow.getCell(0)).trim();
                        }
                    }
                } catch (Exception ignored) {}

                if (userpath == null || userpath.isEmpty()) {
                    userpath = PropertyUtil.getProperty("loginpath");
                }

                if (userpath == null || userpath.trim().isEmpty()) {
                    BugReporter.reportMissingData("userlogin URL", "MobileRegister Row " + i);
                    failCount++;
                    continue;
                }

                System.out.println("[MobileRegister] Row " + i
                    + " | Name: " + name + " | Device: " + device.getDisplayName());

                // ── Step 1: Navigate to user site ─────────────────────────
                Bfun.openURL(driver, userpath);
                Thread.sleep(2000);

                // ── Step 2: Validate Home Page Responsive Layout ──────────
                MobileScreenValidator.validatePage(driver, device, "Register - Home Page");
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Register_Home_Row" + i);

                // ── Step 3: Navigate to Register form ─────────────────────
                try {
                    String base = userpath.endsWith("/") ? userpath.substring(0, userpath.length() - 1) : userpath;
                    Bfun.openURL(driver, base + "/index.php/C_client_main/register");
                } catch (Exception e) {
                    System.out.println("[MobileRegister] Register nav fallback: " + e.getMessage());
                }
                Thread.sleep(2000);

                // ── Step 4: Validate Register Form Responsive Layout ──────
                MobileScreenValidator.validatePage(driver, device, "Register Form");
                MobileScreenValidator.validateElementFitsViewport(
                    driver, device, "//form", "Registration Form");
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Register_Form_Row" + i);

                // ── Step 5: Fill Registration Fields ──────────────────────
                Bfun.type(driver, By.id("cus_name"),             name);
                Bfun.type(driver, By.id("cus_company_name"),     cname);
                Bfun.type(driver, By.id("cus_address"),          addre);
                Bfun.type(driver, By.id("cus_email"),            mail);
                Bfun.type(driver, By.id("cus_whatsapp"),         whatno);
                Bfun.type(driver, By.id("cus_gstno"),            gst);
                Bfun.type(driver, By.id("cus_mobile"),           mob);
                Bfun.type(driver, By.id("cus_login_password"),   pass);
                Bfun.type(driver, By.id("retype_password"),      repass);
                Bfun.setCheckbox(driver, By.id("terms"),         agre);
                Thread.sleep(1000);

                // ── Step 6: Submit ────────────────────────────────────────
                Bfun.click(driver, By.id("generateOTP"));
                Thread.sleep(2000);

                // ── Step 7: Validate Result ───────────────────────────────
                String  alertText = Bfun.getToastMessageIfPresent(driver);
                boolean success   = false;
                String  resultMsg = "";

                if (!alertText.isEmpty()) {
                    System.out.println("[MobileRegister] Toast: " + alertText);
                    success   = alertText.toLowerCase().contains("otp sent");
                    resultMsg = alertText;
                } else {
                    boolean otpVisible = !driver.findElements(By.id("otp")).isEmpty()
                        && driver.findElement(By.id("otp")).isDisplayed();
                    success   = otpVisible;
                    resultMsg = otpVisible ? "OTP page visible" : "No OTP toast or field found";
                }

                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Register_Result_Row" + i);

                if (success) {
                    Main.test.log(Status.PASS,
                        "[" + device.getDisplayName() + "] Mobile Register PASS | "
                        + name + " | " + resultMsg);
                    passCount++;
                } else {
                    Main.test.log(Status.FAIL,
                        "[" + device.getDisplayName() + "] Mobile Register FAIL | "
                        + name + " | " + resultMsg);
                    failCount++;
                }

            } catch (Exception e) {
                BugReporter.reportFailure(
                    "MobileRegister Row " + i + " [" + device.getDisplayName() + "]",
                    "register sheet", e.getMessage(), driver);
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Register_Exception_Row" + i);
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }
}
