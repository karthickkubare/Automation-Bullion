package Utils;

import java.time.LocalDateTime;

import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.Status;

import Winbull.trade.Bfun;
import Winbull.trade.Main;

public class BugReporter {

    public static void reportMissingData(String fieldName, String module) {
        String msg = "[MISSING DATA] " + fieldName + " is empty in " + module;
        System.out.println(msg);
        if (Main.test != null) {
            Main.test.log(Status.WARNING, msg);
        }
    }

    public static void reportFailure(String action, String locator, String errorMsg, WebDriver driver) {
        String msg = "[FAILURE] Action '" + action + "' failed on element " + locator + ". Error: " + errorMsg;
        System.out.println(msg);
        
        if (driver != null) {
            String time = LocalDateTime.now().toString().replace(":", "-").replace(".", "-");
            String safeAction = action.replaceAll("[^a-zA-Z0-9_-]", "_");
            Bfun.captureScreenshot(driver, "Bug_" + safeAction + "_" + time);
        }

        if (Main.test != null) {
            Main.test.log(Status.FAIL, msg);
        }
    }

    public static void reportBlocked(String step, String reason, WebDriver driver) {
        String msg = "[BLOCKED] Step '" + step + "' is blocked. Reason: " + reason;
        System.out.println(msg);
        
        if (driver != null) {
            String time = LocalDateTime.now().toString().replace(":", "-").replace(".", "-");
            String safeStep = step.replaceAll("[^a-zA-Z0-9_-]", "_");
            Bfun.captureScreenshot(driver, "Blocked_" + safeStep + "_" + time);
        }

        if (Main.test != null) {
            Main.test.log(Status.FAIL, msg);
        }
    }

    public static void reportStepSuccess(String stepMessage) {
        if (Main.test != null) {
            Main.test.log(Status.PASS, stepMessage);
        }
        System.out.println("[PASS] " + stepMessage);
    }
}
