package Winbull.trade;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.Status;

public class Userlogin {

    public static int[] execute(WebDriver driver) {
        int passCount = 0;
        int failCount = 0;

        int lastRow = ExcelUtils.usersheet.getLastRowNum();
        System.out.println("Userlogin module rows: " + lastRow);
        DataFormatter formatter = new DataFormatter();

        for (int i = 1; i <= lastRow; i++) {

            try {
                Row row = ExcelUtils.usersheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String url = formatter.formatCellValue(row.getCell(0));
                String user = formatter.formatCellValue(row.getCell(1));
                String pwd = formatter.formatCellValue(row.getCell(2));

                System.out.println("Processing URL: " + url + " | User: " + user);

                if (url == null || url.trim().isEmpty()) {
                    continue;
                }

                Bfun.openURL(driver, url);
                Thread.sleep(2500);

                // ── Click Login link (multiple fallback locators) ──
                boolean loginLinkClicked = false;
                String[] loginLinkXpaths = {
                    "//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]",
                    "//a[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'sign in')]",
                    "//a[contains(@href,'login') or contains(@href,'client_login')]",
                    "/html/body/div[6]/div/div/div[2]/div[1]/a"
                };
                for (String lx : loginLinkXpaths) {
                    try {
                        java.util.List<org.openqa.selenium.WebElement> els =
                            driver.findElements(By.xpath(lx));
                        if (!els.isEmpty()) {
                            ((org.openqa.selenium.JavascriptExecutor) driver)
                                .executeScript("arguments[0].click();", els.get(0));
                            loginLinkClicked = true;
                            Thread.sleep(1500);
                            break;
                        }
                    } catch (Exception ignored) {}
                }
                if (!loginLinkClicked) {
                    System.out.println("[Userlogin] Login link not found — navigating directly.");
                    String loginUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
                    Bfun.openURL(driver, loginUrl + "/index.php/C_client_main/index");
                    Thread.sleep(1500);
                }

                // ── Fill username (try multiple field IDs/names) ──
                String[] userFields = {"user_name", "username", "mobile_no", "email", "mobile"};
                boolean userTyped = false;
                for (String fid : userFields) {
                    try {
                        if (!driver.findElements(By.id(fid)).isEmpty()) {
                            Bfun.type(driver, By.id(fid), user);
                            userTyped = true; break;
                        }
                        if (!driver.findElements(By.name(fid)).isEmpty()) {
                            Bfun.type(driver, By.name(fid), user);
                            userTyped = true; break;
                        }
                    } catch (Exception ignored) {}
                }
                if (!userTyped) System.out.println("[Userlogin] Could not find username field.");

                // ── Fill password ──
                String[] pwdFields = {"password", "pwd", "pass"};
                boolean pwdTyped = false;
                for (String fid : pwdFields) {
                    try {
                        if (!driver.findElements(By.id(fid)).isEmpty()) {
                            Bfun.type(driver, By.id(fid), pwd);
                            pwdTyped = true; break;
                        }
                        if (!driver.findElements(By.name(fid)).isEmpty()) {
                            Bfun.type(driver, By.name(fid), pwd);
                            pwdTyped = true; break;
                        }
                    } catch (Exception ignored) {}
                }
                if (!pwdTyped) System.out.println("[Userlogin] Could not find password field.");

                // ── Click submit ──
                String[] submitXpaths = {
                    "//*[@id='login']//button[@type='submit']",
                    "//button[@type='submit']",
                    "//input[@type='submit']",
                    "//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]"
                };
                for (String sx : submitXpaths) {
                    try {
                        java.util.List<org.openqa.selenium.WebElement> sels =
                            driver.findElements(By.xpath(sx));
                        if (!sels.isEmpty()) {
                            ((org.openqa.selenium.JavascriptExecutor) driver)
                                .executeScript("arguments[0].click();", sels.get(0));
                            break;
                        }
                    } catch (Exception ignored) {}
                }

                Thread.sleep(2000);

                String toastMsg = Bfun.getToastMessageIfPresent(driver);
                boolean isSuccess = false;
                String resultMsg = "";

                if (!toastMsg.isEmpty()) {
                    System.out.println("User Login Toast: " + toastMsg);
                    if (toastMsg.toLowerCase().contains("success") || toastMsg.toLowerCase().contains("welcome") || toastMsg.toLowerCase().contains("logged")) {
                        isSuccess = true;
                        resultMsg = toastMsg;
                    } else {
                        isSuccess = false;
                        resultMsg = toastMsg;
                    }
                } else {
                    // Assume success if no error toast or if user interface is visible. 
                    // Look for generic user dashboard elements.
                    try {
                        boolean isDash = driver.findElements(By.xpath("//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'dashboard') or contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'trade')]")).size() > 0;

                        if (isDash) {
                            isSuccess = true;
                            resultMsg = "Logged in successfully";
                        } else {
                            isSuccess = false;
                            resultMsg = "Login failed, no dashboard or success indicator found";
                        }
                    } catch (Exception e) {
                        isSuccess = false;
                        resultMsg = "Error identifying success state: " + e.getMessage();
                    }
                }

                if (isSuccess) {
                    Main.test.log(Status.PASS, "User Login successful for user: " + user + " Msg: " + resultMsg);
                    ExcelUtils.writeuserLoginResult(i, "Pass", resultMsg);
                    passCount++;
                } else {
                    String errorMsg = "";
                    try {
                        errorMsg = Bfun.getText(driver, By.xpath("//div[contains(@class,'alert') or contains(@class,'error')]"));
                        if (!errorMsg.isEmpty()) {
                            resultMsg = errorMsg;
                        }
                    } catch (Exception e) {
                        // ignore
                    }

                    Main.test.log(Status.FAIL, "User Login failed for user: " + user + " | Note: " + resultMsg);
                    ExcelUtils.writeuserLoginResult(i, "Fail", resultMsg);
                    Bfun.captureScreenshot(driver, "UserLogin_Failed_" + i);
                    failCount++;
                }

            } catch (Exception e) {
                Main.test.log(Status.FAIL, "User Login Exception occurred: " + e.getMessage());
                ExcelUtils.writeuserLoginResult(i, "Fail", "Exception: " + e.getMessage());
                Bfun.captureScreenshot(driver, "UserLogin_Exception_" + i);
                failCount++;
            }
        }

        return new int[]{passCount, failCount};
    }
}
