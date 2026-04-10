
package pageobjects;

import java.time.Duration;
import java.util.List;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import utils.CommonUtils;

public class PlannerLanePageObjects {

     WebDriver driver;
     WebDriverWait wait;
     Logger logger;

    public PlannerLanePageObjects(WebDriver driver,Logger logger) {
    	this.driver=driver;
    	this.logger=logger;
		this.wait=new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
    }

    @FindBy(xpath="//div[@id='bookings_tabnav']//li//a[text()='Planner']")
    WebElement plannerButton;

    @FindBy(xpath="//input[@type='radio' and @value='is_pickup_lane']")
    WebElement pickUpRadioButton;

    @FindBy(xpath="//input[@type='radio' and @value='is_feeder_lane']")
    WebElement feederRadioButton;

    @FindBy(xpath="//input[@type='radio' and @value='is_line_haul_lane']")
    WebElement lineHaulRadioButton;

    @FindBy(xpath="//input[@type='radio' and @value='is_delivery_lane']")
    WebElement deliveryRadioButton;
    
    // For shipper Selction
    
    @FindBy(xpath="//div[@id='shipper_id_chosen']//a[contains(@class, 'chosen-single')]")
    WebElement shipperdropDownElement;
    
    @FindBy(xpath="//div[@id='shipper_id_chosen']//input[@class='chosen-search-input']")
    WebElement shipperInputfield;
    
    @FindBy(xpath="//div[@id='shipper_id_chosen']//ul[@class='chosen-results']/li")
    List<WebElement> shipperOptions;
    
    //Origin Selection
    @FindBy(xpath="//div[@id='facility_id_chosen']//a[contains(@class, 'chosen-single')]")
    WebElement origindropDownElement;
    
    @FindBy(xpath="//div[@id='facility_id_chosen']//input[contains(@class, 'chosen-search-input')]")
    WebElement originInputFiled;
    
    @FindBy(xpath="//div[@id='facility_id_chosen']//ul[@class='chosen-results']/li")
    List<WebElement> originOptions;
    
    //Lane and search for Lr  Elements 
    @FindBy(xpath = "//table[@class='invisible_table data zebra']//strong/a")
    public List<WebElement> laneElements;

    @FindBy(xpath = "//a[@class='show-laneData-link' and @data-page='new_trip']")
    public WebElement goWithNewTripLink;

    @FindBy(xpath = "//a[@class='show-laneData-link' and @data-page='existing_trip']")
    public WebElement goWithExistingTripLink;

    @FindBy(xpath = "//button[@data-dismiss='modal' and normalize-space(text())='Close']")
    public WebElement closeButton;

    @FindBy(xpath = "//input[@type='radio' and @id='theme_LR_No.']")
    public WebElement lrRadioButton;

    @FindBy(xpath = "//input[@type='radio' and @id='theme_DO_No.']")
    public WebElement doRadioButton;

    @FindBy(xpath = "//input[@type='radio' and @id='theme_Inv_Ref_No.']")
    public WebElement invRefRadioButton;

    @FindBy(xpath = "//input[@type='radio' and @id='theme_Inv_No.']")
    public WebElement invNoRadioButton;

    @FindBy(xpath = "//textarea[@name='lrs[numbers]'and @id='lrs_numbers']")
    public WebElement lrInputTextarea;

    @FindBy(xpath = "//div//button[text()='Search']")
    public WebElement searchButton;

    @FindBy(xpath="//div//button[text()='Create new trip']")
    public WebElement createTripButton;
    
    @FindBy(xpath="//button[text()='Create Trip']")
    public WebElement createTripButtonInpopup;
    
    @FindBy(xpath="//div[@class='modal-footer']//button[text()='Close']")
    public WebElement popUpcloseElement;

    @FindBy(xpath = "//a[contains(text(), 'ASOB_CK01_TRAILER_OB New')]")
    public WebElement laneName;
    private final By searchTextBox = By.xpath("//div[@id='content']//div//input[@id='search_text_field']\n" +
            " ");
    private final By searchButton2 = By.xpath("//div[@id='content']//div//input[@id='search_submit']");


    public void clickOnPlannerButton() {
        wait.until(ExpectedConditions.elementToBeClickable(plannerButton)).click();
        logger.info("Clicked on Planner button");
    }

    public void selectPickupLane() {
        wait.until(ExpectedConditions.elementToBeClickable(pickUpRadioButton)).click();
        logger.info("Selected Pickup lane");
    }

    public void selectFeederLane() {
        wait.until(ExpectedConditions.elementToBeClickable(feederRadioButton)).click();
        logger.info("Selected Feeder lane");
    }

    public void selectLineHaulLane() {
        wait.until(ExpectedConditions.elementToBeClickable(lineHaulRadioButton)).click();
        logger.info("Selected Line Haul lane");
    }

    public void selectDeliveryLane() {
        wait.until(ExpectedConditions.elementToBeClickable(deliveryRadioButton)).click();
        logger.info("Selected Delivery lane");
    }

    public void selectShipper(String shipper) throws InterruptedException {
        Thread.sleep(4000);
        CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, shipperdropDownElement, shipperInputfield, shipperOptions, shipper);
        logger.info("Selected Shipper: " + shipper);
    }

    public void selectOrigin(String origin) throws InterruptedException {
        Thread.sleep(4000);
        CommonUtils.selectDropDownbySerchingwithSomeINputText(driver, origindropDownElement, originInputFiled, originOptions, origin);
        logger.info("Selected Origin: " + origin);
    }
    public void selectLane(String lane) throws InterruptedException{
        Thread.sleep(2000);
        wait.until(ExpectedConditions.elementToBeClickable(laneName)).click();
        logger.info("Selected Lane: " + lane);
    }

    public void searchForLrandCreateTripInPlannerLane(String lrNumber) throws InterruptedException {
        CommonUtils.searchAndCreateTrip2(driver, laneElements, goWithNewTripLink, lrRadioButton, lrInputTextarea, searchButton, createTripButton, lrNumber);
        logger.info("Searched for LR and initiated trip creation: " + lrNumber);
    }

    public void clikOnCreateTripInPopup() throws InterruptedException {
        Thread.sleep(8000);
        wait.until(ExpectedConditions.elementToBeClickable(createTripButtonInpopup)).click();
        logger.info("Clicked on Create Trip button in popup");
    }

    public void searchForLr(String searchValue) {

        int attempts = 0;

        while (attempts < 3) {
            try {

                WebElement input = wait.until(
                        ExpectedConditions.elementToBeClickable(searchTextBox));

                input.clear();
                input.sendKeys(searchValue);

                WebElement button = wait.until(
                        ExpectedConditions.elementToBeClickable(searchButton2));

                button.click();

                logger.info("Searched using value: " + searchValue);
                return;

            } catch (StaleElementReferenceException e) {
                attempts++;
                logger.warn("Retrying search due to stale element...");
            }
        }

        throw new RuntimeException("Unable to perform search due to repeated stale element issue.");
    }
    public void searchForLrandCreateTripInPlannerLane2(List<String> lrList) throws InterruptedException {

        String lrCsv = String.join(",", lrList);

        CommonUtils.searchAndCreateTrip2(
                driver,
                laneElements,
                goWithNewTripLink,
                lrRadioButton,
                lrInputTextarea,
                searchButton,
                createTripButton,
                lrCsv
        );

        logger.info("Searched for LRs and created trip: " + lrCsv);
    }
}


