package pageobjects;

import java.time.Duration;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class TripPage {

	WebDriver driver;
	WebDriverWait wait;
	Logger logger;

	public TripPage(WebDriver driver,Logger logger) {
		this.driver = driver;
		this.logger=logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//img[@alt='Edit Truck Category']")  ////img[@alt='Edit Truck Category']
	public WebElement editTruckCategory;

	By editTruckDropDown = By.xpath("//select[@id='manifest_truck_category_id']");

	By truckDropDownOptions = By.xpath("//select[@id='manifest_truck_category_id']//option");
	
	@FindBy(xpath="//a[@id='manifest_truck_category_change']")
	public WebElement savetruckButton;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Create new consignment']")
	public WebElement createConsignmentIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Add Consignments']")
	public WebElement addConsignmentsIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Add Multiple LRs']")
	public WebElement addMultipleLrsIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Force Add consignment']")
	public WebElement forceAddConsignmentIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Remove Consignments']")
	public WebElement removeConsignmentsIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Assign Vehicle and Truck Type']")
	public WebElement assignVehicleIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/i[@class='fa fa-map-marker-alt fa-2x tipsy_tag']")
	public WebElement showRouteMapIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Plan the stops']")
	public WebElement routePlanIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@title='Schedule']")
	public WebElement scheduleIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@original-title='Edit ETA']")
	public WebElement editEtaIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@original-title='Record Event']")
	public WebElement recordEventIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@id='btn_attach']")
	public WebElement attachDocumentsIcon;

	@FindBy(xpath = "//img[@original-title='Create Challan Now']")
	public WebElement createChallanNowIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//a/img[@original-title='Procure']")
	public WebElement procureIcon;

	@FindBy(xpath = "//div[@class='secondary float_right']//div[@class='dropdown']//img[@alt='Print']")
	public WebElement printDropdownIcon;
	
	 public static String getTripSuccessMessage(WebDriver driver,Logger logger) {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	        WebElement messageElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.notice.flash")));
	    	String message = messageElement.getText().trim();
	    	logger.info("Trip success message: " + message);
	        return message;
	    }
	 
	
	public void selectVechileCatogory(String trucktype) throws InterruptedException {
		Thread.sleep(5000);
		CommonUtils.selectOptionFromAutoSuggest(driver, editTruckDropDown, truckDropDownOptions, trucktype, 10);
		wait.until(ExpectedConditions.elementToBeClickable(savetruckButton)).click();
		logger.info("Vehicle category selected and saved: " + trucktype);

	}
	
	public void clickOnEditVehicleCategory() {
		 driver.findElement(By.xpath("//*[@id='manifest_truck_category_change']/img")).click() ;
		 logger.info("Clicked on Edit Vehicle Category icon");

	}

	public void clickOntheChallan() {
		
	      driver.findElement(By.xpath("//img[@alt='Create Challan']")).click();
		  logger.info("Clicked on Create Challan icon");

		}
	
	
}
