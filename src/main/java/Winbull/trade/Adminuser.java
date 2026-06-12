package Winbull.trade;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.aventstack.extentreports.Status;

public class Adminuser {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        System.out.println("Starting Adminuser module...");

        try {
            Bfun.navigateMenu(driver, "Settings", "Admin User");
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("[Adminuser] Navigation failed: " + e.getMessage());
        }


        if (ExcelUtils.adminuserSheet == null) {
            System.out.println("adminuser sheet is NULL");
            return new int[]{0, 0};
        }

        int lastRow = ExcelUtils.adminuserSheet.getLastRowNum();
        DataFormatter formatter = new DataFormatter();

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.adminuserSheet.getRow(i);
                if (row == null) continue;

                String name = formatter.formatCellValue(row.getCell(1)).trim();
                String exec = formatter.formatCellValue(row.getCell(2)).trim();
                String edit = formatter.formatCellValue(row.getCell(3)).trim();
                String editName = formatter.formatCellValue(row.getCell(5)).trim();

                if (!"yes".equalsIgnoreCase(exec)) continue;
                if (!"yes".equalsIgnoreCase(edit)) continue;

                // 3. click the search button and enter the name given in the excel.
                Bfun.click(driver, By.xpath("//input[@type='search']")); // Click Search input
                Bfun.type(driver, By.xpath("//input[@type='search']"), name + "\n");
                Thread.sleep(1500);

                // 4. click the edit button where the row name only equals to the name.
                // Using normalize-space() for exact match
                Bfun.click(driver, By.xpath("//tr[td[normalize-space()='" + name + "']]//a[contains(.,'Edit')]"));
                Thread.sleep(1500);

                // 5. Click the username field and clear the data and type the editname given in the excel.
                // Bfun.type automatically clears.
                Bfun.click(driver, By.id("admin_user_name"));
                Bfun.type(driver, By.id("admin_user_name"), editName);
                
                // Filling mandatory password and security code to ensure save works
                Bfun.type(driver, By.id("admin_user_password"), "Win25@trade#"); 
                Bfun.type(driver, By.id("admin_sec_code"), "123");

                // 6. click the save button.
                Bfun.click(driver, By.cssSelector("button.btn-success"));
                Thread.sleep(1500);

                // 7. get the toast message and check the statu and print the message in terminal and excel.
                String msg = Bfun.getToastMessageIfPresent(driver);
                System.out.println("Toast Message: " + msg);

                if (msg.toLowerCase().contains("success")) {
                    System.out.println("PASS: " + msg);
                    Main.test.log(Status.PASS, "Admin User Edit Successful: " + msg);
                    ExcelUtils.writeadminuserResult(i, "Pass", msg);
                    passCount++;
                } else {
                    System.out.println("FAIL: " + msg);
                    Main.test.log(Status.FAIL, "Admin User Edit Failed: " + msg);
                    ExcelUtils.writeadminuserResult(i, "Fail", msg);
                    failCount++;
                }

                driver.navigate().refresh();
                Thread.sleep(1500);

            } catch (Exception e) {
                System.out.println("Error at Admin User row " + i + ": " + e.getMessage());
                Main.test.log(Status.FAIL, "Exception: " + e.getMessage());
                ExcelUtils.writeadminuserResult(i, "Error", e.getMessage());
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }
}
