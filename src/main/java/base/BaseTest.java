package base;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;

import com.aventstack.extentreports.Status;

import configproperties.PropertiesFileReader;
import pageobjects.LoginPage;
import utils.ExtentTestManager;

public class BaseTest {

    protected static WebDriver driver;     // shared across all Factory runs
    protected static String parentWindow;
    protected Logger logger;
    protected LoginPage loginPage;

    private static boolean isLoggedIn = false;

    // ✅ Centralized list to store all LR numbers across all tests
    public static List<String> allLRValues = new ArrayList<>();

    @BeforeClass
    public void setup() throws InterruptedException {

        logger = LogManager.getLogger(this.getClass());

        // Launch browser ONLY once
        if (driver == null) {
            driver = DriverInitialization.getDriver();
            driver.get(PropertiesFileReader.getProperty("url"));
            driver.manage().window().maximize();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            parentWindow = driver.getWindowHandle();
        }

        // Initialize page object
        loginPage = new LoginPage(driver);

        // Login ONLY once
        if (!isLoggedIn) {
            loginPage.loginIntoApplication();
            isLoggedIn = true;
            logger.info("Login successful (single login for all executions)");
        }
    }

    @AfterClass(alwaysRun = true)
    public void afterClass2() {
    	 if (driver != null) {
             driver.quit();
         }    }
    
    
    
    @AfterSuite(alwaysRun = true)
    public void closeBrowser() {
        // Log all LR numbers to ExtentReport before closing browser
        if (ExtentTestManager.getTest() != null && !allLRValues.isEmpty()) {
            String allLRs = "";
            for (int i = 0; i < allLRValues.size(); i++) {
                allLRs += allLRValues.get(i);
                if (i != allLRValues.size() - 1) {
                    allLRs += ", ";
                }
            }
            ExtentTestManager.getTest().log(Status.INFO, "All LR numbers generated in this suite: " + allLRs);
            System.out.println("All LR numbers generated in this suite: " + allLRs);
        }

        // Close the browser
        if (driver != null) {
            driver.quit();
        }
    }
}
