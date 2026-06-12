package Winbull.trade;

import java.io.IOException;
import Utils.PropertyUtil;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.bonigarcia.wdm.WebDriverManager;

public class Main {

    public static ExtentReports extent;
    public static ExtentTest test;
    public static String currentModuleError = "";
    public static ExtentSparkReporter sparkReporter;

    // ── Summary tracking ────────────────────────────────────────────────────
    static class ModuleStat {
        String moduleName;
        String startTime;
        String endTime;
        String execStatus;   // "Executed" | "Skipped"
        String finalStatus;  // "PASS" | "FAIL" | "PARTIAL" | "SKIP"
        String comment = "";  // Short reason for failure
    }

    public static void setup() throws IOException, InterruptedException {
        sparkReporter = new ExtentSparkReporter("BullionLiteReport.html");
        extent = new ExtentReports();

        extent.attachReporter(sparkReporter);
        System.out.println("Extent initialized");
    }

    public static void main(String[] args) throws Exception {

        // ── Project Selection ──────────────────────────────────────────────
        String mode = "lite"; // Hardcoded for Lite mode
        PropertyUtil.setProjectMode(mode);
        System.out.println("Running: Bullion " + mode.toUpperCase());

        setup();
        WebDriver driver = null;

        // Report title
        sparkReporter.config().setReportName("Bullion " + mode.toUpperCase() + " Automation Report");
        sparkReporter.config().setDocumentTitle("Bullion " + mode.toUpperCase());

        String excelPath = PropertyUtil.getExcelPath();
        System.out.println("[Config] Excel: " + excelPath);
        String browser = PropertyUtil.getProperty("browser");

        if (browser.equalsIgnoreCase("chrome")) {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        } else if (browser.equalsIgnoreCase("firefox")) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        } else if (browser.equalsIgnoreCase("edge")) {
            WebDriverManager.edgedriver().setup();
            driver = new EdgeDriver();
        } else {
            throw new RuntimeException("Browser not supported: " + browser);
        }

        driver.manage().window().maximize();
        ExcelUtils.openExcel(excelPath);

        java.time.format.DateTimeFormatter timeFmt =
            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
        java.util.List<ModuleStat> stats = new java.util.ArrayList<>();

        int pass = 0;
        int fail = 0;

        // ANSI colors
        final String RESET  = "\u001B[0m";
        final String GREEN  = "\u001B[32m";
        final String RED    = "\u001B[31m";
        final String ORANGE = "\u001B[38;5;208m";
        final String CYAN   = "\u001B[36m";
        final String BOLD   = "\u001B[1m";

        for (int i = 0; i < ExcelUtils.functions.size(); i++) {

            String functionName = ExcelUtils.functions.get(i);
            String executionStatus = ExcelUtils.execution.get(i);

            System.out.println("\n" + CYAN + BOLD + "========================================" + RESET);
            System.out.println(CYAN + BOLD + "  MODULE: " + functionName + RESET);
            System.out.println(CYAN + "  EXEC  : " + executionStatus + RESET);
            System.out.println(CYAN + BOLD + "========================================" + RESET);

            test = extent.createTest(functionName);

            // ── Start tracking this module ──
            ModuleStat stat = new ModuleStat();
            stat.moduleName = functionName;
            stat.startTime  = java.time.LocalTime.now().format(timeFmt);

            if (!"yes".equalsIgnoreCase(executionStatus)) {
                test.log(Status.SKIP, "Execution flag set to 'no' in Excel. Skipping module.");
                System.out.println(ORANGE + "  ⏭ SKIP: " + functionName + RESET);
                continue; // Don't add to stats — skipped modules won't appear in summary
            }

            stat.execStatus = "Executed";

            // Reset counters for each module
            pass = 0;
            fail = 0;

            try {
                // ── Close any popup before each module (live rate page popup) ──
                Bfun.closePopupIfPresent(driver);

                switch (functionName.toLowerCase()) {

                    case "login":
                    {
                        int[] result = Login.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "rcommoditytype":
                    {
                        int[] result = RcommodityType.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "commoditymaster":
                    {
                        int[] result = commaster.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "commoditygrp":
                    {
                        int[] result = Commoditygrp.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;



                    case "trader":
                    {
                        System.out.println("Trader executed");
                        int[] result = Trader.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;





                    case "rpanel":
                    {
                        int[] result = Rpanel.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "rpanelset":
                    {
                        int[] result = RpanelSet.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "marquee":
                    {
                        int[] result = Marquee.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "popup":
                    {
                        int[] result = Popup.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "newsevents":
                    {
                        int[] result = NewsEvents.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "admininfo":
                    {
                        int[] result = admininfo.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "userlogin":
                    {
                        int[] result = Userlogin.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;







                    case "liveratesync":
                    {
                        System.out.println("LiveRateSync executing...");
                        int[] result = LiveRateSyncVerification.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "bookreq":
                    {
                        Login.execute(driver);
                        int[] result = Bookreq.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "pendingorder":
                    {
                        System.out.println("PendingOrder module executing...");
                        int[] result = PendingOrder.execute(driver);
                        pass = result[0];
                        fail = result[1];
                    }
                    break;

                    case "mobileresponseview":
                    {
                        System.out.println("Mobile Responsive View executing...");

                        // ── Save admin report references BEFORE MobileMain
                        //    overwrites Main.extent and Main.sparkReporter ──
                        ExtentReports     adminExtent   = Main.extent;
                        ExtentSparkReporter adminSpark  = Main.sparkReporter;
                        ExtentTest        adminTest     = Main.test;

                        // Flush admin report now so all admin modules are captured
                        try { adminExtent.flush(); } catch (Exception ignored) {}

                        try {
                            Mobile.MobileMain.main(new String[]{mode});
                            pass = 1;
                        } catch (Exception mobileEx) {
                            System.out.println("[Mobile] Exception: " + mobileEx.getMessage());
                            fail = 1;
                        }

                        // ── Restore admin report references ──
                        Main.extent        = adminExtent;
                        Main.sparkReporter = adminSpark;
                        Main.test          = adminTest;

                        // Log mobile result into admin report
                        if (pass > 0 && fail == 0) {
                            Main.test.pass("Mobile Responsive View completed successfully.");
                        } else {
                            Main.test.fail("Mobile Responsive View encountered failures.");
                        }
                    }
                    break;

                    default:
                        System.out.println("No matching function for: " + functionName);
                        test.log(Status.SKIP, "No matching handler for module: " + functionName);
                }

            } catch (Exception moduleEx) {
                // ── FAIL-FORWARD: Log, click Cancel, and continue ──
                String shortErr = moduleEx.getMessage() != null
                    ? moduleEx.getMessage().split("\n")[0].replaceAll("\\(Session info.*", "").trim()
                    : "Unknown error";
                if (shortErr.length() > 60) shortErr = shortErr.substring(0, 60) + "...";
                stat.comment = shortErr;

                System.out.println("[FAIL-FORWARD] Module '" + functionName + "' threw exception: " + shortErr);
                fail = 1;

                if (test != null) {
                    test.log(Status.FAIL, "Module '" + functionName + "' FAILED: " + shortErr);
                }

                Bfun.captureScreenshot(driver, "FailForward_" + functionName.replaceAll("[^a-zA-Z0-9]", "_"));

                // Try clicking Cancel button to escape any open form
                try {
                    org.openqa.selenium.By cancelBtn = org.openqa.selenium.By.xpath(
                        "//button[normalize-space()='Cancel'] | //a[normalize-space()='Cancel'] | " +
                        "//input[@type='button' and contains(@value,'Cancel')] | //button[contains(@class,'btn-danger')]"
                    );
                    org.openqa.selenium.WebElement cancel = driver.findElement(cancelBtn);
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", cancel);
                    System.out.println("[FAIL-FORWARD] Clicked Cancel to recover.");
                    Thread.sleep(1500);
                } catch (Exception cancelEx) {
                    System.out.println("[FAIL-FORWARD] No Cancel button found, continuing...");
                }

                // Close any popup that may have appeared
                Bfun.closePopupIfPresent(driver);

            } finally {
                // ── Always close popups after every module ──
                try { Bfun.closePopupIfPresent(driver); } catch (Exception ignored) {}
            }

            // ── Log results + record stat ──
            stat.endTime = java.time.LocalTime.now().format(timeFmt);
            if (pass > 0 && fail == 0) {
                stat.finalStatus = "PASS";
                stat.comment = pass + " action(s) passed";
                System.out.println(GREEN + "  ✔ PASS : " + pass + RESET);
                test.pass("Pass count: " + pass);
            } else if (fail > 0 && pass == 0) {
                stat.finalStatus = "FAIL";
                if (!Main.currentModuleError.isEmpty()) {
                    stat.comment = Main.currentModuleError;
                } else if (stat.comment == null || stat.comment.isEmpty()) {
                    stat.comment = fail + " action(s) failed";
                }
                System.out.println(RED + "  ✘ FAIL : " + fail + RESET);
                test.fail("Fail count: " + fail);
            } else if (pass > 0 && fail > 0) {
                stat.finalStatus = "PARTIAL";
                if (!Main.currentModuleError.isEmpty()) {
                    stat.comment = Main.currentModuleError;
                } else if (stat.comment == null || stat.comment.isEmpty()) {
                    stat.comment = pass + " passed, " + fail + " failed";
                }
                System.out.println(ORANGE + "  ⚠ PARTIAL — Pass: " + pass + " | Fail: " + fail + RESET);
                test.warning("Partial - Pass: " + pass + " | Fail: " + fail);
            } else {
                stat.finalStatus = "SKIP";
                stat.comment = "Exec flag = no";
                System.out.println(ORANGE + "  ⏭ SKIP (no result)" + RESET);
            }
            stats.add(stat);

            try { ExcelUtils.updateMaster(i + 1, pass, fail); } catch (Exception ignored) {}
            try { ExcelUtils.saveExcel(excelPath); } catch (Exception ignored) {}
        }

        // ── Print Formatted Summary Table ─────────────────────────────
        final String L_ORANGE = "\u001B[38;5;214m";

        System.out.println("\n");
        System.out.println("=======================================================================================");
        System.out.println("                             MODULE EXECUTION SUMMARY                                  ");
        System.out.println("=======================================================================================");
        System.out.printf("%-20s %-15s %-15s %-20s %-10s%n", "Module Name", "Start Time", "End Time", "Execution Status", "Result");
        System.out.println("---------------------------------------------------------------------------------------");

        for (ModuleStat s : stats) {
            String resColor = RESET;
            String resSym   = "";
            if ("PASS".equals(s.finalStatus)) {
                resColor = GREEN;
                resSym   = "[PASS] ";
            } else if ("FAIL".equals(s.finalStatus) || "PARTIAL".equals(s.finalStatus)) {
                resColor = RED;
                resSym   = "[FAIL] ";
            } else if ("SKIP".equals(s.finalStatus)) {
                resColor = L_ORANGE;
                resSym   = "[SKIP] ";
            }

            String execStatusStr = ("SKIP".equals(s.finalStatus)) ? "Skipped" : "Executed";
            String execColor = ("Skipped".equals(execStatusStr)) ? L_ORANGE : ORANGE;

            System.out.printf("%-20s %-15s %-15s " + execColor + "%-20s" + RESET + " " + resColor + "%-10s" + RESET + "%n", 
                    s.moduleName, 
                    s.startTime, 
                    s.endTime, 
                    execStatusStr,
                    resSym + s.finalStatus);
        }
        System.out.println("============================================================================================================");
        System.out.println(GREEN + "[OK]" + RESET + " Report: BullionLiteReport.html");
        System.out.println(GREEN + "[OK]" + RESET + " Mobile: MobileResponsiveReport.html");
        System.out.println("============================================================================================================");

        Thread.sleep(2000);
        extent.flush();
        driver.quit();
    }
}
