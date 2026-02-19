package pageobjects;

import java.time.Duration;
import java.util.List;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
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
    @FindBy(xpath="//div[@id='shipx-menu']/ul[1]/li[1]/a[1]")
    WebElement homeMenu;

    public void clickOnHomeMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(homeMenu));
        homeMenu.click();
        logger.info("Clicked on Home Menu");
    }

    public void clickOnbookings() {
        wait.until(ExpectedConditions.elementToBeClickable(bookingsPageElement));
        bookingsPageElement.click();
        logger.info("Clicked on Bookings page element");
    }

    public void switchCompany(String textToSelect) {
        CommonUtils.selectDropdownOptionByText(shipxUserMenu, shipxUserMenuList, textToSelect);
        logger.info("Switched company to: " + textToSelect);
    }

    public void searchinputField(String value) {

        By searchInputBy = By.xpath("//input[@id='search_text_field']");

        WebDriverWait localWait = new WebDriverWait(driver, Duration.ofSeconds(30));

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                // Always locate fresh element
                WebElement searchInput =
                        localWait.until(ExpectedConditions.presenceOfElementLocated(searchInputBy));

                localWait.until(ExpectedConditions.visibilityOf(searchInput));
                localWait.until(ExpectedConditions.elementToBeClickable(searchInput));

                searchInput.clear();
                searchInput.sendKeys(value);
                searchInput.sendKeys(Keys.ENTER);

                logger.info("Search executed for value: " + value);
                return; // ✅ SUCCESS

            } catch (StaleElementReferenceException e) {
                logger.warn("Stale search input detected. Retrying attempt " + attempt);
            }
        }

        throw new RuntimeException("Search input remained stale after retries");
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


}