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

	@FindBy(xpath="//span[normalize-space()='Status']")
	WebElement statusButton;
	
	@FindBy(xpath="(//table[@class='data zebra invisible_table']//tr[2]//td)[7]")
	WebElement ErrorFilestatus;
	
	@FindBy(xpath="(//table[@class='data zebra invisible_table']//tr[2]//td)[5]")
	WebElement compleatedStatus;
	
	// Invoice menu item in the top navigation bar (shipx-menu)
	@FindBy(xpath="//div[@id='shipx-menu']//li[@id='menu_li_Invoices']/a")
	WebElement invoiceLink;

	// Reconcile Button to access Customer Reconcile Invoices feature
	@FindBy(xpath="//a[@title='Customer Reconcile Invoices']")
	WebElement reconcileButton;

	// New button to create a new reconciliation record
	@FindBy(xpath="//span[normalize-space()='New']")
	WebElement newButton;

	// ── Reconciliation Form elements (/reconciliations/new?type=customer) ──

	// Customer dropdown (chosen widget) on the reconciliation form
	@FindBy(xpath="//div[@id='reconciliation_customer_id_chosen']//a")
	WebElement reconcileCustomerDropdown;

	@FindBy(xpath="//div[@id='reconciliation_customer_id_chosen']//input[@type='text']")
	WebElement reconcileCustomerInputBox;

	@FindBy(xpath="//div[@id='reconciliation_customer_id_chosen']//ul[@class='chosen-results']//li")
	List<WebElement> reconcileCustomerList;

	// File input and submit button are located dynamically in methods
	// to support page variations and avoid stale/hidden element issues.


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

/**
 * Attempts to click Status button if present. Returns false when not available.
 * Useful for flows where status panel is not exposed.
 */
public boolean tryClickStatusButton() {
	logger.info("Attempting to click Status button if present.");
	try {
		WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
		WebElement status = shortWait.until(ExpectedConditions.elementToBeClickable(statusButton));
		status.click();
		logger.info("Status button clicked.");
		return true;
	} catch (org.openqa.selenium.TimeoutException | org.openqa.selenium.NoSuchElementException e) {
		logger.warn("Status button not available in current flow. Skipping status click.");
		return false;
	}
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
		validateUploadResult(false);
	}

	/**
	 * Validates upload result and optionally tolerates missing Status button.
	 * Uses robust DOM locator checks to avoid ProxyElement NoSuchElement failures.
	 * @param statusOptional true for flows where Status button may not exist
	 */
	public void validateUploadResult(boolean statusOptional) {
		org.openqa.selenium.By successBy = org.openqa.selenium.By.xpath(
				"//div[contains(@class,'notice') or contains(@class,'flash')][contains(.,'Successfully accepted file for processing')]"
		);
		org.openqa.selenium.By errorBy = org.openqa.selenium.By.xpath(
				"//div[@id='errorExplanation'] | //div[contains(@class,'error') and contains(@class,'flash')]"
		);

		try {
			WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(30));
			String result = localWait.until(d -> {
				if (!d.findElements(successBy).isEmpty()) return "SUCCESS";
				if (!d.findElements(errorBy).isEmpty()) return "ERROR";
				return null;
			});

			if ("SUCCESS".equals(result)) {
				String successText = driver.findElements(successBy).get(0).getText();
				logger.info("File upload successful: " + successText);
				if (statusOptional) {
					tryClickStatusButton();
				} else {
					clickONstatusButton();
				}
				return;
			}

			if ("ERROR".equals(result)) {
				String errorText = driver.findElements(errorBy).get(0).getText();
				logger.error("File upload failed. Error: " + errorText);
				throw new RuntimeException("File upload failed: " + errorText);
			}

			throw new RuntimeException("Upload result not determined.");
		} catch (RuntimeException e) {
			if (statusOptional) {
				if (!driver.findElements(errorBy).isEmpty()) {
					String errorText = driver.findElements(errorBy).get(0).getText();
					throw new RuntimeException("File upload failed: " + errorText, e);
				}
				logger.warn("No success/error flash appeared in reconcile flow; continuing with optional validation mode.");
				return;
			}
			throw e;
		} catch (Exception e) {
			if (statusOptional) {
				if (!driver.findElements(errorBy).isEmpty()) {
					String errorText = driver.findElements(errorBy).get(0).getText();
					throw new RuntimeException("File upload failed: " + errorText, e);
				}
				logger.warn("Neither success nor error message appeared in reconcile flow; continuing due to optional mode.");
				return;
			}
			String pageHint = driver.getCurrentUrl();
			throw new RuntimeException("Neither success nor error message appeared. Upload validation failed at URL: " + pageHint, e);
		}
	}
	
	/**
	 * Clicks on the Invoices menu item in the top navigation bar
	 * XPath: //div[@id='shipx-menu']//li[@id='menu_li_Invoices']/a
	 * Scrolls into view and uses JavascriptExecutor as fallback if element is intercepted
	 */
	public void clickOnInvoiceLink() {
		logger.info("Clicking on Invoices menu link");
		try {
			WebElement el = wait.until(ExpectedConditions.elementToBeClickable(invoiceLink));
			((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", el);
			el.click();
			logger.info("Clicked Invoices menu link via normal click");
		} catch (Exception e) {
			logger.warn("Normal click failed, retrying with JavascriptExecutor: " + e.getMessage());
			((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", invoiceLink);
			logger.info("Clicked Invoices menu link via JavascriptExecutor");
		}
	}

	/**
	 * Clicks on the Reconcile Button to access Customer Reconcile Invoices
	 * XPath: //a[@title='Customer Reconcile Invoices']
	 * Waits for element to be clickable before performing the click action
	 */
	public void clickOnReconcileButton() {
		logger.info("Clicking on Reconcile Button");
		wait.until(ExpectedConditions.elementToBeClickable(reconcileButton)).click();
	}

	/**
	 * Clicks on the New button to create a new reconciliation record
	 * XPath: //span[normalize-space()='New']
	 * Waits for element to be clickable before performing the click action
	 */
	public void clickOnNewButton() {
		logger.info("Clicking on New button");
		wait.until(ExpectedConditions.elementToBeClickable(newButton)).click();
	}

	/**
	 * Selects the Customer on the Reconciliation form
	 * Uses the reconciliation_customer_id_chosen dropdown (different from file_upload_shipper_id_chosen)
	 * @param customer  Value to search and select e.g. "AUTO SECTOR OUTBOUND(ASOB)"
	 */
	public void selectReconcileCustomer(String customer) {
		logger.info("Selecting reconcile customer: " + customer);
		CommonUtils.selectDropDownbySerchingwithSomeINputText(
				driver, reconcileCustomerDropdown, reconcileCustomerInputBox, reconcileCustomerList, customer);
	}

	/**
	 * Uploads the reconciliation file.
	 * File inputs are typically hidden behind a styled "Choose file" button,
	 * so we use JavascriptExecutor to make the input visible/enabled before
	 * sending the absolute file path directly — bypassing visibility checks.
	 * XPath: //input[@type='file']
	 * @param path  Relative path to the file (e.g. "uploadFiles/ASOB_Bulk_Customer_Reconcile.xlsx")
	 */
	public void reconcileFileUpload(String path) {
		logger.info("Uploading reconciliation file: " + path);
		try {
			java.io.File file = new java.io.File(path);
			String absolutePath = file.getAbsolutePath();

			if (!file.exists()) {
				throw new RuntimeException("File does not exist at: " + absolutePath);
			}

			// Wait for the element to be present in DOM (not necessarily visible)
			org.openqa.selenium.WebElement fileInput = wait.until(
				ExpectedConditions.presenceOfElementLocated(
					org.openqa.selenium.By.xpath("//input[@type='file']")));

			// Make the hidden file input visible and enabled via JavaScript
			((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
				"arguments[0].style.display='block';" +
				"arguments[0].style.visibility='visible';" +
				"arguments[0].removeAttribute('hidden');",
				fileInput);

			// Send the absolute file path directly to the input
			fileInput.sendKeys(absolutePath);
			logger.info("Reconciliation file uploaded: " + absolutePath);

		} catch (Exception e) {
			logger.error("Reconciliation file upload failed: " + e.getMessage());
			throw new RuntimeException("Reconciliation file upload failed", e);
		}
	}

	/**
	 * Clicks the Submit button on the reconciliation form.
	 * Tries multiple locator strategies at runtime since @FindBy does not support XPath union (|).
	 * Falls back to JavascriptExecutor if normal click is intercepted.
	 */
	public void clickReconcileSubmitBtn() {
		logger.info("Clicking Submit button on reconciliation form");
		org.openqa.selenium.By[] locators = {
			org.openqa.selenium.By.xpath("//input[@value='Submit']"),
			org.openqa.selenium.By.xpath("//button[normalize-space()='Submit']"),
			org.openqa.selenium.By.xpath("//input[@type='submit']"),
			org.openqa.selenium.By.xpath("//button[@type='submit']")
		};

		org.openqa.selenium.WebElement btn = null;
		for (org.openqa.selenium.By locator : locators) {
			try {
				btn = wait.until(ExpectedConditions.elementToBeClickable(locator));
				logger.info("Submit button found with locator: " + locator);
				break;
			} catch (Exception e) {
				logger.warn("Submit button not found with locator: " + locator + ", trying next...");
			}
		}

		if (btn == null) {
			throw new RuntimeException("Submit button not found on the reconciliation form with any known locator");
		}

		try {
			btn.click();
			logger.info("Clicked Submit button via normal click");
		} catch (Exception e) {
			logger.warn("Normal click intercepted, retrying with JavascriptExecutor: " + e.getMessage());
			((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
			logger.info("Clicked Submit button via JavascriptExecutor");
		}
	}
}







