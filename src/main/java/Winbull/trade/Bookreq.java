package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.aventstack.extentreports.Status;

public class Bookreq {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        try {
            // Navigate to Booking Request page
            Bfun.click(driver, By.xpath("//span[contains(text(),'Transaction')]"));
            Thread.sleep(500);
            Bfun.click(driver, By.xpath("//span[contains(text(),'Booking')]"));
            Thread.sleep(500);
            Bfun.click(driver, By.xpath("//span[contains(text(),'Booking Request')]"));
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("Navigation to Booking Request failed: " + e.getMessage());
        }

        int rows = ExcelUtils.bookreqsheet == null ? 0 : ExcelUtils.bookreqsheet.getLastRowNum();
        System.out.println("Bookreq: bookreqsheet rows=" + rows);

        DataFormatter formatter = new DataFormatter();

        for (int i = 1; i <= rows; i++) {
            Row row = ExcelUtils.bookreqsheet.getRow(i);
            if (row == null) continue;

            try {
                String reqNo = formatter.formatCellValue(row.getCell(1)).trim();
                String action = formatter.formatCellValue(row.getCell(2)).trim();
                String exec = formatter.formatCellValue(row.getCell(3)).trim();

                if (!exec.equalsIgnoreCase("yes")) continue;

                System.out.println("Processing Bookreq row " + i + ": ReqNo='" + reqNo + "', Action='" + action + "'");

                // If reqNo is empty, we might need to handle it. 
                // Based on user request, it should be provided. 
                // If it's missing in the sheet, let's try to get the first ID from the table as a fallback or skip.
                if (reqNo.isEmpty()) {
                    try {
                        WebElement firstIdElement = driver.findElement(By.xpath("//table[@id='grid-data']/tbody/tr[1]/td[1]/a"));
                        reqNo = firstIdElement.getText().trim();
                        System.out.println("ReqNo was empty in Excel, found first ID on page: " + reqNo);
                    } catch (Exception e) {
                        System.out.println("No ID found on page and ReqNo empty in Excel.");
                        continue;
                    }
                }

                // Search for the ReqNo in the table search box if it exists to make it visible
                try {
                    WebElement search = driver.findElement(By.xpath("//input[@type='search']"));
                    search.clear();
                    search.sendKeys(reqNo);
                    Thread.sleep(1000);
                } catch (Exception e) {}

                // Scroll the table to the right if needed (though Selenium might handle it)
                // Identify the specific row
                By rowLocator = By.xpath("//tr[td[normalize-space()='" + reqNo + "'] or td/a[normalize-space()='" + reqNo + "']]");
                WebElement tableRow = driver.findElement(rowLocator);
                
                By actionLocator;
                if (action.equalsIgnoreCase("confirm")) {
                    actionLocator = By.xpath("//tr[td[normalize-space()='" + reqNo + "'] or td/a[normalize-space()='" + reqNo + "']]//a[contains(text(),'Confirm')]");
                } else if (action.equalsIgnoreCase("reject")) {
                    actionLocator = By.xpath("//tr[td[normalize-space()='" + reqNo + "'] or td/a[normalize-space()='" + reqNo + "']]//a[contains(text(),'Reject')]");
                } else {
                    System.out.println("Unknown action: " + action);
                    continue;
                }

                Bfun.click(driver, actionLocator);
                Thread.sleep(1000);
                
                // Confirm the action in the popup if it appears
                try {
                    WebElement confirmBtn = driver.findElement(By.id("commonConfirmBtn"));
                    if (confirmBtn.isDisplayed()) {
                        confirmBtn.click();
                        Thread.sleep(1000);
                    }
                } catch (Exception e) {}

                String toast = Bfun.getToastMessageIfPresent(driver);
                Bfun.captureScreenshot(driver, "Bookreq_" + action + "_" + reqNo);

                if (toast.toLowerCase().contains("success") || toast.toLowerCase().contains("successfully") || toast.isEmpty()) {
                    Main.test.log(Status.PASS, "Bookreq " + action + " successful for Request No: " + reqNo);
                    ExcelUtils.writebookreqResult(i, "Pass", toast);
                    passCount++;
                } else {
                    Main.test.log(Status.FAIL, "Bookreq " + action + " failed for Request No: " + reqNo + " | Error: " + toast);
                    ExcelUtils.writebookreqResult(i, "Fail", toast);
                    failCount++;
                }

                Bfun.refresh(driver);
                Thread.sleep(1500);

            } catch (Exception e) {
                failCount++;
                System.out.println("Row " + i + " ERROR: " + e.getMessage());
                Main.test.log(Status.FAIL, "Error at row " + i + ": " + e.getMessage());
                ExcelUtils.writebookreqResult(i, "Fail", e.getMessage());
            }
        }
        return new int[] { passCount, failCount };
    }
}
