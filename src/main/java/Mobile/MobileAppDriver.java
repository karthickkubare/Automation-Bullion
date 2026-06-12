package Mobile;

import Utils.PropertyUtil;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.WebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * MobileAppDriver
 * 
 * Factory class to initialize and manage Appium Driver instances for 
 * Native/Hybrid Bullion App automation.
 */
public class MobileAppDriver {

    private static WebDriver driver;

    /**
     * Initializes the driver based on config.properties
     * 
     * @return WebDriver instance (AndroidDriver or IOSDriver)
     */
    public static WebDriver initializeDriver() {
        String platform = PropertyUtil.getProperty("mobile.platformName");
        String serverUrl = PropertyUtil.getProperty("mobile.appiumServerUrl");

        try {
            if ("Android".equalsIgnoreCase(platform)) {
                UiAutomator2Options options = new UiAutomator2Options()
                    .setDeviceName(PropertyUtil.getProperty("mobile.deviceName"))
                    .setAutomationName(PropertyUtil.getProperty("mobile.automationName"))
                    .setApp(PropertyUtil.getProperty("mobile.appPath"))
                    .setAppPackage(PropertyUtil.getProperty("mobile.appPackage"))
                    .setAppActivity(PropertyUtil.getProperty("mobile.appActivity"))
                    .setNoReset(false)
                    .setFullReset(false);
                
                driver = new AndroidDriver(new URL(serverUrl), options);
            } 
            else if ("iOS".equalsIgnoreCase(platform)) {
                XCUITestOptions options = new XCUITestOptions()
                    .setDeviceName(PropertyUtil.getProperty("mobile.deviceName"))
                    .setApp(PropertyUtil.getProperty("mobile.appPath"))
                    .setAutomationName("XCUITest");
                
                driver = new IOSDriver(new URL(serverUrl), options);
            }

            if (driver != null) {
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                System.out.println("[MobileAppDriver] " + platform + " Driver initialized successfully.");
            }

        } catch (MalformedURLException e) {
            System.err.println("[MobileAppDriver] Invalid Appium Server URL: " + serverUrl);
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("[MobileAppDriver] Failed to initialize Driver: " + e.getMessage());
            e.printStackTrace();
        }

        return driver;
    }

    public static WebDriver getDriver() {
        if (driver == null) {
            return initializeDriver();
        }
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
            System.out.println("[MobileAppDriver] Driver session terminated.");
        }
    }
}
