package Mobile.modules;

import Mobile.DeviceProfile;
import Mobile.MobileScreenValidator;
import Mobile.MobileViewUtil;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.aventstack.extentreports.Status;

import Utils.BugReporter;
import Winbull.trade.Bfun;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;

/**
 * MobileTrade
 *
 * Executes the trade (market order) flow in mobile responsive view.
 * Data source: 'trade' sheet from Bullion Excel (same as desktop).
 *
 * Flow per row:
 *   1. Login to user portal in mobile browser
 *   2. Validate dashboard responsive layout
 *   3. Navigate to Buy/Sell trade panel
 *   4. Validate trade panel fits viewport (no overflow)
 *   5. Place trade (commodity, type, weight/amount)
 *   6. Capture result and log to ExtentReport
 */
public class MobileTrade {

    /**
     * Runs mobile trade test for all rows in the trade sheet.
     *
     * @param driver Active mobile-emulated WebDriver (must be already logged in, or row contains login)
     * @param device DeviceProfile under test
     * @return int[] {passCount, failCount}
     */
    public static int[] execute(WebDriver driver, DeviceProfile device) {
        int passCount = 0;
        int failCount = 0;

        if (ExcelUtils.tradesheet == null) {
            BugReporter.reportMissingData("trade sheet", "MobileTrade[" + device.name() + "]");
            return new int[]{0, 1};
        }

        int           lastRow   = ExcelUtils.tradesheet.getLastRowNum();
        DataFormatter formatter = new DataFormatter();
        System.out.println("[MobileTrade] Rows: " + lastRow + " | Device: " + device.getSummary());

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.tradesheet.getRow(i);
                if (row == null) continue;

                // Read credentials from usersheet
                Row userRow = ExcelUtils.usersheet.getRow(1);
                String url  = formatter.formatCellValue(userRow.getCell(0)).trim();
                String user = formatter.formatCellValue(userRow.getCell(1)).trim();
                String pwd  = formatter.formatCellValue(userRow.getCell(2)).trim();

                // Read trade fields (same column mapping as Web Trade.java)
                String commodity = formatter.formatCellValue(row.getCell(1)).trim(); // col 1 = com.name
                String tradeType = formatter.formatCellValue(row.getCell(2)).trim(); // col 2 = type (buy/sell)
                String basedOn   = formatter.formatCellValue(row.getCell(3)).trim(); // col 3 = basedon (weight/amount)
                String amnt      = formatter.formatCellValue(row.getCell(4)).trim(); // col 4 = amnt
                String qty       = formatter.formatCellValue(row.getCell(5)).trim(); // col 5 = qty
                String exec      = formatter.formatCellValue(row.getCell(6)).trim(); // col 6 = execution flag

                if (!"yes".equalsIgnoreCase(exec)) {
                    System.out.println("[MobileTrade] Row " + i + " skipped (exec='" + exec + "')");
                    continue;
                }

                if (url.isEmpty()) {
                    BugReporter.reportMissingData("URL (from usersheet)", "MobileTrade Row " + i);
                    failCount++;
                    continue;
                }

                // Determine value to enter based on 'basedOn'
                String value = "";
                if ("amount".equalsIgnoreCase(basedOn)) {
                    value = amnt;
                } else {
                    value = qty;
                    if (value.isEmpty() || value.equals("-")) {
                        value = (!amnt.isEmpty() && !amnt.equals("-")) ? amnt : "1";
                    }
                }

                System.out.println("[MobileTrade] Row " + i
                    + " | Commodity: " + commodity + " | Type: " + tradeType
                    + " | Device: " + device.getDisplayName());

                // ── Step 1: Login to User Portal ──────────────────────────
                Bfun.openURL(driver, url);
                Thread.sleep(2500);

                // Navigate to login page
                try {
                    if (MobileViewUtil.isHamburgerMenuVisible(driver)) {
                        Bfun.click(driver, By.xpath(
                            "//*[contains(@class,'navbar-toggler') or contains(@class,'navbar-toggle')]"));
                        Thread.sleep(800);
                    }
                    Bfun.click(driver, By.xpath("/html/body/div[6]/div/div/div[2]/div[1]/a"));
                } catch (Exception e) {
                    String loginUrl = url.endsWith("/")
                        ? url.substring(0, url.length() - 1) : url;
                    Bfun.openURL(driver, loginUrl + "/index.php/C_client_main/index");
                }

                Bfun.type(driver, By.id("user_name"), user);
                Bfun.type(driver, By.id("password"),  pwd);
                Bfun.click(driver, By.xpath("//*[@id='login']//button[@type='submit']"));
                Thread.sleep(2500);

                // ── Step 2: Validate Dashboard Responsive Layout ──────────
                MobileScreenValidator.validatePage(driver, device, "Trade Dashboard");
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Trade_Dashboard_Row" + i);

                // ── Step 3: Navigate to Trade (Buy/Sell) panel ────────────
                try {
                    // Try sidebar trade link
                    Bfun.click(driver, By.xpath(
                        "//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'trade')]"));
                    Thread.sleep(1500);
                } catch (Exception e) {
                    System.out.println("[MobileTrade] Trade nav click: " + e.getMessage());
                }

                // ── Step 4: Validate Trade Panel Responsive Layout ────────
                MobileScreenValidator.validatePage(driver, device, "Trade Panel");
                MobileScreenValidator.validateElementFitsViewport(
                    driver, device, "//table", "Trade Table");
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Trade_Panel_Row" + i);

                // ── Step 5: Find commodity row and click Buy or Sell ──────
                boolean traded = false;
                try {
                    // Locate the commodity in the trade grid
                    WebElement comRow = MobileViewUtil.waitForElement(driver,
                        By.xpath("//tr[td[contains(text(),'" + commodity + "')]]"), 10);

                    if (comRow != null) {
                        // Click Buy or Sell button in that row
                        String btnText = "buy".equalsIgnoreCase(tradeType) ? "Buy" : "Sell";
                        WebElement tradeBtn = comRow.findElement(
                            By.xpath(".//button[contains(translate(text(),"
                                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
                                + btnText.toLowerCase() + "')]"));
                        tradeBtn.click();
                        Thread.sleep(1500);

                        // ── Step 6: Fill Weight / Amount ─────────────────
                        if ("weight".equalsIgnoreCase(basedOn)) {
                            Bfun.type(driver, By.xpath("//input[contains(@name,'weight') or contains(@id,'weight')]"), value);
                        } else {
                            Bfun.type(driver, By.xpath("//input[contains(@name,'amount') or contains(@id,'amount')]"), value);
                        }
                        Thread.sleep(500);

                        // Submit trade
                        Bfun.click(driver, By.xpath(
                            "//button[@type='submit' and not(contains(@id,'login'))]"));
                        Thread.sleep(2000);

                        // ── Step 7: Capture result toast ──────────────────
                        String toast = Bfun.getToastMessageIfPresent(driver);
                        MobileViewUtil.captureMobileScreenshot(driver, device,
                            "Trade_Result_Row" + i);

                        if (!toast.isEmpty()) {
                            traded    = true;
                            resultLog(device, i, "PASS", commodity, tradeType, toast, passCount);
                            passCount++;
                        } else {
                            resultLog(device, i, "FAIL", commodity, tradeType,
                                "No result toast captured", failCount);
                            failCount++;
                        }
                    } else {
                        BugReporter.reportBlocked(
                            "MobileTrade Row " + i + " [" + device.getDisplayName() + "]",
                            "Commodity '" + commodity + "' not found in trade grid", driver);
                        MobileViewUtil.captureMobileScreenshot(driver, device,
                            "Trade_CommodityNotFound_Row" + i);
                        failCount++;
                    }
                } catch (Exception tradeEx) {
                    BugReporter.reportFailure(
                        "MobileTrade Place Order Row " + i + " [" + device.getDisplayName() + "]",
                        "trade panel", tradeEx.getMessage(), driver);
                    MobileViewUtil.captureMobileScreenshot(driver, device,
                        "Trade_PlaceOrder_Exception_Row" + i);
                    failCount++;
                }

            } catch (Exception e) {
                BugReporter.reportFailure(
                    "MobileTrade Row " + i + " [" + device.getDisplayName() + "]",
                    "trade sheet", e.getMessage(), driver);
                MobileViewUtil.captureMobileScreenshot(driver, device,
                    "Trade_Exception_Row" + i);
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }

    // ── Private helper ───────────────────────────────────────────────────────

    private static void resultLog(DeviceProfile device, int row, String status,
                                   String commodity, String tradeType, String msg, int count) {
        String prefix = "[" + device.getDisplayName() + "] Mobile Trade " + status
            + " | Row " + row + " | " + commodity + " " + tradeType + " | " + msg;
        System.out.println("[" + status + "] " + prefix);
        if (Main.test != null) {
            if ("PASS".equals(status)) Main.test.log(com.aventstack.extentreports.Status.PASS, prefix);
            else                        Main.test.log(com.aventstack.extentreports.Status.FAIL, prefix);
        }
    }
}
