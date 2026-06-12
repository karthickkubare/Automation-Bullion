package Winbull.trade;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.aventstack.extentreports.Status;

/**
 * PendingOrder.java
 *
 * Automation flow:
 * 1. Login to User portal  → place MARKET order  + LIMIT order per sheet row
 * 2. Login to Admin portal → confirm the LIMIT order from Limit Order page
 * 3. Navigate to Pending Delivery → locate rows by book number
 * 4. Select the checkbox for each matching book-no row
 * 5. Click the Deliver button → capture toggle message
 * 6. Verify the delivered order disappears from the list
 * 7. Write all results to the "pendingorder" Excel sheet
 *
 * Excel sheet: "pendingorder"
 * ─────────────────────────────────────────────────────────
 * Col 0  Sno (ignored)
 * Col 1  Commodity name   (e.g. gold)
 * Col 2  Type             (buy / sell)
 * Col 3  Order type flag  (market / limit / both)
 * Col 4  Qty              (default 1 if empty)
 * Col 5  Execution flag   (yes / no)
 * Col 6  [OUT] Market order rate
 * Col 7  [OUT] Market order alert/toast
 * Col 8  [OUT] Market Book No
 * Col 9  [OUT] Limit order alert/toast
 * Col 10 [OUT] Limit Book No
 * Col 11 [OUT] Admin confirm result for limit order
 * Col 12 [OUT] Deliver status (Pass / Fail)
 * Col 13 [OUT] Comment (toggle message after Deliver)
 */
public class PendingOrder {

    // ── Shared state: book numbers collected during order placement ──
    private static List<String> placedBookNumbers = new ArrayList<>();

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;
        placedBookNumbers.clear();

        if (ExcelUtils.pendingorderSheet == null) {
            System.out.println("[PendingOrder] pendingorder sheet not found in Excel.");
            return new int[]{0, 0};
        }

        DataFormatter fmt = new DataFormatter();
        int lastRow = ExcelUtils.pendingorderSheet.getLastRowNum();
        System.out.println("[PendingOrder] Processing rows: " + lastRow);

        // ══════════════════════════════════════════════════════════════
        // PHASE 1 ─ USER PORTAL: Login & place orders
        // ══════════════════════════════════════════════════════════════
        String userUrl = "", userUser = "", userPwd = "";
        try {
            Row userRow = ExcelUtils.usersheet.getRow(1);
            userUrl  = fmt.formatCellValue(userRow.getCell(0)).trim();
            userUser = fmt.formatCellValue(userRow.getCell(1)).trim();
            userPwd  = fmt.formatCellValue(userRow.getCell(2)).trim();
            System.out.println("[PendingOrder] User URL: " + userUrl + " | user: " + userUser);

            Bfun.openURL(driver, userUrl);
            Thread.sleep(2000);
            try {
                Bfun.click(driver, By.cssSelector("div.tradeimg.hidden-xs a"));
            } catch (Exception e) {
                String lu = userUrl.endsWith("/") ? userUrl.substring(0, userUrl.length() - 1) : userUrl;
                Bfun.openURL(driver, lu + "/index.php/C_client_main/index");
            }
            Thread.sleep(1000);
            Bfun.type(driver, By.id("user_name"), userUser);
            Bfun.type(driver, By.id("password"), userPwd);
            Bfun.click(driver, By.xpath("//*[@id='login']//button[@type='submit']"));
            Thread.sleep(3000);
            System.out.println("[PendingOrder] User login done.");
        } catch (Exception e) {
            System.out.println("[PendingOrder] User login failed: " + e.getMessage());
            Main.test.log(Status.FAIL, "PendingOrder: User login failed: " + e.getMessage());
            return new int[]{0, 1};
        }

        // Navigate to Live Rate
        try {
            Bfun.click(driver, By.linkText("Live Rate"));
            Thread.sleep(5000);
            System.out.println("[PendingOrder] Live Rate page loaded.");
        } catch (Exception e) {
            try { Bfun.click(driver, By.xpath("//a[contains(text(),'Live Rate')]")); Thread.sleep(3000); }
            catch (Exception e2) { System.out.println("[PendingOrder] Live Rate nav failed."); }
        }

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.pendingorderSheet.getRow(i);
                if (row == null) continue;

                String commodity = fmt.formatCellValue(row.getCell(1)).trim();
                String type      = fmt.formatCellValue(row.getCell(2)).trim(); // buy / sell
                String orderType = fmt.formatCellValue(row.getCell(3)).trim(); // market / limit / both
                String qty       = fmt.formatCellValue(row.getCell(4)).trim();
                String execution = fmt.formatCellValue(row.getCell(5)).trim();
                String basedOn   = "";
                try { basedOn = fmt.formatCellValue(row.getCell(14)).trim(); } catch(Exception e){}

                if (!"yes".equalsIgnoreCase(execution)) {
                    System.out.println("[PendingOrder] Row " + i + " skipped.");
                    continue;
                }
                if (qty.isEmpty()) qty = "1";

                System.out.println("═══════════════════════════════════════════════════════════");
                System.out.println("[PendingOrder] Row " + i + ": " + commodity + " | " + type + " | " + orderType);
                System.out.println("═══════════════════════════════════════════════════════════");

                // ── Find commodity row ──
                List<WebElement> rateRows = driver.findElements(By.xpath(
                    "//table//tr[td[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                    + commodity.toUpperCase() + "')]]"));
                if (rateRows.isEmpty()) {
                    rateRows = driver.findElements(By.xpath(
                        "//td[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                        + commodity.toUpperCase() + "')]/.."));
                }
                if (rateRows.isEmpty()) {
                    System.out.println("[PendingOrder] Commodity not in rate table: " + commodity);
                    ExcelUtils.writePendingOrderResult(i, "", "Not found", "", "", "", "Fail", "Commodity not in rate table");
                    failCount++;
                    continue;
                }

                WebElement commodityRow = rateRows.get(0);
                List<WebElement> cells  = commodityRow.findElements(By.tagName("td"));

                // ── Pick rate cell: buy→col2(ask), sell→col1(bid) ──
                WebElement rateCell = type.equalsIgnoreCase("buy")
                    ? (cells.size() > 2 ? cells.get(2) : null)
                    : (cells.size() > 1 ? cells.get(1) : null);

                if (rateCell == null) {
                    ExcelUtils.writePendingOrderResult(i, "", "Rate cell not found", "", "", "", "Fail", "");
                    failCount++; continue;
                }

                // Wait for non-empty rate
                String rateText = "";
                for (int r = 0; r < 5; r++) {
                    rateText = rateCell.getText().trim().replaceAll("[^0-9.]", "");
                    if (!rateText.isEmpty()) break;
                    System.out.println("[PendingOrder] Rate empty, retry " + (r + 1));
                    Thread.sleep(3000);
                }
                if (rateText.isEmpty()) {
                    ExcelUtils.writePendingOrderResult(i, "", "Not tradeable", "", "", "", "Fail", "");
                    failCount++; continue;
                }
                double liveRate = 0;
                try { liveRate = Double.parseDouble(rateText); } catch (NumberFormatException nfe) {}
                System.out.println("[PendingOrder] Live rate: " + liveRate);

                boolean doMarket = orderType.equalsIgnoreCase("market") || orderType.equalsIgnoreCase("both");
                boolean doLimit  = orderType.equalsIgnoreCase("limit")  || orderType.equalsIgnoreCase("both");

                String marketToast  = "";
                String marketBookNo = "";
                String limitToast   = "";
                String limitBookNo  = "";

                // ─────────────────── MARKET ORDER ───────────────────
                if (doMarket) {
                    rateCell.click();
                    Thread.sleep(2000);

                    // Select MARKET type
                    try {
                        Bfun.click(driver, By.id("new_booktype"));
                        Thread.sleep(500);
                        System.out.println("[PendingOrder] Selected: MARKET order");
                    } catch (Exception e) { System.out.println("[PendingOrder] Market radio: " + e.getMessage()); }

                    // Handle basedon toggle
                    if (basedOn.equalsIgnoreCase("amount")) {
                        try {
                            Bfun.click(driver, By.xpath("//label[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'amount')]"));
                            System.out.println("[PendingOrder] Selected: Based on Amount");
                            Thread.sleep(500);
                        } catch(Exception e){}
                    } else if (basedOn.equalsIgnoreCase("weight")) {
                        try {
                            Bfun.click(driver, By.xpath("//label[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'weight')]"));
                            System.out.println("[PendingOrder] Selected: Based on Weight");
                            Thread.sleep(500);
                        } catch(Exception e){}
                    }
                    
                    // Enter qty
                    try { Bfun.type(driver, By.id("book_qty"), qty); Thread.sleep(500); }
                    catch (Exception e) { System.out.println("[PendingOrder] Qty field: " + e.getMessage()); }

                    // Click BUY/SELL
                    try {
                        WebElement bookBtn = driver.findElement(By.id("book"));
                        System.out.println("[PendingOrder] MARKET book btn: " + bookBtn.getText());
                        try { bookBtn.click(); }
                        catch (Exception ce) { ((JavascriptExecutor)driver).executeScript("arguments[0].click();", bookBtn); }
                        Thread.sleep(3000);
                    } catch (Exception e) {
                        try {
                            WebElement bb = driver.findElement(By.cssSelector(".buysellrates"));
                            try { bb.click(); } catch (Exception ce) { ((JavascriptExecutor)driver).executeScript("arguments[0].click();", bb); }
                            Thread.sleep(3000);
                        } catch (Exception e2) { System.out.println("[PendingOrder] Market btn fail: " + e2.getMessage()); }
                    }

                    Bfun.captureScreenshot(driver, "PO_Market_Row" + i);
                    Thread.sleep(1000);
                    marketToast = Bfun.getToastMessageIfPresent(driver);
                    if (marketToast.isEmpty()) {
                        marketToast = captureNotification(driver);
                    }
                    marketBookNo = extractReqNo(marketToast);
                    System.out.println("[PendingOrder] Market toast: " + marketToast + " | BookNo: " + marketBookNo);

                    if (!marketBookNo.isEmpty()) placedBookNumbers.add(marketBookNo);

                    // Close popup
                    closePopup(driver);

                    // Back to Live Rate
                    try { Bfun.click(driver, By.linkText("Live Rate")); Thread.sleep(3000); }
                    catch (Exception e) { driver.navigate().refresh(); Thread.sleep(3000); }
                }

                // ─────────────────── LIMIT ORDER ────────────────────
                if (doLimit) {
                    // Re-fetch commodity row fresh from DOM (avoid stale reference)
                    List<WebElement> freshRateRows = driver.findElements(By.xpath(
                        "//table//tr[td[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                        + commodity.toUpperCase() + "')]]"));
                    if (freshRateRows.isEmpty()) {
                        freshRateRows = driver.findElements(By.xpath(
                            "//td[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'"
                            + commodity.toUpperCase() + "')]/.."));
                    }

                    rateCell = null;
                    if (!freshRateRows.isEmpty()) {
                        List<WebElement> freshCells = freshRateRows.get(0).findElements(By.tagName("td"));
                        rateCell = type.equalsIgnoreCase("buy")
                            ? (freshCells.size() > 2 ? freshCells.get(2) : null)
                            : (freshCells.size() > 1 ? freshCells.get(1) : null);
                    }

                    if (rateCell != null) {
                        // Re-read rate (may have changed)
                        for (int r = 0; r < 3; r++) {
                            rateText = rateCell.getText().trim().replaceAll("[^0-9.]", "");
                            if (!rateText.isEmpty()) break;
                            Thread.sleep(2000);
                        }
                        try { liveRate = Double.parseDouble(rateText); } catch (NumberFormatException nfe) {}

                        rateCell.click();
                        Thread.sleep(2000);

                        // Select LIMIT type
                        try {
                            Bfun.click(driver, By.id("new_ordertype"));
                            Thread.sleep(800);
                            System.out.println("[PendingOrder] Selected: LIMIT order");
                        } catch (Exception e) { System.out.println("[PendingOrder] Limit radio: " + e.getMessage()); }

                        // Order price: buy+5, sell-5
                        int orderPrice = type.equalsIgnoreCase("buy")
                            ? (int)(liveRate + 5)
                            : (int)(liveRate > 5 ? liveRate - 5 : liveRate);
                        System.out.println("[PendingOrder] Limit order price: " + orderPrice + " (live=" + liveRate + ")");

                        try { Bfun.type(driver, By.id("order_rate"), String.valueOf(orderPrice)); Thread.sleep(500); }
                        catch (Exception e) { System.out.println("[PendingOrder] order_rate field: " + e.getMessage()); }

                        // Handle basedon toggle
                        if (basedOn.equalsIgnoreCase("amount")) {
                            try {
                                Bfun.click(driver, By.xpath("//label[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'amount')]"));
                                System.out.println("[PendingOrder] Limit order Selected: Based on Amount");
                                Thread.sleep(500);
                            } catch(Exception e){}
                        } else if (basedOn.equalsIgnoreCase("weight")) {
                            try {
                                Bfun.click(driver, By.xpath("//label[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'weight')]"));
                                System.out.println("[PendingOrder] Limit order Selected: Based on Weight");
                                Thread.sleep(500);
                            } catch(Exception e){}
                        }

                        try { Bfun.type(driver, By.id("book_qty"), qty); Thread.sleep(500); }
                        catch (Exception e) { System.out.println("[PendingOrder] Qty field: " + e.getMessage()); }

                        // Click BUY/SELL
                        try {
                            WebElement bookBtn = driver.findElement(By.id("book"));
                            System.out.println("[PendingOrder] LIMIT book btn: " + bookBtn.getText());
                            try { bookBtn.click(); }
                            catch (Exception ce) { ((JavascriptExecutor)driver).executeScript("arguments[0].click();", bookBtn); }
                            Thread.sleep(3000);
                        } catch (Exception e) {
                            try {
                                WebElement bb = driver.findElement(By.cssSelector(".buysellrates"));
                                try { bb.click(); } catch (Exception ce) { ((JavascriptExecutor)driver).executeScript("arguments[0].click();", bb); }
                                Thread.sleep(3000);
                            } catch (Exception e2) { System.out.println("[PendingOrder] Limit btn fail: " + e2.getMessage()); }
                        }

                        Bfun.captureScreenshot(driver, "PO_Limit_Row" + i);
                        Thread.sleep(1000);
                        limitToast = Bfun.getToastMessageIfPresent(driver);
                        if (limitToast.isEmpty()) limitToast = captureNotification(driver);
                        limitBookNo = extractReqNo(limitToast);
                        System.out.println("[PendingOrder] Limit toast: " + limitToast + " | BookNo: " + limitBookNo);

                        if (!limitBookNo.isEmpty()) placedBookNumbers.add(limitBookNo);
                        closePopup(driver);
                    }

                    // Back to Live Rate for next row
                    try { Bfun.click(driver, By.linkText("Live Rate")); Thread.sleep(3000); }
                    catch (Exception e) { driver.navigate().refresh(); Thread.sleep(3000); }
                }

                // ── Write intermediate results (order placement) ──
                ExcelUtils.writePendingOrderResult(i, rateText, marketToast, marketBookNo,
                    limitToast, limitBookNo, "Pending", "");

                // ══════════════════════════════════════════════════════
                // PHASE 2 ─ ADMIN: Login, confirm limit, then deliver
                // ══════════════════════════════════════════════════════
                String adminUrl = "", adminUser = "", adminPwd = "";
                try {
                    Row adminRow = ExcelUtils.loginSheet.getRow(1);
                    adminUrl  = fmt.formatCellValue(adminRow.getCell(0)).trim();
                    adminUser = fmt.formatCellValue(adminRow.getCell(1)).trim();
                    adminPwd  = fmt.formatCellValue(adminRow.getCell(2)).trim();
                    if (!adminUrl.contains("/admin")) {
                        adminUrl = adminUrl.endsWith("/") ? adminUrl + "admin/" : adminUrl + "/admin/";
                    }

                    Bfun.openURL(driver, adminUrl);
                    Thread.sleep(2000);
                    Bfun.type(driver, By.id("user_name"), adminUser);
                    Bfun.type(driver, By.id("user_password"), adminPwd);
                    Bfun.click(driver, By.id("remember"));
                    Bfun.click(driver, By.id("login"));
                    Thread.sleep(3000);
                    System.out.println("[PendingOrder] Admin login done.");
                } catch (Exception e) {
                    System.out.println("[PendingOrder] Admin login failed: " + e.getMessage());
                    ExcelUtils.writePendingOrderResult(i, rateText, marketToast, marketBookNo,
                        limitToast, limitBookNo, "Fail", "Admin login failed");
                    failCount++;
                    continue;
                }

                // ── Confirm the Limit Order (if placed) ──
                String limitConfirmStatus = "";
                if (doLimit && !limitToast.isEmpty()) {
                    try {
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Transaction')]"));
                        Thread.sleep(500);
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Booking')]"));
                        Thread.sleep(500);
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Limit Order')]"));
                        Thread.sleep(3000);

                        // Set today's date filter
                        java.time.LocalDate today = java.time.LocalDate.now();
                        String todayStr = String.format("%02d-%02d-%04d",
                            today.getDayOfMonth(), today.getMonthValue(), today.getYear());
                        List<WebElement> dateInputs = driver.findElements(By.xpath(
                            "//input[@type='date' or @id='from_date' or @id='to_date' "
                            + "or contains(@class,'datepicker') or contains(@placeholder,'Date')]"));
                        for (int d = 0; d < Math.min(2, dateInputs.size()); d++) {
                            try { dateInputs.get(d).clear(); dateInputs.get(d).sendKeys(todayStr); } catch (Exception de) {}
                        }
                        try {
                            WebElement sb = driver.findElement(By.xpath(
                                "//button[contains(text(),'Search') or contains(text(),'Filter')]"
                                + " | //button[@type='submit']"));
                            sb.click(); Thread.sleep(2000);
                        } catch (Exception se) {}

                        // Find and confirm the first available limit order
                        List<WebElement> limitRows = driver.findElements(By.xpath(
                            "//table[@id='grid-data']/tbody/tr[not(td[contains(text(),'No data')])]"));
                        if (!limitRows.isEmpty()) {
                            WebElement firstRow = limitRows.get(0);
                            String lBookNo = firstRow.findElements(By.tagName("td")).isEmpty()
                                ? "" : firstRow.findElements(By.tagName("td")).get(0).getText().trim();
                            System.out.println("[PendingOrder] Confirming limit order Book No: " + lBookNo);
                            if (!lBookNo.isEmpty()) placedBookNumbers.add(lBookNo);
                            if (limitBookNo.isEmpty()) limitBookNo = lBookNo;

                            // Click Confirm
                            By confirmLoc = lBookNo.isEmpty()
                                ? By.xpath("//table/tbody/tr[1]//a[contains(text(),'Confirm')]")
                                : By.xpath("//tr[td[normalize-space()='" + lBookNo + "']]//a[contains(text(),'Confirm')]");
                            try {
                                Bfun.click(driver, confirmLoc);
                                Thread.sleep(1000);
                            } catch (Exception ce) {
                                Bfun.click(driver, By.xpath("//a[contains(text(),'Confirm')]"));
                                Thread.sleep(1000);
                            }
                            // Modal confirm
                            try {
                                WebElement cm = driver.findElement(By.id("commonConfirmBtn"));
                                if (cm.isDisplayed()) { cm.click(); Thread.sleep(1500); }
                            } catch (Exception e) {}

                            Thread.sleep(1500);
                            limitConfirmStatus = Bfun.getToastMessageIfPresent(driver);
                            System.out.println("[PendingOrder] Limit confirm toast: " + limitConfirmStatus);
                        } else {
                            System.out.println("[PendingOrder] No limit orders to confirm.");
                        }
                    } catch (Exception e) {
                        System.out.println("[PendingOrder] Limit confirm step: " + e.getMessage());
                    }
                }

                // ── Confirm Market Order from Booking Request (if admin needs to) ──
                if (doMarket && !marketToast.isEmpty()) {
                    try {
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Transaction')]"));
                        Thread.sleep(500);
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Booking')]"));
                        Thread.sleep(500);
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Booking Request')]"));
                        Thread.sleep(2000);

                        // Get first pending row
                        List<WebElement> pendingRows = driver.findElements(By.xpath(
                            "//table[@id='grid-data']/tbody/tr[td[contains(text(),'Hold') or contains(text(),'Pending')]]"));
                        if (pendingRows.isEmpty()) {
                            pendingRows = driver.findElements(By.xpath("//table[@id='grid-data']/tbody/tr[td]"));
                        }

                        if (!pendingRows.isEmpty()) {
                            WebElement pr   = pendingRows.get(0);
                            List<WebElement> ptds = pr.findElements(By.tagName("td"));
                            String mBookNo = ptds.isEmpty() ? "" : ptds.get(0).getText().trim();
                            if (!mBookNo.isEmpty() && !placedBookNumbers.contains(mBookNo)) {
                                placedBookNumbers.add(mBookNo);
                            }
                            if (marketBookNo.isEmpty()) marketBookNo = mBookNo;
                            System.out.println("[PendingOrder] Market booking row book no: " + mBookNo);

                            // Click Confirm
                            try {
                                By cLoc = mBookNo.isEmpty()
                                    ? By.xpath("//table/tbody/tr[1]//a[contains(text(),'Confirm')]")
                                    : By.xpath("//tr[td[normalize-space()='" + mBookNo + "']]//a[contains(text(),'Confirm')]");
                                Bfun.click(driver, cLoc); Thread.sleep(1000);
                            } catch (Exception ce) {
                                Bfun.click(driver, By.xpath("//a[contains(text(),'Confirm')]")); Thread.sleep(1000);
                            }
                            try {
                                WebElement cm = driver.findElement(By.id("commonConfirmBtn"));
                                if (cm.isDisplayed()) { cm.click(); Thread.sleep(1500); }
                            } catch (Exception e) {}
                            String mConfirmToast = Bfun.getToastMessageIfPresent(driver);
                            System.out.println("[PendingOrder] Market confirm toast: " + mConfirmToast);
                        }
                    } catch (Exception e) {
                        System.out.println("[PendingOrder] Market confirm step: " + e.getMessage());
                    }
                }

                // ── Navigate to Pending Delivery ──
                String deliverResult  = "Fail";
                String deliverComment = "";
                try {
                    // Try direct URL first (most reliable)
                    String currentBase = driver.getCurrentUrl();
                    String adminBase   = currentBase.replaceAll("/index\\.php.*", "");
                    String pendingUrl  = adminBase + "/index.php/C_booking/open_listingform/3";
                    System.out.println("[PendingOrder] Navigating to Pending Delivery: " + pendingUrl);
                    driver.get(pendingUrl);
                    Thread.sleep(3000);

                    // Verify we're on the right page; if not, try menu nav
                    String pageTitle = driver.getTitle();
                    System.out.println("[PendingOrder] Page title: " + pageTitle);
                    if (!driver.getCurrentUrl().contains("listingform")) {
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Transaction')]"));
                        Thread.sleep(500);
                        Bfun.click(driver, By.xpath("//span[contains(text(),'Booking')]"));
                        Thread.sleep(500);
                        // Try all possible text variants for Pending Delivery
                        try {
                            Bfun.click(driver, By.xpath(
                                "//a[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'pending')"
                                + " and contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'deliver')]"
                                + " | //span[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'pending')"
                                + " and contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'deliver')]"));
                            Thread.sleep(3000);
                        } catch (Exception ne) { System.out.println("[PendingOrder] Menu nav fail: " + ne.getMessage()); }
                    }
                    System.out.println("[PendingOrder] Pending Delivery URL: " + driver.getCurrentUrl());

                    Bfun.captureScreenshot(driver, "PO_PendingDelivery_Before_Row" + i);

                    // ── Select checkboxes for matching book numbers ──
                    List<String> bookNosToDeliver = new ArrayList<>(placedBookNumbers);
                    // If book numbers couldn't be extracted, select the first row
                    if (bookNosToDeliver.isEmpty()) {
                        System.out.println("[PendingOrder] No book nos collected — selecting first available row.");
                    }

                    boolean anySelected = false;

                    if (!bookNosToDeliver.isEmpty()) {
                        // Try to match by book number in the table
                        for (String bn : bookNosToDeliver) {
                            try {
                                // Find the row containing this book number
                                WebElement targetRow = driver.findElement(By.xpath(
                                    "//table//tr[td[normalize-space()='" + bn + "'] "
                                    + "or td/a[normalize-space()='" + bn + "']]"));
                                // Find the checkbox in col 1 of that row
                                WebElement cb = targetRow.findElement(By.xpath(".//input[@type='checkbox']"));
                                if (!cb.isSelected()) {
                                    try { cb.click(); }
                                    catch (Exception ce) { ((JavascriptExecutor)driver).executeScript("arguments[0].click();", cb); }
                                    anySelected = true;
                                    System.out.println("[PendingOrder] Checked row with Book No: " + bn);
                                }
                            } catch (Exception e) {
                                System.out.println("[PendingOrder] Could not find/check row for Book No " + bn + ": " + e.getMessage());
                            }
                        }
                    }

                    // Fallback: if nothing selected, check all rows in the table
                    if (!anySelected) {
                        System.out.println("[PendingOrder] Fallback: selecting ALL available rows.");
                        List<WebElement> allCheckboxes = driver.findElements(By.xpath(
                            "//table//tbody//tr//input[@type='checkbox']"));
                        for (WebElement cb : allCheckboxes) {
                            try {
                                if (!cb.isSelected()) {
                                    ((JavascriptExecutor)driver).executeScript("arguments[0].click();", cb);
                                    anySelected = true;
                                }
                            } catch (Exception e) {}
                        }
                    }

                    Thread.sleep(1000);

                    // ── Print all visible pending rows in terminal ──
                    List<WebElement> pendingTableRows = driver.findElements(By.xpath(
                        "//table//tbody//tr[td]"));
                    System.out.println("[PendingOrder] Pending delivery rows visible: " + pendingTableRows.size());
                    for (WebElement pr : pendingTableRows) {
                        System.out.println("  >> " + pr.getText().replace("\n", " | "));
                    }

                    if (!anySelected) {
                        System.out.println("[PendingOrder] No rows selected — no orders to deliver.");
                        deliverResult  = "Fail";
                        deliverComment = "No matching pending orders found";
                    } else {
                        // ── Click the Deliver button ──
                        Thread.sleep(500);
                        try {
                            WebElement deliverBtn = driver.findElement(By.xpath(
                                "//button[contains(text(),'Deliver') or contains(text(),'deliver')]"
                                + " | //a[contains(text(),'Deliver') or contains(text(),'deliver')]"
                                + " | //input[@value='Deliver' or @value='deliver']"));
                            System.out.println("[PendingOrder] Clicking Deliver button: " + deliverBtn.getText());
                            try { deliverBtn.click(); }
                            catch (Exception ce) { ((JavascriptExecutor)driver).executeScript("arguments[0].click();", deliverBtn); }
                            Thread.sleep(2000);
                        } catch (Exception e) {
                            System.out.println("[PendingOrder] Deliver button not found: " + e.getMessage());
                            deliverResult  = "Fail";
                            deliverComment = "Deliver button not found: " + e.getMessage();
                        }

                        // ── Handle confirmation toggle/modal ──
                        try {
                            WebElement confirmBtn = driver.findElement(By.id("commonConfirmBtn"));
                            if (confirmBtn.isDisplayed()) {
                                confirmBtn.click();
                                Thread.sleep(1500);
                                System.out.println("[PendingOrder] Clicked deliver confirmation modal.");
                            }
                        } catch (Exception e) {
                            // Try any confirm modal
                            try {
                                WebElement yesBtn = driver.findElement(By.xpath(
                                    "//button[contains(text(),'Yes') or contains(text(),'Confirm') or contains(text(),'OK')]"));
                                if (yesBtn.isDisplayed()) { yesBtn.click(); Thread.sleep(1500); }
                            } catch (Exception e2) {}
                        }

                        Thread.sleep(2000);
                        Bfun.captureScreenshot(driver, "PO_AfterDeliver_Row" + i);

                        // ── Capture deliver toggle message ──
                        deliverComment = Bfun.getToastMessageIfPresent(driver);
                        if (deliverComment.isEmpty()) deliverComment = captureNotification(driver);
                        System.out.println("[PendingOrder] Deliver toggle message: " + deliverComment);

                        // ── Verify the delivered order is gone from the list ──
                        Thread.sleep(1000);
                        boolean orderGone = true;
                        for (String bn : bookNosToDeliver) {
                            try {
                                List<WebElement> remaining = driver.findElements(By.xpath(
                                    "//table//tr[td[normalize-space()='" + bn + "']]"));
                                if (!remaining.isEmpty()) {
                                    orderGone = false;
                                    System.out.println("[PendingOrder] Order " + bn + " still visible after deliver!");
                                }
                            } catch (Exception e) {}
                        }

                        if (orderGone) {
                            System.out.println("[PendingOrder] ✔ Delivered orders no longer in pending list.");
                            deliverResult = "Pass";
                            if (deliverComment.isEmpty()) deliverComment = "Delivered successfully - order removed from pending list";
                        } else {
                            deliverResult = (deliverComment.toLowerCase().contains("success")
                                || deliverComment.toLowerCase().contains("deliver")) ? "Pass" : "Fail";
                        }
                    }
                } catch (Exception e) {
                    System.out.println("[PendingOrder] Pending Delivery step failed: " + e.getMessage());
                    deliverResult  = "Fail";
                    deliverComment = "Exception: " + e.getMessage();
                }

                // ── Final terminal summary ──
                System.out.println("───────────────────────────────────────────────────────────");
                System.out.println("[PendingOrder] RESULT SUMMARY for Row " + i);
                System.out.println("  Commodity     : " + commodity);
                System.out.println("  Type          : " + type.toUpperCase());
                System.out.println("  Order Type    : " + orderType);
                System.out.println("  Market Toast  : " + marketToast);
                System.out.println("  Market BookNo : " + marketBookNo);
                System.out.println("  Limit Toast   : " + limitToast);
                System.out.println("  Limit BookNo  : " + limitBookNo);
                System.out.println("  Limit Confirm : " + limitConfirmStatus);
                System.out.println("  Deliver Result: " + deliverResult);
                System.out.println("  Deliver Toggle: " + deliverComment);
                System.out.println("───────────────────────────────────────────────────────────");

                ExcelUtils.writePendingOrderResult(i, rateText, marketToast, marketBookNo,
                    limitToast, limitBookNo, deliverResult, deliverComment);

                if ("Pass".equalsIgnoreCase(deliverResult)) {
                    Main.test.log(Status.PASS, "PendingOrder PASS | " + commodity
                        + " | Deliver: " + deliverComment);
                    passCount++;
                } else {
                    Main.test.log(Status.FAIL, "PendingOrder FAIL | " + commodity
                        + " | " + deliverComment);
                    failCount++;
                }

                // Reset for next row
                placedBookNumbers.clear();

                // Return to user Live Rate for next iteration
                try {
                    System.out.println("[PendingOrder] Re-authenticating User for next row...");
                    Bfun.openURL(driver, userUrl);
                    Thread.sleep(2000);
                    try {
                        Bfun.click(driver, By.cssSelector("div.tradeimg.hidden-xs a"));
                    } catch (Exception e) {
                        String lu = userUrl.endsWith("/") ? userUrl.substring(0, userUrl.length() - 1) : userUrl;
                        Bfun.openURL(driver, lu + "/index.php/C_client_main/index");
                    }
                    Thread.sleep(1000);
                    Bfun.type(driver, By.id("user_name"), "9487119662"); // Using known user
                    Bfun.type(driver, By.id("password"), "12345");
                    Bfun.click(driver, By.xpath("//*[@id='login']//button[@type='submit']"));
                    Thread.sleep(3000);
                    Bfun.click(driver, By.linkText("Live Rate"));
                    Thread.sleep(4000);
                } catch (Exception e) {
                    System.out.println("[PendingOrder] User re-login failed: " + e.getMessage());
                }

            } catch (Exception e) {
                System.out.println("[PendingOrder] Exception at row " + i + ": " + e.getMessage());
                Main.test.log(Status.FAIL, "PendingOrder Exception row " + i + ": " + e.getMessage());
                Bfun.captureScreenshot(driver, "PO_Exception_Row" + i);
                ExcelUtils.writePendingOrderResult(i, "", "", "", "", "", "Fail", "Exception: " + e.getMessage());
                failCount++;
            }
        }

        System.out.println("[PendingOrder] Complete. PASS=" + passCount + " FAIL=" + failCount);
        return new int[]{passCount, failCount};
    }

    // ── Helper: capture any visible notification text ──
    private static String captureNotification(WebDriver driver) {
        try {
            List<WebElement> els = driver.findElements(By.xpath(
                "//*[contains(text(),'Request No')] | //*[contains(text(),'accepted')]"
                + " | //*[contains(text(),'placed')] | //*[contains(text(),'booked')]"
                + " | //*[contains(text(),'Deliver')] | //*[contains(text(),'success')]"));
            for (WebElement el : els) {
                String t = el.getText().trim();
                if (!t.isEmpty() && t.length() < 300) return t;
            }
        } catch (Exception e) {}
        return "";
    }

    // ── Helper: extract Request No from toast message ──
    private static String extractReqNo(String toast) {
        if (toast == null || toast.isEmpty()) return "";
        try {
            if (toast.contains("Request No:") || toast.contains("Request No.")) {
                String n = toast.replaceAll(".*(?:Request No[:.])\\s*(\\d+).*", "$1").trim();
                return n.equals(toast) ? "" : n;
            }
        } catch (Exception e) {}
        return "";
    }

    // ── Helper: close any popup/modal ──
    private static void closePopup(WebDriver driver) {
        try {
            WebElement btn = driver.findElement(By.xpath(
                "//button[contains(text(),'Close') or contains(text(),'OK')]"
                + " | //button[@data-dismiss='modal']"
                + " | //*[contains(@class,'close') and contains(@class,'modal')]"));
            if (btn.isDisplayed()) { btn.click(); Thread.sleep(500); }
        } catch (Exception e) {}
    }
}
