package pageobjects;

import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.Logger;
public class LRpage {

	WebDriver driver;
	WebDriverWait wait;
	Logger logger;
	public LRpage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
	}


	@FindBy(xpath="//a[contains(@href, '/charges/multi_edit')]//img[contains(@alt, 'Charges')]")
	WebElement rupeeSymbolInLrpage;
	
	//@FindBy(xpath="")
	
	
	public void clickOnEditCharges() {
		wait.until(ExpectedConditions.visibilityOf(rupeeSymbolInLrpage));
		rupeeSymbolInLrpage.click();
	}
}
