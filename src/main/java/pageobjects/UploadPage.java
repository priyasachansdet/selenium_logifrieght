package pageobjects;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import utils.CommonUtils;
import utils.WaitUtils;

public class UploadPage {

	WebDriver driver;
	Logger logger;

	public UploadPage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
	}

	// ---------------- LOCATORS ----------------

	private final By uploadButton =
			By.xpath("//img[@alt='Upload File']");

	private final By fileInput =
			By.xpath("//input[@type='file']");

	private final By uploadSubmitButton =
			By.xpath("//button[normalize-space()='Submit']");

	private final By successMessage =
			By.cssSelector("div.notice.flash");

	// ---------------- ACTIONS ----------------

//	public void clickOnUploadButton() {
//		WaitUtils.safeClick(driver, uploadButton);
//		logger.info("Clicked on Upload button");
//	}

	public void uploadFile(String relativeFilePath) {
		CommonUtils.uploadFile(
				driver,
				driver.findElement(fileInput),
				relativeFilePath
		);
		logger.info("File uploaded: " + relativeFilePath);
	}

//	public void clickOnSubmitButton() {
//		WaitUtils.safeClick(driver, uploadSubmitButton);
//		logger.info("Clicked on Upload Submit button");
//	}

//	public String getUploadSuccessMessage() {
//		String message =
//				WaitUtils.waitForVisible(driver, successMessage)
//						.getText()
//						.trim();
//
//		logger.info("Upload success message: " + message);
//		return message;
//	}
}