package Winbull.trade;

import java.io.FileWriter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import Utils.PropertyUtil;

public class DumpHtml {
    public static void main(String[] args) throws Exception {
        Main.setup();
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        ExcelUtils.openExcel(PropertyUtil.getProperty("excelPath"));
        
        System.out.println("Executing login...");
        Main.test = Main.extent.createTest("Userlogin");
        Userlogin.execute(driver);
        Thread.sleep(3000); // Wait for the terminal elements to load/dashboard to render
        
        System.out.println("Dumping HTML source...");
        try (FileWriter fw = new FileWriter("d:\\work practise\\trade\\terminal_form.html")) {
            fw.write(driver.getPageSource());
        }
        System.out.println("Done dumping.");
        driver.quit();
    }
}
