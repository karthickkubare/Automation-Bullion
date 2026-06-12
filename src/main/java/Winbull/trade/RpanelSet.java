package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import com.aventstack.extentreports.Status;

public class RpanelSet {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        // R-Panel is a top-level sidebar link on this portal (not under Settings)
        try {
            Bfun.click(driver, By.xpath("//*[@id='sidebar']/ul[1]/li[6]/ul/li[2]/a/span"));
            Thread.sleep(1500);
            System.out.println("[Nav] R-Panel (top-level)");
        } catch (Exception navEx) {
            Main.test.log(Status.FAIL, "[RpanelSet] Navigation failed: " + navEx.getMessage());
            System.out.println("[RpanelSet] Navigation failed: " + navEx.getMessage());
            return new int[]{0, 1};
        }

        int rows = ExcelUtils.rpanelsetSheet == null ? 0
                : ExcelUtils.rpanelsetSheet.getLastRowNum();
        System.out.println("RpanelSet: rpanelsetSheet rows=" + rows);

        for (int i = 1; i <= rows; i++) {

            Row row = ExcelUtils.rpanelsetSheet.getRow(i);
            if (row == null) {
                continue;
            }

            try {
                DataFormatter fmt = new DataFormatter();

                String goldWeight = fmt.formatCellValue(row.getCell(1)).trim();
                String silverWeight = fmt.formatCellValue(row.getCell(2)).trim();
                String goldRoundOff = fmt.formatCellValue(row.getCell(3)).trim();
                String silverRoundOff = fmt.formatCellValue(row.getCell(4)).trim();
                String exec = fmt.formatCellValue(row.getCell(5)).trim();

                if (!exec.equalsIgnoreCase("yes")) {
                    Main.test.log(Status.INFO, "Skipped row " + i + " - exec=" + exec);
                    continue;
                }

                System.out.println("Processing RpanelSet: GoldWeight=" + goldWeight
                        + " | SilverWeight=" + silverWeight
                        + " | GoldRoundOff=" + goldRoundOff
                        + " | SilverRoundOff=" + silverRoundOff);

                // ── Gold Weight (first text/number input on page) ──────────
                if (!goldWeight.isEmpty()) {
                    try {
                        WebElement el = driver.findElement(By.xpath(
                                "(//input[@type='text' or @type='number'])[1]"));
                        el.clear();
                        el.sendKeys(goldWeight);
                        Thread.sleep(400);
                    } catch (Exception ex) {
                        Utils.BugReporter.reportFailure("Gold Weight", "input[1]", ex.getMessage(), driver);
                    }
                }

                // ── Silver Weight (second text/number input) ───────────────
                if (!silverWeight.isEmpty()) {
                    try {
                        WebElement el = driver.findElement(By.xpath(
                                "(//input[@type='text' or @type='number'])[2]"));
                        el.clear();
                        el.sendKeys(silverWeight);
                        Thread.sleep(400);
                    } catch (Exception ex) {
                        Utils.BugReporter.reportFailure("Silver Weight", "input[2]", ex.getMessage(), driver);
                    }
                }

                // ── Gold Round Off (first <select>) ────────────────────────
                if (!goldRoundOff.isEmpty()) {
                    try {
                        Select sel = new Select(driver.findElement(By.xpath("(//select)[1]")));
                        // Try case-insensitive match against visible text
                        boolean matched = false;
                        for (WebElement opt : sel.getOptions()) {
                            if (opt.getText().trim().equalsIgnoreCase(goldRoundOff)) {
                                sel.selectByVisibleText(opt.getText().trim());
                                matched = true;
                                break;
                            }
                        }
                        if (!matched) {
                            // partial match
                            for (WebElement opt : sel.getOptions()) {
                                if (opt.getText().trim().toLowerCase()
                                        .contains(goldRoundOff.toLowerCase())) {
                                    sel.selectByVisibleText(opt.getText().trim());
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (!matched) {
                            System.out.println("[RpanelSet] Gold RoundOff option '" + goldRoundOff
                                    + "' not found. Available: " + sel.getOptions().stream()
                                            .map(o -> o.getText().trim()).reduce(", ", String::concat));
                        }
                        Thread.sleep(400);
                    } catch (Exception ex) {
                        Utils.BugReporter.reportFailure("Gold RoundOff", "select[1]", ex.getMessage(), driver);
                    }
                }

                // ── Silver Round Off (second <select>) ────────────────────
                if (!silverRoundOff.isEmpty()) {
                    try {
                        Select sel = new Select(driver.findElement(By.xpath("(//select)[2]")));
                        boolean matched = false;
                        for (WebElement opt : sel.getOptions()) {
                            if (opt.getText().trim().equalsIgnoreCase(silverRoundOff)) {
                                sel.selectByVisibleText(opt.getText().trim());
                                matched = true;
                                break;
                            }
                        }
                        if (!matched) {
                            for (WebElement opt : sel.getOptions()) {
                                if (opt.getText().trim().toLowerCase()
                                        .contains(silverRoundOff.toLowerCase())) {
                                    sel.selectByVisibleText(opt.getText().trim());
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (!matched) {
                            System.out.println("[RpanelSet] Silver RoundOff option '" + silverRoundOff
                                    + "' not found. Available: " + sel.getOptions().stream()
                                            .map(o -> o.getText().trim()).reduce(", ", String::concat));
                        }
                        Thread.sleep(400);
                    } catch (Exception ex) {
                        Utils.BugReporter.reportFailure("Silver RoundOff", "select[2]", ex.getMessage(), driver);
                    }
                }

                // ── Save & Verify ─────────────────────────────────────────
                boolean saved = Bfun.clickSaveAndVerify(driver, "RpanelSet_Row_" + i);
                Bfun.captureScreenshot(driver, "RpanelSet_Row_" + i);

                if (saved) {
                    Main.test.log(Status.PASS, "R-Panel Settings updated: GoldWeight=" + goldWeight
                            + " | SilverWeight=" + silverWeight
                            + " | GoldRoundOff=" + goldRoundOff
                            + " | SilverRoundOff=" + silverRoundOff);
                    ExcelUtils.writerpanelsetResult(i, "Pass", "");
                    passCount++;
                } else {
                    Main.test.log(Status.FAIL, "R-Panel Settings update did not confirm for row " + i);
                    ExcelUtils.writerpanelsetResult(i, "Fail", "No success toast");
                    failCount++;
                }

            } catch (Exception e) {
                System.out.println("RpanelSet Error row " + i + ": " + e.getMessage());
                Main.test.log(Status.FAIL, "Exception at row " + i + ": " + e.getMessage());
                Bfun.captureScreenshot(driver, "RpanelSet_Failed_" + i);
                ExcelUtils.writerpanelsetResult(i, "Fail", e.getMessage());
                failCount++;
                // Recovery: go back to R-Panel
                try {
                    Bfun.click(driver, By.xpath(
                            "//*[self::span or self::a][contains(normalize-space(text()),'R-Panel')]"));
                    Thread.sleep(1000);
                } catch (Exception ignore) {
                }
            }
        }

        return new int[]{passCount, failCount};
    }
}
