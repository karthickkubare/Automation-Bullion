package Mobile.pages;

import Mobile.MobileBasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * MobileTradePage
 * 
 * Handles interactions in the Bullion App Trade Screen.
 * Implements refined scrolling to find commodities in long lists.
 */
public class MobileTradePage extends MobileBasePage {

    // --- Locators (Placeholders - Update using Appium Inspector) ---
    private final By tradeListContainer = By.id("com.bullion.trade:id/trade_list");
    private final By searchField        = By.id("com.bullion.trade:id/search_commodity");

    public MobileTradePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Finds a commodity in the list by scrolling until visible.
     * 
     * @param commodityName Name of the commodity to find
     * @return boolean true if found
     */
    public boolean findCommodity(String commodityName) {
        System.out.println("[MobileTradePage] Searching for commodity: " + commodityName);
        
        // Dynamic locator for the commodity name text
        By commodityLocator = By.xpath("//android.widget.TextView[contains(@text,'" + commodityName + "')]");
        
        // Use the refined scroll utility from MobileBasePage
        boolean found = scrollUntilElementVisible(commodityLocator, 10);
        
        if (found) {
            System.out.println("[MobileTradePage] Found: " + commodityName);
        } else {
            System.err.println("[MobileTradePage] Could not find: " + commodityName + " after scrolling.");
        }
        
        return found;
    }

    /**
     * Clicks on a commodity if found.
     */
    public void selectCommodity(String commodityName) {
        if (findCommodity(commodityName)) {
            By commodityLocator = By.xpath("//android.widget.TextView[contains(@text,'" + commodityName + "')]");
            click(commodityLocator);
        }
    }
}
