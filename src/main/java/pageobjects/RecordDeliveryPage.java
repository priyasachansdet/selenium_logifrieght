package pageobjects;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;
import utils.WaitUtils;

public class RecordDeliveryPage {

	private WebDriver driver;
	private WebDriverWait wait;
	private Logger logger;

	private String statusText;
	private String tripStatusText;

	// ---------------- CONSTRUCTOR ----------------

	public RecordDeliveryPage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(45));
		PageFactory.initElements(driver, this); // safe (no dynamic elements here)
	}

	// ---------------- LOCATORS (By only for dynamic elements) ----------------

	private final By recordDeliveryButtonBy =
			By.xpath("//a[./img[@title='Record Delivery']]");

	private final By deliveryTimeInputBy =
			By.id("default_delivery_time");

	private final By recordDeliveryTableBy =
			By.id("bulk_record_delivery_table");

	private final By lrCheckBoxesBy =
			By.xpath("//table[@id='bulk_record_delivery_table']//input[contains(@class,'lr_select')]");

	private final By submitButtonBy =
			By.xpath("//span//button[text()='Submit']");

	private final By deliveredStatusCellBy =
			By.xpath("//table//tbody/tr/td[@class='noprint']/a");

	private final By tripStatusBy =
			By.xpath("//div[@class='primary']//h3");

	// ---------------- ACTION METHODS ----------------

	public void clickOnRecordDeliveryButton() {

		// 1️⃣ Wait until Record Delivery button is clickable
		WebElement recordDeliveryBtn =
				wait.until(ExpectedConditions.elementToBeClickable(recordDeliveryButtonBy));

		// 2️⃣ Scroll + JS click (safe)
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView(true); arguments[0].click();",
				recordDeliveryBtn
		);

		logger.info("Clicked on Record Delivery button");

		// 3️⃣ WAIT until Record Delivery page is fully loaded
		wait.until(ExpectedConditions.visibilityOfElementLocated(recordDeliveryTableBy));

		logger.info("Record Delivery page loaded successfully");
	}

	/**
	 * Safe time update
	 * - Skips if field not present
	 * - No exception thrown
	 */
	public void updateDeliveryTimeByTwoMinutes() {

		List<WebElement> timeFields = driver.findElements(deliveryTimeInputBy);

		if (timeFields.isEmpty()) {
			logger.warn("Delivery time input not present. Skipping update.");
			return;
		}

		WebElement inputBox =
				wait.until(ExpectedConditions.visibilityOf(timeFields.get(0)));

		String currentTime = inputBox.getAttribute("value");

		if (currentTime == null || currentTime.isEmpty()) {
			logger.warn("Delivery time is empty. Skipping update.");
			return;
		}

		String updatedTime = CommonUtils.addMinutesToTime(currentTime, 2);

		inputBox.click();
		inputBox.clear();
		inputBox.sendKeys(updatedTime);

		logger.info("Updated delivery time to: " + updatedTime);
	}

	/**
	 * ✅ MOST IMPORTANT FIX
	 * - No @FindBy
	 * - Waits for table
	 * - Waits for rows
	 * - JS click
	 */
	public void selectCheckBox() {

		// 1️⃣ Wait for table to be visible
		wait.until(ExpectedConditions.visibilityOfElementLocated(recordDeliveryTableBy));

		// 2️⃣ Wait until at least one LR checkbox is present
		wait.until(driver -> driver.findElements(lrCheckBoxesBy).size() > 0);

		// 3️⃣ Fetch checkbox dynamically
		WebElement checkbox = driver.findElements(lrCheckBoxesBy).get(0);

		// 4️⃣ Scroll & JS click (most reliable)
		((JavascriptExecutor) driver)
				.executeScript("arguments[0].scrollIntoView(true);", checkbox);

		((JavascriptExecutor) driver)
				.executeScript("arguments[0].click();", checkbox);

		logger.info("Selected LR checkbox for delivery");
	}

	public void clickOnSubmitButton() {

		WebElement submitButton =
				wait.until(ExpectedConditions.elementToBeClickable(submitButtonBy));

		((JavascriptExecutor) driver)
				.executeScript("arguments[0].click();", submitButton);

		logger.info("Clicked on Submit button");
	}

	// ---------------- VALIDATIONS ----------------

	public boolean isConsignmentDelivered() {
		try {
			WebElement statusCell =
					wait.until(ExpectedConditions.visibilityOfElementLocated(deliveredStatusCellBy));

			statusText = statusCell.getText().trim();
			logger.info("Consignment status: " + statusText);

			return statusText.equalsIgnoreCase("Delivered");

		} catch (TimeoutException e) {
			logger.error("Delivery status not visible within timeout", e);
			statusText = "";
			return false;
		}
	}

	public String getStatusText() {
		return statusText;
	}

	public String getTripColsedText() {

		WebElement tripStatusElement =
				wait.until(ExpectedConditions.visibilityOfElementLocated(tripStatusBy));

		tripStatusText = tripStatusElement.getText().trim();
		logger.info("Trip status text: " + tripStatusText);

		return tripStatusText;
	}

	/**
	 * Optional wait if backend is slow
	 */
	public boolean waitUntilConsignmentDelivered() {

		By deliveredStatusBy =
				By.xpath("//span[contains(text(),'Delivered') or contains(text(),'DELIVERED')]");

		try {
			wait.until(ExpectedConditions.refreshed(
					ExpectedConditions.visibilityOfElementLocated(deliveredStatusBy)
			));
			return true;
		} catch (TimeoutException e) {
			return false;
		}
	}


}