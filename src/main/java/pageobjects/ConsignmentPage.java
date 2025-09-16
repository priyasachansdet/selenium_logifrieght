package pageobjects;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class ConsignmentPage {

	 WebDriver driver;
	 WebDriverWait wait;
	 Logger logger;

	    public ConsignmentPage(WebDriver driver,Logger logger) {
	        this.driver = driver;
	        this.logger=logger;
	        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	        PageFactory.initElements(driver, this);
	    }
	
	    @FindBy(xpath="//a[normalize-space()='Create Consignment']")
	     WebElement createConsignmentButton;
	
	    @FindBy(xpath="//a[normalize-space()='Create Consignment (manual)']")
	     WebElement createConsignmentManualButton;
	    
	    @FindBy(xpath="//div[@id='lr_shipper_id_chosen']")
	     WebElement requestedBydropDown;
	    
	   
	    
	    @FindBy(xpath="//div[@id='lr_shipper_id_chosen']//input")
	     WebElement inputBoxforRequestBy;

	    @FindBy(xpath="//ul[@class='chosen-results']/li[contains(@class, 'active-result')]")
	     List<WebElement> requestedbyOptions;
	    
	    @FindBy(xpath="//div[@id='lr_shipper_id_chosen']//ul//li")
	    List<WebElement> requestByoptionforIB;
	    
	    
	    @FindBy(xpath="//div[@id='toe_consignment_type_chosen']//a")
	    WebElement consignmentTypeDD;
	    
	    @FindBy(xpath=" //div[@id='toe_consignment_type_chosen']//div[@class='chosen-search']//input")
	    WebElement consignmentInputtextbox;
	    
	    @FindBy(xpath="//div[@id='toe_consignment_type_chosen']//ul[@class='chosen-results']/li")
	    List<WebElement> consignmentTypeOptions;

	    
	    @FindBy(xpath="//input[@id='lr_weight']")
	    WebElement LR_weight;
	    
	    
	    @FindBy(xpath="//input[contains(@id, 'lr_consignment_invoice_attributes') and contains(@id, 'invoice_number')]")
	     WebElement invoiceNumberInput;
	    
	    @FindBy(xpath="//div[@id='consignor_facility_selector_chosen']")
	     WebElement consignorDropdown;
	    
	    @FindBy(xpath="//div[@id='consignor_facility_selector_chosen']//input[contains(@class, 'chosen-search-input')]")
	     WebElement consignorInput;
	    
	    @FindBy(xpath="//div[@id='consignor_facility_selector_chosen']//ul[@class='chosen-results']/li")
	     List<WebElement> activeConsignorOptions;
	    
	    @FindBy(xpath="//div[@id='consignee_facility_selector_chosen']//a")
	     WebElement consigneeDropDown;
	    
	    @FindBy(xpath="//div[@id='consignee_facility_selector_chosen']//input[contains(@class, 'chosen-search-input')]")
	     WebElement consigneeInput;
	    
	    @FindBy(xpath="//div[@id='consignee_facility_selector_chosen']//ul[@class='chosen-results']/li")
	     List<WebElement> activeConsigneeOptions;
	    
	    @FindBy(xpath="//span[text()='Select an Option']")
	     WebElement serviceOptionDropdown;
	    	    
	    @FindBy(xpath="//div[@id='lr_provided_service_option_id_chosen']//div//ul//li")
	     List<WebElement> servicedropdownAllOptions;
	    
	    @FindBy(xpath="//input[starts-with(@id, 'product_name_')]")
	     WebElement descriptionOptioninput;
	    
	    By descreptionsuggestionList = By.xpath("//ul[contains(@id,'ui-id-')]/li/div");
	    
	    @FindBy(xpath="//ul[contains(@class, 'ui-autocomplete')]//li[@class='ui-menu-item']//div")
	     List<WebElement> descriptionAutoOptions;
	    
	    @FindBy(xpath="//input[contains(@id,'inventory_reference_')]")
	     WebElement referenceInputbox;
	    
	    @FindBy(xpath="//input[@name='lr[lr_contents_attributes][0][units]' and @type='text']")
	     WebElement untitInputBox;
	    
	    @FindBy(xpath="//input[@name='lr[lr_contents_attributes][0][weight_input]']")
	     WebElement weightInputBox;
	    
	    @FindBy(xpath="//button[@type='submit' and normalize-space(text())='Submit']")
	     WebElement submitButton;
	    
	    @FindBy(xpath="//div[@class='card-header']//a[starts-with(@href, '/manifests/')]")
	     WebElement tripNumber;
	  //input[@id='lr_weight']

	    @FindBy(xpath="//input[@id='lr_weight']")
	    WebElement lrWeightField;
	    
	    
	  //div[@id='toe_consignment_type_chosen']//a
	    
	    public void clickONCreateConsignment() {
	        wait.until(ExpectedConditions.elementToBeClickable(createConsignmentButton)).click();
	        logger.info("Clicked on Create Consignment button");
	    }

	    public void selectRequestedBy(String shipperName) throws InterruptedException {
	        Thread.sleep(4000);
	        CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, requestedBydropDown, inputBoxforRequestBy, requestedbyOptions, shipperName);
	        logger.info("Selected 'Requested By' shipper: " + shipperName);
	    }

	    public void selectRequestByforIB(String reqBy) throws InterruptedException {
	        Thread.sleep(4000);

	    	CommonUtils.selectDropDownbySerchingwithSomeINputText(driver,requestedBydropDown,inputBoxforRequestBy,requestByoptionforIB,reqBy);
	    	logger.info("Selected 'Requested By' shipper: " + reqBy);
	    }
	    
	    
	    
	    public void enterInvoiceInput(int invoice) {
	        wait.until(ExpectedConditions.visibilityOf(invoiceNumberInput)).sendKeys(Integer.toString(invoice));
	        logger.info("Entered invoice number: " + invoice);
	    }

	    public void selectConsignor(String consignor) throws InterruptedException {
	        Thread.sleep(4000);
	        CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, consignorDropdown, consignorInput, activeConsignorOptions, consignor);
	        logger.info("Selected Consignor: " + consignor);
	    }

	    public void selectConsignee(String consignee) throws InterruptedException {
	        Thread.sleep(5000);
	        CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, consigneeDropDown, consigneeInput, activeConsigneeOptions, consignee);
	        logger.info("Selected Consignee: " + consignee);
	    }

	    public void clickServiceOption() throws InterruptedException {
	        driver.findElement(By.xpath("//span[text()='Select an Option']")).click();
	        logger.info("Clicked on Service Option dropdown");
	    }

	    public void selectServiceOption(WebDriver driver, String optionText) {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	        String xpath = "//div[@id='lr_provided_service_option_id_chosen']//li[contains(normalize-space(text()),'" + optionText + "')]";

	        for (int attempt = 0; attempt < 2; attempt++) {
	            try {
	                WebElement option = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
	                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
	                option.click();
	                System.out.println("Clicked option: " + optionText);
	                logger.info("Selected service option: " + optionText);
	                return;
	            } catch (ElementClickInterceptedException e) {
	                System.out.println("Click intercepted, retrying... attempt " + (attempt + 1));
	                try {
	                    Thread.sleep(1000);
	                } catch (InterruptedException ie) {
	                    Thread.currentThread().interrupt();
	                }
	            } catch (TimeoutException e) {
	                throw new RuntimeException("Option not clickable or not found: " + optionText, e);
	            }
	        }

	        try {
	            WebElement option = driver.findElement(By.xpath(xpath));
	            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
	            System.out.println("Clicked using JavaScript: " + optionText);
	            logger.info("Selected service option using JavaScript fallback: " + optionText);
	        } catch (Exception e) {
	            throw new RuntimeException("Failed to click service option even after JS fallback: " + optionText, e);
	        }
	    }

	    public void selectDescription(String des, String completeDes) throws InterruptedException {
	        Thread.sleep(2000);
	        CommonUtils.selectFromAutocompleteSuggestions(driver, descriptionOptioninput, descreptionsuggestionList, des, completeDes);
	        logger.info("Selected Description from suggestions: " + completeDes);
	    }
	    
	    public void enterreferenceInputbox(String reference) {
	    	wait.until(ExpectedConditions.visibilityOf(referenceInputbox)).sendKeys(reference);
	        logger.info("Entered reference: " + reference);

	    }

	    public void enterUnits(String units) {
	        wait.until(ExpectedConditions.visibilityOf(untitInputBox)).sendKeys(units);
	        logger.info("Entered units: " + units);
	    }

	    public void enterWeight(String weight) {
	        wait.until(ExpectedConditions.visibilityOf(weightInputBox)).sendKeys(weight);
	        logger.info("Entered weight: " + weight);
	    }

	    public void clickSubmitbtn() {
	        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
	        logger.info("Clicked on Submit button for consignment");
	    }

	    public String getTripNumberText() {
	        if (tripNumber == null) {
	            System.err.println("tripNumber WebElement is null!");
	            return "";
	        }

	        String tripNum = tripNumber.getText().trim();
	        System.out.println("Trip number: '" + tripNum + "'");
	        logger.info("Fetched Trip Number text: '" + tripNum + "'");

	        return tripNum;
	    }


	    public void clickTripNumber() {
	        tripNumber.click();
	        System.out.println("Trip number link clicked.");
	        logger.info("Clicked on Trip number link");
	    }

	    public void selectConsignmentType(String consignorType) {
	    CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, consignmentTypeDD, consignmentInputtextbox, consignmentTypeOptions, consignorType);
        logger.info("Selected Consignor: " + consignorType);
	    }
	    
	    public void enterLrWeight(String weight) {
	    	wait.until(ExpectedConditions.visibilityOf(LR_weight)).sendKeys(weight);
	        logger.info("Selected Consignor: " + weight);

	    }
	    
	    
	    public String getInboundLRNumber() throws InterruptedException {
	    	
	    	WebElement consignmentElement = driver.findElement(By.xpath("//div[@class='card-header'][contains(., 'Consignment:')]//b"));
	    	wait.until(ExpectedConditions.visibilityOf(consignmentElement));
	    	Thread.sleep(3000);
	    	String consignmentNumber = consignmentElement.getText();
	    	return consignmentNumber;
	    }
	    
	    public String getProductInvoiceNumber() {
	    	WebElement invoiceElement = driver.findElement(By.xpath("//td[b[contains(text(), 'Product Invoice:')]]/following-sibling::td/a"));
	    	String invoiceNumber = invoiceElement.getText();
	    	return invoiceNumber;
	    }
	    
	    
	    public void enterlrWeight(String weight) {
	        wait.until(ExpectedConditions.elementToBeClickable(lrWeightField)).sendKeys(weight);

	    }
	    
}
