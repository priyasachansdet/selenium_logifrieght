package pageobjects;

import java.time.Duration;
import java.time.LocalTime;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class DispatchPage {

	WebDriver driver;
	WebDriverWait wait;
	Logger logger;

	public DispatchPage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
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

	public void clickOnConfirmToDispatch() {
		wait.until(ExpectedConditions.elementToBeClickable(confirmToDispatchButton)).click();
		logger.info("Clicked on Confirm to Dispatch button");
	}

	public void clickOnDispatchButton() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

		WebElement dispatchBtn = wait
				.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[./img[@title='Dispatch']]")));

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);
		logger.info("Clicked on Dispatch button using JavaScript");
	}

	public void clcikOnDispatchButton() {
		try {
			By dispatchLocator = By.xpath("//img[@alt='Dispatch' or @title='Dispatch' or @original-title='Dispatch']");

			boolean isDispatchReady = false;
			try {
				isDispatchReady = CommonUtils.waitForDispatchText(dispatchLocator, "Dispatch", 3);
			} catch (Exception e) {
				logger.error("Failed while waiting for Dispatch text", e);
			}

			if (isDispatchReady) {
				WebElement ptldispatchBtn = wait.until(ExpectedConditions.presenceOfElementLocated(dispatchLocator));
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", ptldispatchBtn);
				logger.info("Clicked on Dispatch button directly after waiting.");
				System.out.println("Successfully clicked on the Dispatch button");
			} else {
				// Fallback logic if dispatch text not matched even after retries
				WebElement LrVhcbutton = wait.until(
						ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='See LR/VHC Generated']")));

				Thread.sleep(4000);
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", LrVhcbutton);
				logger.info("Clicked on LR/VHC button");

				WebElement rupeesymbolbutton = wait.until(
						ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='Edit Charges']")));
				Thread.sleep(4000);
				rupeesymbolbutton.click();

				WebElement paymentText = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_payable_visible']")));

				System.out.println("Payment showing like---" + paymentText.getText());

				if (!paymentText.getText().equalsIgnoreCase("0.00")) {
					driver.navigate().back();
					logger.info("Clicked on 'go back' link via img parent.");

					WebElement tripNumberLink = wait.until(ExpectedConditions
							.elementToBeClickable(By.xpath("//p[strong[contains(text(), 'Trip #:')]]/a")));
					Thread.sleep(4000);
					tripNumberLink.click();

					WebElement dispatchBtn = wait
							.until(ExpectedConditions.presenceOfElementLocated(dispatchLocator));
					Thread.sleep(4000);
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);

					logger.info("Clicked on Dispatch button after returning from charges page.");
					System.out.println("Successfully clicked on the Dispatch button after returning from charges");
				}
			}

		} catch (Exception e) {
			logger.error("Exception occurred while clicking on Dispatch or related actions", e);
		}
	}


	public void clickonConfirmToDispatch() {
		WebElement ptlconfirmtodispatchBtn = wait
				.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='Confirm to Dispatch']")));

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", ptlconfirmtodispatchBtn);
		logger.info("Clicked on Confirm Dispatch button using ");
	}

	public void clickOnLrVHcbutton() {
		try {
			WebElement ptldispatchBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//img[@alt='Dispatch' or @title='Dispatch' or @original-title='Dispatch']")));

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
				System.out.println("Successfully clicked on the Dispatch button");
			} else {
				WebElement LrVhcbutton = wait.until(
						ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='See LR/VHC Generated']")));
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", LrVhcbutton);
				logger.info("Clicked on LR/VHC button");

				WebElement rupeesymbolbutton = wait
						.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='Edit Charges']")));
				rupeesymbolbutton.click();

				WebElement paymentText = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
						"//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_payable_visible']")));

				if (!paymentText.getText().isEmpty()) {
					WebElement backbuttonInchargesPages = wait.until(ExpectedConditions
							.presenceOfElementLocated(By.xpath("//img[@original-title='go back']//parent::a")));
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", backbuttonInchargesPages);

					WebElement tripNumberLink = wait.until(ExpectedConditions
							.elementToBeClickable(By.xpath("//p[strong[contains(text(), 'Trip #:')]]/a")));
					tripNumberLink.click();

					WebElement dispatchBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//img[@alt='Dispatch' or @title='Dispatch' or @original-title='Dispatch']")));

					String dispatchTooltip = dispatchBtn.getAttribute("alt");
					if (dispatchTooltip == null || dispatchTooltip.isEmpty()) {
						dispatchTooltip = dispatchBtn.getAttribute("title");
					}
					if (dispatchTooltip == null || dispatchTooltip.isEmpty()) {
						dispatchTooltip = dispatchBtn.getAttribute("original-title");
					}

					if ("Dispatch".equalsIgnoreCase(dispatchTooltip.trim())) {
						((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);
						logger.info("Clicked on Dispatch button after charges page.");
						System.out.println("Successfully clicked on Dispatch after returning from charges");
					} else {
						logger.warn("Tooltip after return is not 'Dispatch': " + dispatchTooltip);
					}
				}
			}
		} catch (Exception e) {
			logger.error("Exception occurred while clicking on LR/VHC or Dispatch button", e);
		}
	}

	public void enterReportedByText(String reporter) throws InterruptedException {
		Thread.sleep(7000);
		wait.until(ExpectedConditions.visibilityOf(reportedByInputbox)).sendKeys(reporter);
		logger.info("Entered Reported By text: " + reporter);
	}

	public void clickOnDispatchTripSubmitButton() {
		System.out.println("Waiting for Confirm to Dispatch button at: " + LocalTime.now());

		// wait.until(ExpectedConditions.elementToBeClickable(dispatchTripSubmitButton)).click();
		driver.findElement(By.xpath("//span[@class='button']")).click();

		System.out.println("Clicked button at: " + LocalTime.now());
		logger.info("Clicked on Dispatch Trip Submit button");
	}

	public String getDispatchedText() {
		String mainText = wait.until(ExpectedConditions.visibilityOf(dispatchedTextElement)).getText();
		String imgAlt = dispatchedTextImage.getAttribute("alt");
		String dispatchedText = mainText.replace("Trip", "Trip " + imgAlt);
		logger.info("Retrieved dispatched text: " + dispatchedText);
		return dispatchedText;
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
				WebElement ptldispatchBtn = wait.until(ExpectedConditions.presenceOfElementLocated(dispatchLocator));
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", ptldispatchBtn);
				logger.info("Clicked on Dispatch button directly after waiting.");
				System.out.println("Successfully clicked on the Dispatch button");
			} else {
				WebElement LrVhcbutton = wait.until(
						ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='See LR/VHC Generated']")));

				Thread.sleep(4000);
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", LrVhcbutton);
				logger.info("Clicked on LR/VHC button");

				WebElement rupeesymbolbutton = wait.until(
						ExpectedConditions.presenceOfElementLocated(By.xpath("//img[@title='Edit Charges']")));
				Thread.sleep(4000);
				rupeesymbolbutton.click();

				WebElement paymentText = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_payable_visible']")));

				System.out.println("Payment showing like---" + paymentText.getText());

				if (!paymentText.getText().equalsIgnoreCase("0.00")) {
					driver.navigate().back();
					logger.info("Clicked on 'go back' link via img parent.");

					WebElement tripNumberLink = wait.until(ExpectedConditions
							.elementToBeClickable(By.xpath("//p[strong[contains(text(), 'Trip #:')]]/a")));
					Thread.sleep(4000);
					tripNumberLink.click();

					WebElement dispatchBtn = wait
							.until(ExpectedConditions.presenceOfElementLocated(dispatchLocator));
					Thread.sleep(4000);
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);

					logger.info("Clicked on Dispatch button after returning from charges page.");
					System.out.println("Successfully clicked on the Dispatch button after returning from charges");
				}
			}

		} catch (Exception e) {
			logger.error("Exception occurred while clicking on Dispatch or related actions", e);
		}
	}
	public String getDispatchedTextSafe() {

		By headerBy = By.xpath("//div[@class='primary']//h3");
		By headerImgBy = By.xpath("//div[@class='primary']//h3/img");

		WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(40));

		for (int attempt = 1; attempt <= 3; attempt++) {
			try {
				WebElement header =
						localWait.until(ExpectedConditions.presenceOfElementLocated(headerBy));

				String mainText = header.getText().trim();
				String imgAlt = "";

				if (driver.findElements(headerImgBy).size() > 0) {
					imgAlt = driver.findElement(headerImgBy).getAttribute("alt");
				}

				String finalText = imgAlt.isEmpty()
						? mainText
						: mainText.replace("Trip", "Trip " + imgAlt);

				logger.info("Dispatch status text (safe): " + finalText);
				return finalText;

			} catch (org.openqa.selenium.StaleElementReferenceException e) {
				logger.warn("Stale dispatch text detected. Retrying attempt " + attempt);
			}
		}

		throw new RuntimeException("Unable to read dispatched text after retries");
	}
	public void enterReportedByTextSafe(String reporter) {
		By reportedByBy = By.id("event_reported_by");

		for (int attempt = 1; attempt <= 3; attempt++) {
			try {
				WebElement reportedBy =
						wait.until(ExpectedConditions.presenceOfElementLocated(reportedByBy));

				wait.until(ExpectedConditions.visibilityOf(reportedBy));

				reportedBy.clear();
				reportedBy.sendKeys(reporter);

				logger.info("Entered Reported By text safely: " + reporter);
				return;

			} catch (StaleElementReferenceException | TimeoutException e) {
				logger.warn("Retrying enterReportedByTextSafe (attempt " + attempt + ")");
				CommonUtils.sleep(2000);
			}
		}

		throw new TimeoutException(
				"event_reported_by input not found after retries");
	}


}