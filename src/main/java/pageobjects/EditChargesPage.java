package pageobjects;

import java.time.Duration;
import java.util.Set;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.aventstack.extentreports.Status;

import utils.CommonUtils;
import utils.ExtentTestManager;

public class EditChargesPage {

	WebDriver driver;
	WebDriverWait wait;
	Logger logger;
    public String refreshedStatus;
   

	public EditChargesPage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
	}
	@FindBy(xpath="//form[@id='edit_transport_order']//tr//td//span[@id='total_balance_receivable_visible']")
	WebElement total_balance_receivable_visibletext;
	
	@FindBy(xpath="//form[@id='edit_transport_order']//tr//td//span[@id='total_10']")
	WebElement totalFreightCharge;
	
	@FindBy(xpath="//h3[contains(text(), 'Add/Edit Charges')]//a[contains(@href, '/provision_details')]")
	WebElement provisionsLink;
	
	@FindBy(xpath="//table[@id='provision_details_table']//tbody//tr//td//a[contains(text(),'202')]")
	WebElement dateLink;
	
	public String gettotal_balance_receivable_visible() {
		wait.until(ExpectedConditions.visibilityOf(total_balance_receivable_visibletext));
		return total_balance_receivable_visibletext.getText();
	}
	
	public String getTotalFreight() {
		wait.until(ExpectedConditions.visibilityOf(totalFreightCharge));
		return totalFreightCharge.getText();
	}
	
	public void clickOnProvisionsLink() {
		wait.until(ExpectedConditions.visibilityOf(provisionsLink));
		provisionsLink.click();
	    String mainWindowHandle = driver.getWindowHandle();
	    wait.until(driver -> driver.getWindowHandles().size() > 1);
	    Set<String> allWindowHandles = driver.getWindowHandles();

	    for (String handle : allWindowHandles) {
	        if (!handle.equals(mainWindowHandle)) {
	            driver.switchTo().window(handle);
	            break;
	        }
	    }
	}
	
	public void validateProvisionSubmission(String transportOrderNumber, int timeoutSeconds, int refreshIntervalSeconds) throws InterruptedException {
	    String rowXpath = "//table[@id='provision_details_table']//tbody//tr[td[3][text()='" + transportOrderNumber + "']]";
	    String statusXpath = rowXpath + "/td[4]";
	    String dateLinkXpath = rowXpath + "//td/a[starts-with(text(),'20')]"; // Assuming date starts with "20XX"
	    String lrxpath = rowXpath + "//td/a[starts-with(text(),'Lr')]";

	    long end = System.currentTimeMillis() + timeoutSeconds * 1000L;

	    while (System.currentTimeMillis() < end) {
	        try {
	            WebElement statusEl = driver.findElement(By.xpath(statusXpath));
	            String status = statusEl.getText().trim();

	            if ("Submitted".equalsIgnoreCase(status)) {
	                driver.findElement(By.xpath(dateLinkXpath)).click();
	                System.out.println("Status is Submitted — clicked on date link.");
	                return;
	            } else {
	                WebElement lrlink = driver.findElement(By.xpath(lrxpath));
	                lrlink.click();
	                Thread.sleep(4000);
	                driver.navigate().back();
	            }
	        } catch (NoSuchElementException e) {
	            System.out.println("Row or status not found — refreshing...");
	        }

	        driver.navigate().refresh();
	        try {
	            Thread.sleep(refreshIntervalSeconds * 1000L);
	        } catch (InterruptedException ie) {
	            Thread.currentThread().interrupt(); // Restore interrupted state
	            System.out.println("Thread interrupted during sleep.");
	            break;
	        }
	    }

	    System.out.println("Timeout reached — status did not become 'Submitted' for TO " + transportOrderNumber);
	}

	
	public void validateProvisions(String transportOrderNumber, int timeoutSeconds, int refreshIntervalSeconds) throws InterruptedException {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	    if (transportOrderNumber == null || transportOrderNumber.trim().isEmpty()) {
	        throw new IllegalArgumentException("Transport Order Number is null or empty.");
	    }
	    
	    
	    String rowXpath = "//table[@id='provision_details_table']//tbody//tr[td[2][a[contains(text(),'" + transportOrderNumber.trim() + "')]]]";
	 //   String statusXpath = rowXpath + "/td[4]";
	    String statusXpath = "//table[@id='provision_details_table']//tr[td[.='"+ transportOrderNumber.trim()+ "']]/td[count(//table[@id='provision_details_table']//th[.='Status']/preceding-sibling::th)+1]";

	    String dateLinkXpath = rowXpath + "//td[1]/a"; // Adjust as needed

	    String status = "";
	    long endTime = System.currentTimeMillis() + timeoutSeconds * 1000L;

	    while (System.currentTimeMillis() < endTime) {
	        try {
	            WebElement statusEl = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(statusXpath)));
	            status = statusEl.getText()
	                    .replace("\u00A0", " ")
	                    .replaceAll("\\s+", " ")
	                    .replaceAll("[^\\x20-\\x7E]", "")
	                    .trim();

	            System.out.println("Current Status: " + status);

	            if ("Submitted".equalsIgnoreCase(status) || "Submit failed".equalsIgnoreCase(status)) {
	                WebElement dateLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dateLinkXpath)));
	                dateLink.click();
	                System.out.println("Clicked on date link as status is " + status + ".");
	                return;
	            }
	        } catch (TimeoutException te) {
	            System.out.println("Timeout waiting for element. Will retry after refresh.");
	        } catch (Exception e) {
	            System.out.println("Unexpected exception occurred: " + e.getMessage());
	        }

	        driver.navigate().refresh();
	        Thread.sleep(refreshIntervalSeconds * 1000L);
	    }

	    // Timeout reached without status being Submitted or Submit failed
	    throw new RuntimeException("Status did not become 'Submitted' or 'Submit failed' within the timeout for transportOrderNumber: " + transportOrderNumber + ". Last status: " + status);
	}

	
	public String getSapProvisionText() {
		
		  By sapProvisionLocator = By.xpath("//table[contains(@class,'zebra')]//tr//td[contains(text(),'SAP Provision')]");
		    WebElement sapProvisionText = wait.until(ExpectedConditions.visibilityOfElementLocated(sapProvisionLocator));
		    return sapProvisionText.getText().trim();
		    
	}
	
	public String getTotalChargeAmount() {
	    By totalChargeLocator = By.xpath("//table[contains(@class, 'invisible_table')]//tr[td/b[text()='Total Charge']]//td/b[2]");
	    WebElement totalChargeElement = wait.until(ExpectedConditions.visibilityOfElementLocated(totalChargeLocator));
	    return totalChargeElement.getText().trim(); // returns: 64362.00
	}
	
	public void clickOnTheInvoiceLink() {
		
		  By invoicelink = By.xpath("//div[@id='div_multi_edit_rates_is_market_vehicle']//p[contains(text(),'Invoice#:')]//a");
		    WebElement Invoicelink = wait.until(ExpectedConditions.visibilityOfElementLocated(invoicelink));
		    wait.until(ExpectedConditions.elementToBeClickable(Invoicelink));
		    Invoicelink.click();
	}

	
}
