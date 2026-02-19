package utils;

import base.DriverInitialization;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class WaitUtils {

    private static final int DEFAULT_TIMEOUT = 10;

    private static WebDriver getDriver() {
        return DriverInitialization.getDriver();
    }

    private static WebDriverWait getWait(int timeoutInSeconds) {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(timeoutInSeconds));
    }

    // ======================
    // Existing single element methods
    // ======================

    public static WebElement waitForElementToBeVisible(WebElement element) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForElementToBeVisible(WebElement element, int timeout) {
        return getWait(timeout)
                .until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForElementToBeClickable(WebElement element) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.elementToBeClickable(element));
    }

    public static boolean waitForElementToBeInvisible(WebElement element) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.invisibilityOf(element));
    }

    public static void customWait(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ======================
    // By locator methods
    // ======================

    public static WebElement waitForElementPresence(By locator) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static WebElement waitForElementPresence(By locator, int timeout) {
        return getWait(timeout)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static WebElement waitForElementVisibility(By locator) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForElementVisibility(By locator, int timeout) {
        return getWait(timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForElementToBeClickable(By locator) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForElementToBeClickable(By locator, int timeout) {
        return getWait(timeout)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static List<WebElement> waitForElementsToBeVisible(By locator, int timeout) {
        return getWait(timeout).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static List<WebElement> waitForElementsToBeVisible(By locator) {
        return waitForElementsToBeVisible(locator, DEFAULT_TIMEOUT);
    }

    // ======================
    // ✅ New methods for list of elements
    // ======================

    /**
     * Wait for all elements in the list to be visible (default timeout)
     */
    public static List<WebElement> waitForElementsToBeVisible(List<WebElement> elements) {
        return getWait(DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOfAllElements(elements));
    }

    /**
     * Wait for all elements in the list to be visible (custom timeout)
     */
    public static List<WebElement> waitForElementsToBeVisible(List<WebElement> elements, int timeout) {
        return getWait(timeout)
                .until(ExpectedConditions.visibilityOfAllElements(elements));
    }

    /**
     * Wait for each element in the list to be clickable (default timeout)
     */
    public static List<WebElement> waitForElementsToBeClickable(List<WebElement> elements) {
        WebDriverWait wait = getWait(DEFAULT_TIMEOUT);
        for (WebElement element : elements) {
            wait.until(ExpectedConditions.elementToBeClickable(element));
        }
        return elements;
    }

    /**
     * Wait for each element in the list to be clickable (custom timeout)
     */
    public static List<WebElement> waitForElementsToBeClickable(List<WebElement> elements, int timeout) {
        WebDriverWait wait = getWait(timeout);
        for (WebElement element : elements) {
            wait.until(ExpectedConditions.elementToBeClickable(element));
        }
        return elements;
    }
}