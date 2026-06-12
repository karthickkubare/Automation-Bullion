package Winbull.trade;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class MenuDumper {
    public static void execute(WebDriver driver) {
        System.out.println("=== DUMPING MASTERS MENU ===");
        try {
            driver.findElement(By.xpath("//*[normalize-space(text())='Masters']")).click();
            Thread.sleep(1000);
            String html = driver.findElement(By.cssSelector("body")).getAttribute("outerHTML");
            
            // Extract just the sidebar list items
            List<WebElement> items = driver.findElements(By.cssSelector("ul.sidebar-menu li"));
            for (WebElement item : items) {
                System.out.println("MENU ITEM: " + item.getText().replace("\n", " -> "));
            }
        } catch (Exception e) {
            System.out.println("Error dumping: " + e.getMessage());
        }
    }
}
