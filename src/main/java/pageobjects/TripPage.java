package pageobjects;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import utils.CommonUtils;
import utils.WaitUtils;

public class TripPage {

	WebDriver driver;
	Logger logger;

	public TripPage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
	}

	// ---------------- LOCATORS ----------------

	private final By editTruckCategoryIcon =
			By.xpath("//img[@alt='Edit Truck Category']");

	private final By truckCategoryDropdown =
			By.id("manifest_truck_category_id");

	private final By truckCategoryOptions =
			By.xpath("//select[@id='manifest_truck_category_id']//option");

	private final By saveTruckCategoryButton =
			By.id("manifest_truck_category_change");

	private final By createChallanIcon =
			By.xpath("//img[@alt='Create Challan']");

	private final By successMessage =
			By.cssSelector("div.notice.flash");

	// ---------------- ACTIONS ----------------

	public void clickOnEditVehicleCategory() {
		WaitUtils.safeClick(driver, editTruckCategoryIcon);
		logger.info("Clicked on Edit Vehicle Category icon");
	}

	public void selectVechileCatogory(String truckType) {

		CommonUtils.selectOptionFromAutoSuggest(
				driver,
				truckCategoryDropdown,
				truckCategoryOptions,
				truckType,
				10
		);

		WaitUtils.safeClick(driver, saveTruckCategoryButton);
		logger.info("Vehicle category selected and saved: " + truckType);
	}

	public void clickOntheChallan() {
		WaitUtils.safeClick(driver, createChallanIcon);
		logger.info("Clicked on Create Challan icon");
	}

	// ---------------- VALIDATIONS ----------------

	public static String getTripSuccessMessage(WebDriver driver, Logger logger) {
		String message = WaitUtils.waitForVisible(driver, By.cssSelector("div.notice.flash"))
				.getText()
				.trim();

		logger.info("Trip success message: " + message);
		return message;
	}
}