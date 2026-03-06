package base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import configproperties.PropertiesFileReader;
import io.github.bonigarcia.wdm.WebDriverManager;

public class DriverInitialization {

	private static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<>();

	public static WebDriver getDriver() {

		if (threadDriver.get() == null) {

			String browser = System.getProperty("browser");

			if (browser == null || browser.isEmpty()) {
				browser = PropertiesFileReader.getProperty("browser");
			}

			boolean headless = Boolean.parseBoolean(
					System.getProperty("headless", PropertiesFileReader.getProperty("headless")));

			switch (browser.toLowerCase()) {

				case "chrome":

					ChromeOptions chromeOptions = new ChromeOptions();
					chromeOptions.addArguments("--disable-notifications");

					if (headless) {
						chromeOptions.addArguments("--headless=new", "--window-size=1920,1080");
					}

					threadDriver.set(new ChromeDriver(chromeOptions));
					break;

				case "firefox":

					WebDriverManager.firefoxdriver().setup();

					FirefoxOptions firefoxOptions = new FirefoxOptions();
					if (headless) {
						firefoxOptions.addArguments("-headless");
					}

					threadDriver.set(new FirefoxDriver(firefoxOptions));
					break;

				case "edge":

					WebDriverManager.edgedriver().setup();

					EdgeOptions edgeOptions = new EdgeOptions();
					if (headless) {
						edgeOptions.addArguments("--headless=new", "--window-size=1920,1080");
					}

					threadDriver.set(new EdgeDriver(edgeOptions));
					break;

				default:
					throw new RuntimeException("Unsupported browser: " + browser);
			}

			threadDriver.get().manage().window().maximize();
		}

		return threadDriver.get();
	}
	public static String getBrowser() {
		String browser = System.getProperty("browser");
		if (browser == null || browser.isEmpty()) {
			browser = PropertiesFileReader.getProperty("browser");
		}
		return browser;
	}

	public static void quitDriver() {

		if (threadDriver.get() != null) {
			threadDriver.get().quit();
			threadDriver.remove();
		}
	}
}