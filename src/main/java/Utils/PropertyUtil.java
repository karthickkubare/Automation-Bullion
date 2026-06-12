package Utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertyUtil {

    private static Properties properties;

    /** "trade" = Bullion Trade (Bullion1.xlsx), "lite" = Bullion Lite (Bullion2.xlsx) */
    public static String projectMode = "lite";

    static {
        try {
            FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
            properties = new Properties();
            properties.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties: " + e.getMessage());
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    /** Returns the Excel path based on projectMode */
    public static String getExcelPath() {
        if ("trade".equalsIgnoreCase(projectMode)) {
            return properties.getProperty("excelPath1");
        } else {
            return properties.getProperty("excelPath2");
        }
    }

    public static void setProjectMode(String mode) {
        projectMode = (mode != null) ? mode.toLowerCase().trim() : "lite";
        System.out.println("[Config] Project mode: " + projectMode.toUpperCase());
    }
}
