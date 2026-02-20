package pageobjects;

import java.time.LocalTime;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import utils.CommonUtils;
import utils.WaitUtils;

public class DispatchPage {

	WebDriver driver;
	Logger logger;

	public DispatchPage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//img[@original-title='Confirm to Dispatch']")
	WebElement confirmToDispatchButton;

	@FindBy(xpath = "//img[@original-title='Dispatch']")
	WebElement dispatchButton;

	@FindBy(xpath = "//input[@id='event_reported_by']")
	WebElement reportedByInputbox;

	@FindBy(xpath = "//span[@class='button']")
	WebElement dispatchTripSubmitButton;

	@FindBy(xpath = "//div[@class='primary']//h3")
	WebElement dispatchedTextElement;

	@FindBy(xpath = "//div[@class='primary']//h3/img")
	WebElement dispatchedTextImage;

	/*
	 * public void clickOnConfirmToDispatch() {
	 * wait.until(ExpectedConditions.elementToBeClickable(confirmToDispatchButton)).
	 * click(); logger.info("Clicked on Confirm to Dispatch button"); }
	 */

	public void clickOnDispatchButton() {

		WebElement dispatchBtn = WaitUtils.waitForElementToBeVisible(
				driver.findElement(By.xpath("//a[./img[@title='Dispatch']]")));

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);
		logger.info("Clicked on Dispatch button using JavaScript");
	}

	public void clickingOnDispatchButton() {

		try {

			By dispatchLocator = By.xpath("//img[@alt='Dispatch' or @title='Dispatch' or @original-title='Dispatch']");

			boolean isDispatchReady = false;

			try {
				isDispatchReady = CommonUtils.waitForDispatchText(dispatchLocator, "Dispatch", 3);
			} catch (Exception e) {
				logger.error("Failed while waiting for Dispatch text", e);
			}

			if (isDispatchReady) {

				WebElement ptldispatchBtn = WaitUtils.waitForElementToBeVisible(
						driver.findElement(dispatchLocator));

				((JavascriptExecutor) driver).executeScript("arguments[0].click();", ptldispatchBtn);
				logger.info("Clicked on Dispatch button directly after waiting.");

			} else {

				WebElement LrVhcbutton = WaitUtils.waitForElementToBeVisible(
						driver.findElement(By.xpath("//img[@title='See LR/VHC Generated']")));

				((JavascriptExecutor) driver).executeScript("arguments[0].click();", LrVhcbutton);
				logger.info("Clicked on LR/VHC button");

				WebElement rupeesymbolbutton = WaitUtils.waitForElementToBeVisible(
						driver.findElement(By.xpath("//img[@title='Edit Charges']")));

				rupeesymbolbutton.click();

				WebElement paymentText = WaitUtils.waitForElementToBeVisible(
						driver.findElement(By.xpath(
								"//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_payable_visible']")));

				if (!paymentText.getText().equalsIgnoreCase("0.00")) {

					driver.navigate().back();
					logger.info("Clicked on 'go back' link via img parent.");

					WebElement tripNumberLink = WaitUtils.waitForElementToBeClickable(
							driver.findElement(By.xpath("//p[strong[contains(text(), 'Trip #:')]]/a")));

					tripNumberLink.click();

					WebElement dispatchBtn = WaitUtils.waitForElementToBeVisible(
							driver.findElement(dispatchLocator));

					((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);

					logger.info("Clicked on Dispatch button after returning from charges page.");
				}
			}

		} catch (Exception e) {
			logger.error("Exception occurred while clicking on Dispatch or related actions", e);
		}
	}

	public void clickonConfirmToDispatch() {

		WebElement ptlconfirmtodispatchBtn = WaitUtils.waitForElementToBeVisible(
				driver.findElement(By.xpath("//img[@title='Confirm to Dispatch']")));

		ptlconfirmtodispatchBtn.click();

		logger.info("Clicked on Confirm Dispatch button using normal click");
	}

	public void clickOnLrVHcbutton() {

		try {

			WebElement ptldispatchBtn = WaitUtils.waitForElementToBeVisible(
					driver.findElement(By.xpath("//img[@alt='Dispatch' or @title='Dispatch' or @original-title='Dispatch']")));

			String tooltipText = ptldispatchBtn.getAttribute("alt");
			if (tooltipText == null || tooltipText.isEmpty()) {
				tooltipText = ptldispatchBtn.getAttribute("title");
			}
			if (tooltipText == null || tooltipText.isEmpty()) {
				tooltipText = ptldispatchBtn.getAttribute("original-title");
			}

			if ("Dispatch".equalsIgnoreCase(tooltipText.trim())) {

				((JavascriptExecutor) driver).executeScript("arguments[0].click();", ptldispatchBtn);
				logger.info("Clicked on Dispatch button directly.");

			} else {

				WebElement LrVhcbutton = WaitUtils.waitForElementToBeVisible(
						driver.findElement(By.xpath("//img[@title='See LR/VHC Generated']")));

				((JavascriptExecutor) driver).executeScript("arguments[0].click();", LrVhcbutton);
				logger.info("Clicked on LR/VHC button");

				WebElement rupeesymbolbutton = WaitUtils.waitForElementToBeVisible(
						driver.findElement(By.xpath("//img[@title='Edit Charges']")));

				rupeesymbolbutton.click();

				WebElement paymentText = WaitUtils.waitForElementToBeVisible(
						driver.findElement(By.xpath(
								"//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_payable_visible']")));

				if (!paymentText.getText().isEmpty()) {

					WebElement backbuttonInchargesPages = WaitUtils.waitForElementToBeVisible(
							driver.findElement(By.xpath("//img[@original-title='go back']//parent::a")));

					((JavascriptExecutor) driver).executeScript("arguments[0].click();", backbuttonInchargesPages);

					WebElement tripNumberLink = WaitUtils.waitForElementToBeClickable(
							driver.findElement(By.xpath("//p[strong[contains(text(), 'Trip #:')]]/a")));

					tripNumberLink.click();

					WebElement dispatchBtn = WaitUtils.waitForElementToBeVisible(
							driver.findElement(By.xpath("//img[@alt='Dispatch' or @title='Dispatch' or @original-title='Dispatch']")));

					((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);

					logger.info("Clicked on Dispatch button after charges page.");
				}
			}

		} catch (Exception e) {
			logger.error("Exception occurred while clicking on LR/VHC or Dispatch button", e);
		}
	}

	public void enterReportedByText(String reporter) {

		WaitUtils.waitForElementToBeVisible(reportedByInputbox)
				.sendKeys(reporter);

		logger.info("Entered Reported By text: " + reporter);
	}

	public void clickOnDispatchTripSubmitButton() {

		System.out.println("Waiting for Confirm to Dispatch button at: " + LocalTime.now());

		WaitUtils.waitForElementToBeClickable(dispatchTripSubmitButton).click();

		System.out.println("Clicked button at: " + LocalTime.now());
		logger.info("Clicked on Dispatch Trip Submit button");
	}

	public String getDispatchedText() throws InterruptedException {
		WaitUtils.waitForElementToBeVisible(dispatchedTextElement,20);
		Thread.sleep(3000);
		String mainText = dispatchedTextElement.getText();
		String imgAlt = dispatchedTextImage.getAttribute("alt");

		String dispatchedText = mainText.replace("Trip", "Trip " + imgAlt);

		logger.info("Retrieved dispatched text: " + dispatchedText);

		return dispatchedText;
	}
}