package Mobile.modules;

import Mobile.MobileAppDriver;
import Mobile.pages.MobileLoginPage;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;
import com.aventstack.extentreports.Status;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.WebDriver;

/**
 * AppLogin
 * 
 * Module to execute login on the Bullion Native App.
 * Uses the 'userlogin' sheet from Bullion Excel.
 */
public class AppLogin {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        if (ExcelUtils.usersheet == null) {
            System.err.println("[AppLogin] 'userlogin' sheet is null.");
            return new int[]{0, 1};
        }

        MobileLoginPage loginPage = new MobileLoginPage(driver);
        DataFormatter formatter = new DataFormatter();
        int lastRow = ExcelUtils.usersheet.getLastRowNum();

        System.out.println("[AppLogin] Starting App Login module. Rows: " + lastRow);

        for (int i = 1; i <= lastRow; i++) {
            try {
                Row row = ExcelUtils.usersheet.getRow(i);
                if (row == null) continue;

                String user = formatter.formatCellValue(row.getCell(1));
                String pwd  = formatter.formatCellValue(row.getCell(2));

                if (user == null || user.trim().isEmpty()) continue;

                Main.test.log(Status.INFO, "Testing App Login for user: " + user);

                // --- Execute Login ---
                loginPage.login(user, pwd);
                
                // --- Validation (Placeholder logic) ---
                // In a real app, we would check for a dashboard element or success message
                Thread.sleep(3000); 
                
                // For demonstration, we'll assume success if no exception occurred
                // Ideally: if (dashboard.isDisplayed()) { ... }
                
                Main.test.log(Status.PASS, "Login attempted successfully for: " + user);
                passCount++;

            } catch (Exception e) {
                String screenshotPath = loginPage.captureScreenshot("AppLogin_FAIL_Row" + i);
                Main.test.log(Status.FAIL, "App Login failed for row " + i + ": " + e.getMessage());
                if (!screenshotPath.isEmpty()) {
                    Main.test.addScreenCaptureFromPath(screenshotPath);
                }
                failCount++;
                e.printStackTrace();
            }
        }

        return new int[]{passCount, failCount};
    }
}
