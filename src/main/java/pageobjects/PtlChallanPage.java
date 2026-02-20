//package pageobjects;
//
//import java.time.Duration;
//
//import org.apache.logging.log4j.Logger;
//import org.openqa.selenium.By;
//import org.openqa.selenium.NoSuchElementException;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.WebElement;
//import org.openqa.selenium.support.FindBy;
//import org.openqa.selenium.support.PageFactory;
//import org.openqa.selenium.support.ui.ExpectedConditions;
//import org.openqa.selenium.support.ui.WebDriverWait;
//
//import utils.CommonUtils;
//import utils.WaitUtils;
//
//public class PtlChallanPage {
//    WebDriver driver;
//    WebDriverWait wait;
//    Logger logger;
//
//    public PtlChallanPage(WebDriver driver, Logger logger) {
//        this.driver = driver;
//        this.logger = logger;
//        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
//        PageFactory.initElements(driver, this);
//    }
//
//    // By locators
//   By transporterDD = By.xpath("//div[@id='lr_service_provider_id_chosen']");
//   By transporterSearchField = By.xpath("//div[@id='lr_service_provider_id_chosen']//div//input");
//   By transporterList = By.xpath("//div[@id='lr_service_provider_id_chosen']//div//ul//li");
//
//   @FindBy(xpath="//input[@id='lr_number']")
//   WebElement VHCLrInputbox;
//
//   @FindBy(xpath="//button[text()='Submit ']")
//   WebElement challanSubmitButton;
//
//    public void selectTransporter(String searchText, String expectedOption) {
//        CommonUtils.selectDropDownBySearchingWithInputText(
//            driver,
//            transporterDD,
//            transporterSearchField,
//            transporterList,
//            searchText,
//            expectedOption
//        );
//        logger.info("Transporter selected: " + expectedOption);
//    }
//
//   public void enterVHCLr(String vhclr) {
//	   wait.until(ExpectedConditions.visibilityOf(VHCLrInputbox));
//	   VHCLrInputbox.sendKeys(vhclr);
//
//   }
//    public void clickOnSubmitButton() {
//
// 	   wait.until(ExpectedConditions.visibilityOf(challanSubmitButton));
//    	challanSubmitButton.click();
//    }
//    public static void selectDropDownBySearchingWithInputText(
//            WebDriver driver,
//            By dropdownLocator,
//            By inputLocator,
//            By suggestionLocator,
//            String searchText,
//            String expectedOption
//    ) {
//
//        // Open dropdown
//        WaitUtils.safeClick(driver, dropdownLocator);
//
//        // Type search text
//        WaitUtils.safeSendKeys(driver, inputLocator, searchText);
//
//        // Find suggestions fresh every time
//        for (WebElement suggestion : driver.findElements(suggestionLocator)) {
//
//            String text = suggestion.getText().trim();
//
//            if (text.equalsIgnoreCase(expectedOption.trim())) {
//                suggestion.click();
//                return;
//            }
//        }
//
//        throw new NoSuchElementException(
//                "Dropdown option not found. Expected: " + expectedOption
//        );
//    }
//
//}
