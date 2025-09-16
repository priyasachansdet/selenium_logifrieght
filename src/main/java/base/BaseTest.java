package base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

import configproperties.PropertiesFileReader;
import pageobjects.LoginPage;

import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
public class BaseTest {
	
	  protected WebDriver driver;
	  protected Logger logger;
	  public LoginPage loginPage ;
	  public String parentWindow;
        
	   // @Parameters("browser")
	    @BeforeClass
	    public void setup() throws InterruptedException {
	        logger = LogManager.getLogger(this.getClass());
	       // System.setProperty("browser", browserParameter);

	        driver = DriverInitialization.getDriver();
	        parentWindow = driver.getWindowHandle();
	    	loginPage=new LoginPage(driver);

	        logger.info(DriverInitialization.getBrowser() + " browser launched.");

	        String url = PropertiesFileReader.getProperty("url"); 
	        driver.get(url);
	        logger.info("Application URL launched: " + url);

	        driver.manage().deleteAllCookies();
	        driver.manage().window().maximize();
	        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
	  	    loginPage.loginIntoApplication();

	    }

	    @AfterClass(alwaysRun = true)
	    public void teardown() {
	     //  DriverInitialization.quitDriver();
	        logger.info("Browser closed.");
	    }
}
