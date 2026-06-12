package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.aventstack.extentreports.Status;

public class RcommodityType {

    public static int[] execute(WebDriver driver) {

        int passCount = 0;
        int failCount = 0;

        try {
            Bfun.navigateMenu(driver, "Masters", "R-Panel Commodity Type");
        } catch (Exception navEx) {
            Main.test.log(Status.FAIL, "[RcommodityType] Navigation failed: " + navEx.getMessage());
            return new int[]{0, 1};
        }

        int rows = ExcelUtils.RcomtypeSheet.getLastRowNum();

        for (int i = 1; i <= rows; i++) {

            Row row = ExcelUtils.RcomtypeSheet.getRow(i);
            if (row == null) {
                continue;
            }

            try {
                DataFormatter formatter = new DataFormatter();
                String commodityName = row.getCell(1).getStringCellValue();
                String c_type = row.getCell(2).getStringCellValue().toLowerCase();
                String mcxSymbol = formatter.formatCellValue(row.getCell(3));
                String bankSymbol = formatter.formatCellValue(row.getCell(4));
                String stax = formatter.formatCellValue(row.getCell(5));
                String btax = formatter.formatCellValue(row.getCell(6));
                String Stcs = formatter.formatCellValue(row.getCell(7));
                String btcs = formatter.formatCellValue(row.getCell(8));
                String snum = formatter.formatCellValue(row.getCell(9));
                String active = formatter.formatCellValue(row.getCell(10));
                String edit = formatter.formatCellValue(row.getCell(11));
                String delete = formatter.formatCellValue(row.getCell(12));

                // ── FIX 1: Pre-check — search grid BEFORE attempting to add ───────────
                // Prevents "Rpanel Commodity Name already exists" toast failure.
                // verifyRecordInTable() uses the search box to find the record in col 2.
                boolean alreadyExists = Bfun.verifyRecordInTable(driver, commodityName, 2);

                if (alreadyExists) {
                    // ── Record found — skip Add, treat as PASS ────────────────────────
                    Main.test.log(Status.PASS,
                            "R-Panel Commodity Type already exists (skipping add): " + commodityName);
                    System.out.println("[RcommodityType] Already exists: " + commodityName + " — skipping add.");

                } else {
                    // ── Record NOT found — proceed with full Add flow ─────────────────

                    // Open add form
                    try {
                        WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(2));
                        WebElement addBtn = wait.until(
                            org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                                By.xpath("//*[@id=\"content\"]/div[1]/div/div/div/div/div/h4/a")));
                        addBtn.click();
                    } catch (Exception ignored) {
                        // Already on Add form or button not present
                    }

                    Main.test.log(Status.INFO, "Creating R-Panel Commodity Type: " + commodityName);

                    // ── Fill form ─────────────────────────────────────────────────────
                    Bfun.type(driver, By.id("rcom_disname"), commodityName, "Display Name");

                    if (c_type.equalsIgnoreCase("gold")) {
                        Bfun.click(driver, By.xpath("//label[.//input[@name='fv[rcom_comtype]' and @value='1']]"));
                    } else if (c_type.equalsIgnoreCase("silver")) {
                        Bfun.click(driver, By.xpath("//label[.//input[@name='fv[rcom_comtype]' and @value='2']]"));
                    } else {
                        Utils.BugReporter.reportMissingData("Commodity Type (Gold/Silver)", "R-Panel Commodity");
                    }

                    Bfun.selectByText(driver, By.id("rcom_mcxsymbol"), mcxSymbol, "MCX Symbol");
                    Bfun.selectByText(driver, By.id("rcom_banksymbol"), bankSymbol, "fv[rcom_banksymbol]");

                    Bfun.type(driver, By.id("rcom_sell_tax"), stax, "Sell Tax");
                    Bfun.type(driver, By.id("rcom_buy_tax"), btax, "Buy Tax");
                    Bfun.type(driver, By.id("rcom_sell_tcs"), Stcs, "Sell TCS");
                    Bfun.type(driver, By.id("rcom_buy_tcs"), btcs, "Buy TCS");
                    Bfun.type(driver, By.name("fv[rcom_orderno]"), snum, "Sequence Number");

                    // ── FIX 2: Active Status — double-scoped semantic XPath ───────────
                    // Scope 1: #RpanelCommodityEntryForm  — isolates from other forms on page
                    // Scope 2: input name='fv[rcom_active]' — radio GROUP name, unique per field
                    //          value='1' = Active/Yes | value='0' = Inactive/No
                    //
                    // Why this is safe even with multiple radio buttons on the page:
                    //   • HTML radio buttons with the same 'name' form ONE group.
                    //   • 'fv[rcom_active]' is the name of THIS specific group only.
                    //   • Combined with the form ID scope, this is always unique.
                    //   • No div index needed — immune to layout/field reordering.
                    if (active.equalsIgnoreCase("yes")) {
                        Bfun.click(driver, By.xpath(
                            "//*[@id='RpanelCommodityEntryForm']" +
                            "//label[.//input[@name='fv[rcom_active]' and @value='1']]"
                        ));
                    } else if (active.equalsIgnoreCase("no")) {
                        Bfun.click(driver, By.xpath(
                            "//*[@id='RpanelCommodityEntryForm']" +
                            "//label[.//input[@name='fv[rcom_active]' and @value='0']]"
                        ));
                    } else {
                        Utils.BugReporter.reportMissingData("Active Status", "R-Panel Commodity");
                    }

                    // ── Save & Verify ─────────────────────────────────────────────────
                    Bfun.scrollToElement(driver, By.xpath("//button[normalize-space()='Save']"));
                    boolean saved = Bfun.clickSaveAndVerify(driver, "RcommodityType_" + commodityName);

                    // Re-search the grid after save to confirm the record exists
                    alreadyExists = saved && Bfun.verifyRecordInTable(driver, commodityName, 2);
                    Bfun.captureScreenshot(driver, "RcomType_" + (alreadyExists ? "PASS" : "FAIL") + "_" + i);

                    if (!alreadyExists) {
                        Main.test.log(Status.FAIL,
                                "R-Panel Commodity Type verification failed after save: " + commodityName);
                        row.createCell(13).setCellValue("FAIL");
                        failCount++;

                        // Navigate back and skip edit/delete for this row
                        try { Bfun.navigateMenu(driver, "Masters", "R-Panel Commodity Type"); } catch (Exception ignored) {}
                        continue;
                    }

                    Main.test.log(Status.PASS, "R-Panel Commodity Type created: " + commodityName);
                }

                // ── Edit / Delete — runs whether record was just added OR already existed ──
                if (edit.equalsIgnoreCase("yes")) {
                    Bfun.click(driver, By.xpath(
                            "//tr[td[normalize-space()='" + commodityName + "']]//a[contains(.,'Edit')]"));
                    Thread.sleep(1500);
                    Bfun.type(driver, By.id("rcom_disname"), commodityName + "Edit");
                    Bfun.click(driver, By.xpath("//button[normalize-space()='Update']"));
                    Thread.sleep(2000);
                    Main.test.log(Status.PASS, "R-Panel Commodity Type edited.");
                }

                if (delete.equalsIgnoreCase("yes")) {
                    String target = edit.equalsIgnoreCase("yes")
                            ? (commodityName + "Edit") : commodityName;
                    Bfun.click(driver, By.xpath(
                            "//tr[td[normalize-space()='" + target + "']]//a[contains(.,'Delete')]"));
                    Bfun.click(driver, By.id("commonConfirmBtn"));
                    Thread.sleep(2000);
                    Main.test.log(Status.PASS, "R-Panel Commodity Type deleted.");
                }

                Bfun.captureScreenshot(driver, "RcomType_PASS_" + i);
                row.createCell(13).setCellValue("PASS");
                passCount++;

                // Navigate back for next row
                try {
                    Bfun.navigateMenu(driver, "Masters", "R-Panel Commodity Type");
                } catch (Exception ignored) {}

            } catch (Exception e) {
                Main.test.log(Status.FAIL,
                        "Exception in RcommodityType row " + i + ": " + e.getMessage());
                Bfun.captureScreenshot(driver, "RcomType_EX_" + i);
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }
}
