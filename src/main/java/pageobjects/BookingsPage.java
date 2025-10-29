package pageobjects;

import java.time.Duration;

import org.openqa.selenium.By;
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
    public String pickupRequestNumber;


    public BookingsPage(WebDriver driver, Logger logger) {
        this.driver = driver;
        this.logger = logger;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//a[@id='pickup_requests_dashboard_tab']")
    private WebElement pickUpRequestLink;
    @FindBy(xpath = "//a[contains(@href,'system_request_type=CONSIGNMENT') and normalize-space()='By Request']")
    private WebElement bypickUpRequestLink;

    @FindBy(xpath = "//div//a[text()='Consignments']")
    private WebElement consignmentsLink;

    @FindBy(xpath = "//div//a[text()='Planner']")
    private WebElement plannerLink;

    @FindBy(xpath = "//div//a[text()='Trips']")
    private WebElement tripsLink;

    @FindBy(xpath = "//a//span[normalize-space(text())='Create Pickup Request']")
    WebElement createPickUprequestButton;


    public void clickOnPickupRequests() {
        wait.until(ExpectedConditions.elementToBeClickable(pickUpRequestLink)).click();
    }

    public void clickOnByPickupRequests() {
        wait.until(ExpectedConditions.elementToBeClickable(bypickUpRequestLink)).click();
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

    public String getConsignmentNumber(String pickupRequestNumber) throws InterruptedException {
        Thread.sleep(3000);

        // ✅ Use the method parameter, not instance variable
        String numericPart = pickupRequestNumber.replaceAll("\\D+", "");

        String xpath = "//*[@id='quote_" + numericPart + "']/td[11]/table/tbody/tr/td/a";

        WebElement consignmentCell = driver.findElement(By.xpath(xpath));
        String consignmentValue = consignmentCell.getText().trim();

        System.out.println("Fetched Consignment Number for Pickup Request " + pickupRequestNumber + ": " + consignmentValue);
        logger.info("Fetched Consignment Number: " + consignmentValue);

        return consignmentValue;
    }
}