package pageobjects;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import configproperties.PropertiesFileReader;
public class LoginPage {

	
	WebDriver driver;
	WebDriverWait wait;
	private static final Logger logger = (Logger) LogManager.getLogger(LoginPage.class);

	public LoginPage(WebDriver driver) {
		
		this.driver=driver;
		this.wait=new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
	}
	
	
	@FindBy(xpath="//input[@id='login-username']") 
	private WebElement userName;

	@FindBy(xpath= "//input[@id='login-password']") 
	private WebElement passWord;

	@FindBy(xpath = "//button[@id='login']")        
	private WebElement loginBtn;
	
	@FindBy(xpath="//input[@id='verifyotp_otp_login']")
	private WebElement otpinputField;
	
	@FindBy(xpath="//a[@class='user-nav-link ']")
	private WebElement shipxUserMenu;
	
	@FindBy(xpath="//ul[@class='dropdown-menu show']//li[@class='dropdown-item']")
	private List<WebElement>  shipxUserMenuList;
	
	//Outlook Locators
	
	@FindBy(css = "#i0116")
	private WebElement emailId;

	@FindBy(xpath = "(//div[@class='table-cell text-left content'])[1]")
	private WebElement emailIdValue;

	@FindBy(xpath = "//input[@id='idSIButton9']")
	private WebElement nextBtn;
	
	@FindBy(id = "i0118")     
	private WebElement passWordId;
	
	@FindBy(xpath="//input[@id='KmsiCheckboxField']")
	private WebElement checkBox;
	
	// @FindBy(xpath="//div[@id='threeColumnRollupContainer']")
	@FindBy(xpath="//div[@data-folder-name='logipace' and @role='treeitem' ]//span[text()='logipace']")
	 private WebElement otherEmails;
	
    @FindBy(xpath = "//div[@aria-label='Message list']//*[contains(@aria-label,'Unread ')]")
    private List<WebElement> unreadEmails;  

	/*
	 * @FindBy(xpath = "//div[@id='UniqueMessageBody_2']") private WebElement
	 * emailBody;
	 */
    
    @FindBy(xpath="//button[@id='loginOtpButton' and @type='submit']")
   	private WebElement otpsubmitandverifyBtn; 
    
    
    @FindBy(xpath="//div[@id='shipx-menu']//li[@id='menu_li_Home']/a")
    private WebElement HomeButton;
	
   //Methods for above Login objects
   
   public void enterUsername(String username) {
	    wait.until(ExpectedConditions.visibilityOf(userName));
	    userName.clear();
	    userName.sendKeys(username);
	}

	public void enterPassword(String password) {
	    wait.until(ExpectedConditions.visibilityOf(passWord));
	    passWord.clear();
	    passWord.sendKeys(password);
	}

	public void clickLoginButton() {
	    wait.until(ExpectedConditions.elementToBeClickable(loginBtn)).click();
	}

	public void enterOtp(String otp) {
	    wait.until(ExpectedConditions.visibilityOf(otpinputField));
	    otpinputField.clear();
	    otpinputField.sendKeys(otp);
	}

	public void clickUserMenu() {
	    wait.until(ExpectedConditions.elementToBeClickable(shipxUserMenu)).click();
	}

	public List<String> getUserMenuOptions() {
	    wait.until(ExpectedConditions.visibilityOfAllElements(shipxUserMenuList));
	    List<String> options = new ArrayList<>();
	    for (WebElement menuItem : shipxUserMenuList) {
	        options.add(menuItem.getText().trim());
	    }
	    return options;
	}

	public void clickUserMenuOption(String optionText) {
	    wait.until(ExpectedConditions.visibilityOfAllElements(shipxUserMenuList));
	    for (WebElement menuItem : shipxUserMenuList) {
	        if (menuItem.getText().trim().equalsIgnoreCase(optionText)) {
	            menuItem.click();
	            break;
	        }
	    }
	}

	public void loginIntoApplication() throws InterruptedException {
	    logger.info("Starting login process...");

	    String username = PropertiesFileReader.getCreadProperty("app.username");
	    String password = PropertiesFileReader.getCreadProperty("app.password");
	    String email = PropertiesFileReader.getCreadProperty("email.username");
	    String emailPassword = PropertiesFileReader.getCreadProperty("email.password");

	    logger.info("Entering username: " + username);
	    enterUsername(username);

	    logger.info("Entering password.");
	    enterPassword(password);

	    logger.info("Clicking on login button.");
	    clickLoginButton();

	    logger.info("Fetching OTP from email: " + email);
	    String otp = getOtpValueFromMail(email, emailPassword);

	    logger.info("Entering OTP.");

	    logger.info("Submitting OTP to verify login.");
	    sendOtpValue(otp);

	    logger.info("Login process completed.");
	    
	    wait.until(ExpectedConditions.visibilityOf(HomeButton));
	    
	    if(HomeButton.isDisplayed()) {
		    Assert.assertTrue(true);
	    }
	    else {
		    Assert.assertTrue(false);

	    }
	}

   
   
   
   
   public String getOtpValueFromMail(String emailValue, String passWordValue) throws InterruptedException {

       ((JavascriptExecutor) driver).executeScript("window.open('https://outlook.office.com/mail/');");
       Thread.sleep(9000);

       ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
       String parentTab = tabs.get(0);
       String outlookTab = tabs.get(1);
       driver.switchTo().window(outlookTab);

       WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

       // Login to Outlook
       wait.until(ExpectedConditions.visibilityOf(emailId)).sendKeys(emailValue);
       nextBtn.click();

       wait.until(ExpectedConditions.visibilityOf(passWordId)).sendKeys(passWordValue);
       nextBtn.click();

       try {
           wait.until(ExpectedConditions.elementToBeClickable(checkBox)).click(); 

           wait.until(ExpectedConditions.elementToBeClickable(nextBtn)).click(); 
       } catch (Exception ignored) {}

       
      // wait.until(ExpectedConditions.elementToBeClickable(otherEmails));
       //Thread.sleep(3000);

      // otherEmails.click();
       Thread.sleep(4000);
      // wait.until(ExpectedConditions.visibilityOfAllElements(unreadEmails));
       List<WebElement> unreadEmails = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
    		    By.xpath("//div[@aria-label='Message list']//*[contains(@aria-label,'Unread ')]")
    		));
       if (unreadEmails.isEmpty()) {
           driver.close();
           driver.switchTo().window(parentTab);
           throw new RuntimeException("No unread OTP email found.");
       }

       unreadEmails.get(0).click();
       Thread.sleep(3000);
       WebElement emailBody = wait.until(ExpectedConditions.visibilityOfElementLocated(
    		    By.xpath("//div[contains(@id,'UniqueMessageBody')]")
    		));
       wait.until(ExpectedConditions.visibilityOf(emailBody));
       String emailText = emailBody.getText();

       Pattern pattern = Pattern.compile("\\b\\d{6}\\b");
       Matcher matcher = pattern.matcher(emailText);

       if (matcher.find()) {
           String otp = matcher.group();
           System.out.println("OTP Value: " + otp);
           driver.close();
           driver.switchTo().window(parentTab);
           return otp;
       } else {
           driver.close();
           driver.switchTo().window(parentTab);
           throw new RuntimeException("OTP not found in the email body.");
       }
   }

   public void sendOtpValue(String otpValue) {
   	otpinputField.sendKeys(otpValue);
   	otpsubmitandverifyBtn.click();
   }

}
