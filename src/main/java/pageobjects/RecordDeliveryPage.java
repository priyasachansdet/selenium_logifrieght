package pageobjects;

import java.time.Duration;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class RecordDeliveryPage {
	WebDriver driver;
	WebDriverWait wait;
	public String statusText;
	public String tripStatusText;
	Logger logger;

	public RecordDeliveryPage(WebDriver driver,Logger logger) {
		this.driver = driver;
		this.logger=logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
	}


	@FindBy(xpath="//img[@original-title='Record Delivery']")
	WebElement recordDeliveryButton;

	@FindBy(xpath="//input[@id='default_delivery_time']")
	WebElement deliveryTimeInputbox;

	@FindBy(xpath="//table[@id='bulk_record_delivery_table']//input[@class='lr_select']")
	WebElement checkBox;
	@FindBy(xpath = "//input[@id='all_consignments']")
	WebElement selectAllCheckBox;

	private final By deliveredStatusCellBy =
			By.xpath("//table//tbody/tr/td[@class='noprint']/a");

	@FindBy(xpath="//span//button[text()='Submit']")
	WebElement submitButton;

	public void clickOnRecordDeliveryButton() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement recordDeliveryBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
				By.xpath("//a[./img[@title='Record Delivery']]")));

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", recordDeliveryBtn);
	}


	public void updateDeliveryTimeByTwoMinutes() {

		String currentTime = driver.findElement(By.xpath("//input[@id='default_delivery_time']")).getAttribute("value");
		String updatedTime = CommonUtils.addMinutesToTime(currentTime, 2);

		WebElement inputBox = driver.findElement(By.xpath("//input[@id='default_delivery_time']"));
		inputBox.clear();
		inputBox.sendKeys(updatedTime);
		logger.info("Updated delivery time by two minutes: " + updatedTime);

	}

	public void selectCheckBox() {

		checkBox.click();
		logger.info("Selected checkbox for consignment");

	}
	public void selectAllCheckBoxClick() {

		selectAllCheckBox.click();
		logger.info("Selected All checkbox for consignment");

	}
	public void clickOnSubmitButton() {

		submitButton.click();
		logger.info("Clicked on Submit button");

	}

	public boolean isConsignmentDelivered(WebDriver driver) {
		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			WebElement statusCell = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//table//tbody/tr/td[@class='noprint']/a")));

			statusText = statusCell.getText().trim();
			logger.info("Consignment status text: " + statusText);

			System.out.println("Status Text: " + statusText);

			return statusText.equalsIgnoreCase("Delivered");
		} catch (Exception e) {
			logger.error("Failed to get delivery status: " + e.getMessage());
			statusText = "";
			return false;
		}
	}

	public String getStatusText() {
		return statusText;
	}

	public String getTripColsedText() {
		WebElement tripStausTextElement = driver.findElement(By.xpath("//div[@class='primary']//h3"));
		tripStatusText = tripStausTextElement.getText();
		System.out.println("Trip Status Text: " + tripStatusText);
		return tripStatusText;
	}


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

}
