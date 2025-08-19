package pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.Logger;

public class CreatePickUpRequestPage {

	WebDriver driver;
	Logger logger;
	WebDriverWait wait;
	
	public CreatePickUpRequestPage(WebDriver driver,Logger logger) {
		this.driver=driver;
		this.logger=logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	    PageFactory.initElements(driver, this);
	    }

	@FindBy(xpath="//div[@id='quote_pickup_request_type_chosen']/a/span")
	WebElement requestTypeDD;
	
	@FindBy(xpath="//div[@id='quote_pickup_request_type_chosen']//input")
	WebElement requestTypeInputBox;
	
	@FindBy(xpath="//div[@id='quote_pickup_request_type_chosen']/div/ul/li")
	List<WebElement> requestTypeList; 
	
	@FindBy(xpath="//div[@id='quote_creator_shipper_facility_id_chosen']//a//span")
	WebElement shipperDD;
	
	@FindBy(xpath="//div[@id='quote_creator_shipper_facility_id_chosen']//input")
	WebElement shipperInputBox;
	
	@FindBy(xpath="//div[@id='quote_creator_shipper_facility_id_chosen']//ul//li")
	List<WebElement> shipperList;
	
	@FindBy(xpath="//input[@id='quote_additional_contact_name']")
	WebElement nameinputBox;
	
	@FindBy(xpath="//input[@id='quote_consignee_company_name']")
	WebElement consigneeInputbox;
	
	@FindBy(xpath="//ul//li[@class='ui-menu-item']")
	List<WebElement> consigneeList;
		
	@FindBy(xpath="//input[@id='quote_consignor_company_name']")
	WebElement consignorDD;
	By consignorDrop=By.xpath("//input[@id='quote_consignor_company_name']");
	
	@FindBy(xpath="//ul[contains(@id,'ui-id-') and contains(@class,'ui-autocomplete')]//li[contains(@class,'ui-menu-item')]//div")
	List<WebElement> consignorList;
	
	@FindBy(xpath="//div[@id='lr_truck_category_id_chosen']//a")
	WebElement vehicleForftlDD;
	
	@FindBy(xpath="//div[@id='lr_truck_category_id_chosen']//input")
	WebElement vehicleFTLinputfield;
	
	@FindBy(xpath="//div[@id='lr_truck_category_id_chosen']//ul//li")
	List<WebElement> vehiclesListofFTL;
	
	
	By consignoroptions=By.xpath("//body[@id='body-inside']/ul[3]/li");//body[@id='body-inside']/ul[3]/li
	
	String listContainer = "//ul[contains(@class,'ui-autocomplete')]";
	
	@FindBy(xpath="//div[@id='quote_service_option_id_chosen']//a[@class='chosen-single']")
	WebElement serviceDD;
	
	By service=By.xpath("//div[@id='quote_service_option_id_chosen']//a[@class='chosen-single']");
	
	@FindBy(xpath="//div[@id='lr_provided_service_option_id_chosen']//a[@class='chosen-single']")
	WebElement serviceDDforIB;
	
	By serviceIB=By.xpath("//div[@id='lr_provided_service_option_id_chosen']//a[@class='chosen-single']");
	
	@FindBy(xpath="//div[@id='quote_service_option_id_chosen']//input[@type='text']")
	WebElement serviceInput;
	
	By servicetext=By.xpath("//div[@id='quote_service_option_id_chosen']//input[@type='text']");
	
	@FindBy(xpath="//div[@id='quote_service_option_id_chosen']//ul[@class='chosen-results']")//div[@id='quote_service_option_id_chosen']//ul[@class='chosen-results']
	List<WebElement> serviceList;
	
	By serviceoptions=By.xpath("//div[@id='quote_service_option_id_chosen']//ul//li");
	
	By serviceOptionsIB=By.xpath("//div[@id='lr_provided_service_option_id_chosen']//ul//li");
	
	@FindBy(xpath="//div[@id='lr_provided_service_option_id_chosen']//ul//li")
	List<WebElement> serviceIblist;
	
	@FindBy(xpath="//input[contains(@id,'description_')]")
	WebElement descriptionInputbox;
	
	@FindBy(xpath="//ul[contains(@id,'ui-id-')]/li/div")
	List<WebElement> descriptionList;
	
	@FindBy(xpath="//button[normalize-space()='Create']")
	WebElement crateButton;
	
	By descriptionoptions = By.xpath("(//div/following-sibling::ul[contains(@id, 'ui-id-')])[3]//li");

	
	@FindBy(xpath="//input[@id='quote_weight']")
	WebElement weightinputbox;
	
	@FindBy(xpath="//input[contains(@id,'units_')]")
	WebElement unitsInputbox;
	
	@FindBy(xpath="//input[@id='quote_invoice_number']")
	WebElement referenceNumberInputbox;
	
	@FindBy(xpath="//input[contains(@id,'units_')]")
	WebElement unittextBox;
	

	@FindBy(xpath="//div[contains(@class, 'notice') and contains(., 'Pickup request') and contains(., 'was created successfully')]")
	WebElement successMessage;
	String sucessText="//div[contains(@class, 'notice') and contains(., 'Pickup request') and contains(., 'was created successfully')]";
	
	
	public void selectRequestType(String RequestType) throws InterruptedException {
        Thread.sleep(5000);
		CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, requestTypeDD, requestTypeInputBox, requestTypeList, RequestType);
	}
	
	public void selectShipper(String shipper) throws InterruptedException {
		
        Thread.sleep(5000);
		CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, shipperDD, shipperInputBox, shipperList, shipper);
	
	}
	
	public void selectConsignee(String consigneecode,String consignee) throws InterruptedException {
        Thread.sleep(5000);

		CommonUtils.selectDropDownBySearchingWithPartialAndFullMatch(driver, consigneeInputbox, consigneeInputbox, consigneeList, consigneecode, consignee);
	}
	
	/*public void selectConsignor(String consinorcode,String consignor) throws InterruptedException {
        Thread.sleep(5000);

		CommonUtils.selectDropDownBySearchingWithPartialAndFullMatch(driver, consignorDD, consignorDD, consignorList, consinorcode, consignor);
	}*/
	
	public void selectVehicleForFTLflow(String vehicleType,String vehicle) throws InterruptedException {
        Thread.sleep(5000);

		CommonUtils.selectDropDownBySearchingWithPartialAndFullMatch(driver, vehicleForftlDD, vehicleFTLinputfield, vehiclesListofFTL, vehicleType, vehicle);
	}
	
	
	
	public void selectConsignorcode(String searchText,String consignor) {
		CommonUtils.selectDropDownBySearchingWithInputText(driver,consignorDrop,consignorDrop,consignoroptions,searchText,consignor);
	}
	
	
	public void selectService(String text) throws InterruptedException {
        Thread.sleep(5000);
		CommonUtils.selectDropDownBySearchingWithInputText(driver, service, servicetext, serviceoptions, text,text);

	}
	
	public void selectServiceforIB(String serviceIB) throws InterruptedException {

	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	    WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//div[@id='lr_provided_service_option_id_chosen']")));
	    dropdown.click();

	    WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//div[@id='lr_provided_service_option_id_chosen']//ul//li[contains(text(), '" + serviceIB + "')]")));
	    
	    try {
	        option.click();
	    } catch (ElementClickInterceptedException e) {
	        JavascriptExecutor js = (JavascriptExecutor) driver;
	        js.executeScript("arguments[0].click();", option);
	    }
	}

	
	public void enterWeight() throws InterruptedException {
        Thread.sleep(3000);
		weightinputbox.sendKeys(CommonUtils.getRandomWeightValue());
	}
	
	
	public void selectDescription(String des, String completeDes) throws InterruptedException {
        Thread.sleep(5000);
		CommonUtils.selectFromAutocompleteSuggestions(driver, descriptionInputbox, descriptionoptions, des, completeDes);
	}
	
	public void enterUnits() throws InterruptedException {
        Thread.sleep(3000);
        unittextBox.sendKeys(CommonUtils.getRandomUnitValue());
	}
	
	public void clickONCreateButton() {
		wait.until(ExpectedConditions.elementToBeClickable(crateButton)).click();
	}
	
	public boolean successMessageisDisplayed() {
		return successMessage.isDisplayed();
		
	}
	
	public boolean isPickupSuccessMessageDisplayed() {
	    try {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

	        WebElement flashMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
	            By.xpath("//div[contains(@class, 'notice') and contains(text(), 'Pickup request') and contains(text(), 'was created successfully')]")
	        ));

	        return flashMessage.isDisplayed(); // optional check
	    } catch (TimeoutException e) {
	        return false; // flash message disappeared before we could catch it
	    }
	}
	
	
	public String getSuccessMessage() {
		 return CommonUtils.getRequestNumber(driver, sucessText);
	}
	
	public  void selectUsingSelectClass(WebDriver driver,String visibleText) {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	    JavascriptExecutor js = (JavascriptExecutor) driver;

	    // 1. Make the hidden <select> visible
	    js.executeScript("document.getElementById('lr_provided_service_option_id').style.display='block';");

	    // 2. Now use Select class
	    WebElement selectElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        By.id("lr_provided_service_option_id")));

	    Select select = new Select(selectElement);
	    select.selectByVisibleText(visibleText);

	    // 3. Optional: Trigger Chosen update if required
	    js.executeScript("$('#lr_provided_service_option_id').trigger('change');");
	}
	
	
	
	
	
	

	
}
