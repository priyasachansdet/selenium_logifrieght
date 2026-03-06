package pageobjects;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.CommonUtils;
import utils.WaitUtils;

import java.util.List;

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
	@FindBy(xpath="//div[@id='file_upload_import_translation_header_id_chosen']//a")
	WebElement importTranslationDropdown;
	@FindBy(xpath="//div[@id='file_upload_shipper_id_chosen']//a")
	WebElement shipperDropdown;

	@FindBy(xpath="//div[@id='file_upload_shipper_id_chosen']//input")
	WebElement shipperInputBox;

	@FindBy(xpath="//div[@id='file_upload_shipper_id_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> shipperlist;
	@FindBy(xpath="//div[@id='file_upload_action_chosen']//a")
	WebElement transactionDropdown;

	@FindBy(xpath="//div[@id='file_upload_action_chosen']//input")
	WebElement transactionInputbox;

	@FindBy(xpath="//div[@id='file_upload_action_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> transactionlist;

	@FindBy(xpath="//div[@id='file_upload_import_translation_header_id_chosen']//input[@type='text']")
	WebElement importTranslationinputbox;

	@FindBy(xpath="//div[@id='file_upload_import_translation_header_id_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> importTranslationlist;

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


	public void selectTransaction(String transctioninput) {
		logger.info("Selecting transaction: " + transctioninput);
		CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, transactionDropdown, transactionInputbox, transactionlist, transctioninput);
	}

	public void selectImportTranslation(String importTransalation) {
		logger.info("Selecting import translation: " + importTransalation);
		CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, importTranslationDropdown, importTranslationinputbox, importTranslationlist, importTransalation);
	}

	public void selectShipper(String shipper) {
		logger.info("Selecting shipper: " + shipper);
		CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, shipperDropdown, shipperInputBox, shipperlist, shipper);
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