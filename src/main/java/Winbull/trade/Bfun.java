package Winbull.trade;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import com.aventstack.extentreports.Status;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class Bfun {

    public static void openURL(WebDriver driver, String url) {
        driver.get(url);
    }

    /**
     * Proactively closes popups (like the gold bars image) if they appear on the screen.
     */
    public static void closePopupIfPresent(WebDriver driver) {
        String[] closeLocators = {
            "/html/body/div[2]/div/div[1]/div/button",
            "//*[@id='common_popup_modal']//button[@class='close']",
            "//button[@class='close' and @data-dismiss='modal']",
            "//div[contains(@class,'modal')]//button[contains(.,'×')]",
            "//a[contains(@class,'close')]",
            "//*[@id='popup_modal']//button",
            "//button[contains(@class,'close')]",
            "//*[@class='modal-header']//button"
        };

        // 1. Try standard clicking
        for (String xpath : closeLocators) {
            try {
                List<WebElement> elements = driver.findElements(By.xpath(xpath));
                for (WebElement el : elements) {
                    if (el.isDisplayed()) {
                        System.out.println("DEBUG: Closing popup via locator: " + xpath);
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                        Thread.sleep(1000);
                    }
                }
            } catch (Exception ignored) {}
        }

        // 2. Forcefully remove any modal backdrops or active modals that remain
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                "var modals = document.querySelectorAll('.modal.show, .modal.in, #common_popup_modal, #popup_modal');" +
                "for(var i=0; i<modals.length; i++) { modals[i].style.display='none'; modals[i].classList.remove('show'); }" +
                "var backdrops = document.querySelectorAll('.modal-backdrop');" +
                "for(var j=0; j<backdrops.length; j++) { backdrops[j].remove(); }" +
                "document.body.classList.remove('modal-open');" +
                "document.body.style.overflow = 'auto';"
            );
        } catch (Exception e) {
            System.out.println("DEBUG: Force popup removal failed: " + e.getMessage());
        }
    }

    public static void type(WebDriver driver, By locator, String value, String fieldName) {
        try { Thread.sleep(1000); } catch (Exception ignored) {}
        if (value == null || value.trim().isEmpty()) {
            Utils.BugReporter.reportMissingData(fieldName, "Current Module");
            return;
        }

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            element.clear();
            element.sendKeys(value);
        } catch (Exception e) {
            // Retry once with scroll
            try {
                Thread.sleep(1000);
                WebElement element = driver.findElement(locator);
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
                Thread.sleep(500);
                element.clear();
                element.sendKeys(value);
            } catch (Exception retryEx) {
                Utils.BugReporter.reportFailure("Type into " + fieldName, locator.toString(), retryEx.getMessage(), driver);
            }
        }
    }

    // Legacy support to prevent breaking other files immediately
    public static void type(WebDriver driver, By locator, String value) {
        type(driver, locator, value, locator.toString());
    }

    public static void clear(WebDriver driver, By locator) {
        try { Thread.sleep(3000); } catch (Exception ignored) {}
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            el.clear();
        } catch (Exception e) {
            try {
                driver.findElement(locator).clear();
            } catch (Exception ignored) {
                System.out.println("[Bfun.clear] Cannot clear " + locator + ": " + e.getMessage());
            }
        }
    }

    public static void uploadFile(WebDriver driver, By locator, String filePath) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        element.sendKeys(filePath);
    }

    public static void typel(WebDriver driver, By locator, List<String> values) {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));

        element.clear();

        for (String value : values) {
            element.sendKeys(value);
            element.sendKeys(Keys.ENTER); // optional (for search fields)
        }
    }

    public static boolean click(WebDriver driver, By locator) {
        try { Thread.sleep(3000); } catch (Exception ignored) {}
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            try {
                element.click();
            } catch (Exception e) {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].click();", element);
            }
            return true;
        } catch (Exception mainEx) {
            // Retry once
            try {
                Thread.sleep(1000);
                WebElement element = driver.findElement(locator);
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", element);
                return true;
            } catch (Exception retryEx) {
                Utils.BugReporter.reportFailure("Click", locator.toString(), retryEx.getMessage(), driver);
                return false;
            }
        }
    }

    public static String getToastMessageIfPresent(WebDriver driver) {
        // Ordered by most commonly matching first for speed
        String[] xpaths = {
            "//div[contains(@class,'toast-body')]",
            "//div[@class='toast-message']",
            "//div[@id='toast-container']//div[contains(@class,'toast-message')]",
            "//*[@id='toastContainer']",
            "//span[contains(@class,'text-break')]",
            "//*[contains(@class,'jq-toast-single')]",
            "//*[contains(@id,'toast-container')]",
            "//*[contains(@class,'toast')]"
        };

        for (String xpath : xpaths) {
            try {
                // 300ms wait per locator instead of 1s — much faster failure detection
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofMillis(300));
                WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
                String text = msg.getText().trim();
                System.out.println("DEBUG: Found toast with xpath [" + xpath + "]: " + text);
                if (!text.isEmpty()) {
                    return text;
                }
            } catch (Exception e) {
            }
        }
        return "";
    }


    public static void fillTinyMCE(WebDriver driver, By iframeLocator, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            WebElement iframe = wait.until(ExpectedConditions.presenceOfElementLocated(iframeLocator));
            driver.switchTo().frame(iframe);
            WebElement body = driver.findElement(By.id("tinymce"));

            // Use JS to focus
            ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", body);

            body.sendKeys(Keys.CONTROL + "a");
            body.sendKeys(Keys.BACK_SPACE);
            body.sendKeys(text);
            driver.switchTo().defaultContent();
            System.out.println("DEBUG: TinyMCE filled using locator " + iframeLocator);
        } catch (Exception e) {
            driver.switchTo().defaultContent();
            System.out.println("TinyMCE Primary Fill Error: " + e.getMessage());

            // Debugging iframes fallback
            List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
            for (int i = 0; i < iframes.size(); i++) {
                WebElement f = iframes.get(i);
                driver.switchTo().frame(f);
                try {
                    WebElement body = driver.findElement(By.id("tinymce"));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", body);
                    body.sendKeys(Keys.CONTROL + "a");
                    body.sendKeys(Keys.BACK_SPACE);
                    body.sendKeys(text);
                    driver.switchTo().defaultContent();
                    System.out.println("DEBUG: TinyMCE filled using fallback iframe index " + i + " (id=" + f.getAttribute("id") + ")");
                    return;
                } catch (Exception ex) {
                    driver.switchTo().defaultContent();
                }
            }
            System.out.println("DEBUG: TinyMCE fallback also failed.");
        }
    }

    public static void setComtraper(WebDriver driver, String tableId, String commodityName, String buy, String sell,
            String amount) {

        // Bug 3 Fix: If the activation modal uses a real <iframe id="iframeForm">,
        // the commodity table lives inside that frame and is invisible to the main context.
        // Detect the tag name at runtime and switch only when it is a true iframe.
        boolean switchedToFrame = false;
        try {
            WebElement iframeEl = driver.findElement(By.id("iframeForm"));
            if ("iframe".equalsIgnoreCase(iframeEl.getTagName())) {
                driver.switchTo().frame(iframeEl);
                switchedToFrame = true;
                System.out.println("[setComtraper] Switched into iframeForm");
            }
        } catch (Exception e) {
            // iframeForm not present or not an iframe — proceed in current context
        }

        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table[@id='" + tableId + "']/tbody/tr"));
            System.out.println("[setComtraper] Rows found in table '" + tableId + "': " + rows.size());

            for (WebElement rowElement : rows) {

                String uiCommodity = rowElement.findElement(By.xpath("./td[1]")).getText().trim();

                if (uiCommodity.equalsIgnoreCase(commodityName)) {

                    List<WebElement> inputs = rowElement.findElements(
                            By.xpath(".//input[@type='checkbox' or translate(@type,'CHECKBOX','checkbox')='checkbox']"));
                    if (inputs.isEmpty()) {
                        inputs = rowElement.findElements(By.tagName("input")); // fallback
                    }

                    if (inputs.size() >= 3) {

                        WebElement buyCheckbox = inputs.get(0);
                        if (buy != null) {
                            try {
                                if (buy.equalsIgnoreCase("yes") && !buyCheckbox.isSelected()) {
                                    buyCheckbox.click();
                                } else if (buy.equalsIgnoreCase("no") && buyCheckbox.isSelected()) {
                                    buyCheckbox.click();
                                }
                            } catch (Exception e) {
                                System.out.println("Could not click buy checkbox: " + e.getMessage());
                            }
                        }

                        WebElement sellCheckbox = inputs.get(1);
                        if (sell != null) {
                            try {
                                if (sell.equalsIgnoreCase("yes") && !sellCheckbox.isSelected()) {
                                    sellCheckbox.click();
                                } else if (sell.equalsIgnoreCase("no") && sellCheckbox.isSelected()) {
                                    sellCheckbox.click();
                                }
                            } catch (Exception e) {
                                System.out.println("Could not click sell checkbox: " + e.getMessage());
                            }
                        }

                        WebElement amntCheckbox = inputs.get(2);
                        if (amount != null) {
                            try {
                                if (amount.equalsIgnoreCase("yes") && !amntCheckbox.isSelected()) {
                                    amntCheckbox.click();
                                } else if (amount.equalsIgnoreCase("no") && amntCheckbox.isSelected()) {
                                    amntCheckbox.click();
                                }
                            } catch (Exception e) {
                                System.out.println("Could not click amount checkbox: " + e.getMessage());
                            }
                        }

                    } else {
                        System.out.println("[setComtraper] Expected >=3 checkboxes but found "
                                + inputs.size() + " for commodity: " + commodityName);
                    }
                    break; // commodity matched — no need to check remaining rows
                }
            }
        } finally {
            // Always restore context so subsequent calls work on the main document
            if (switchedToFrame) {
                driver.switchTo().defaultContent();
                System.out.println("[setComtraper] Restored to default content");
            }
        }
    }

    public static void setCommodityValues(WebDriver driver, String tableId, String commodityName, String buyValue,
            String sellValue, String diffTypeValue, String tradeBuyValue, String tradeSellValue, String buyPremiumValue,
            String sellPremiumValue, String deliveryDaysValue) {

        List<WebElement> rows = driver.findElements(By.xpath("//table[@id='" + tableId + "']/tbody/tr"));

        for (int i = 0; i < rows.size(); i++) {

            WebElement rowElement = rows.get(i);

            String uiCommodity = rowElement.findElement(By.xpath("./td[1]")).getText().trim();

            if (uiCommodity.equalsIgnoreCase(commodityName)) {

                // BUY Checkbox & Premium
                try {
                    List<WebElement> buyCheckboxes = rowElement.findElements(By.xpath("./td[2]//input[@type='checkbox']"));
                    if (!buyCheckboxes.isEmpty() && buyValue != null && buyValue.equalsIgnoreCase("yes")) {
                        WebElement buyCheckbox = buyCheckboxes.get(0);
                        if (!buyCheckbox.isSelected()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", buyCheckbox);
                            Thread.sleep(500); // Wait for premium box to become enabled
                        }

                        List<WebElement> buyPremiumBoxes = rowElement.findElements(By.xpath("./td[5]//input"));
                        if (!buyPremiumBoxes.isEmpty() && buyPremiumValue != null) {
                            try {
                                buyPremiumBoxes.get(0).clear();
                                buyPremiumBoxes.get(0).sendKeys(buyPremiumValue);
                            } catch (Exception ex) {
                                ((JavascriptExecutor) driver).executeScript("arguments[0].value=arguments[1];", buyPremiumBoxes.get(0), buyPremiumValue);
                            }
                            Main.test.log(Status.PASS, "BUY premium value is updated");
                        }
                    }
                } catch (Exception e) { System.out.println("Error setting BUY: " + e.getMessage()); }

                // SELL Checkbox & Premium
                try {
                    List<WebElement> sellCheckboxes = rowElement.findElements(By.xpath("./td[3]//input[@type='checkbox']"));
                    if (!sellCheckboxes.isEmpty() && sellValue != null && sellValue.equalsIgnoreCase("yes")) {
                        WebElement sellCheckbox = sellCheckboxes.get(0);
                        if (!sellCheckbox.isSelected()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sellCheckbox);
                            Thread.sleep(500); // Wait for premium box to become enabled
                        }

                        List<WebElement> sellPremiumBoxes = rowElement.findElements(By.xpath("./td[6]//input"));
                        if (!sellPremiumBoxes.isEmpty() && sellPremiumValue != null) {
                            try {
                                sellPremiumBoxes.get(0).clear();
                                sellPremiumBoxes.get(0).sendKeys(sellPremiumValue);
                            } catch (Exception ex) {
                                ((JavascriptExecutor) driver).executeScript("arguments[0].value=arguments[1];", sellPremiumBoxes.get(0), sellPremiumValue);
                            }
                            Main.test.log(Status.PASS, "SELL premium value is updated");
                        }
                    }
                } catch (Exception e) { System.out.println("Error setting SELL: " + e.getMessage()); }

                // Diff Type (Auto/Manual)
                try {
                    if (diffTypeValue != null && !diffTypeValue.trim().isEmpty()) {
                        List<WebElement> radioAuto = rowElement.findElements(By.xpath(".//input[contains(@name,'com_premium_type') and @value='0']"));
                        List<WebElement> radioManual = rowElement.findElements(By.xpath(".//input[contains(@name,'com_premium_type') and @value='1']"));

                        if (diffTypeValue.equalsIgnoreCase("auto") && !radioAuto.isEmpty()) {
                            if (!radioAuto.get(0).isSelected()) ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radioAuto.get(0));
                            Main.test.log(Status.PASS, "Diff Type set to AUTO for: " + commodityName);
                        } else if (diffTypeValue.equalsIgnoreCase("manual") && !radioManual.isEmpty()) {
                            if (!radioManual.get(0).isSelected()) ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radioManual.get(0));
                            Main.test.log(Status.PASS, "Diff Type set to MANUAL for: " + commodityName);
                        }
                    }
                } catch (Exception e) { System.out.println("Error setting Diff Type: " + e.getMessage()); }

                // Trade Buy
                try {
                    List<WebElement> tradeBuyCheckboxes = rowElement.findElements(By.xpath("./td[7]//input[@type='checkbox']"));
                    if (!tradeBuyCheckboxes.isEmpty() && tradeBuyValue != null && tradeBuyValue.equalsIgnoreCase("yes")) {
                        WebElement tradeBuyCheckbox = tradeBuyCheckboxes.get(0);
                        if (!tradeBuyCheckbox.isSelected()) ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tradeBuyCheckbox);
                    }
                } catch (Exception e) { System.out.println("Error setting Trade Buy: " + e.getMessage()); }

                // Trade Sell
                try {
                    List<WebElement> tradeSellCheckboxes = rowElement.findElements(By.xpath("./td[8]//input[@type='checkbox']"));
                    if (!tradeSellCheckboxes.isEmpty() && tradeSellValue != null && tradeSellValue.equalsIgnoreCase("yes")) {
                        WebElement tradeSellCheckbox = tradeSellCheckboxes.get(0);
                        if (!tradeSellCheckbox.isSelected()) ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tradeSellCheckbox);
                    }
                } catch (Exception e) { System.out.println("Error setting Trade Sell: " + e.getMessage()); }

                // Delivery Days
                try {
                    if (deliveryDaysValue != null && !deliveryDaysValue.isEmpty()) {
                        List<WebElement> deliveryBoxes = rowElement.findElements(By.xpath("./td[9]//input"));
                        if (!deliveryBoxes.isEmpty()) {
                            try {
                                deliveryBoxes.get(0).clear();
                                deliveryBoxes.get(0).sendKeys(deliveryDaysValue);
                            } catch (Exception ex) {
                                ((JavascriptExecutor) driver).executeScript("arguments[0].value=arguments[1];", deliveryBoxes.get(0), deliveryDaysValue);
                            }
                        }
                    }
                } catch (Exception e) { System.out.println("Error setting Delivery Days: " + e.getMessage()); }

                break;
            }
        }
    }

    public static boolean clickEdit(WebDriver driver, String dispName) {

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            By editBtn = By.xpath("//table//tbody//tr[td[2][normalize-space()='" + dispName + "']]//td[7]/a[1]");

            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(editBtn));

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);

            return true;

        } catch (Exception e) {
            System.out.println("Edit not clicked: " + e.getMessage());
            return false;
        }
    }

    public static String getText(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    public static void scrollToElement(WebDriver driver, By locator) {

        WebElement element = driver.findElement(locator);

        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    public static void enableCheckbox(WebDriver driver, By id) {

        WebElement checkbox = driver.findElement(id);
        if (!checkbox.isSelected()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
        }
    }

    public static void setCheckbox(WebDriver driver, By locator, String value) {
        try { Thread.sleep(1000); } catch (Exception ignored) {}

        try {
            WebElement checkbox = driver.findElement(locator);
            boolean shouldBeChecked = value.equalsIgnoreCase("yes");

            if (checkbox.isSelected() != shouldBeChecked) {
                checkbox.click();
            }
        } catch (Exception e) {
            try {
                WebElement checkbox = driver.findElement(locator);
                boolean shouldBeChecked = value.equalsIgnoreCase("yes");
                
                if (checkbox.isSelected() != shouldBeChecked) {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("arguments[0].scrollIntoView({block: 'center'});", checkbox);
                    Thread.sleep(500);
                    js.executeScript("arguments[0].click();", checkbox);
                }
            } catch (Exception retryEx) {
                Utils.BugReporter.reportFailure("Set Checkbox", locator.toString(), retryEx.getMessage(), driver);
            }
        }
    }

    public static void selectByText(WebDriver driver, By locator, String text, String fieldName) {
        try { Thread.sleep(3000); } catch (Exception ignored) {}
        if (text == null || text.trim().isEmpty()) {
            Utils.BugReporter.reportMissingData(fieldName, "Current Module");
            return;
        }

        try {
            WebElement dropdownElement = driver.findElement(locator);
            Select dropdown = new Select(dropdownElement);
            dropdown.selectByVisibleText(text);
        } catch (Exception e) {
            // Retry once
            try {
                Thread.sleep(1000);
                WebElement dropdownElement = driver.findElement(locator);
                Select dropdown = new Select(dropdownElement);
                dropdown.selectByVisibleText(text);
            } catch (Exception retryEx) {
                Utils.BugReporter.reportFailure("Select " + text + " in " + fieldName, locator.toString(), "Option not found or element missing.", driver);
            }
        }
    }

    // Legacy overload
    public static void selectByText(WebDriver driver, By locator, String text) {
        selectByText(driver, locator, text, locator.toString());
    }

    public static void setCheckboxWithExcelValue(WebDriver driver, By checkboxLocator, By inputLocator, String excelValue) {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {

            WebElement checkbox = wait.until(ExpectedConditions.visibilityOfElementLocated(checkboxLocator));
            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));

            if (excelValue != null && !excelValue.trim().isEmpty()) {

                if (!checkbox.isSelected()) {
                    wait.until(ExpectedConditions.elementToBeClickable(checkbox));
                    checkbox.click();
                }

                input.clear();
                input.sendKeys(excelValue);

            } else {

                if (checkbox.isSelected()) {
                    checkbox.click();
                }
            }

        } catch (Exception e) {
            System.out.println("Checkbox handling error: " + e.getMessage());
        }
    }

    public static void setCheckboxWithBSValue(WebDriver driver, String tableId, String commodityName, String buy, String sell, String excelValue, String excelValue1) {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table[@id='" + tableId + "']/tbody/tr"));
            System.out.println(tableId);
            for (int i = 0; i < rows.size(); i++) {

                WebElement rowElement = rows.get(i);

                String uiCommodity = rowElement.findElement(By.xpath("./td[1]")).getText().trim();
                if (uiCommodity.equalsIgnoreCase(commodityName)) {

                    WebElement buyInput = rowElement.findElement(By.xpath(".//td[2]//input"));
                    WebElement buyCheckbox = rowElement.findElement(By.id("prem_combuy_active"));
                    if (excelValue != null && !excelValue.trim().isEmpty()) {

                        if (!buyCheckbox.isSelected()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", buyCheckbox);
                        }

                        buyInput.clear();
                        buyInput.sendKeys(excelValue);

                    } else {

                        if (buyCheckbox.isSelected()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", buyCheckbox);
                        }
                    }

                    WebElement sellInput = rowElement.findElement(By.xpath("./td[3]//input"));
                    WebElement sellCheckbox = rowElement.findElement(By.id("prem_comsell_active"));

                    if (excelValue1 != null && !excelValue1.trim().isEmpty()) {

                        if (!sellCheckbox.isSelected()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sellCheckbox);
                        }

                        sellInput.clear();
                        sellInput.sendKeys(excelValue1);

                    } else {

                        if (sellCheckbox.isSelected()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sellCheckbox);
                        }
                    }

                    break; // commodity matched and processed; no need to continue
                }
            }

        } catch (Exception e) {
            System.out.println("Checkbox handling error: " + e.getMessage());
        }
    }

    public static void setvalidTillDate(WebDriver driver, By locator, String date) {
        String DoM = date;
        String[] Date = DoM.split("-");
        String year = Date[2].toString();
        int month = Integer.parseInt(Date[1]);
        String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September",
            "October", "November", "December"};
        String mon = months[(month) - 1];
        String mOnTh = mon.substring(0, 3);
        System.out.println(mOnTh);
        String date1 = Date[0].toString();
        driver.findElement(By.xpath("//*[@class=\"datepicker\"]")).click();

        for (int i = 1; i <= 12; i++) {
            String monthDate = driver.findElement(By.xpath("/html/body/div[2]/div[2]/table/thead/tr/th[2]")).getText();
            System.out.println("MonthDate is " + monthDate);
            if (monthDate.contains(year)) {
                System.out.println("Year Matches");

                System.out.println(mOnTh);
                driver.findElement(By.xpath("//span[contains(text(),'" + mOnTh + "')]")).click();

                System.out.println(date);
                driver.findElement(By.xpath("//td[@class='day' and contains(text(),'" + date1 + "')]")).click();
                break;
            } else {
                WebElement prevBtn = driver.findElement(By.xpath("//th[@class='prev']"));
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].click();", prevBtn);
            }
        }
    }

    public static boolean setRadioButton(WebDriver driver, By locator) {
        try {
            java.util.List<WebElement> radios = driver.findElements(locator);
            if (radios.isEmpty()) {
                System.out.println("[WARNING] Radio button not found: " + locator + " - ignoring.");
                return false;
            }
            WebElement radio = radios.get(0);
            if (!radio.isSelected()) {
                radio.click();
            }
            return true;
        } catch (Exception mainEx) {
            try {
                Thread.sleep(1000);
                WebElement radio = driver.findElement(locator);
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", radio);
                return true;
            } catch (Exception retryEx) {
                Utils.BugReporter.reportFailure("Set Radio", locator.toString(), retryEx.getMessage(), driver);
                return false;
            }
        }
    }

    public static void setValidTillDate(WebDriver driver, By locator, String date) {

        WebElement dateField = driver.findElement(locator);

        dateField.clear();
        dateField.sendKeys(date);
        dateField.sendKeys(Keys.TAB); // triggers blur event

    }

    public static void scrollToBottom(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(1000, document.body.scrollHeight)");

    }

    public static boolean setCustomerGroup(WebDriver driver, String customerName, String groupName) {

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // 1. CLEAR then FILTER: clear the search box, then type the customer name
            WebElement searchBox = driver.findElement(By.id("customersearch"));
            searchBox.clear();
            searchBox.sendKeys(customerName);

            // Give the table a moment to filter the new DOM elements 
            Thread.sleep(1000);

            // 2. RETRIEVE THE ROW: Grab the now-filtered list of rows 
            List<WebElement> tableRows = driver.findElements(By.xpath("//table[@id='data_grid']/tbody/tr"));

            for (WebElement tableRow : tableRows) {

                String uiCustomer = tableRow.findElement(By.xpath("./td[2]")).getText().trim();

                if (uiCustomer.equalsIgnoreCase(customerName)) {

                    // 3. TARGET THE DROPDOWN: Find the specific dropdown for this filtered target row
                    WebElement groupDropdown = tableRow.findElement(
                            By.xpath("./td[4]//select[contains(@class,'cgitems_comgroupid')]"));

                    // Wait until it is clickable, then apply the select value
                    wait.until(ExpectedConditions.elementToBeClickable(groupDropdown));
                    Select select = new Select(groupDropdown);

                    // Print all available options for debugging
                    System.out.print("Available groups for " + customerName + ": ");
                    for (WebElement opt : select.getOptions()) {
                        System.out.print("[" + opt.getText().trim() + "] ");
                    }
                    System.out.println();

                    // Try exact match first, then case-insensitive partial match as fallback
                    boolean selected = false;
                    for (WebElement opt : select.getOptions()) {
                        if (opt.getText().trim().equalsIgnoreCase(groupName)) {
                            select.selectByVisibleText(opt.getText().trim());
                            selected = true;
                            break;
                        }
                    }
                    if (!selected) {
                        // Fallback: partial match
                        for (WebElement opt : select.getOptions()) {
                            if (opt.getText().trim().toLowerCase().contains(groupName.toLowerCase())) {
                                select.selectByVisibleText(opt.getText().trim());
                                selected = true;
                                System.out.println("Partial match used: '" + opt.getText().trim() + "' for requested: '" + groupName + "'");
                                break;
                            }
                        }
                    }

                    if (selected) {
                        System.out.println("Successfully set group '" + groupName + "' for customer: " + customerName);
                        return true;
                    } else {
                        System.out.println("No matching group option found for: '" + groupName + "' (customer: " + customerName + ")");
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error in setCustomerGroup: " + e.getMessage());
        }

        return false;
    }

    public static void selectDropdownCaseInsensitive(WebDriver driver, By locator, String text) {
        if (text == null || text.trim().isEmpty()) {
            Utils.BugReporter.reportMissingData(locator.toString(), "Current Module");
            return;
        }

        try {
            WebElement dropdownElement = driver.findElement(locator);
            Select select = new Select(dropdownElement);

            // Print available options for debugging
            List<WebElement> options = select.getOptions();
            System.out.print("  Dropdown options: ");
            for (WebElement opt : options) {
                System.out.print("[" + opt.getText().trim() + "] ");
            }
            System.out.println();

            for (WebElement opt : options) {
                if (opt.getText().trim().equalsIgnoreCase(text)) {
                    select.selectByVisibleText(opt.getText().trim());
                    System.out.println("  Selected: " + opt.getText().trim());
                    return;
                }
            }

            for (WebElement opt : options) {
                if (opt.getText().trim().toLowerCase().contains(text.toLowerCase())) {
                    select.selectByVisibleText(opt.getText().trim());
                    System.out.println("  Partial match selected: " + opt.getText().trim() + " for: " + text);
                    return;
                }
            }

            Utils.BugReporter.reportFailure("Select " + text, locator.toString(), "No dropdown option found matching: " + text, driver);
        } catch (Exception e) {
            Utils.BugReporter.reportFailure("SelectDropdownCaseInsensitive: " + text, locator.toString(), e.getMessage(), driver);
        }
    }

    public static void selectDropdownByValue(WebDriver driver, By locator, String value) {
        if (value == null || value.trim().isEmpty()) {
            Utils.BugReporter.reportMissingData(locator.toString(), "Current Module");
            return;
        }

        try {
            WebElement dropdown = driver.findElement(locator);
            Select select = new Select(dropdown);
            select.selectByValue(value);
        } catch (Exception e) {
            Utils.BugReporter.reportFailure("SelectDropdownByValue: " + value, locator.toString(), e.getMessage(), driver);
        }
    }

    public static void waiT(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static void captureScreenshot(WebDriver driver, String testName) {
        TakesScreenshot ts = (TakesScreenshot) driver;
        File source = ts.getScreenshotAs(OutputType.FILE);
        File destination = new File("Screenshot/" + testName + ".png");

        try {
            FileUtils.copyFile(source, destination);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void refresh(WebDriver driver) {
        driver.navigate().refresh();
    }

    /**
     * Navigates to a sidebar menu item safely. Only clicks the parent menu if
     * the child link is not already visible. This prevents collapsing a menu
     * that is already open.
     *
     * @param driver WebDriver instance
     * @param parentMenu Text of the parent menu (e.g. "Masters", "Settings")
     * @param childMenu Text of the child menu item (e.g. "Commodity Master")
     */
    public static void navigateMenu(WebDriver driver, String parentMenu, String childMenu) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            By childLocator = By.xpath(
                    "//*[self::span or self::a][contains(normalize-space(text()),'" + childMenu + "')]"
            );

            boolean childVisible = false;
            try {
                WebElement child = shortWait.until(
                        ExpectedConditions.visibilityOfElementLocated(childLocator));
                childVisible = child.isDisplayed();
            } catch (Exception ignored) {
                // child not visible — need to expand parent
            }

            if (!childVisible) {
                // Click parent to expand
                By parentLocator = By.xpath(
                        "//*[self::span or self::a][contains(normalize-space(text()),'" + parentMenu + "')]"
                );
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                WebElement parentEl = wait.until(
                        ExpectedConditions.elementToBeClickable(parentLocator));
                parentEl.click();
                Thread.sleep(600);
            }

            // Click child
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement childEl = wait.until(
                    ExpectedConditions.elementToBeClickable(childLocator));
            try {
                childEl.click();
            } catch (Exception clickEx) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", childEl);
            }
            Thread.sleep(1000);

            System.out.println("[Nav] " + parentMenu + " > " + childMenu);
        } catch (Exception e) {
            throw new RuntimeException("[Nav] Failed to navigate to '"
                    + parentMenu + " > " + childMenu + "': " + e.getMessage(), e);
        }
    }

    /**
     * Searches for a record in the listing page using the search box and
     * verifies it exists.
     *
     * @param driver WebDriver instance
     * @param searchValue Value to search (usually the record name)
     * @param colIndex 1-based column index where the name appears in the table
     * @return true if found, false otherwise
     */
    public static boolean verifyRecordInTable(WebDriver driver, String searchValue, int colIndex) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // Clear and type in search box
            WebElement searchBox = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='search']")));
            searchBox.clear();
            searchBox.sendKeys(searchValue);
            Thread.sleep(1500);

            // Read all tbody rows
            List<WebElement> rows = driver.findElements(
                    By.xpath("//table//tbody//tr"));

            for (WebElement row : rows) {
                try {
                    String cellText = row
                            .findElement(By.xpath("./td[" + colIndex + "]"))
                            .getText().trim();
                    if (cellText.equalsIgnoreCase(searchValue)) {
                        System.out.println("[Verify] Record FOUND: " + searchValue);
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }

            System.out.println("[Verify] Record NOT found: " + searchValue);
            return false;
        } catch (Exception e) {
            System.out.println("[Verify] Exception during verification: " + e.getMessage());
            return false;
        }
    }

    /**
     * Clicks the Save button, then verifies a success toast message appears.
     *
     * If the toast is found → logs PASS and returns true.
     * If the toast is NOT found → captures a screenshot, clicks Cancel, logs FAIL and returns false.
     * In both cases execution continues — never throws or halts the suite.
     *
     * @param driver   WebDriver instance
     * @param stepName A descriptive label for reporting (e.g. "R-Panel Commodity Save")
     * @return true if save succeeded (toast found), false if it did not
     */
    public static boolean clickSaveAndVerify(WebDriver driver, String stepName) {
        try {
            // Expanded locators for Save/Update buttons
            String[] saveLocators = {
                "//button[normalize-space()='Save']",
                "//button[normalize-space()='Update']",
                "//input[@type='submit' and (contains(@value,'Save') or contains(@value,'Update'))]",
                "//button[contains(@class,'btn-success')]",
                "//button[@type='submit']",
                "//a[normalize-space()='Save']",
                "//a[normalize-space()='Update']"
            };

            WebElement btn = null;
            for (String xpath : saveLocators) {
                try {
                    btn = driver.findElement(By.xpath(xpath));
                    if (btn.isDisplayed()) {
                        System.out.println("[SaveVerify] Found Save/Update button via: " + xpath);
                        break;
                    }
                } catch (Exception ignored) {}
            }

            if (btn == null) {
                System.out.println("[SaveVerify] ✘ " + stepName + " → Save/Update button not found.");
                captureScreenshot(driver, "SaveMissing_" + stepName.replaceAll("[^a-zA-Z0-9]", "_"));
                return false;
            }

            // Click using JS for maximum reliability
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
                Thread.sleep(500);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            } catch (Exception clickEx) {
                System.out.println("[SaveVerify] JS Click failed, trying standard click: " + clickEx.getMessage());
                btn.click();
            }

            // --- Enhanced Toast Wait Loop ---
            String toast = "";
            boolean isSuccess = false;
            boolean isFail = false;
            
            System.out.println("[SaveVerify] Waiting for result toggle/toast...");
            for (int i = 0; i < 30; i++) { // Wait up to 15 seconds (30 * 500ms)
                toast = getToastMessageIfPresent(driver);
                if (!toast.isEmpty()) {
                    String lowerToast = toast.toLowerCase();
                    
                    // Check for Success indicators
                    if (lowerToast.contains("success") || lowerToast.contains("successfully") || 
                        lowerToast.contains("added") || lowerToast.contains("saved") || 
                        lowerToast.contains("updated") || lowerToast.contains("created")) {
                        isSuccess = true;
                        break;
                    }
                    
                    // Check for Failure indicators (Already exists, error, invalid, etc.)
                    if (lowerToast.contains("error") || lowerToast.contains("fail") || 
                        lowerToast.contains("already") || lowerToast.contains("exist") || 
                        lowerToast.contains("required") || lowerToast.contains("invalid")) {
                        isFail = true;
                        break;
                    }
                }
                Thread.sleep(500);
            }

            if (isSuccess) {
                System.out.println("[SaveVerify] ✔ " + stepName + " → PASS: " + toast);
                if (Main.test != null) {
                    Main.test.log(com.aventstack.extentreports.Status.PASS,
                            stepName + " saved successfully. Toast: " + toast);
                }
                return true;
            } else {
                // Failure or Timeout case
                String reason = isFail ? "Failure toast detected" : "Timeout waiting for result";
                System.out.println("[SaveVerify] ✘ " + stepName + " → " + reason + ". Toast: '" + toast + "'");
                
                if (isFail && !toast.isEmpty()) {
                    Main.currentModuleError = toast;
                }
                
                captureScreenshot(driver, "SaveFail_" + stepName.replaceAll("[^a-zA-Z0-9]", "_"));
                if (Main.test != null) {
                    Main.test.log(com.aventstack.extentreports.Status.FAIL,
                            stepName + " – " + reason + ". Toast: '" + toast + "'. Clicking Cancel.");
                }

                // Mandatory Click Cancel on Failure
                try {
                    By cancelBtn = By.xpath(
                            "//button[normalize-space()='Cancel'] | //a[normalize-space()='Cancel'] | //input[@type='button' and contains(@value,'Cancel')] | //button[contains(@class,'btn-danger')]");
                    WebElement cancel = driver.findElement(cancelBtn);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cancel);
                    System.out.println("[SaveVerify] Form cancelled successfully.");
                    Thread.sleep(1500);
                } catch (Exception cancelEx) {
                    System.out.println("[SaveVerify] Warning: Could not click Cancel: " + cancelEx.getMessage());
                }
                return false;
            }
        } catch (Exception e) {
            System.out.println("[SaveVerify] Exception: " + e.getMessage());
            captureScreenshot(driver, "SaveException_" + stepName.replaceAll("[^a-zA-Z0-9]", "_"));
            if (Main.test != null) {
                Main.test.log(com.aventstack.extentreports.Status.FAIL,
                        stepName + " – Exception: " + e.getMessage());
            }
            return false;
        }
    }

}
