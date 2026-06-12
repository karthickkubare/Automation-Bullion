import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class DumpCommodityGrp {
    public static void main(String[] args) throws Exception {
        ChromeOptions opts = new ChromeOptions();
        // opts.addArguments("--headless");
        WebDriver driver = new ChromeDriver(opts);
        try {
            // Login
            driver.get("http://bullion_v4.logimaxindia.com/admin/index.php");
            Thread.sleep(2000);
            driver.findElement(By.name("username")).sendKeys("bullion");
            driver.findElement(By.name("password")).sendKeys("Win26@trade#");
            driver.findElement(By.cssSelector("button[type='submit']")).click();
            Thread.sleep(3000);

            // Navigate to Commodity Group
            driver.get("http://bullion_v4.logimaxindia.com/admin/index.php/C_commoditygroup");
            Thread.sleep(3000);

            // Dump table HTML
            try {
                WebElement table = driver.findElement(By.xpath("//table"));
                String html = table.getAttribute("outerHTML");
                // Print first 4000 chars
                System.out.println("=== TABLE HTML ===");
                System.out.println(html.length() > 5000 ? html.substring(0, 5000) : html);
            } catch (Exception e) {
                System.out.println("No table found: " + e.getMessage());
                System.out.println("=== PAGE SOURCE ===");
                System.out.println(driver.getPageSource().substring(0, 3000));
            }

            // Also dump all buttons/links in first row
            System.out.println("\n=== FIRST ROW BUTTONS/LINKS ===");
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            if (!rows.isEmpty()) {
                String rowHtml = rows.get(0).getAttribute("outerHTML");
                System.out.println(rowHtml);
            }

        } finally {
            Thread.sleep(5000);
            driver.quit();
        }
    }
}
