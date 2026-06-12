package Mobile;

import Mobile.modules.AppLogin;
import Utils.PropertyUtil;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.WebDriver;

import java.util.Scanner;

/**
 * MobileAppMain
 * 
 * Entry point for Bullion NATIVE APP Automation.
 * This class initializes the Appium session and executes app modules.
 */
public class MobileAppMain {

    public static void main(String[] args) throws Exception {
        
        // 1. Resolve Mode
        String mode = (args.length > 0) ? args[0].toLowerCase().trim() : "";
        if (!mode.equals("trade") && !mode.equals("lite")) {
            System.out.println("========================================");
            System.out.println("  BULLION NATIVE APP AUTOMATION");
            System.out.println("========================================");
            System.out.print("Enter choice (1-Trade, 2-Lite): ");
            Scanner sc = new Scanner(System.in);
            mode = sc.nextLine().trim().equals("1") ? "trade" : "lite";
            sc.close();
        }
        PropertyUtil.setProjectMode(mode);

        // 2. Setup Reporting
        ExtentSparkReporter spark = new ExtentSparkReporter("BullionAppAutomationReport.html");
        spark.config().setDocumentTitle("Bullion App Report - " + mode.toUpperCase());
        spark.config().setReportName("Bullion Native App Automation");
        
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        Main.extent = extent;
        
        // 3. Open Data Source
        String excelPath = PropertyUtil.getExcelPath();
        ExcelUtils.openExcel(excelPath);

        // 4. Initialize Appium Driver
        System.out.println("[MobileAppMain] Initializing Appium Session...");
        WebDriver driver = MobileAppDriver.initializeDriver();

        if (driver == null) {
            System.err.println("[MobileAppMain] Critical: Appium Driver could not be initialized. Check Appium Server and Config.");
            extent.flush();
            return;
        }

        try {
            // 5. Execute Modules (Example: AppLogin)
            Main.test = extent.createTest("App Login Module");
            int[] result = AppLogin.execute(driver);
            
            System.out.println("[MobileAppMain] Module Complete: PASS=" + result[0] + " | FAIL=" + result[1]);
            
        } catch (Exception e) {
            System.err.println("[MobileAppMain] execution Error: " + e.getMessage());
            if (Main.test != null) Main.test.fail("Execution Error: " + e.getMessage());
        } finally {
            // 6. Cleanup
            MobileAppDriver.quitDriver();
            ExcelUtils.saveExcel(excelPath);
            extent.flush();
            System.out.println("[MobileAppMain] Automation Finished. Report: BullionAppAutomationReport.html");
        }
    }
}
