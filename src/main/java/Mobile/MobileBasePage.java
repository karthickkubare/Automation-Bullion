package Mobile;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Collections;
import java.io.File;
import java.io.File;

/**
 * MobileBasePage
 * 
 * Provides foundational mobile interaction methods (Gestures, Waits, Inputs)
 * specifically optimized for Appium.
 */
public class MobileBasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public MobileBasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void click(By locator) {
        try {
            waitForClickable(locator).click();
        } catch (Exception e) {
            System.out.println("[MobileBasePage] Standard click failed, retrying with JavaScript...");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(locator));
        }
    }

    public void type(By locator, String text) {
        WebElement el = waitForVisibility(locator);
        el.clear();
        el.sendKeys(text);
        hideKeyboard();
    }

    public void hideKeyboard() {
        if (driver instanceof AndroidDriver) {
            try {
                ((AndroidDriver) driver).hideKeyboard();
            } catch (Exception ignored) {}
        } else if (driver instanceof AppiumDriver) {
            // iOS might need a different strategy like clicking "Done" or a blank area
        }
    }

    /**
     * Performs a generic swipe gesture using W3C Actions
     */
    public void swipe(int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(700), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        ((AppiumDriver) driver).perform(Collections.singletonList(swipe));
    }

    public void swipeDown() {
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.8);
        int endY = (int) (size.height * 0.2);
        swipe(startX, startY, startX, endY);
    }

    public void swipeUp() {
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.2);
        int endY = (int) (size.height * 0.8);
        swipe(startX, startY, startX, endY);
    }

    /**
     * Captures a screenshot and saves it to the Screenshot/ directory.
     */
    public String captureScreenshot(String fileName) {
        String path = "Screenshot/" + fileName + "_" + System.currentTimeMillis() + ".png";
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = new File(path);
            org.apache.commons.io.FileUtils.copyFile(source, destination);
            System.out.println("[MobileBasePage] Screenshot saved: " + path);
            return destination.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("[MobileBasePage] Failed to capture screenshot: " + e.getMessage());
            return "";
        }
    }

    /**
     * Continuously swipes down until the element is visible or max attempts reached.
     */
    public boolean scrollUntilElementVisible(By locator, int maxSwipes) {
        int attempts = 0;
        while (attempts < maxSwipes) {
            try {
                if (driver.findElement(locator).isDisplayed()) {
                    System.out.println("[MobileBasePage] Element found after " + attempts + " swipes.");
                    return true;
                }
            } catch (Exception e) {
                swipeDown();
                attempts++;
            }
        }
        System.out.println("[MobileBasePage] Element not found after " + maxSwipes + " swipes.");
        return false;
    }
}
