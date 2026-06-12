package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.aventstack.extentreports.Status;

public class admininfo {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        String listingUrl = "";
        try {
            Row adminRow = ExcelUtils.loginSheet.getRow(1);
            String adminUrl = new org.apache.poi.ss.usermodel.DataFormatter().formatCellValue(adminRow.getCell(0)).trim();
            if (adminUrl.endsWith("/")) adminUrl = adminUrl.substring(0, adminUrl.length() - 1);
            if (!adminUrl.contains("/admin/index.php")) {
                adminUrl = adminUrl + "/admin/index.php";
            }
            listingUrl = adminUrl + "/C_admininfo/open_listingform";

            Bfun.click(driver, By.xpath("//span[contains(text(),'Settings')]"));
            Bfun.click(driver, By.xpath("//span[contains(text(),'Admin Information')]"));
            Thread.sleep(1000);
        } catch (Exception e) {
        }

        int rows = ExcelUtils.admininfoSheet == null ? 0 : ExcelUtils.admininfoSheet.getLastRowNum();
        System.out.println("AdminInfo: admininfoSheet rows=" + rows);

        for (int i = 1; i <= rows; i++) {
            Row row = ExcelUtils.admininfoSheet.getRow(i);
            if (row == null) {
                continue;
            }

            try {
                Bfun.refresh(driver);
                Thread.sleep(1000);

                DataFormatter formatter = new DataFormatter();
                String adminText = formatter.formatCellValue(row.getCell(1)).trim();
                String active = formatter.formatCellValue(row.getCell(2)).trim();
                String exec = formatter.formatCellValue(row.getCell(3)).trim();
                String add = formatter.formatCellValue(row.getCell(4)).trim();
                String edit = formatter.formatCellValue(row.getCell(5)).trim();
                String editAdminText = formatter.formatCellValue(row.getCell(6)).trim();
                String delete = formatter.formatCellValue(row.getCell(7)).trim();

                if (adminText.isEmpty()) {
                    continue;
                }
                if (!exec.equalsIgnoreCase("yes")) {
                    continue;
                }

                System.out.println("Processing AdminInfo row " + i + ": Text='" + adminText + "'");

                // ========== ADD ==========
                if (add.equalsIgnoreCase("yes")) {
                    Bfun.click(driver, By.xpath("//h4/a[contains(.,'Add')] | //h4/a"));
                    Thread.sleep(1500);

                    // Robust typing for Text
                    Bfun.type(driver, By.id("ai_text"), adminText);

                    // Set Active status
                    if (active.equalsIgnoreCase("yes")) {
                        Bfun.setRadioButton(driver, By.id("ai_active_yes"));
                    } else if (active.equalsIgnoreCase("no")) {
                        Bfun.setRadioButton(driver, By.id("ai_active_no"));
                    }

                    Bfun.click(driver, By.xpath("//button[normalize-space()='Save']"));

                    String toast = Bfun.getToastMessageIfPresent(driver);
                    Bfun.captureScreenshot(driver, "AdminInfo_Add_" + i);

                    if (toast.toLowerCase().contains("success") || toast.toLowerCase().contains("successfully") || toast.isEmpty()) {
                        Main.test.log(Status.PASS, "AdminInfo added: " + adminText);
                        ExcelUtils.writeadmininfoResult(i, "Pass", toast);
                        passCount++;
                        Thread.sleep(1000);
                    } else {
                        Main.test.log(Status.FAIL, "AdminInfo add fail: " + toast);
                        ExcelUtils.writeadmininfoResult(i, "Fail", toast);
                        failCount++;
                    }
                }

                if (edit.equalsIgnoreCase("yes")) {
                    driver.get(listingUrl);
                    Thread.sleep(2000);
                    Bfun.type(driver, By.xpath("//input[@type='search']"), adminText + "\n");
                    Thread.sleep(3000);

                    Bfun.click(driver, By.xpath("//tr[td[contains(.,'" + adminText + "')]]//a[contains(.,'Edit')] | //a[contains(.,'Edit')] | //a[contains(text(),'Edit')]"));
                    Thread.sleep(1500);

                    if (!editAdminText.isEmpty()) {
                        Bfun.type(driver, By.id("ai_text"), editAdminText);
                    }

                    Bfun.click(driver, By.xpath("//button[normalize-space()='Update'] | //button[normalize-space()='Save']"));

                    String toast = Bfun.getToastMessageIfPresent(driver);
                    Bfun.captureScreenshot(driver, "AdminInfo_Edit_" + i);

                    if (toast.toLowerCase().contains("success") || toast.toLowerCase().contains("successfully") || toast.isEmpty()) {
                        Main.test.log(Status.PASS, "AdminInfo edited: " + adminText + " -> " + editAdminText);
                        passCount++;
                        ExcelUtils.writeadmininfoResult(i, "Pass", toast);
                        Thread.sleep(1000);
                    } else {
                        Main.test.log(Status.FAIL, "AdminInfo edit fail: " + toast);
                        ExcelUtils.writeadmininfoResult(i, "Fail", toast);
                        failCount++;
                    }
                }

                // ========== DELETE ==========
                if (delete.equalsIgnoreCase("yes")) {
                    String textToFind = edit.equalsIgnoreCase("yes") ? editAdminText : adminText;
                    driver.get(listingUrl);
                    Thread.sleep(2000);
                    Bfun.type(driver, By.xpath("//input[@type='search']"), textToFind);
                    Thread.sleep(2000);

                    Bfun.click(driver, By.xpath("//tr[td[contains(.,'" + textToFind + "')]]//a[contains(.,'Delete')] | //a[contains(text(),'Delete')]"));
                    Thread.sleep(1000);
                    Bfun.click(driver, By.id("commonConfirmBtn"));

                    String toast = Bfun.getToastMessageIfPresent(driver);
                    Bfun.captureScreenshot(driver, "AdminInfo_Delete_" + i);

                    if (toast.toLowerCase().contains("success") || toast.toLowerCase().contains("successfully") || toast.isEmpty()) {
                        Main.test.log(Status.PASS, "AdminInfo deleted: " + textToFind);
                        ExcelUtils.writeadmininfoResult(i, "Pass", toast);
                        passCount++;
                        Thread.sleep(1000);
                    } else {
                        Main.test.log(Status.FAIL, "AdminInfo delete fail: " + toast);
                        ExcelUtils.writeadmininfoResult(i, "Fail", toast);
                        failCount++;
                    }
                }

            } catch (Exception e) {
                failCount++;
                System.out.println("Row " + i + " ERROR: " + e.getMessage());
                Main.test.log(Status.FAIL, "Error at row " + i + ": " + e.getMessage());
                ExcelUtils.writeadmininfoResult(i, "Fail", e.getMessage());
            }
        }
        return new int[]{passCount, failCount};
    }
}
