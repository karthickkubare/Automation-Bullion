package Mobile.pages;

import Mobile.MobileBasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * MobileLoginPage
 * 
 * Page Object for the Bullion App Login Screen.
 * Locators should be updated via Appium Inspector.
 */
public class MobileLoginPage extends MobileBasePage {

    // --- Locators (Placeholders - Update using Appium Inspector) ---
    private final By userNameField = By.xpath("//android.widget.EditText[@content-desc='user_name' or @text='Username']");
    private final By passwordField = By.xpath("//android.widget.EditText[@content-desc='password' or @text='Password']");
    private final By loginButton   = By.xpath("//android.widget.Button[@content-desc='login_button' or contains(@text,'LOGIN')]");
    
    public MobileLoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Performs login in the app
     */
    public void login(String username, String password) {
        System.out.println("[MobileLoginPage] Attempting login for: " + username);
        type(userNameField, username);
        type(passwordField, password);
        click(loginButton);
    }
    
    /**
     * Verifies if the login screen is displayed
     */
    public boolean isDisplayed() {
        try {
            return waitForVisibility(userNameField).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
