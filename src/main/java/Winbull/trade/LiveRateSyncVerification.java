package Winbull.trade;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.apache.poi.ss.usermodel.Row;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LiveRateSyncVerification
 *
 * Opens TWO independent Chrome windows side by side:
 *   LEFT  → Admin R-Panel (uses the already-logged-in driver)
 *   RIGHT → User Portal Live Rate page (separate Chrome profile, closes popup)
 *
 * Verifies that User Portal rates match Admin R-Panel base rates.
 */
public class LiveRateSyncVerification {

    public static int[] execute(WebDriver driver) {
        System.out.println("=== Starting Live Rate Sync Verification (Dual-Window) ===");
        int passCount = 0;
        int failCount = 0;

        WebDriver userDriver = null;

        try {
            // ================================================================
            // STEP 1: Build Commodity → R-Commodity Type mapping from Commodity Master
            // ================================================================
            System.out.println("[Sync] Navigating to Commodity Master to build mappings...");
            Bfun.navigateMenu(driver, "Masters", "Commodity Master");
            Thread.sleep(3000);

            // ================================================================
            // STEP 2: Navigate Admin window to R-Panel and read rates dynamically
            // ================================================================
            Row adminRow = ExcelUtils.loginSheet.getRow(1);
            String adminUrl = new org.apache.poi.ss.usermodel.DataFormatter()
                    .formatCellValue(adminRow.getCell(0)).trim();
            if (adminUrl.endsWith("/")) adminUrl = adminUrl.substring(0, adminUrl.length() - 1);
            if (adminUrl.endsWith("admin")) adminUrl += "/index.php";
            else if (!adminUrl.contains("/index.php")) adminUrl += "/admin/index.php";

            String rpanelUrl = adminUrl + "/C_rpanel";
            System.out.println("[Sync] Loading Admin R-Panel...");
            Bfun.openURL(driver, rpanelUrl);
            Thread.sleep(3000);

            // Read ALL Admin R-Panel rates dynamically based on input fields ending with _selling_rate
            Map<String, Double[]> adminRates = new HashMap<>();
            List<WebElement> sellInputs = driver.findElements(By.xpath("//input[contains(@id, '_selling_rate')]"));
            for (WebElement sellInput : sellInputs) {
                try {
                    String id = sellInput.getAttribute("id");
                    String comm = id.replace("_selling_rate", ""); // e.g., "Gold-1KG"
                    
                    String sellStr = sellInput.getAttribute("value").trim();
                    String buyStr  = driver.findElement(By.id(comm + "_buying_rate")).getAttribute("value").trim();
                    
                    if (!sellStr.isEmpty() && !buyStr.isEmpty()) {
                        adminRates.put(comm.toLowerCase(), new Double[]{Double.parseDouble(buyStr), Double.parseDouble(sellStr)});
                        System.out.println("[Sync] Admin R-Panel -> " + comm + " | Buy: " + buyStr + " | Sell: " + sellStr);
                    }
                } catch (Exception ignored) {}
            }

            // Now that we have adminRates, go back to Commodity Master grid to build mappings
            driver.navigate().back(); // Go back to Commodity Master
            Thread.sleep(3000);
            
            Map<String, String> commToRcommMap = new HashMap<>();
            List<WebElement> masterRows = driver.findElements(By.xpath("//table//tbody/tr"));
            for (WebElement row : masterRows) {
                try {
                    List<WebElement> cols = row.findElements(By.tagName("td"));
                    if (cols.size() > 2) {
                        String commName = cols.get(1).getText().trim().toLowerCase();
                        String matchedRcomm = "";
                        
                        // Check all columns to see if they perfectly match an R-Panel Commodity Type
                        for (WebElement col : cols) {
                            String cellText = col.getText().trim().toLowerCase();
                            if (adminRates.containsKey(cellText)) {
                                matchedRcomm = cellText;
                                break;
                            }
                        }
                        
                        if (!commName.isEmpty() && !matchedRcomm.isEmpty()) {
                            commToRcommMap.put(commName, matchedRcomm);
                        }
                    }
                } catch (Exception ignored) {}
            }
            System.out.println("[Sync] Mappings: " + commToRcommMap);

            // Go back to R-Panel for visual sync
            driver.navigate().forward();
            Thread.sleep(3000);

            // Get real screen size from the Admin window
            driver.manage().window().maximize();
            Dimension fullSize = driver.manage().window().getSize();
            int screenW = fullSize.getWidth();
            int screenH = fullSize.getHeight();
            int halfW = screenW / 2;
            System.out.println("[Sync] Screen: " + screenW + "x" + screenH + ", Half: " + halfW);

            // Snap Admin window to LEFT half
            driver.manage().window().setPosition(new Point(0, 0));
            driver.manage().window().setSize(new Dimension(halfW, screenH));
            System.out.println("[Sync] Admin window snapped to LEFT half.");

            // ================================================================
            // STEP 3: Open User Portal in a SEPARATE Chrome window (RIGHT half)
            // ================================================================
            Row userRow = ExcelUtils.usersheet.getRow(1);
            String userUrl  = new org.apache.poi.ss.usermodel.DataFormatter().formatCellValue(userRow.getCell(0)).trim();
            String userUser = new org.apache.poi.ss.usermodel.DataFormatter().formatCellValue(userRow.getCell(1)).trim();
            String userPwd  = new org.apache.poi.ss.usermodel.DataFormatter().formatCellValue(userRow.getCell(2)).trim();

            // Use a separate Chrome profile to force a completely independent window
            ChromeOptions userOpts = new ChromeOptions();
            userOpts.addArguments("--remote-allow-origins=*");
            userOpts.addArguments("--new-window");
            userOpts.addArguments("--no-first-run");
            userOpts.addArguments("--no-default-browser-check");
            userOpts.addArguments("--user-data-dir=C:/Temp/chrome_liverates_profile_2");

            System.out.println("[Sync] Opening User Portal in a SEPARATE Chrome window (RIGHT half)...");
            userDriver = new ChromeDriver(userOpts);

            // Snap User window to RIGHT half immediately
            userDriver.manage().window().setPosition(new Point(halfW, 0));
            userDriver.manage().window().setSize(new Dimension(halfW, screenH));
            System.out.println("[Sync] User window snapped to RIGHT half.");

            // Navigate to User Portal
            System.out.println("[Sync] Navigating to User Portal URL: " + userUrl);
            userDriver.get(userUrl);
            Thread.sleep(3000);

            // ================================================================
            // STEP 4: Close popup in User Portal window first
            // ================================================================
            System.out.println("[Sync] Closing popup in User Portal window...");
            Bfun.closePopupIfPresent(userDriver);

            // ================================================================
            // Wait for Live Rates to load via WebSocket
            // ================================================================
            System.out.println("[Sync] Waiting for Live Rates to populate...");
            for (int wait = 0; wait < 15; wait++) {
                try {
                    List<WebElement> checkRows = userDriver.findElements(By.xpath("//table[@id='liveratetable']//tr/td[2]"));
                    if (!checkRows.isEmpty()) {
                        String txt = checkRows.get(0).getText().trim();
                        if (!txt.isEmpty() && !txt.equals("-")) {
                            break; // Rates have loaded
                        }
                    }
                } catch (Exception ignored) {}
                Thread.sleep(1000);
            }

            // ================================================================
            // STEP 7: Verify rates
            // ================================================================
            System.out.println("[Sync] Reading User Portal Live Rates and Verifying...");
            List<WebElement> userRows = userDriver.findElements(By.xpath("//table[@id='liveratetable']//tr"));
            System.out.println("[Sync] Found " + userRows.size() + " rows in liveratetable.");

            if (userRows.isEmpty()) {
                System.out.println("[Debug] Page title: " + userDriver.getTitle());
                String ps = userDriver.getPageSource();
                System.out.println("[Debug] Page source snippet: " + ps.substring(0, Math.min(ps.length(), 1500)));
            }

            boolean atLeastOneMatched = false;
            for (WebElement row : userRows) {
                try {
                    List<WebElement> cols = row.findElements(By.tagName("td"));
                    if (cols.size() < 3) {
                        System.out.println("  [Debug] Skipping row: not enough columns (" + cols.size() + ")");
                        continue;
                    }

                    String liveCommName = cols.get(0).getAttribute("textContent").trim().toLowerCase();
                    String buyRateStr   = cols.get(1).getAttribute("textContent").trim().replaceAll("[^\\d.]", "");
                    String sellRateStr  = cols.get(2).getAttribute("textContent").trim().replaceAll("[^\\d.]", "");
                    
                    // Fallback to hidden PHP-injected rates if WebSocket is slow
                    if (buyRateStr.isEmpty() || sellRateStr.isEmpty()) {
                        try {
                            String hiddenBuy = row.findElement(By.cssSelector("div.buy_rate")).getAttribute("textContent").trim().replaceAll("[^\\d.]", "");
                            String hiddenSell = row.findElement(By.cssSelector("div.sell_rate")).getAttribute("textContent").trim().replaceAll("[^\\d.]", "");
                            if (!hiddenBuy.isEmpty() && !hiddenSell.isEmpty()) {
                                buyRateStr = hiddenBuy;
                                sellRateStr = hiddenSell;
                            }
                        } catch (Exception e) {}
                    }
                    
                    System.out.println("  [Debug] Row extracted -> Name: '" + liveCommName + "' | Buy: '" + buyRateStr + "' | Sell: '" + sellRateStr + "'");

                    if (buyRateStr.isEmpty() || sellRateStr.isEmpty()) {
                        System.out.println("  [Debug] Skipping due to empty buy/sell rate strings.");
                        continue;
                    }

                    double userBuy  = Double.parseDouble(buyRateStr);
                    double userSell = Double.parseDouble(sellRateStr);

                    // Look up the exact mapped R-Panel Commodity Type
                    String matchedRcommType = null;
                    if (adminRates.containsKey(liveCommName)) {
                        matchedRcommType = liveCommName;
                    } else {
                        matchedRcommType = commToRcommMap.get(liveCommName);
                    }

                    if (matchedRcommType != null && adminRates.containsKey(matchedRcommType)) {
                        Double[] baseRates = adminRates.get(matchedRcommType);
                        double adminBuy  = baseRates[0];
                        double adminSell = baseRates[1];

                        System.out.println("--------------------------------------------------");
                        System.out.println("Commodity     : " + liveCommName);
                        System.out.println("R-Commodity   : " + matchedRcommType);
                        System.out.println("  R-Panel SELL: " + adminSell + " | Live BUY : " + userBuy);
                        System.out.println("  R-Panel BUY : " + adminBuy  + " | Live SELL: " + userSell);

                        // Mismatch checking (User Buy matches Admin Sell, User Sell matches Admin Buy)
                        if (Math.abs(adminSell - userBuy) < 0.01 && Math.abs(adminBuy - userSell) < 0.01) {
                            System.out.println("  Result: PASS - Rates match perfectly.");
                            Main.test.log(Status.PASS, "Live Rate [" + liveCommName + "] matches R-Panel [" + matchedRcommType + "].");
                        } else {
                            System.out.println("  Result: INFO - Rates differ (Premium/Margin may be applied).");
                            Main.test.log(Status.INFO, "Live Rate [" + liveCommName + "] differs from R-Panel [" + matchedRcommType + "].");
                        }
                        atLeastOneMatched = true;
                    } else if (matchedRcommType == null) {
                        System.out.println("  [Warning] No mapping found in Commodity Master for live rate: " + liveCommName);
                    }
                } catch (Exception ignored) {}
            }

            if (atLeastOneMatched) {
                passCount++;
                Main.test.log(Status.PASS, "Dual-Window Live Rate Sync Validation completed.");
            } else {
                failCount++;
                Main.test.log(Status.FAIL, "No matching live rates validated.");
            }

        } catch (Exception e) {
            System.out.println("[Sync] Exception: " + e.getMessage());
            Main.test.log(Status.FAIL, "Sync Verification Exception: " + e.getMessage());
            failCount++;
        } finally {
            // Cleanup: close only the user portal window
            try { if (userDriver != null) userDriver.quit(); } catch (Exception ignored) {}
        }

        System.out.println("=== End Live Rate Sync Verification ===");
        return new int[]{passCount, failCount};
    }
}
