package base;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;

import configproperties.PropertiesFileReader;
import pageobjects.LoginPage;
import pageobjects.LoginPage2;

public class BaseTest {

    protected static WebDriver driver;   // shared across all Factory runs
    protected static String parentWindow;
    protected Logger logger;
    protected LoginPage loginPage;

    private static boolean isLoggedIn = false;

    // ✅ Centralized list to store all LR numbers across all tests
    public static List<String> allLRValues = new ArrayList<>();

    // -------------------- SETUP --------------------
    @BeforeClass(alwaysRun = true)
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

        // Login ONLY once
        if (!isLoggedIn) {
            loginPage = new LoginPage(driver);
            loginPage.loginIntoApplication();
            isLoggedIn = true;
            logger.info("Login successful (single login for all executions)");
        }
    }

    // -------------------- SUITE CLEANUP --------------------
    @AfterSuite(alwaysRun = true)
    public void closeBrowser() {

        // Print LR numbers to console only (safe at suite level)
        if (!allLRValues.isEmpty()) {
            String allLRs = String.join(", ", allLRValues);
            System.out.println("All LR numbers generated in this suite: " + allLRs);
        }

        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}