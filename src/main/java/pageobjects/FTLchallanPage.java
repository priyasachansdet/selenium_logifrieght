package pageobjects;

import java.time.Duration;
import java.util.List;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class FTLchallanPage {

	WebDriver driver;
	WebDriverWait wait;
	Logger logger;
	  public FTLchallanPage(WebDriver driver,Logger logger) {
	        this.driver = driver;
	        this.logger=logger;
	        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	        PageFactory.initElements(driver, this);
	    }
	
	//for Transporter Selection
	@FindBy(xpath="//div[@id='challan_service_provider_id_chosen']")
	WebElement transporterDD;
	
	@FindBy(xpath="(//div[@class='chosen-search']//input)[1]")
	WebElement transporterNameInputbox;
	
	@FindBy(xpath="//ul[contains(@id,'ui-id-')]//li//div")
	List<WebElement> listofTransporters;
	
	By transporterdropd = By.xpath("//div[@id='challan_service_provider_id_chosen']");
	By transporterNameInputfield = By.xpath("(//div[@class='chosen-search']//input)[1]");
	By suggestedtransporters=By.xpath("//ul[@class='chosen-results']//li");
	
	
	
	@FindBy(css ="ul.chosen-results li")
	List<WebElement> transporterList;
	
	By allTransporters = By.cssSelector("ul.chosen-results li");

	//
	@FindBy(xpath="//input[@id='vehicle_number']")
	WebElement vehicleNumber;
	
	@FindBy(xpath="//input[@id='driver_number']")
	WebElement driverNumber;
	
	By driverNO=By.xpath("//input[@id='driver_number']");
	
	
	@FindBy(xpath="//ul[contains(@id,'ui-id-')]//li")
	List<WebElement> listOfDriverNumbers;  //ul[contains(@id,'ui-id-')]//li
	
    By driverContacts = By.xpath("//body[@id='body-inside']/ul[3]/li");

	
	@FindBy(xpath="//button[normalize-space()='Submit']")
	WebElement challanSubmitButton;
	
	public void selectTransporter(String transport) {
	    CommonUtils.selectFirstSuggestionFromDropdown(driver, transporterdropd, transporterNameInputfield, transport, suggestedtransporters);
	    logger.info("Selected transporter: " + transport);
	}

	public void enterVehicleNumber(String vehNumber) {
	    wait.until(ExpectedConditions.visibilityOf(vehicleNumber)).sendKeys(vehNumber);
	    logger.info("Entered vehicle number: " + vehNumber);
	}

	public void selectDriverNumber(String contactno) {
	    CommonUtils.selectFirstSuggestion(driver, driverNO, contactno, driverContacts);
	    logger.info("Selected driver contact number: " + contactno);
	}

	public void clickONSubmitButton() {
	    wait.until(ExpectedConditions.elementToBeClickable(challanSubmitButton)).click();
	    logger.info("Clicked on Submit button for challan");
	}

    public void waitForChallanPopup() {
    }
}
