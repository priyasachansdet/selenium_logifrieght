package pageobjects;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import configproperties.PropertiesFileReader;
import utils.CommonUtils;

public class DashBoardPage {
	
	WebDriver driver;
	WebDriverWait wait;
	Logger logger;

public DashBoardPage(WebDriver driver,Logger logger) {
		
		this.driver=driver;
        this.logger=logger;
		this.wait=new WebDriverWait(driver, Duration.ofSeconds(20));
		PageFactory.initElements(driver, this);
	}

String exestngcompany=PropertiesFileReader.getProperty("inbound");

	
@FindBy(xpath="//div[@id='company-name-full']")
 WebElement companyName;

@FindBy(xpath="//a[@class='user-nav-link ']")
 WebElement shipxUserMenu;

@FindBy(xpath="//ul[@class='dropdown-menu show']//li")
 List<WebElement>  shipxUserMenuList;

@FindBy(xpath="//div[@id='shipx-menu']//li[@id='menu_li_Bookings']/a")
 WebElement bookingsPageElement;

@FindBy(xpath="//input[@id='search_text_field']")
 WebElement searchField;

@FindBy(xpath="//input[@id='search_submit']")
 WebElement searchButton;

@FindBy(xpath="//a[@id='user-logout']")
WebElement LogoutButton;

@FindBy(xpath="//img[@alt='Upload File']")
 WebElement uploadFileIcon;

@FindBy(xpath="//img[@original-title='Edit Charges']//parent::a")
WebElement editChargesButton;



public void clickOnbookings() {
    wait.until(ExpectedConditions.elementToBeClickable(bookingsPageElement));
    bookingsPageElement.click();
    logger.info("Clicked on Bookings page element");
}

public void switchCompany(String textToSelect) {
    CommonUtils.selectDropdownOptionByText(shipxUserMenu, shipxUserMenuList, textToSelect);
    logger.info("Switched company to: " + textToSelect);
}

public void searchinputField(String input) throws InterruptedException {
    wait.until(ExpectedConditions.visibilityOf(searchField)).sendKeys(input);
    Thread.sleep(3000);
    wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
    logger.info("Searched using input: " + input);
}

public void clickOnuploadFileIcon() {
    wait.until(ExpectedConditions.elementToBeClickable(uploadFileIcon));
    uploadFileIcon.click();
    logger.info("Clicked on Upload File icon");
}

public void clickOnLogoutButton() {
    wait.until(ExpectedConditions.elementToBeClickable(LogoutButton));
    LogoutButton.click();
    logger.info("Clicked on logout buton");
}

public boolean clickOnEditChargesButtonAndGetRatesOfLr() {
    try {
    	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    	WebElement editChargesBtn = wait.until(ExpectedConditions.elementToBeClickable(
    	    By.xpath("//img[@alt='Charges' or @title='Edit Charges' or contains(@src,'rupee')]")));

    	editChargesBtn.click();
        logger.info("Clicked on Edit Charges button.");

        WebElement paymentTextElement = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_receivable_visible']")));

        String paymentText = paymentTextElement.getText().trim().replaceAll("[^0-9.]", ""); // Clean ₹, spaces, etc.

        System.out.println("Payment showing as: " + paymentText);
        logger.info("Payment amount found: " + paymentText);

        if (!paymentText.equals("0.00")) {
            driver.navigate().back();
            logger.info("Navigated back due to non-zero payable balance.");
            return true;
        } else {
            logger.info("No balance payable. No need to navigate back.");
            return false;
        }

    } catch (Exception e) {
        logger.error("Exception while trying to check and handle Edit Charges.", e);
        return false;
    }
}
//a[@href[contains(., '/update_service_lane')]]/img[@title='Reassign service lane']

public void refreshTheServiceLane() {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    try {
        By serviceLaneTextXpath = By.xpath("//tr[td/b[contains(text(), 'Service Lane')]]/td[2]/a[1]");

        // Try finding the text first
        WebElement serviceLaneText = wait.until(ExpectedConditions.presenceOfElementLocated(serviceLaneTextXpath));

        if (serviceLaneText.isDisplayed() && !serviceLaneText.getText().trim().isEmpty()) {
            System.out.println("Service Lane is: " + serviceLaneText.getText());
        } else {
            // If not found or empty, click the refresh icon
            By refreshIconXpath = By.xpath("//a[contains(@href, '/update_service_lane')]/img[@title='Reassign service lane']");

            WebElement refreshIcon = wait.until(ExpectedConditions.elementToBeClickable(refreshIconXpath));

            // Use JavaScript click to avoid blocking issues
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", refreshIcon);
            System.out.println("Clicked on Reassign Service Lane icon.");

            // Optional: Wait for service lane text to appear post-click
            wait.until(ExpectedConditions.textToBePresentInElementLocated(serviceLaneTextXpath, "Lane"));
        }

    } catch (Exception e) {
        System.err.println("Error while refreshing service lane: " + e.getMessage());
    }
}


}
