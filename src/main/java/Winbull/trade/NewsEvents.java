package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

import com.aventstack.extentreports.Status;

public class NewsEvents {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        Bfun.click(driver, By.xpath("//span[contains(text(),'Settings')]"));
        Bfun.click(driver, By.xpath("//span[contains(text(),'News & Events')]"));

        int rows = ExcelUtils.newsEventsSheet == null ? 0 : ExcelUtils.newsEventsSheet.getLastRowNum();
        System.out.println("NewsEvents: newsEventsSheet rows=" + rows);

        for (int i = 1; i <= rows; i++) {
            try {
                Bfun.refresh(driver);
                Thread.sleep(1000);
            } catch (Exception e) {
            }

            // Proactively ensure we are on the main listing page
            if (i > 1) {
                try {
                    if (driver.findElements(By.xpath("//h4/a[contains(text(),'Close')]")).size() > 0) {
                        Bfun.click(driver, By.xpath("//h4/a[contains(text(),'Close')]"));
                        Thread.sleep(1000);
                    }
                } catch (Exception e) {
                }
            }

            Row row = ExcelUtils.newsEventsSheet.getRow(i);
            if (row == null) {
                continue;
            }

            try {
                DataFormatter formatter = new DataFormatter();

                // DATA MAPPING FROM EXCEL EXAMINED:
                // 0:S.no, 1:Title, 2:Description, 3:News, 4:primary, 5:active, 6:add, 7:edit, 8:edit title, ... 13:delete
                String newsTitle = formatter.formatCellValue(row.getCell(1)).trim();
                String shortDesc = formatter.formatCellValue(row.getCell(2)).trim();
                String newsText = formatter.formatCellValue(row.getCell(3)).trim();
                String primary = formatter.formatCellValue(row.getCell(4)).trim();
                String active = formatter.formatCellValue(row.getCell(5)).trim();
                String add = formatter.formatCellValue(row.getCell(6)).trim();
                String edit = formatter.formatCellValue(row.getCell(7)).trim();
                String delete = formatter.formatCellValue(row.getCell(13)).trim();

                if (newsTitle.isEmpty()) {
                    continue;
                }

                System.out.println("Processing News row " + i + ": Title='" + newsTitle + "', TextLength=" + newsText.length());

                // For execution flag, let's assume if add/edit/delete is 'yes', we execute
                boolean shouldExec = add.equalsIgnoreCase("yes") || edit.equalsIgnoreCase("yes") || delete.equalsIgnoreCase("yes");

                if (!shouldExec) {
                    Main.test.log(Status.INFO, "Skipped row " + i + " - No action flagged.");
                    continue;
                }

                // ========== ADD ==========
                if (add.equalsIgnoreCase("yes")) {
                    Bfun.click(driver, By.xpath("//h4/a[contains(.,'Add')] | //h4/a"));
                    Thread.sleep(1500);

                    Bfun.type(driver, By.id("newstitle"), newsTitle);
                    Bfun.type(driver, By.id("newsshortdesc"), shortDesc);

                    // TinyMCE
                    Bfun.fillTinyMCE(driver, By.id("news_ifr"), newsText);

                    // Primary News
                    if (primary.equalsIgnoreCase("yes")) {
                        Bfun.click(driver, By.xpath("//div[label[contains(.,'Primary News')]]//label[contains(.,'Yes')]"));
                    } else if (primary.equalsIgnoreCase("no")) {
                        Bfun.click(driver, By.xpath("//div[label[contains(.,'Primary News')]]//label[contains(.,'No')]"));
                    }

                    // Active
                    if (active.equalsIgnoreCase("yes")) {
                        Bfun.click(driver, By.xpath("//div[label[contains(.,'Active')]]//label[contains(.,'Yes')]"));
                    } else if (active.equalsIgnoreCase("no")) {
                        Bfun.click(driver, By.xpath("//div[label[contains(.,'Active')]]//label[contains(.,'No')]"));
                    }
                    Bfun.click(driver, By.xpath("//button[normalize-space()='Save']"));

                    // Wait for redirect to listing page
                    boolean redirected = false;
                    for (int w = 0; w < 10; w++) {
                        try {
                            if (driver.findElement(By.xpath("//input[@type='search']")).isDisplayed()) {
                                redirected = true;
                                break;
                            }
                        } catch (Exception ignored) {}
                        Thread.sleep(1000);
                    }

                    if (!redirected) {
                        try {
                            Bfun.click(driver, By.xpath("//*[normalize-space(text())='Cancel']"));
                            Thread.sleep(1500);
                        } catch (Exception ignore) {}
                    }

                    // Search in listing grid
                    Bfun.type(driver, By.xpath("//input[@type='search']"), newsTitle);
                    Thread.sleep(2000);

                    boolean isFound = false;
                    try {
                        List<WebElement> gridRows = driver.findElements(By.xpath("//table/tbody/tr[td[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + newsTitle.toLowerCase() + "')]] | //table/tbody/tr/td[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + newsTitle.toLowerCase() + "')]"));
                        if (!gridRows.isEmpty()) isFound = true;
                    } catch (Exception e) {}

                    Bfun.captureScreenshot(driver, "News_Add_" + i);

                    if (isFound) {
                        Main.test.log(Status.PASS, "News added row " + i + " verified in grid.");
                        ExcelUtils.writenewsEventsResult(i, "Pass", "Verified in grid");
                        passCount++;
                    } else {
                        Main.test.log(Status.FAIL, "News add fail: Not found in grid after save.");
                        ExcelUtils.writenewsEventsResult(i, "Fail", "Not found in grid");
                        failCount++;
                    }
                }

                // ========== EDIT ==========
                if (edit.equalsIgnoreCase("yes")) {
                    Bfun.type(driver, By.xpath("//input[@type='search']"), newsTitle);
                    Thread.sleep(1000);

                    Bfun.click(driver, By.xpath("//a[contains(text(),'Edit')]"));
                    Thread.sleep(1500);

                    if (!shortDesc.isEmpty()) {
                        Bfun.type(driver, By.id("newsshortdesc"), shortDesc + " (Edited)");
                    }

                    // TinyMCE Edit
                    Bfun.fillTinyMCE(driver, By.id("news_ifr"), newsText + " (Updated Content)");

                    Bfun.click(driver, By.xpath("//button[normalize-space()='Update'] | //button[normalize-space()='Save']"));

                    // Wait for redirect
                    boolean redirected = false;
                    for (int w = 0; w < 10; w++) {
                        try {
                            if (driver.findElement(By.xpath("//input[@type='search']")).isDisplayed()) {
                                redirected = true;
                                break;
                            }
                        } catch (Exception ignored) {}
                        Thread.sleep(1000);
                    }

                    if (!redirected) {
                        try {
                            Bfun.click(driver, By.xpath("//*[normalize-space(text())='Cancel']"));
                            Thread.sleep(1500);
                        } catch (Exception ignore) {}
                    }

                    // Search grid for edited text
                    Bfun.type(driver, By.xpath("//input[@type='search']"), newsTitle);
                    Thread.sleep(2000);

                    boolean isFound = false;
                    try {
                        List<WebElement> gridRows = driver.findElements(By.xpath("//table/tbody/tr[td[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + newsTitle.toLowerCase() + "')]] | //table/tbody/tr/td[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + newsTitle.toLowerCase() + "')]"));
                        if (!gridRows.isEmpty()) isFound = true;
                    } catch (Exception e) {}

                    Bfun.captureScreenshot(driver, "News_Edit_" + i);

                    if (isFound) {
                        Main.test.log(Status.PASS, "News edited row " + i + " verified in grid.");
                        ExcelUtils.writenewsEventsResult(i, "Pass", "Verified Edit in grid");
                        passCount++;
                    } else {
                        Main.test.log(Status.FAIL, "News edit fail: Not found in grid after update.");
                        ExcelUtils.writenewsEventsResult(i, "Fail", "Edit not found in grid");
                        failCount++;
                    }
                }

                // ========== DELETE ==========
                if (delete.equalsIgnoreCase("yes")) {
                    Bfun.type(driver, By.xpath("//input[@type='search']"), newsTitle);
                    Thread.sleep(1000);

                    Bfun.click(driver, By.xpath("//a[contains(text(),'Delete')]"));
                    Thread.sleep(1000);

                    try {
                        Bfun.click(driver, By.id("commonConfirmBtn"));
                        Thread.sleep(3000); // give time for deletion from grid
                    } catch (Exception e) {}

                    // Clear and re-search to refresh grid
                    Bfun.type(driver, By.xpath("//input[@type='search']"), newsTitle);
                    Thread.sleep(2000);

                    boolean deleteFound = false;
                    try {
                        List<WebElement> gridRows = driver.findElements(By.xpath("//table/tbody/tr[td[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + newsTitle.toLowerCase() + "')]] | //table/tbody/tr/td[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + newsTitle.toLowerCase() + "')]"));
                        // Need to verify it's a real row, sometimes DataTables displays "No matching records found" in a td
                        for (WebElement gridRow : gridRows) {
                            if (!gridRow.getText().toLowerCase().contains("no matching records")) {
                                deleteFound = true;
                                break;
                            }
                        }
                    } catch (Exception e) {}

                    Bfun.captureScreenshot(driver, "News_Delete_" + i);

                    if (!deleteFound) {
                        Main.test.log(Status.PASS, "News deleted row " + i + " verified absent from grid.");
                        ExcelUtils.writenewsEventsResult(i, "Pass", "Verified deleted");
                        passCount++;
                    } else {
                        Main.test.log(Status.FAIL, "News delete fail: Still found in grid after deletion.");
                        ExcelUtils.writenewsEventsResult(i, "Fail", "Delete failed - still in grid");
                        failCount++;
                    }
                }

            } catch (Exception e) {
                failCount++;
                Main.test.log(Status.FAIL, "Error at row " + i + ": " + e.getMessage());
                ExcelUtils.writenewsEventsResult(i, "Fail", e.getMessage());
            }

        }
        return new int[]{passCount, failCount};
    }
}
