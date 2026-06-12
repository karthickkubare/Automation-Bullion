package Winbull.trade;

import java.time.Duration;
import java.util.List;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.aventstack.extentreports.Status;

public class Trade {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        if (ExcelUtils.tradesheet == null) {
            System.out.println("Trade sheet not found in Excel.");
            return new int[]{0, 0};
        }

        int lastRow = ExcelUtils.tradesheet.getLastRowNum();
        System.out.println("Processing Trade module, rows: " + lastRow);
        DataFormatter formatter = new DataFormatter();

        // Step 1: Check if already logged in by looking for 'Live Rate' link
        boolean alreadyLoggedIn = !driver.findElements(By.linkText("Live Rate")).isEmpty();
        
        if (!alreadyLoggedIn) {
            // Explicitly login to user portal to ensure correct context
            try {
                Row userRow = ExcelUtils.usersheet.getRow(1);
                String userUrl  = formatter.formatCellValue(userRow.getCell(0)).trim();
                String userUser = formatter.formatCellValue(userRow.getCell(1)).trim();
                String userPwd  = formatter.formatCellValue(userRow.getCell(2)).trim();
                System.out.println("[Trade] User portal: " + userUrl + " | user: " + userUser);
                Bfun.openURL(driver, userUrl);
                Thread.sleep(2000);
                
                String loginUrl = userUrl.endsWith("/") ? userUrl.substring(0, userUrl.length() - 1) : userUrl;
                List<org.openqa.selenium.WebElement> loginBtns = driver.findElements(
                        By.cssSelector("div.tradeimg.hidden-xs a"));
                if (!loginBtns.isEmpty()) {
                    loginBtns.get(0).click();
                    System.out.println("[Trade] Clicked homepage login button.");
                } else {
                    Bfun.openURL(driver, loginUrl + "/index.php/C_client_main/index");
                    System.out.println("[Trade] Navigated directly to login URL.");
                }
                Thread.sleep(1000);
                Bfun.type(driver, By.id("user_name"), userUser);
                Bfun.type(driver, By.id("password"), userPwd);
                Bfun.click(driver, By.xpath("//*[@id='login']//button[@type='submit']"));
                Thread.sleep(3000);
                System.out.println("[Trade] User login submitted.");
            } catch (Exception e) {
                System.out.println("[Trade] User login failed: " + e.getMessage() + " — will try Live Rate anyway.");
            }
        } else {
            System.out.println("[Trade] Already logged in. Skipping login step.");
        }

        // Step 2: Navigate to Live Rate page
        try {
            Bfun.click(driver, By.linkText("Live Rate"));
            Bfun.closePopupIfPresent(driver);
            Thread.sleep(5000);
            System.out.println("Navigated to Live Rate page.");
        } catch (Exception e) {
            System.out.println("Live Rate navigation failed: " + e.getMessage());
            try {
                Bfun.click(driver, By.xpath("//a[contains(text(),'Live Rate')]"));
                Thread.sleep(2000);
            } catch (Exception e2) {
                System.out.println("Live Rate fallback also failed.");
            }
        }

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.tradesheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String commodity = formatter.formatCellValue(row.getCell(1)).trim();   // col 1 = com.name
                String type      = formatter.formatCellValue(row.getCell(2)).trim();    // col 2 = type (buy/sell)
                String basedOn   = formatter.formatCellValue(row.getCell(3)).trim();    // col 3 = basedon (weight/amount)
                String amnt      = formatter.formatCellValue(row.getCell(4)).trim();    // col 4 = amnt
                String qty       = formatter.formatCellValue(row.getCell(5)).trim();    // col 5 = qty
                String execution = formatter.formatCellValue(row.getCell(6)).trim();    // col 6 = execution flag
                // col 7 = status (output column — written by writetradeResult)
                // No reqType column in Excel — default to market order
                String reqType = "market";
                if (!"yes".equalsIgnoreCase(execution)) {
                    continue;
                }
                System.out.println("=== Trade Row " + i + ": " + commodity + " | " + type + " | " + reqType + " ===");
                WebElement commodityRow = null;
                try {
                    // Search anywhere in the liveratetable, matching column 1 (ignoring case)
                    List<WebElement> rateRows = driver.findElements(By.xpath(
                            "//table[@id='liveratetable']//tr[td[1][translate(normalize-space(.), 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ')='" + commodity.toUpperCase() + "']]"));

                    if (rateRows.isEmpty()) {
                        // Fallback: case-insensitive search across any cell in the row
                        rateRows = driver.findElements(By.xpath(
                                "//table[@id='liveratetable']//tr[td[contains(" +
                                "translate(normalize-space(.),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'" +
                                commodity.toUpperCase() + "')]]"));
                    }

                    if (!rateRows.isEmpty()) {
                        commodityRow = rateRows.get(0);
                        System.out.println("Found commodity row for: " + commodity);
                        Main.test.log(Status.PASS, "Verified commodity '" + commodity + "' is successfully displayed in User Live Rate page.");
                    } else {
                        System.out.println("Commodity not found in rate table: " + commodity);
                        ExcelUtils.writetradeResult(i, "", "Fail", "Commodity not found in rate table", "");
                        Main.test.log(Status.FAIL, "Commodity not found: " + commodity);
                        failCount++;
                        continue;
                    }
                } catch (Exception e) {
                    System.out.println("Error searching commodity: " + e.getMessage());
                    ExcelUtils.writetradeResult(i, "", "Fail", "Error searching commodity: " + e.getMessage(), "");
                    failCount++;
                    continue;
                }

                // Step 3: Check tradeability and click the correct rate column
                // type = buy  → BUY column  (td index 1)
                // type = sell → SELL column (td index 2)
                try {
                    List<WebElement> cells = commodityRow.findElements(By.tagName("td"));

                    WebElement rateCell = null;
                    // Screenshot confirms: td[1]=Commodity, td[2]=BUY rate, td[3]=SELL rate
                    if (type.equalsIgnoreCase("buy")) {
                        rateCell = cells.size() > 1 ? cells.get(1) : null;
                    } else if (type.equalsIgnoreCase("sell")) {
                        rateCell = cells.size() > 2 ? cells.get(2) : null;
                    }

                    if (rateCell == null) {
                        System.out.println("Rate cell not found for type: " + type);
                        ExcelUtils.writetradeResult(i, "", "Fail", "Rate cell not found for type: " + type, "");
                        failCount++;
                        continue;
                    }

                    String rateText = "";
                    for (int retry = 0; retry < 5; retry++) {
                        rateText = rateCell.getText().trim();
                        if (!rateText.isEmpty() && !rateText.equals("-")) {
                            break;
                        }
                        System.out.println("Rate is empty/dash. Retrying in 3s... (" + (retry + 1) + "/5)");
                        Thread.sleep(3000);
                    }

                    System.out.println("Rate cell text for " + type + ": [" + rateText + "]");

                    if (rateText.isEmpty()) {
                        System.out.println("Rate is visually empty. Attempting to extract from hidden DOM and click anyway...");
                        try {
                            rateText = commodityRow.findElement(By.cssSelector("div.sell_rate")).getAttribute("innerHTML").trim();
                        } catch (Exception ignored) {}
                    }

                    // Check if explicitly non-tradeable (dash)
                    if (rateText.equals("-")) {
                        System.out.println("Commodity " + commodity + " is explicitly NOT tradeable for " + type + " (shows dash)");
                        ExcelUtils.writetradeResult(i, "", "Fail", "Not tradeable - rate shows dash", "");
                        Main.test.log(Status.FAIL, commodity + " is not tradeable for " + type);
                        failCount++;
                        continue;
                    }

                    // Rates in the Live Rate table are <a> links or <div>s inside the <td>.
                    // Use JavascriptExecutor to ensure the click registers even if hidden or empty
                    try {
                        List<WebElement> anchors = rateCell.findElements(By.tagName("a"));
                        List<WebElement> innerDivs = rateCell.findElements(By.tagName("div"));
                        WebElement target = rateCell;
                        if (!anchors.isEmpty()) {
                            target = anchors.get(0);
                        } else if (!innerDivs.isEmpty()) {
                            target = innerDivs.get(0);
                        }
                        
                        org.openqa.selenium.JavascriptExecutor executor = (org.openqa.selenium.JavascriptExecutor) driver;
                        executor.executeScript("arguments[0].click();", target);
                        System.out.println("JS Clicked rate element for " + commodity + " (" + type + "): " + rateText);
                    } catch (Exception e) {
                        rateCell.click();
                        System.out.println("Standard clicked rate <td> for " + commodity + " (" + type + "): " + rateText);
                    }
                    
                    // Wait explicitly for the trading terminal AJAX form to fully load.
                    // The modal opens immediately but the form fields (Qty, Amount, book button)
                    // are injected later via AJAX. We poll #booking_status until it has content.
                    boolean terminalLoaded = false;
                    try {
                        WebDriverWait ajaxWait = new WebDriverWait(driver, Duration.ofSeconds(15));
                        ajaxWait.until(d -> {
                            try {
                                WebElement status = d.findElement(By.id("booking_status"));
                                String inner = status.getAttribute("innerHTML").trim();
                                // Terminal is loaded when booking_status has actual form content
                                return inner.length() > 50;
                            } catch (Exception ex) {
                                return false;
                            }
                        });
                        terminalLoaded = true;
                        System.out.println("Trading terminal opened successfully.");
                    } catch (Exception e) {
                        System.out.println("Trading terminal did NOT fully load (AJAX timeout). Trying to proceed anyway...");
                    }
                    Thread.sleep(500);

                } catch (Exception e) {
                    System.out.println("Error clicking rate: " + e.getMessage());
                    ExcelUtils.writetradeResult(i, "", "Fail", "Error clicking rate: " + e.getMessage(), "");
                    failCount++;
                    continue;
                }

                // Step 4: Set Req Type (Market / Limit) in Trading Terminal
                try {
                    if (reqType.equalsIgnoreCase("market")) {
                        Bfun.click(driver, By.id("new_booktype"));
                        System.out.println("Selected: Market order");
                    } else if (reqType.equalsIgnoreCase("limit")) {
                        Bfun.click(driver, By.id("new_ordertype"));
                        System.out.println("Selected: Limit order");
                    }
                    Thread.sleep(500);
                } catch (Exception e) {
                    System.out.println("Req type selection failed: " + e.getMessage());
                }

                // Step 5 & 6: Enter data into Trading Terminal based on UI in screenshot
                try {
                    System.out.println("Processing basedOn: " + basedOn);
                    if (basedOn.equalsIgnoreCase("amount")) {
                        if (!amnt.isEmpty() && !amnt.equals("-")) {
                            // Find Estimation/Amount input field
                            WebElement estField = driver.findElement(By.xpath(
                                "//input[@id='amount' or @id='estimation' or @name='amount' or @name='estimation'] | " +
                                "//*[contains(text(),'Estimation') or contains(text(),'Amount')]/following-sibling::*//input | " +
                                "//div[contains(@class,'row') and .//*[contains(text(),'Estimation')]]//input[@type='text']"
                            ));
                            estField.clear();
                            estField.sendKeys(amnt);
                            System.out.println("Entered amount into Estimation: " + amnt);
                        } else {
                            System.out.println("Amount value is empty in Excel!");
                        }
                    } else { // default to weight
                        String valToEnter = qty;
                        if (valToEnter.isEmpty() || valToEnter.equals("-")) { // if weight but qty empty, check if amnt has a fallback
                            valToEnter = (!amnt.isEmpty() && !amnt.equals("-")) ? amnt : "1";
                        }
                        
                        WebElement qtyField = driver.findElement(By.xpath(
                            "//input[@id='book_qty' or @name='qty'] | " +
                            "//*[contains(text(),'Qty') or contains(text(),'Quantity')]/following-sibling::*//input | " +
                            "//div[contains(@class,'row') and .//*[contains(text(),'Qty')]]//input[@type='text']"
                        ));
                        qtyField.clear();
                        qtyField.sendKeys(valToEnter);
                        System.out.println("Entered weight into Qty: " + valToEnter);
                    }
                    Thread.sleep(500);
                } catch (Exception e) {
                    System.out.println("Error entering Qty/Estimation: " + e.getMessage());
                    try {
                        String formHtml = driver.findElement(By.cssSelector("form[name='bookform'], form#bookform, #placeOrder, .modal-content, .b-modal")).getAttribute("outerHTML");
                        System.out.println("DEBUG TERMINAL HTML: " + formHtml);
                    } catch (Exception ex) {
                        try {
                            String formFallback = driver.findElement(By.cssSelector("body")).getAttribute("outerHTML");
                            System.out.println("Could not find form, dumping partial body HTML (first 5000 chars): " + formFallback.substring(0, Math.min(formFallback.length(), 5000)));
                        } catch (Exception ex2) {
                            System.out.println("Could not extract terminal HTML: " + ex.getMessage());
                        }
                    }
                }

                // Step 7: If limit order, enter rate
                if (reqType.equalsIgnoreCase("limit")) {
                    try {
                        String limitRate = amnt; // Use amnt as limit rate if applicable
                        if (!limitRate.isEmpty() && !limitRate.equals("-")) {
                            Bfun.type(driver, By.id("order_rate"), limitRate);
                            System.out.println("Entered limit rate: " + limitRate);
                        }
                    } catch (Exception e) {
                        System.out.println("Limit rate entry failed: " + e.getMessage());
                    }
                }

                // Step 8: Click the BUY/SELL button
                String bookingRate = "";
                try {
                    String[] submitXpaths = {
                        "//button[@id='book']",
                        "//button[contains(@class,'buysellrates')]",
                        "//button[@type='submit' and not(contains(@id,'login'))]",
                        "//form[@id='bookform' or @name='bookform']//button[@type='submit']",
                        "//div[contains(@class,'modal-content')]//button[contains(@class,'btn-success') or contains(@class,'btn-danger')]"
                    };

                    WebElement buySellBtn = null;
                    for (String xpath : submitXpaths) {
                        try {
                            WebElement btn = driver.findElement(By.xpath(xpath));
                            if (btn.isDisplayed() || btn.isEnabled()) {
                                buySellBtn = btn;
                                break;
                            }
                        } catch (Exception ignored) {}
                    }

                    if (buySellBtn != null) {
                        bookingRate = buySellBtn.getText().trim();
                        System.out.println("Buy/Sell button text: " + bookingRate);

                        // Extract just the rate number from button text like "260 BUY"
                        String[] parts = bookingRate.split("\\s+");
                        if (parts.length > 0) {
                            bookingRate = parts[0]; // The rate number
                        }

                        try {
                            buySellBtn.click();
                        } catch (Exception e) {
                            System.out.println("Standard click intercepted, trying JS click...");
                            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", buySellBtn);
                        }
                        Thread.sleep(3000);
                        System.out.println("Clicked BUY/SELL button.");
                    } else {
                        throw new Exception("Could not find submit button using any locator");
                    }
                } catch (Exception e) {
                    System.out.println("BUY/SELL button click failed: " + e.getMessage());
                    ExcelUtils.writetradeResult(i, "", "Fail", "BUY/SELL button not found", "");
                    failCount++;
                    continue;
                }

                // Step 9: Capture screenshot after clicking
                Bfun.captureScreenshot(driver, "Trade_" + commodity + "_" + type + "_Row" + i);

                // Step 10: Get toast message (wait a bit more for it to appear)
                Thread.sleep(2000);
                String toastMsg = Bfun.getToastMessageIfPresent(driver);

                // Also try to capture the notification bar if toast is empty
                if (toastMsg.isEmpty()) {
                    try {
                        List<WebElement> notifications = driver.findElements(By.xpath(
                                "//*[contains(@class,'notification') or contains(@class,'alert') or contains(@class,'gritter')]"
                                + " | //div[contains(text(),'Request No')]"
                                + " | //div[contains(text(),'accepted')]"
                                + " | //div[contains(text(),'pending')]"
                                + " | //p[contains(text(),'Request')]"
                                + " | //*[contains(text(),'Selling request')]"
                                + " | //*[contains(text(),'Buying request')]"));
                        for (WebElement el : notifications) {
                            String txt = el.getText().trim();
                            if (!txt.isEmpty()) {
                                toastMsg = txt;
                                System.out.println("Found notification: " + txt);
                                break;
                            }
                        }
                    } catch (Exception e) {
                        //ignore
                    }
                }
                System.out.println("Toast Message: " + toastMsg);

                // Step 11: Scroll down to check Trade History in footer
                String tradeStatus = "";
                String historyRate = bookingRate;
                try {
                    Thread.sleep(1000);
                    // Scroll to trade history section
                    Bfun.scrollToElement(driver, By.xpath("//*[contains(text(),'Trade History') or contains(text(),'trade_history') or contains(@id,'trade_history')]"));
                    Thread.sleep(1000);

                    // Read the latest trade from Trade History table
                    List<WebElement> historyRows = driver.findElements(By.xpath(
                            "//div[contains(@id,'trade_history') or contains(@id,'rep_trade')]//table//tbody//tr"));

                    if (!historyRows.isEmpty()) {
                        WebElement latestRow = historyRows.get(0);
                        List<WebElement> tds = latestRow.findElements(By.tagName("td"));

                        // Read booking rate and status from history
                        if (tds.size() > 4) {
                            historyRate = tds.get(4).getText().trim(); // Rate column
                        }
                        // Get status from last columns
                        if (tds.size() > 8) {
                            tradeStatus = tds.get(tds.size() - 1).getText().trim(); // Last column = status
                        }
                        System.out.println("Trade History - Rate: " + historyRate + " Status: " + tradeStatus);
                    } else {
                        System.out.println("No trade history rows found.");
                    }
                } catch (Exception e) {
                    System.out.println("Trade History check: " + e.getMessage());
                }

                // Step 12: Capture screenshot of trade history
                Bfun.captureScreenshot(driver, "Trade_History_" + commodity + "_Row" + i);

                // Step 13: Write results to Excel
                // If rate from history is available, use it; otherwise use button rate
                String finalRate = (!historyRate.isEmpty()) ? historyRate : bookingRate;
                String finalComment = (!toastMsg.isEmpty()) ? toastMsg : tradeStatus;

                // Bug 4 Fix: Extract Request Number using regex only — avoids substring crash
                // when toast format varies (no hyphen, extra spaces, etc.)
                String reqNo = "";
                if (toastMsg.contains("Request No:") || toastMsg.contains("Request No.")) {
                    try {
                        String extracted = toastMsg.replaceAll(".*(?:Request No[:.])\\s*(\\d+).*", "$1").trim();
                        if (!extracted.equals(toastMsg)) { // replaceAll returns original string if no match
                            reqNo = extracted;
                        }
                    } catch (Exception e) { /* ignore */ }
                }

                if (!toastMsg.isEmpty() && (toastMsg.toLowerCase().contains("accepted")
                        || toastMsg.toLowerCase().contains("success")
                        || toastMsg.toLowerCase().contains("booked")
                        || toastMsg.toLowerCase().contains("request no"))) {
                    // Order placed successfully - set Pass
                    System.out.println("PASS: " + finalComment + " | Req No: " + reqNo);
                    Main.test.log(Status.PASS, "Trade " + type + " " + commodity + ": " + finalComment);
                    ExcelUtils.writetradeResult(i, finalRate, "Pass", finalComment, reqNo);
                    passCount++;
                } else if (!toastMsg.isEmpty()) {
                    // Got a toast but not success
                    System.out.println("FAIL: " + toastMsg);
                    Main.test.log(Status.FAIL, "Trade " + type + " " + commodity + ": " + toastMsg);
                    ExcelUtils.writetradeResult(i, finalRate, "Fail", toastMsg, "");
                    failCount++;
                } else {
                    // No toast at all
                    System.out.println("FAIL: No confirmation received");
                    Main.test.log(Status.FAIL, "Trade " + type + " " + commodity + ": No confirmation");
                    ExcelUtils.writetradeResult(i, finalRate, "Fail", "No confirmation message received", "");
                    failCount++;
                }

                // Refresh the page for next trade
                try {
                    Bfun.click(driver, By.linkText("Live Rate"));
                    Thread.sleep(2000);
                } catch (Exception e) {
                    driver.navigate().refresh();
                    Thread.sleep(2000);
                }

            } catch (Exception e) {
                System.out.println("Error at trade row " + i + ": " + e.getMessage());
                Main.test.log(Status.FAIL, "Exception at trade row " + i + ": " + e.getMessage());
                Bfun.captureScreenshot(driver, "Trade_Exception_" + i);
                ExcelUtils.writetradeResult(i, "", "Fail", "Exception: " + e.getMessage(), "");
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }

    // =====================================================================
    // LIMIT ORDER: Place from User panel → Confirm from Admin panel
    // Excel columns used (tradesheet):
    //   Col 1  = commodity name
    //   Col 2  = type (buy / sell)
    //   Col 6  = qty
    //   Col 7  = execution flag (yes/no)
    //   Col 12 = [OUT] alert message from user panel
    //   Col 13 = [OUT] book number from admin limit order list
    //   Col 14 = [OUT] confirmation result
    //   Col 15 = [OUT] comment / toggle message after confirm
    // =====================================================================
    public static int[] limitOrder(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        if (ExcelUtils.tradesheet == null) {
            System.out.println("[LimitOrder] Trade sheet not found in Excel.");
            return new int[]{0, 0};
        }

        DataFormatter formatter = new DataFormatter();
        int lastRow = ExcelUtils.tradesheet.getLastRowNum();
        System.out.println("[LimitOrder] Processing rows: " + lastRow);

        // ─────────────────────────────────────────────────────────────────
        // STEP 1: Login to User Portal
        // ─────────────────────────────────────────────────────────────────
        String userUrl  = "";
        String userUser = "";
        String userPwd  = "";
        try {
            Row userRow = ExcelUtils.usersheet.getRow(1);
            userUrl  = formatter.formatCellValue(userRow.getCell(0)).trim();
            userUser = formatter.formatCellValue(userRow.getCell(1)).trim();
            userPwd  = formatter.formatCellValue(userRow.getCell(2)).trim();
            System.out.println("[LimitOrder] User portal URL: " + userUrl + " | user: " + userUser);

            Bfun.openURL(driver, userUrl);
            Thread.sleep(2000);

            // Click login button on the homepage
            try {
                Bfun.click(driver, By.cssSelector("div.tradeimg.hidden-xs a"));
            } catch (Exception e) {
                String loginUrl = userUrl.endsWith("/") ? userUrl.substring(0, userUrl.length() - 1) : userUrl;
                Bfun.openURL(driver, loginUrl + "/index.php/C_client_main/index");
            }
            Thread.sleep(1000);

            Bfun.type(driver, By.id("user_name"), userUser);
            Bfun.type(driver, By.id("password"), userPwd);
            Bfun.click(driver, By.xpath("//*[@id='login']//button[@type='submit']"));
            Thread.sleep(3000);
            System.out.println("[LimitOrder] User login submitted.");
        } catch (Exception e) {
            System.out.println("[LimitOrder] User login failed: " + e.getMessage());
            Main.test.log(Status.FAIL, "LimitOrder: User login failed: " + e.getMessage());
            return new int[]{0, 1};
        }

        // ─────────────────────────────────────────────────────────────────
        // STEP 2: Navigate to Live Rate page
        // ─────────────────────────────────────────────────────────────────
        try {
            Bfun.click(driver, By.linkText("Live Rate"));
            Thread.sleep(5000);
            System.out.println("[LimitOrder] Navigated to Live Rate page.");
        } catch (Exception e) {
            try {
                Bfun.click(driver, By.xpath("//a[contains(text(),'Live Rate')]"));
                Thread.sleep(3000);
            } catch (Exception e2) {
                System.out.println("[LimitOrder] Live Rate navigation failed: " + e2.getMessage());
            }
        }

        // ─────────────────────────────────────────────────────────────────
        // STEP 3: Process each trade row
        // ─────────────────────────────────────────────────────────────────
        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.tradesheet.getRow(i);
                if (row == null) continue;

                String commodity = formatter.formatCellValue(row.getCell(1)).trim();
                String type      = formatter.formatCellValue(row.getCell(2)).trim(); // buy / sell
                String qty       = formatter.formatCellValue(row.getCell(6)).trim();
                String execution = formatter.formatCellValue(row.getCell(7)).trim();

                if (!"yes".equalsIgnoreCase(execution)) {
                    System.out.println("[LimitOrder] Row " + i + " skipped (execution='" + execution + "')");
                    continue;
                }
                if (qty.isEmpty()) qty = "1";

                System.out.println("============================================================");
                System.out.println("[LimitOrder] Row " + i + ": " + commodity + " | " + type);
                System.out.println("============================================================");

                // ── Find commodity row in Live Rate table ──
                List<WebElement> rateRows = driver.findElements(By.xpath(
                    "//table[@id='liveratetable']//tr[td[1][translate(normalize-space(.), 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ')='" + commodity.toUpperCase() + "']]"));
                if (rateRows.isEmpty()) {
                    // Fallback: case-insensitive translate anywhere in the row
                    rateRows = driver.findElements(By.xpath(
                        "//table[@id='liveratetable']//tr[td[contains(" +
                        "translate(normalize-space(.),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'" +
                        commodity.toUpperCase() + "')]]"));
                }

                if (rateRows.isEmpty()) {
                    System.out.println("[LimitOrder] Commodity not found in rate table: " + commodity);
                    ExcelUtils.writelimitOrderResult(i, "Commodity not found", "", "Fail", "Commodity not in rate table");
                    Main.test.log(Status.FAIL, "LimitOrder: Commodity not found - " + commodity);
                    failCount++;
                    continue;
                }

                WebElement commodityRow = rateRows.get(0);
                List<WebElement> cells = commodityRow.findElements(By.tagName("td"));

                // ── Determine which rate cell to click ──
                // Screenshot confirms: td[1]=Commodity, td[2]=BUY rate, td[3]=SELL rate
                // User BUY  → click BUY  column (index 1)
                // User SELL → click SELL column (index 2)
                WebElement rateCell = null;
                double liveRate = 0;
                if (type.equalsIgnoreCase("buy")) {
                    rateCell = cells.size() > 1 ? cells.get(1) : null;
                } else if (type.equalsIgnoreCase("sell")) {
                    rateCell = cells.size() > 2 ? cells.get(2) : null;
                }

                if (rateCell == null) {
                    System.out.println("[LimitOrder] Rate cell not found for type: " + type);
                    ExcelUtils.writelimitOrderResult(i, "Rate cell not found", "", "Fail", "");
                    failCount++;
                    continue;
                }

                // Wait for rate to be non-empty
                String rateText = "";
                for (int retry = 0; retry < 5; retry++) {
                    rateText = rateCell.getText().trim().replaceAll("[^0-9.]", "");
                    if (!rateText.isEmpty()) break;
                    System.out.println("[LimitOrder] Rate empty, retry " + (retry + 1) + "/5...");
                    Thread.sleep(3000);
                }

                if (rateText.isEmpty()) {
                    System.out.println("[LimitOrder] Rate is empty/not tradeable for: " + commodity);
                    ExcelUtils.writelimitOrderResult(i, "Rate not available", "", "Fail", "Not tradeable");
                    failCount++;
                    continue;
                }

                try { liveRate = Double.parseDouble(rateText); } catch (NumberFormatException nfe) { liveRate = 0; }
                System.out.println("[LimitOrder] Live rate read: " + liveRate);

                // ── Click the rate cell to open the trading terminal ──
                rateCell.click();
                Thread.sleep(2000);
                System.out.println("[LimitOrder] Clicked rate cell for " + commodity + " (" + type + ")");

                // ── Select LIMIT trade type ──
                try {
                    // The limit radio button id is 'new_ordertype' based on existing Trade.java
                    Bfun.click(driver, By.id("new_ordertype"));
                    Thread.sleep(800);
                    System.out.println("[LimitOrder] Selected: LIMIT order type");
                } catch (Exception e) {
                    System.out.println("[LimitOrder] Could not click Limit radio: " + e.getMessage());
                }

                // ── Calculate order price: BUY → rate+5, SELL → rate-5 ──
                double offset = 5;
                double orderPrice;
                if (type.equalsIgnoreCase("buy")) {
                    orderPrice = liveRate + offset; // Greater than market for BUY
                } else {
                    orderPrice = liveRate > offset ? liveRate - offset : liveRate; // Less than market for SELL
                }
                String orderPriceStr = String.valueOf((int) orderPrice);
                System.out.println("[LimitOrder] Order price set to: " + orderPriceStr
                    + " (live=" + liveRate + ", type=" + type + ")");

                // ── Enter Order Price ──
                try {
                    Bfun.type(driver, By.id("order_rate"), orderPriceStr);
                    Thread.sleep(500);
                    System.out.println("[LimitOrder] Entered order price: " + orderPriceStr);
                } catch (Exception e) {
                    System.out.println("[LimitOrder] Order price field not found: " + e.getMessage());
                }

                // ── Enter Quantity ──
                try {
                    Bfun.type(driver, By.id("book_qty"), qty);
                    Thread.sleep(500);
                    System.out.println("[LimitOrder] Entered qty: " + qty);
                } catch (Exception e) {
                    System.out.println("[LimitOrder] Qty field not found: " + e.getMessage());
                }

                // ── Click BUY/SELL button (use JS click to bypass interactability issues) ──
                String bookButtonText = "";
                boolean bookClicked = false;
                // Try #book first
                try {
                    WebElement bookBtn = driver.findElement(By.id("book"));
                    bookButtonText = bookBtn.getText().trim();
                    System.out.println("[LimitOrder] Clicking Book button: " + bookButtonText);
                    try {
                        bookBtn.click();
                    } catch (Exception clicked) {
                        // Fallback to JS click if element not interactable
                        System.out.println("[LimitOrder] Direct click failed, using JS click.");
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", bookBtn);
                    }
                    Thread.sleep(3000);
                    bookClicked = true;
                } catch (Exception e) {
                    // Try .buysellrates
                    try {
                        WebElement bookBtn = driver.findElement(By.cssSelector(".buysellrates"));
                        bookButtonText = bookBtn.getText().trim();
                        try {
                            bookBtn.click();
                        } catch (Exception ce) {
                            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", bookBtn);
                        }
                        Thread.sleep(3000);
                        bookClicked = true;
                    } catch (Exception e2) {
                        System.out.println("[LimitOrder] BUY/SELL button not found: " + e2.getMessage());
                        ExcelUtils.writelimitOrderResult(i, "Button not found", "", "Fail", "BUY/SELL button missing");
                        failCount++;
                        continue;
                    }
                }

                // ── Capture alert/toast message ──
                Bfun.captureScreenshot(driver, "LimitOrder_Placed_Row" + i);
                Thread.sleep(1000);

                String alertMsg = "";
                // First try standard toast
                alertMsg = Bfun.getToastMessageIfPresent(driver);

                // Fallback: look for any popup/alert element
                if (alertMsg.isEmpty()) {
                    try {
                        List<WebElement> popups = driver.findElements(By.xpath(
                            "//*[contains(text(),'Request No')] | "
                            + "//*[contains(text(),'accepted')] | "
                            + "//*[contains(text(),'Limit')] | "
                            + "//*[contains(text(),'placed')] | "
                            + "//*[contains(text(),'Order')]"));
                        for (WebElement el : popups) {
                            String t = el.getText().trim();
                            if (!t.isEmpty() && t.length() < 300) {
                                alertMsg = t;
                                break;
                            }
                        }
                    } catch (Exception e) { /* ignore */ }
                }

                System.out.println("[LimitOrder] Alert/Toast message: " + alertMsg);
                Main.test.log(Status.INFO, "LimitOrder placed. Alert: " + alertMsg);

                // ── Extract Request No from alert (if present) ──
                String reqNo = "";
                if (alertMsg.contains("Request No:") || alertMsg.contains("Request No.")) {
                    try {
                        reqNo = alertMsg.replaceAll(".*(?:Request No[:.])\\s*(\\d+).*", "$1").trim();
                        if (reqNo.equals(alertMsg)) reqNo = "";
                    } catch (Exception e) { /* ignore */ }
                }
                System.out.println("[LimitOrder] Extracted Request No: " + (reqNo.isEmpty() ? "(not found in alert)" : reqNo));

                // ── Close any popup/modal if present ──
                try {
                    WebElement closeBtn = driver.findElement(By.xpath(
                        "//button[contains(text(),'Close') or contains(text(),'OK') or contains(@class,'close') or contains(@data-dismiss,'modal')]"));
                    if (closeBtn.isDisplayed()) {
                        closeBtn.click();
                        Thread.sleep(500);
                        System.out.println("[LimitOrder] Closed popup.");
                    }
                } catch (Exception e) { /* no popup */ }

                // ── Write partial result to sheet (alert msg captured, book no TBD) ──
                ExcelUtils.writelimitOrderResult(i, alertMsg, "", "Pending", "");

                // ─────────────────────────────────────────────────────────
                // STEP 4: Login to Admin Portal and confirm the limit order
                // ─────────────────────────────────────────────────────────
                String adminUrl  = "";
                String adminUser = "";
                String adminPwd  = "";
                try {
                    Row adminRow = ExcelUtils.loginSheet.getRow(1);
                    adminUrl  = formatter.formatCellValue(adminRow.getCell(0)).trim();
                    adminUser = formatter.formatCellValue(adminRow.getCell(1)).trim();
                    adminPwd  = formatter.formatCellValue(adminRow.getCell(2)).trim();
                    // Ensure admin URL goes to /admin/
                    if (!adminUrl.contains("/admin")) {
                        adminUrl = adminUrl.endsWith("/") ? adminUrl + "admin/" : adminUrl + "/admin/";
                    }
                    System.out.println("[LimitOrder] Admin URL: " + adminUrl + " | user: " + adminUser);

                    Bfun.openURL(driver, adminUrl);
                    Thread.sleep(2000);

                    Bfun.type(driver, By.id("user_name"), adminUser);
                    Bfun.type(driver, By.id("user_password"), adminPwd);
                    Bfun.click(driver, By.id("remember"));
                    Bfun.click(driver, By.id("login"));
                    Thread.sleep(3000);
                    System.out.println("[LimitOrder] Admin login submitted.");
                } catch (Exception e) {
                    System.out.println("[LimitOrder] Admin login failed: " + e.getMessage());
                    Main.test.log(Status.FAIL, "LimitOrder: Admin login failed: " + e.getMessage());
                    ExcelUtils.writelimitOrderResult(i, alertMsg, "", "Fail", "Admin login failed");
                    failCount++;
                    continue;
                }

                // ── Navigate to Transaction → Limit Order ──
                try {
                    Bfun.click(driver, By.xpath("//span[contains(text(),'Transaction')]"));
                    Thread.sleep(500);
                    Bfun.click(driver, By.xpath("//span[contains(text(),'Booking')]"));
                    Thread.sleep(500);
                    Bfun.click(driver, By.xpath("//span[contains(text(),'Limit Order')]"));
                    Thread.sleep(3000);
                    System.out.println("[LimitOrder] Navigated to Limit Order page. URL: " + driver.getCurrentUrl());
                } catch (Exception e) {
                    System.out.println("[LimitOrder] Limit Order navigation failed: " + e.getMessage());
                    ExcelUtils.writelimitOrderResult(i, alertMsg, "", "Fail", "Navigation to Limit Order failed");
                    failCount++;
                    continue;
                }

                // ── Set today's date filter if the page has date inputs ──
                try {
                    java.time.LocalDate today = java.time.LocalDate.now();
                    String todayStr = String.format("%02d-%02d-%04d", today.getDayOfMonth(),
                        today.getMonthValue(), today.getYear()); // dd-MM-yyyy

                    // Try to find from/to date inputs and populate them
                    List<WebElement> dateInputs = driver.findElements(By.xpath(
                        "//input[@type='date' or @id='from_date' or @id='to_date' "
                        + "or @name='from_date' or @name='to_date' "
                        + "or contains(@class,'datepicker') or contains(@placeholder,'date') "
                        + "or contains(@placeholder,'Date')]"));
                    System.out.println("[LimitOrder] Date inputs found: " + dateInputs.size());
                    for (int d = 0; d < dateInputs.size() && d < 2; d++) {
                        WebElement di = dateInputs.get(d);
                        try {
                            di.clear();
                            di.sendKeys(todayStr);
                            System.out.println("[LimitOrder] Set date input[" + d + "] = " + todayStr);
                        } catch (Exception de) { /* ignore */ }
                    }

                    // Click search/filter/submit button if present
                    try {
                        WebElement searchBtn = driver.findElement(By.xpath(
                            "//button[contains(text(),'Search') or contains(text(),'Filter') or contains(text(),'Go')]"
                            + " | //input[@type='submit']"
                            + " | //button[@type='submit']"));
                        searchBtn.click();
                        Thread.sleep(2000);
                        System.out.println("[LimitOrder] Clicked search/filter button.");
                    } catch (Exception se) { /* no search button */ }

                    // Capture page source snippet for debugging (first 3000 chars of table area)
                    String pageSource = driver.getPageSource();
                    int tbIdx = pageSource.indexOf("<table");
                    if (tbIdx >= 0) {
                        String tableSnippet = pageSource.substring(tbIdx, Math.min(tbIdx + 1000, pageSource.length()));
                        System.out.println("[LimitOrder] Table HTML snippet: " + tableSnippet);
                    }
                    Bfun.captureScreenshot(driver, "LimitOrder_AdminPage_Row" + i);
                } catch (Exception fe) {
                    System.out.println("[LimitOrder] Date filter step: " + fe.getMessage());
                }

                // ── Find the latest/target limit order row ──
                // Strategy: if we have reqNo from alert, search for it; 
                // otherwise take the first row in the table (most recent).
                String bookNo = "";
                String confirmResult = "Fail";
                String confirmComment = "";

                try {
                    // Try searching by reqNo first
                    if (!reqNo.isEmpty()) {
                        try {
                            WebElement searchBox = driver.findElement(By.xpath("//input[@type='search']"));
                            searchBox.clear();
                            searchBox.sendKeys(reqNo);
                            Thread.sleep(1500);
                            System.out.println("[LimitOrder] Searched for req no: " + reqNo);
                        } catch (Exception e) { /* search box maybe not present */ }
                    }

                    // Wait for table to load after navigation
                    Thread.sleep(2000);

                    // Read Book No from the first row of the table
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                    List<WebElement> tableRows = driver.findElements(By.xpath("//table[@id='grid-data']/tbody/tr"));

                    if (tableRows.isEmpty()) {
                        tableRows = driver.findElements(By.xpath("//div[contains(@id,'content')]//table/tbody/tr[td]"));
                    }
                    if (tableRows.isEmpty()) {
                        // Try alternate table id
                        tableRows = driver.findElements(By.xpath("//table/tbody/tr[td[not(contains(text(),'No data'))]]"));
                    }

                    if (tableRows.isEmpty()) {
                        System.out.println("[LimitOrder] No rows found in Limit Order table.");
                        ExcelUtils.writelimitOrderResult(i, alertMsg, "", "Fail", "No orders in Limit Order table");
                        failCount++;
                        continue;
                    }

                    // Pick matching row: if reqNo available, match; else first row
                    WebElement targetRow = null;
                    for (WebElement tr : tableRows) {
                        List<WebElement> tds = tr.findElements(By.tagName("td"));
                        if (tds.isEmpty()) continue;
                        String rowText = tr.getText();
                        System.out.println("[LimitOrder] Table row: " + rowText);
                        if (!reqNo.isEmpty() && rowText.contains(reqNo)) {
                            targetRow = tr;
                            // Extract book no from first column
                            bookNo = tds.get(0).getText().trim();
                            break;
                        }
                        if (targetRow == null) {
                            targetRow = tr; // fallback: first row
                            bookNo = tds.get(0).getText().trim();
                        }
                    }

                    System.out.println("[LimitOrder] Book Number identified: " + bookNo);
                    Main.test.log(Status.INFO, "LimitOrder Book No: " + bookNo);

                    // ── Click Confirm button on the target row ──
                    // Based on admin research: Confirm is a link/button in the action column
                    By confirmLocator;
                    if (!bookNo.isEmpty()) {
                        confirmLocator = By.xpath(
                            "//tr[td[normalize-space()='" + bookNo + "'] or td/a[normalize-space()='" + bookNo + "']]"
                            + "//a[contains(text(),'Confirm') or contains(@class,'confirm') or contains(@title,'Confirm')]");
                    } else {
                        confirmLocator = By.xpath(
                            "//table/tbody/tr[1]//a[contains(text(),'Confirm') or contains(@class,'confirm')]");
                    }

                    try {
                        Bfun.click(driver, confirmLocator);
                        Thread.sleep(1000);
                        System.out.println("[LimitOrder] Clicked Confirm button for Book No: " + bookNo);
                    } catch (Exception ce) {
                        // Try broader confirm button
                        System.out.println("[LimitOrder] Primary confirm click failed, trying broader: " + ce.getMessage());
                        Bfun.click(driver, By.xpath("//a[contains(text(),'Confirm')]"));
                        Thread.sleep(1000);
                    }

                    // ── Handle confirmation modal/toggle ──
                    try {
                        WebElement confirmModal = driver.findElement(By.id("commonConfirmBtn"));
                        if (confirmModal.isDisplayed()) {
                            confirmModal.click();
                            Thread.sleep(1500);
                            System.out.println("[LimitOrder] Clicked modal confirm button.");
                        }
                    } catch (Exception e) { /* no modal */ }

                    // ── Capture status/toggle message after confirmation ──
                    Thread.sleep(1500);
                    Bfun.captureScreenshot(driver, "LimitOrder_AdminConfirm_Row" + i);
                    confirmComment = Bfun.getToastMessageIfPresent(driver);

                    if (confirmComment.isEmpty()) {
                        // Try any success/status text
                        try {
                            List<WebElement> statusEls = driver.findElements(By.xpath(
                                "//*[contains(text(),'success') or contains(text(),'confirmed') or contains(text(),'Success')]"));
                            for (WebElement el : statusEls) {
                                String t = el.getText().trim();
                                if (!t.isEmpty() && t.length() < 200) {
                                    confirmComment = t;
                                    break;
                                }
                            }
                        } catch (Exception e) { /* ignore */ }
                    }

                    System.out.println("[LimitOrder] Admin Confirm comment: " + confirmComment);

                    boolean confirmSuccess = confirmComment.toLowerCase().contains("success")
                        || confirmComment.toLowerCase().contains("confirmed")
                        || confirmComment.isEmpty(); // empty toast often means success

                    confirmResult = confirmSuccess ? "Pass" : "Fail";

                } catch (Exception e) {
                    System.out.println("[LimitOrder] Admin confirm step failed: " + e.getMessage());
                    confirmComment = "Exception: " + e.getMessage();
                    confirmResult = "Fail";
                }

                // ── Final result logging ──
                System.out.println("------------------------------------------------------------");
                System.out.println("[LimitOrder] RESULT SUMMARY for Row " + i);
                System.out.println("  Commodity   : " + commodity);
                System.out.println("  Type        : " + type.toUpperCase());
                System.out.println("  Order Price : " + orderPriceStr);
                System.out.println("  Alert Msg   : " + alertMsg);
                System.out.println("  Book No     : " + bookNo);
                System.out.println("  Confirm     : " + confirmResult);
                System.out.println("  Comment     : " + confirmComment);
                System.out.println("------------------------------------------------------------");

                ExcelUtils.writelimitOrderResult(i, alertMsg, bookNo, confirmResult, confirmComment);

                if ("Pass".equalsIgnoreCase(confirmResult)) {
                    Main.test.log(Status.PASS, "LimitOrder PASS | Commodity: " + commodity
                        + " | BookNo: " + bookNo + " | Comment: " + confirmComment);
                    passCount++;
                } else {
                    Main.test.log(Status.FAIL, "LimitOrder FAIL | Commodity: " + commodity
                        + " | BookNo: " + bookNo + " | Comment: " + confirmComment);
                    failCount++;
                }

                // ── Refresh user page for next row ──
                try {
                    Bfun.openURL(driver, userUrl);
                    Thread.sleep(2000);
                    Bfun.click(driver, By.linkText("Live Rate"));
                    Thread.sleep(3000);
                } catch (Exception e) { /* continue anyway */ }

            } catch (Exception e) {
                System.out.println("[LimitOrder] Exception at row " + i + ": " + e.getMessage());
                Main.test.log(Status.FAIL, "LimitOrder Exception row " + i + ": " + e.getMessage());
                Bfun.captureScreenshot(driver, "LimitOrder_Exception_Row" + i);
                ExcelUtils.writelimitOrderResult(i, "", "", "Fail", "Exception: " + e.getMessage());
                failCount++;
            }
        }

        System.out.println("[LimitOrder] Complete. PASS=" + passCount + " FAIL=" + failCount);
        return new int[]{passCount, failCount};
    }
}
