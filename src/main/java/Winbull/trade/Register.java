package Winbull.trade;

import Utils.PropertyUtil;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.Status;

public class Register {

	public static int[] execute(WebDriver driver)
	{
		   int passCount = 0;
	        int failCount = 0;
	        
	    	int lastRow = ExcelUtils.regissheet.getLastRowNum();
			System.out.println(lastRow);

			for (int i = 1; i <= lastRow; i++) {

				try {
					Row row = ExcelUtils.regissheet.getRow(i);
					if (row == null)
						continue;
					DataFormatter formatter = new DataFormatter();
					String name = formatter.formatCellValue(row.getCell(1));
					String cname = formatter.formatCellValue(row.getCell(2));
					String addre = formatter.formatCellValue(row.getCell(3));
					String mail = formatter.formatCellValue(row.getCell(4));
					String whatno = formatter.formatCellValue(row.getCell(5));
					String gst = formatter.formatCellValue(row.getCell(6));
					String mob = formatter.formatCellValue(row.getCell(7));
					String pass = formatter.formatCellValue(row.getCell(8));
					String repass = formatter.formatCellValue(row.getCell(9));
					String agre = formatter.formatCellValue(row.getCell(10));
					String exec = formatter.formatCellValue(row.getCell(11));
					String userpath = PropertyUtil.getProperty("loginpath");
					Bfun.openURL(driver, userpath);
					
					Thread.sleep(2000);
					Bfun.click(driver, By.cssSelector("div.tradeimg.hidden-xs a"));
					Thread.sleep(2000);
					Bfun.click(driver, By.xpath("//span[1]/a"));
					Bfun.type(driver, By.id("cus_name"), name);
					Bfun.type(driver, By.id("cus_company_name"), cname);
					Bfun.type(driver, By.id("cus_address"), addre);
					Bfun.type(driver, By.id("cus_email"), mail);
					Bfun.type(driver, By.id("cus_whatsapp"), whatno);
					Bfun.type(driver, By.id("cus_gstno"), gst);
					Bfun.type(driver, By.id("cus_mobile"), mob);
					Bfun.type(driver, By.id("cus_login_password"), pass);
					Bfun.type(driver, By.id("retype_password"), repass);
					Bfun.setCheckbox(driver, By.id("terms"), agre);
					
					Thread.sleep(1000); // Give a short moment before clicking
					
					// Click the Register button
					Bfun.click(driver, By.id("generateOTP"));
					
					Thread.sleep(2000); // Wait for the response (e.g., OTP sent message)
					
					// Basic verification checking if the OTP form step appears or error toast appears
					String alertText = Bfun.getToastMessageIfPresent(driver);
					if (!alertText.isEmpty()) {
						System.out.println("Registration alert: " + alertText);
						if(alertText.toLowerCase().contains("otp sent")) {
							Main.test.log(Status.PASS, "Registration form filled correctly: " + alertText);
							ExcelUtils.writeregisResult(i, "Pass", alertText);
							passCount++;
						} else {
							Main.test.log(Status.FAIL, "Registration failed: " + alertText);
							Bfun.captureScreenshot(driver, "Register_Failed_" + i);
							ExcelUtils.writeregisResult(i, "Fail", alertText);
							failCount++;
						}
					} else {
                        boolean isOtpVisible = driver.findElements(By.id("otp")).size() > 0 && driver.findElement(By.id("otp")).isDisplayed();
                        if(isOtpVisible) {
                            Main.test.log(Status.PASS, "Registration form completed, OTP page visible.");
                            ExcelUtils.writeregisResult(i, "Pass", "OTP page visible");
                            passCount++;
                        } else {
                            Main.test.log(Status.FAIL, "OTP form not visible and no error alert captured.");
                            Bfun.captureScreenshot(driver, "Register_Failed_Unknown_" + i);
                            ExcelUtils.writeregisResult(i, "Fail", "Unknown error");
                            failCount++;
                        }
					}
					
				}catch (Exception e) {
	                System.out.println("Error at row " + i + ": " + e.getMessage());
	                Main.test.log(Status.FAIL, "Exception at row " + i + ": " + e.getMessage());
	                Bfun.captureScreenshot(driver, "Register_Failed_Exception_" + i);
	                ExcelUtils.writeregisResult(i, "Fail", "Exception: " + e.getMessage());
	                failCount++;
				}

			}
		 return new int[]{passCount, failCount};
	}
}