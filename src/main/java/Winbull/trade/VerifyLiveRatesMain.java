package Winbull.trade;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
public class VerifyLiveRatesMain {
    public static void main(String[] args) {
        System.out.println("Initializing Live Rate Verification...");
        try {
            Main.setup(); // Initialize Extent reports and PropertyUtil
            ExcelUtils.openExcel("D:/work practise/BullionLite.xlsx");
            
            // Set up driver
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--remote-allow-origins=*");
            WebDriver driver = new ChromeDriver(options);
            driver.manage().window().maximize();

            try {
                Main.test = Main.extent.createTest("Instant Live Rate Verification");
                // Log into Admin first for R-Panel access
                Login.execute(driver);

                // Run the sync verification
                LiveRateSyncVerification.execute(driver);
                
            } finally {
                driver.quit();
                if (Main.extent != null) Main.extent.flush(); // Save Extent Report
                System.out.println("Verification complete. Check BullionAutomationReport.html");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
