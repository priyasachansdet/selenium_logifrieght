package pageobjects;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LrInvoicePage {
	
	WebDriver driver;
	WebDriverWait wait;
	Logger logger;

	public LrInvoicePage(WebDriver driver, Logger logger) {
		this.driver = driver;
		this.logger = logger;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		PageFactory.initElements(driver, this);
	}
	//div[contains(@class,'secondary w')]//a/img[@title='Submit Invoice']

	@FindBy(xpath="//div[contains(@class,'secondary w')]//a/img[@title='Submit Invoice']")
	WebElement invoiceSubmitButton;
	
	@FindBy(xpath="//label[@for='invoice_notes']/following-sibling::textarea")
	WebElement submitNoteInputField;
	
	@FindBy(xpath="//td[strong[contains(text(), 'State:')]]")
	WebElement invoiceStateElement;
	
	@FindBy(xpath="//button[text()='Submit']")
	WebElement finalInvoice_submitButton;
	
	@FindBy(xpath="(//img[@alt='Edit']/parent::a)[1]")
	WebElement editInvoiceButton;
	
	@FindBy(xpath="//input[@id='invoice_invoice_date']")
	WebElement invoiceDateinput;
	
	@FindBy(xpath="//img[@alt='Submit Invoice']/parent::a")
	WebElement submitInvoiceInHeader;
    
	@FindBy(xpath="//img[@alt='prepare']/parent::a")
	WebElement prepareInvoiceButton;
	
	public String getTotalAmountByLRFromInvoice(String lrNumber) {
	    String totalAmount = "";

	    try {
	    	String xpath = "//table[@class='data zebra']//tr[td[3]/a[normalize-space(text())='Lr " + lrNumber + "']]/td[@class='invoice_table_total_charges']";

	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	        WebElement totalAmountElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));

	        totalAmount = totalAmountElement.getText().trim();
	        System.out.println("Total Amount for LR " + lrNumber + " is: " + totalAmount);

	    } catch (org.openqa.selenium.TimeoutException e) {
	        System.out.println("Timeout: LR number '" + lrNumber + "' not found in the table.");
	    } catch (Exception e) {
	        System.out.println("Error while fetching total amount: " + e.getMessage());
	    }

	    return totalAmount;
	}

	public String getAmountFromAmountCell() {
	    String amount = "";

	    try {
	        String xpath = "//td[@class='amount']/strong/text()[2]";
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	        WebElement amountElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
	        amount = amountElement.getText().trim();
	        System.out.println("Extracted Total Amount: " + amount);
	    } catch (org.openqa.selenium.TimeoutException e) {
	        System.out.println("Timeout: Amount element not found.");
	    } catch (Exception e) {
	        System.out.println("Error fetching amount: " + e.getMessage());
	    }

	    return amount;
	}

	 public  void waitForLoaderToDisappear(WebDriver driver, int timeoutSeconds) {
	        try {
	            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
	            By loaderLocator = By.xpath("//div[contains(@class, 'loading') and not(contains(@style, 'display: none'))]");

	            wait.until(ExpectedConditions.invisibilityOfElementLocated(loaderLocator));
	            System.out.println(" Loader is no longer visible.");
	        } catch (org.openqa.selenium.TimeoutException e) {
	            System.err.println(" Loader did not disappear within " + timeoutSeconds + " seconds.");
	        } catch (Exception e) {
	            System.err.println(" Exception while waiting for loader: " + e.getMessage());
	        }
	    }
	 
	
	     public  String getInvoiceBalanceReceivableAmount(WebDriver driver, int timeoutSeconds) {
	         String xpath = "//tr[td[contains(text(), 'Balance Receivable')]]/td[2]";
	         try {
	             WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
	             WebElement amountElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
	             String amountText = amountElement.getText().trim();
	             System.out.println("Balance Receivable Amount: " + amountText);
	             return amountText;
	         } catch (Exception e) {
	             System.err.println("⚠️ Balance Receivable amount not found within timeout.");
	         }
			return null; 
	        
	 }

	    public void clickONtheInvoiceSubmitbutton() {
	    	wait.until(ExpectedConditions.elementToBeClickable(invoiceSubmitButton));
	    	invoiceSubmitButton.click();
	    }
	     
	    public void clickOnTheEditInvoiceButton() {
	    	
	    	wait.until(ExpectedConditions.elementToBeClickable(editInvoiceButton));
	    	editInvoiceButton.click();
	    }
	    
	    public void clickOnSubmitInvoiceAfterPrepare() {
	    	wait.until(ExpectedConditions.elementToBeClickable(submitInvoiceInHeader));

	    	submitInvoiceInHeader.click();
	    }
	    
	    
	    public void enterSubmitNote(String submitNote) {
	    	wait.until(ExpectedConditions.visibilityOf(submitNoteInputField));
	    	submitNoteInputField.sendKeys(submitNote);
	    }
	    
	    public String getInvoiceState() {
	        String invoiceStatus = "";

	        try {
	            wait.until(ExpectedConditions.visibilityOf(invoiceStateElement));
	            if (invoiceStateElement.isDisplayed()) {
	                String fullText = invoiceStateElement.getText().trim();
	                if (fullText.contains(":")) {
	                    invoiceStatus = fullText.split(":")[1].replace("]", "").trim();
	                } else {
	                    invoiceStatus = fullText;
	                }
	            } else {
	                System.out.println("Invoice state element is not displayed.");
	            }
	        } catch (Exception e) {
	            System.err.println("Error fetching invoice state: " + e.getMessage());
	        }

	        return invoiceStatus;
	    }


	 
	    public void clickONfinalInvoice_submitButton() {
	    	wait.until(ExpectedConditions.elementToBeClickable(finalInvoice_submitButton));
	    	finalInvoice_submitButton.click();
	    }
	    
		public void invoiceDateSelect() {
			wait.until(ExpectedConditions.elementToBeClickable(invoiceDateinput));
			invoiceDateinput.click();

			WebElement todayDate = driver.findElement(By.xpath("//td[contains(@class,'today')]"));
			wait.until(ExpectedConditions.elementToBeClickable(todayDate));

			todayDate.click();

			WebElement nowButton = driver.findElement(By.xpath("//a[contains(@class,'now_button')]"));
			wait.until(ExpectedConditions.elementToBeClickable(nowButton));

			nowButton.click();

			WebElement okButton = driver.findElement(By.xpath("//a[contains(@class,'ok_button')]"));
			wait.until(ExpectedConditions.elementToBeClickable(okButton));

			okButton.click();
		}
	    
		
		public void submitInvoiceAfterSubmitNotes() {
			WebElement submitButton = driver.findElement(By.xpath("//ancestor::div[@id='facebox']//button[normalize-space(.)='Submit']"));
			wait.until(ExpectedConditions.elementToBeClickable(submitButton));
			submitButton.click();
		}
	    
		public void clickOnThePrepareInvoicebutton() {
			wait.until(ExpectedConditions.elementToBeClickable(prepareInvoiceButton));
			prepareInvoiceButton.click();
		}
		
		
		public String getTheBillingLifeCycle() {
		    try {
		        WebElement billingCycleContainer = driver.findElement(By.xpath("//strong[text()='Billing Cycle:']/parent::p"));
		        String billingCycleFullText = billingCycleContainer.getText();

		        if (billingCycleFullText.contains("Billing Cycle:")) {
		            String billingCycle = billingCycleFullText.split("Billing Cycle:")[1].split("\\r?\\n|\\r")[0].trim();
		            System.out.println(billingCycle);
		            return billingCycle;
		        } else {
		            System.err.println("Billing Cycle label not found.");
		            return "";
		        }
		    } catch (Exception e) {
		        System.err.println("Error extracting billing cycle: " + e.getMessage());
		        return "";
		    }
		}

		
}

