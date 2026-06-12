import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.time.Duration;

public class TestLogin {
    public static void main(String[] args) throws Exception {

        // ── 1. Read credentials from Bullion1.xlsx "login" sheet ──
        String excelPath = "Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(excelPath);
        Workbook wb = new XSSFWorkbook(fis);
        Sheet loginSheet = wb.getSheet("login");
        Row row = loginSheet.getRow(1);           // first data row
        String url  = row.getCell(0).getStringCellValue();
        String user = row.getCell(1).getStringCellValue();
        String pwd  = row.getCell(2).getStringCellValue();
        wb.close();
        fis.close();

        System.out.println("URL  : " + url);
        System.out.println("User : " + user);

        // ── 2. Launch Chrome ──
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        try {
            // ── 3. Navigate & login ──
            driver.get(url);
            Thread.sleep(2000);

            // close popup if present
            try {
                WebElement closeBtn = driver.findElement(By.xpath("//button[@class='close']"));
                closeBtn.click();
                Thread.sleep(500);
            } catch (Exception ignore) {}

            driver.findElement(By.id("user_name")).clear();
            driver.findElement(By.id("user_name")).sendKeys(user);
            driver.findElement(By.id("user_password")).clear();
            driver.findElement(By.id("user_password")).sendKeys(pwd);

            driver.findElement(By.id("login")).click();
            Thread.sleep(3000);

            // ── 4. Verify login success ──
            String currentUrl = driver.getCurrentUrl();
            boolean loggedIn = currentUrl.contains("C_main") || currentUrl.contains("dashboard");

            // Also check for Dashboard text on page
            if (!loggedIn) {
                try {
                    loggedIn = driver.findElements(By.xpath(
                        "//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'dashboard')]"
                    )).size() > 0;
                } catch (Exception ignored) {}
            }

            if (loggedIn) {
                System.out.println("=========================================");
                System.out.println(">>> ADMIN LOGIN SUCCESS");
                System.out.println(">>> URL: " + currentUrl);
                System.out.println(">>> Title: " + driver.getTitle());
                System.out.println("=========================================");
            } else {
                System.out.println(">>> LOGIN FAILED — Current URL: " + currentUrl);
            }

            System.out.println("Browser is open. Press Enter in terminal to quit...");
            System.in.read();

        } finally {
            driver.quit();
        }
    }
}
