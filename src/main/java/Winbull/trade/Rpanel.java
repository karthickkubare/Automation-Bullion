package Winbull.trade;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class Rpanel {

    public static int[] execute(WebDriver driver) {
        System.out.println("Processing R-Panel module");
        int passCount = 0;
        int failCount = 0;

        try {
            // Wait for menu to be ready
            Thread.sleep(1000);
            
            // Navigate directly to the R-Panel URL based on Excel config
            org.apache.poi.ss.usermodel.Row adminRow = ExcelUtils.loginSheet.getRow(1);
            String adminUrl = new org.apache.poi.ss.usermodel.DataFormatter().formatCellValue(adminRow.getCell(0)).trim();
            if (adminUrl.endsWith("/")) adminUrl = adminUrl.substring(0, adminUrl.length() - 1);
            if (adminUrl.endsWith("admin")) {
                adminUrl = adminUrl + "/index.php";
            } else if (!adminUrl.contains("/index.php")) {
                adminUrl = adminUrl + "/admin/index.php";
            }
            String rpanelUrl = adminUrl + "/C_rpanel";
            driver.get(rpanelUrl);
            System.out.println("[Nav] Navigated directly to: " + rpanelUrl);
            Thread.sleep(5000); 
            System.out.println("[Nav] Current URL: " + driver.getCurrentUrl());

            // Take a screenshot of the opened R-Panel to verify its contents visually
            Bfun.captureScreenshot(driver, "Rpanel_Opened");

            // Verify Selling and Buying Rates in input fields
            java.util.List<String> dynamicCommodities = new java.util.ArrayList<>();
            org.apache.poi.ss.usermodel.DataFormatter formatter = new org.apache.poi.ss.usermodel.DataFormatter();

            // =================================================================
            // VERIFY R-COMMODITY TYPES ARE DISPLAYED ON R-PANEL
            // =================================================================
            if (ExcelUtils.RcomtypeSheet != null) {
                int rcomRows = ExcelUtils.RcomtypeSheet.getLastRowNum();
                for (int i = 1; i <= rcomRows; i++) {
                    org.apache.poi.ss.usermodel.Row row = ExcelUtils.RcomtypeSheet.getRow(i);
                    if (row != null) {
                        String rcomName = formatter.formatCellValue(row.getCell(1)).trim();
                        String active = formatter.formatCellValue(row.getCell(10)).trim();
                        String delete = formatter.formatCellValue(row.getCell(12)).trim();
                        
                        // If it was created, active, and not deleted
                        if (!rcomName.isEmpty() && active.equalsIgnoreCase("yes") && !delete.equalsIgnoreCase("yes")) {
                            boolean displayed = driver.findElements(By.xpath("//*[contains(normalize-space(text()),'" + rcomName + "')]")).size() > 0;
                            if (displayed) {
                                Main.test.log(Status.PASS, "Verified R-Panel Commodity Type is displayed: " + rcomName);
                                System.out.println("Verified R-Commodity Type displayed: " + rcomName);
                            } else {
                                Main.test.log(Status.FAIL, "R-Panel Commodity Type NOT displayed on R-Panel: " + rcomName);
                                System.out.println("NOT FOUND R-Commodity Type on R-Panel: " + rcomName);
                            }
                        }
                    }
                }
            }
            // =================================================================

            if (ExcelUtils.comgrp != null) {
                int rows = ExcelUtils.comgrp.getLastRowNum();
                for (int i = 1; i <= rows; i++) {
                    org.apache.poi.ss.usermodel.Row row = ExcelUtils.comgrp.getRow(i);
                    if (row != null) {
                        String excelCommodity = formatter.formatCellValue(row.getCell(1)).trim();
                        String execu = formatter.formatCellValue(row.getCell(2)).trim();
                        if (execu.equalsIgnoreCase("yes") && !excelCommodity.isEmpty()) {
                            dynamicCommodities.add(excelCommodity);
                        }
                    }
                }
            }
            String[] commodities = dynamicCommodities.toArray(new String[0]);
            boolean allPassed = true;
            for (String comm : commodities) {
                try {
                    org.openqa.selenium.WebElement sellRateInput = driver.findElement(By.id(comm + "_selling_rate"));
                    org.openqa.selenium.WebElement buyRateInput = driver.findElement(By.id(comm + "_buying_rate"));
                    
                    String sellRate = sellRateInput.getAttribute("value");
                    String buyRate = buyRateInput.getAttribute("value");
                    
                    System.out.println("Verifying " + comm + ": Sell=" + sellRate + ", Buy=" + buyRate);
                    
                    if (sellRate.isEmpty() || buyRate.isEmpty()) {
                        System.out.println("[Fail] Rates are empty for " + comm);
                        Main.test.log(Status.FAIL, comm + " rates are empty.");
                        allPassed = false;
                        continue;
                    }

                    boolean sellOk = checkRounding(sellRate);
                    boolean buyOk = checkRounding(buyRate);
                    
                    if (sellOk && buyOk) {
                        Main.test.log(Status.PASS, comm + " rates are correctly displayed and rounded (5 Ps).");
                    } else {
                        Main.test.log(Status.FAIL, comm + " rounding verification failed.");
                        allPassed = false;
                    }
                    
                } catch (org.openqa.selenium.NoSuchElementException e) {
                    System.out.println("Commodity " + comm + " not found in R-Panel.");
                    Main.test.log(Status.WARNING, comm + " not found in R-Panel.");
                }
            }

            if (allPassed) {
                passCount++;
            } else {
                failCount++;
            }

        } catch (Exception e) {
            Main.test.log(Status.FAIL, "[R-Panel] Execution failed: " + e.getMessage());
            System.out.println("[R-Panel] Execution failed: " + e.getMessage());
            Bfun.captureScreenshot(driver, "Rpanel_Error");
            failCount++;
        }

        return new int[]{passCount, failCount};
    }

    private static boolean checkRounding(String rateStr) {
        try {
            double rate = Double.parseDouble(rateStr);
            double decimals = Math.round((rate - Math.floor(rate)) * 100.0) / 100.0;
            double remainder = (decimals * 100) % 5;
            return Math.abs(remainder) < 0.001 || Math.abs(remainder - 5) < 0.001;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
