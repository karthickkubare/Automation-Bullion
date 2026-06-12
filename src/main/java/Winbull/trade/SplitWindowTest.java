package Winbull.trade;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;

/**
 * Standalone test to verify two-window split-screen positioning.
 * Left window = Admin site, Right window = User site.
 * Uses separate Chrome user-data-dir profiles to force 2 truly independent windows.
 */
public class SplitWindowTest {

    public static void main(String[] args) throws Exception {
        System.out.println("=== SPLIT WINDOW TEST STARTING ===");

        // --- Window 1: Admin (LEFT) ---
        // --user-data-dir forces a completely separate Chrome process
        ChromeOptions adminOpts = new ChromeOptions();
        adminOpts.addArguments("--remote-allow-origins=*");
        adminOpts.addArguments("--new-window");
        adminOpts.addArguments("--user-data-dir=C:/Temp/chrome_admin_profile");

        WebDriver adminDriver = new ChromeDriver(adminOpts);
        adminDriver.manage().window().maximize();

        // Get screen dimensions from the maximized window
        Dimension fullSize = adminDriver.manage().window().getSize();
        int screenW = fullSize.getWidth();
        int screenH = fullSize.getHeight();
        int halfW = screenW / 2;

        System.out.println("[TEST] Screen size: " + screenW + " x " + screenH + ", Half: " + halfW);

        // Snap Window 1 (Admin) to LEFT half
        adminDriver.manage().window().setPosition(new Point(0, 0));
        adminDriver.manage().window().setSize(new Dimension(halfW, screenH));
        adminDriver.get("http://www.mkrjewellers.com/admin/");
        System.out.println("[TEST] Window 1 (Admin) -> LEFT (0,0) size: " + halfW + "x" + screenH);

        Thread.sleep(2000);

        // --- Window 2: User Portal (RIGHT) ---
        // Different user-data-dir = separate independent Chrome process
        ChromeOptions userOpts = new ChromeOptions();
        userOpts.addArguments("--remote-allow-origins=*");
        userOpts.addArguments("--new-window");
        userOpts.addArguments("--user-data-dir=C:/Temp/chrome_user_profile");

        WebDriver userDriver = new ChromeDriver(userOpts);

        // Snap Window 2 (User) to RIGHT half
        userDriver.manage().window().setPosition(new Point(halfW, 0));
        userDriver.manage().window().setSize(new Dimension(halfW, screenH));
        userDriver.get("http://www.mkrjewellers.com");
        System.out.println("[TEST] Window 2 (User) -> RIGHT (" + halfW + ",0) size: " + halfW + "x" + screenH);

        Thread.sleep(3000);

        System.out.println("=== VERIFICATION ===");
        System.out.println("[TEST] Admin pos: " + adminDriver.manage().window().getPosition()
                         + " size: " + adminDriver.manage().window().getSize());
        System.out.println("[TEST] User  pos: " + userDriver.manage().window().getPosition()
                         + " size: " + userDriver.manage().window().getSize());
        System.out.println("[TEST] Both windows open side by side. Press Enter to close...");
        System.in.read();

        adminDriver.quit();
        userDriver.quit();
        System.out.println("=== TEST COMPLETE ===");
    }
}
