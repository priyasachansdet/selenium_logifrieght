package utils;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WaitUtils {

    private static final int TIMEOUT = 30;

    private static WebDriverWait wait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
    }

    // ---------------- BLOCK UI ----------------

    public static void waitForBlockUI(WebDriver driver) {
        wait(driver).until(d ->
                d.findElements(By.cssSelector("div.blockUI.blockOverlay")).isEmpty()
        );
    }

    // ---------------- VISIBILITY ----------------

    public static WebElement waitForVisible(WebDriver driver, By locator) {
        waitForBlockUI(driver);
        return wait(driver).until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }

    // ---------------- CLICK ----------------

    public static void safeClick(WebDriver driver, By locator) {
        for (int i = 0; i < 3; i++) {
            try {
                waitForBlockUI(driver);
                wait(driver).until(
                        ExpectedConditions.elementToBeClickable(locator)
                ).click();
                return;
            } catch (StaleElementReferenceException |
                     ElementClickInterceptedException e) {
                // retry
            }
        }
        throw new RuntimeException("Unable to click element: " + locator);
    }

    // ---------------- SEND KEYS ----------------

    public static void safeSendKeys(WebDriver driver, By locator, String text) {
        for (int i = 0; i < 3; i++) {
            try {
                WebElement element = waitForVisible(driver, locator);
                element.clear();
                element.sendKeys(text);
                return;
            } catch (StaleElementReferenceException e) {
                // retry
            }
        }
        throw new RuntimeException("Unable to send keys to: " + locator);
    }

    // ---------------- ALERT ----------------

    public static Alert waitForAlert(WebDriver driver) {
        return wait(driver).until(ExpectedConditions.alertIsPresent());
    }
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return waitForVisible(driver, locator);
    }
}