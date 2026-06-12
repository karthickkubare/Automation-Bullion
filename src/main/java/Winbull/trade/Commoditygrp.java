package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.aventstack.extentreports.Status;

public class Commoditygrp {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        try {
            // ── Step 1: Wipe DataTables state BEFORE navigating ──────────────────
            // Only clear localStorage/sessionStorage — NOT cookies (deleting cookies logs out the session)
            try {
                ((org.openqa.selenium.JavascriptExecutor) driver)
                        .executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
            } catch (Exception ignored) {}

            // ── Step 2: Navigate to Commodity Group LISTING page ─────────────────
            Bfun.navigateMenu(driver, "Masters", "Commodity Group");
            Thread.sleep(2000);

            // ── Step 2b: Verify we are actually on the Commodity Group page ───────
            // Print the actual URL so we know what to check, then wait for DOM heading.
            System.out.println("[CommodityGrp] Current URL after navigation: " + driver.getCurrentUrl());
            try {
                new WebDriverWait(driver, java.time.Duration.ofSeconds(10)).until(
                    org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[self::h1 or self::h4 or self::li][contains(normalize-space(.),'Commodity Group')]")
                    )
                );
                System.out.println("[CommodityGrp] Page confirmed: Commodity Group listing loaded.");
            } catch (Exception e) {
                System.out.println("[CommodityGrp] WARNING: Could not confirm Commodity Group page. Retrying navigation...");
                System.out.println("[CommodityGrp] URL at retry: " + driver.getCurrentUrl());
                Bfun.navigateMenu(driver, "Masters", "Commodity Group");
                Thread.sleep(3000);
                System.out.println("[CommodityGrp] URL after retry: " + driver.getCurrentUrl());
            }

            // ── Step 3: Click Edit button on the listing row ─────────────────────
            boolean editClicked = false;
            String[] editXpaths = {
                "//a[contains(@class,'btn-success') and contains(normalize-space(.),'Edit')]",
                "//tbody/tr[1]//a[contains(normalize-space(.),'Edit')]",
                "//td[contains(@class,'action')]//a[contains(normalize-space(.),'Edit')]"
            };

            for (String xp : editXpaths) {
                try {
                    WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(5));
                    WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xp)));
                    System.out.println("[CommodityGrp] Clicking Edit via: " + xp);
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", editBtn);
                    Thread.sleep(2000);
                    editClicked = true;
                    break;
                } catch (Exception ignored) {}
            }

            if (!editClicked) {
                Main.test.log(Status.FAIL, "[CommodityGrp] Could not find Edit button on listing page.");
                return new int[]{0, 1};
            }

            Main.test.log(Status.INFO, "[CommodityGrp] Edit form opened. Configuring commodities...");

            // ── Step 5: Loop Excel rows and configure each commodity in the form ──
            int rows = ExcelUtils.comgrp.getLastRowNum();
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= rows; i++) {
                Row row = ExcelUtils.comgrp.getRow(i);
                if (row == null) continue;

                String excelCommodity = formatter.formatCellValue(row.getCell(1)).trim();
                String execu          = formatter.formatCellValue(row.getCell(2)).trim();

                if (!execu.equalsIgnoreCase("yes")) {
                    Main.test.log(Status.INFO, "Skipped: " + excelCommodity + " (exec=no)");
                    continue;
                }

                String buyValue      = formatter.formatCellValue(row.getCell(3));
                String sellValue     = formatter.formatCellValue(row.getCell(4));
                String diffTypeValue = formatter.formatCellValue(row.getCell(5));
                String prebuy        = formatter.formatCellValue(row.getCell(6));
                String presel        = formatter.formatCellValue(row.getCell(7));
                String tradeBuyValue = formatter.formatCellValue(row.getCell(8));
                String tradeSellValue= formatter.formatCellValue(row.getCell(9));
                String delday        = formatter.formatCellValue(row.getCell(10));

                System.out.println("[CommodityGrp] Configuring: " + excelCommodity);
                Main.test.log(Status.INFO, "Configuring: " + excelCommodity);

                Bfun.setCommodityValues(driver, "com_table", excelCommodity,
                        buyValue, sellValue, diffTypeValue,
                        tradeBuyValue, tradeSellValue, prebuy, presel, delday);

                passCount++;
            }

            // ── Step 6: Save form ─────────────────────────────────────────────────
            boolean saved = Bfun.clickSaveAndVerify(driver, "CommodityGrp_Update");
            Bfun.captureScreenshot(driver, "CommodityGrp_" + (saved ? "PASS" : "FAIL"));

            if (saved) {
                Main.test.log(Status.PASS, "Commodity Group form saved successfully.");
            } else {
                Main.test.log(Status.FAIL, "Commodity Group save failed or no confirmation received.");
                failCount++;
            }

        } catch (Exception e) {
            Main.test.log(Status.FAIL, "[CommodityGrp] Exception: " + e.getMessage());
            Bfun.captureScreenshot(driver, "CommodityGrp_EX");
            failCount++;
        }

        return new int[]{passCount, failCount};
    }
}
