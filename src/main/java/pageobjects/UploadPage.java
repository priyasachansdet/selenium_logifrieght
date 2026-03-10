package pageobjects;

import java.time.Duration;
import java.util.List;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class UploadPage {

	
	 WebDriver driver;
	    WebDriverWait wait;
	    Logger logger;

	    public UploadPage(WebDriver driver, Logger logger) {
	        this.driver = driver;
	        this.logger = logger;
	        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	        PageFactory.initElements(driver, this);
	    }
	
	
	@FindBy(xpath="//div[@id='file_upload_action_chosen']//a")
	WebElement transactionDropdown;
	
	@FindBy(xpath="//div[@id='file_upload_action_chosen']//input")
	WebElement transactionInputbox;
	
	@FindBy(xpath="//div[@id='file_upload_action_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> transactionlist;
	
	
	
	@FindBy(xpath="//div[@id='file_upload_import_translation_header_id_chosen']//a")
	WebElement importTranslationDropdown;
	
	@FindBy(xpath="//div[@id='file_upload_import_translation_header_id_chosen']//input[@type='text']")
	WebElement importTranslationinputbox;
	
	@FindBy(xpath="//div[@id='file_upload_import_translation_header_id_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> importTranslationlist;
	
	
	
	@FindBy(xpath="//div[@id='file_upload_shipper_id_chosen']//a")
	WebElement shipperDropdown;
	
	@FindBy(xpath="//div[@id='file_upload_shipper_id_chosen']//input")
	WebElement shipperInputBox;
	
	@FindBy(xpath="//div[@id='file_upload_shipper_id_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> shipperlist;
	
	
	
	@FindBy(xpath = "//input[@id='file_upload_document']")
	WebElement chooseFileElement;
	 
	@FindBy(css = "button[type='submit']")
	WebElement upload;

	@FindBy(xpath = "//div[@class='notice flash']")
	WebElement successFlashMsg;
	@FindBy(xpath = "//div[@id='errorExplanation']//h2")
	WebElement errorMsgBox;
	
	@FindBy(xpath="//span[normalize-space()='Status']")
	WebElement statusButton;
	
	@FindBy(xpath="(//table[@class='data zebra invisible_table']//tr[2]//td)[7]")
	WebElement ErrorFilestatus;
	
	@FindBy(xpath="(//table[@class='data zebra invisible_table']//tr[2]//td)[5]")
	WebElement compleatedStatus;
	
	
	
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

	    public void fileUpload(String path) {
	        logger.info("Uploading file: " + path);
	        CommonUtils.uploadFile(driver, chooseFileElement, path);
	    }

	    public void clickUploadBtn() {
	        logger.info("Clicking Upload button.");
	        upload.click();
	    }

//	    public void clickONstatusButton() {
//	        logger.info("Clicking Status button.");
//	        statusButton.click();
//	    }
public void clickONstatusButton() {
	logger.info("Clicking Status button.");

	WebElement status = wait.until(ExpectedConditions.refreshed(
			ExpectedConditions.elementToBeClickable(statusButton)
	));

	status.click();
}

	    public String getCompletedStatus() {
	        String status = compleatedStatus.getText().trim();
	        logger.info("Completed status is: " + status);
	        return status;
	    }

	    public boolean handleErrorFileStatus() {
	        String errorText = ErrorFilestatus.getText().trim();
	        if (errorText.isEmpty()) {
	            logger.info("No error file found. Upload successful.");
	            return true;
	        } else {
	            logger.warn("Error file found. Upload not successful.");
	            ErrorFilestatus.click();
	            logger.info("Clicked on Error File link.");
	            return false;
	        }
	    }
	public void validateUploadResult() {
		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
			// First check if success message is visible
			wait.until(ExpectedConditions.or(
					ExpectedConditions.visibilityOf(successFlashMsg),
					ExpectedConditions.visibilityOf(errorMsgBox)
			));

			if (successFlashMsg.isDisplayed() && successFlashMsg.getText().contains("Successfully accepted file for processing")) {
				logger.info("File upload successful: " + successFlashMsg.getText());
				clickONstatusButton();
			} else if (errorMsgBox.isDisplayed()) {
				String errorText = errorMsgBox.getText();
				logger.error("File upload failed. Error: " + errorText);
				throw new RuntimeException("File upload failed: " + errorText);
			}

		} catch (Exception e) {
			throw new RuntimeException("Neither success nor error message appeared. Upload validation failed.", e);
		}
	}
	
	
	
}
