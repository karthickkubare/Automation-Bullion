package Winbull.trade;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import java.nio.file.Files;
import java.nio.file.Paths;

public class GetSource {
    public static void execute(WebDriver driver) {
        try {
            Bfun.click(driver, By.xpath("//span[contains(text(),'Settings')]"));
            Bfun.click(driver, By.xpath("//span[contains(text(),'Admin Information')]"));
            Thread.sleep(3000);
            String source = driver.getPageSource();
            Files.write(Paths.get("admin_list_source.html"), source.getBytes());
            System.out.println("Listing Source captured to admin_list_source.html");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
