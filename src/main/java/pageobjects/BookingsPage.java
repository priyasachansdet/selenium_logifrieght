package pageobjects;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.Logger;


public class BookingsPage {

    WebDriver driver;
    WebDriverWait wait;
    Logger logger;


    public BookingsPage(WebDriver driver,Logger logger) {
        this.driver = driver;
        this.logger=logger;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//a[@id='pickup_requests_dashboard_tab']")
    private WebElement pickUpRequestLink;

    @FindBy(xpath = "//div//a[text()='Consignments']")
    private WebElement consignmentsLink;

    @FindBy(xpath = "//div//a[text()='Planner']")
    private WebElement plannerLink;

    @FindBy(xpath = "//div//a[text()='Trips']")
    private WebElement tripsLink;
    
    @FindBy(xpath="//a//span[normalize-space(text())='Create Pickup Request']")
    WebElement createPickUprequestButton;

    public void clickOnPickupRequests() {
        wait.until(ExpectedConditions.elementToBeClickable(pickUpRequestLink)).click();
    }

    public void clickOnConsignments() {
        wait.until(ExpectedConditions.elementToBeClickable(consignmentsLink)).click();
    }

    public void clickOnPlanner() {
        wait.until(ExpectedConditions.elementToBeClickable(plannerLink)).click();
    }

    public void clickOnTrips() {
        wait.until(ExpectedConditions.elementToBeClickable(tripsLink)).click();
    }
    
    public void clickOnCreatePickupRequestButton() {
        wait.until(ExpectedConditions.elementToBeClickable(createPickUprequestButton)).click();
    }
    
    
}
