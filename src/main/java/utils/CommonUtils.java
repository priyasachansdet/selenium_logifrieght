package utils;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.io.File;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.By.ById;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import base.BaseTest;
import base.DriverInitialization;

public class CommonUtils  {

	public static String consignmentNumber;

	
	// Screenshot method
	public static String captureScreenshot(WebDriver driver, String testName) {
		if (driver == null) {
			System.out.println("Driver is null. Skipping screenshot.");
			return null;
		}

		try {
			String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
			String screenshotDir = System.getProperty("user.dir") + File.separator + "screenshots";
			File dir = new File(screenshotDir);
			if (!dir.exists() && !dir.mkdirs()) {
				System.err.println("Failed to create screenshot directory: " + screenshotDir);
				return null;
			}

			String screenshotPath = screenshotDir + File.separator + testName + "_" + timestamp + ".png";
			File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
			FileUtils.copyFile(srcFile, new File(screenshotPath));

			System.out.println(" Screenshot saved at: " + screenshotPath);
			return screenshotPath;

		} catch (Exception e) {
			System.err.println(" Exception while capturing screenshot: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	// used for Description Selection
	public static void selectFromAutocompleteSuggestions(WebDriver driver, WebElement inputElement,
			By suggestionLocator, String textToSelect, String completeSuggestionElement) {
		
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		inputElement.clear();
		inputElement.sendKeys(textToSelect);
		wait.until(ExpectedConditions.visibilityOfElementLocated(suggestionLocator));
		List<WebElement> suggestions = driver.findElements(suggestionLocator);
		for (WebElement suggestion : suggestions) {
			if (suggestion.getText().trim().equalsIgnoreCase(completeSuggestionElement)) {
				suggestion.click();
				break;
			}
		}
	}

	// used for Consignor and Consignee Selection, RequesrType

	public static void selectDropDownbySerchingwithSomeINputText(WebDriver driver, WebElement dropdownTrigger,
			WebElement searchInput, List<WebElement> dropdownOptions, String shipperName) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

		try {
			dropdownTrigger.click();
			wait.until(ExpectedConditions.visibilityOf(searchInput));
			searchInput.clear();
			searchInput.sendKeys(shipperName);

			wait.until(ExpectedConditions.visibilityOfAllElements(dropdownOptions));

			boolean found = false;
			for (WebElement option : dropdownOptions) {
				if (option.getText().trim().equalsIgnoreCase(shipperName.trim())) {
					option.click();
					found = true;
					break;
				}
			}
			if (!found) {
				System.out.println("Dropdown option not found: " + shipperName);
			}
		} catch (Exception e) {
			System.out.println("Error selecting dropdown value: " + e.getMessage());
			e.printStackTrace();
		}
	}

	// dropdown Handling by without any input searching

	public static void selectDropdownOptionWithoutSearch(WebDriver driver, WebElement dropdownTrigger,
			List<WebElement> optionsList, String textToSelect) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		try {
			dropdownTrigger.click();
			Thread.sleep(300);

			wait.until(ExpectedConditions.visibilityOfAllElements(optionsList));

			boolean found = false;

			for (WebElement option : optionsList) {
				String optionText = option.getText().trim();
				if (optionText.equalsIgnoreCase(textToSelect.trim())) {
					try {
						((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
						option.click();
					} catch (ElementClickInterceptedException e) {
						System.out.println("Click intercepted. Trying JS click...");
						((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
					}

					System.out.println("Selected: " + optionText);
					found = true;
					break;
				}
			}

			if (!found) {
				System.out.println("Option not found: " + textToSelect);
			}

		} catch (Exception e) {
			System.out.println("Error selecting dropdown option: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public static void selectDropdownOptionByText(WebElement shipxUserMenu, List<WebElement> shipxUserMenuList,
			String textToSelect) {
		shipxUserMenu.click();
		for (WebElement option : shipxUserMenuList) {
			if (option.getText().trim().contains(textToSelect)) {
				option.click();
				break;
			}
		}
	}

	// random numnber Generate for the Invoice

	public static int generateSixDigitNumber() {
		Random random = new Random();
		return 100000 + random.nextInt(900000);
	}

	// Get consignment success message and consignment Number

	public static String getConsignmentMessageText(WebDriver driver) {
		WebElement successMessage = driver.findElement(By.cssSelector("div.notice.flash"));
		String messageText = (String) ((JavascriptExecutor) driver).executeScript("return arguments[0].innerText;",
				successMessage);

		System.out.println("Full message text: " + messageText);
		consignmentNumber = messageText.replaceAll("[^0-9]", "");
		System.out.println("Extracted consignment number: " + consignmentNumber);

		return messageText.trim();
	}

	// set zoom window zoom percentage
	public static void setZoom(WebDriver driver, int zoomPercentage) {
		if (zoomPercentage < 10 || zoomPercentage > 200) {
			throw new IllegalArgumentException("Zoom percentage must be between 10 and 200.");
		}
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("document.body.style.zoom='" + zoomPercentage + "%'");
	}

	// search for the Lr and Create the Trip

	public static void searchAndCreateTrip(WebDriver driver, List<WebElement> laneElements, WebElement goWithNewTrip,
			WebElement lrRadio, WebElement textarea, WebElement searchButton, WebElement createTripButton,
			String lrText) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		for (int i = 0; i < laneElements.size(); i++) {
			try {
				WebElement lane = laneElements.get(i);
				((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", lane);
				Thread.sleep(3000);
				wait.until(ExpectedConditions.elementToBeClickable(lane)).click();
				Thread.sleep(3000);

				wait.until(ExpectedConditions.elementToBeClickable(goWithNewTrip)).click();
				Thread.sleep(3000);

				wait.until(ExpectedConditions.elementToBeClickable(lrRadio)).click();

				WebElement input = wait.until(ExpectedConditions.visibilityOf(textarea));
				input.click();
				Thread.sleep(5000);
				input.sendKeys(lrText);

				Thread.sleep(5000);

				wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();

				String checkboxXPath = "//table//tr[td/a[text()='" + lrText + "']]/td/input[@type='checkbox']";

				try {
					WebElement lrCheckbox = wait
							.until(ExpectedConditions.elementToBeClickable(By.xpath(checkboxXPath)));
					Thread.sleep(3000);

					lrCheckbox.click();
					Thread.sleep(3000);

					wait.until(ExpectedConditions.elementToBeClickable(createTripButton)).click();

					System.out.println("LR '" + lrText + "' found and trip created using lane " + (i + 1));
					break;

				} catch (TimeoutException e) {
					System.out.println(" LR '" + lrText + "' not found in lane " + (i + 1) + ", trying next...");
					driver.navigate().back();

					Thread.sleep(1000);
					driver.navigate().back();

					waitForLoaderToDisappear(driver, 60);
					List<WebElement> closeButtons = driver.findElements(By.xpath("//button[text()='Close']"));
					if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed()) {
						closeButtons.get(0).click();
					}

					wait.until(ExpectedConditions.visibilityOfAllElements(laneElements));
				}

			} catch (Exception e) {
				System.out.println("Error on lane " + (i + 1) + ": " + e.getMessage());
				driver.navigate().back();
			}
		}
	}

	public static void waitForLoaderToDisappear(WebDriver driver, int timeoutSeconds) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
		By loaderLocator = By.cssSelector("div.blockUI.blockMsg.blockPage");

		try {
			wait.until(ExpectedConditions.invisibilityOfElementLocated(loaderLocator));
		} catch (Exception e) {
			System.out.println("Loader did not disappear within " + timeoutSeconds + " seconds.");
			e.printStackTrace();
		}
	}

	// used at vehicle category selection

	public static void selectOptionFromAutoSuggest(WebDriver driver, By dropdownLocator, By suggestionsLocator,
			String optionText, int timeoutSeconds) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
		WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
		// dropdown.click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(suggestionsLocator));
		List<WebElement> suggestions = driver.findElements(suggestionsLocator);
		boolean optionFound = false;
		for (WebElement suggestion : suggestions) {
			if (suggestion.getText().trim().equalsIgnoreCase(optionText)) {
				suggestion.click();
				optionFound = true;
				break;
			}
		}
		if (!optionFound) {
			throw new RuntimeException("Option '" + optionText + "' not found in suggestions.");
		}
	}

	public static void selectDropDownBySearchingWithPartialAndFullMatch(WebDriver driver, WebElement dropdownTrigger,
			WebElement searchInput, List<WebElement> dropdownOptions, String partialText, String fullText) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		try {
			dropdownTrigger.click();

			wait.until(ExpectedConditions.visibilityOf(searchInput));
			searchInput.clear();
			searchInput.sendKeys(partialText);

			wait.until(ExpectedConditions.visibilityOfAllElements(dropdownOptions));

			boolean found = false;
			for (WebElement option : dropdownOptions) {
				if (option.getText().trim().toLowerCase().contains(fullText.trim().toLowerCase())) {
					option.click(); // Select the matching option
					found = true;
					break;
				}
			}

			if (!found) {
				System.out.println("Dropdown option not found: " + fullText);
			}

		} catch (TimeoutException e) {
			System.out.println("Timed out waiting for dropdown options: " + e.getMessage());
			e.printStackTrace();
		} catch (NoSuchElementException e) {
			System.out.println("Dropdown option not found: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			System.out.println("Error selecting dropdown value: " + e.getMessage());
			e.printStackTrace();
		}
	}

	// for Transporter Selection

	public static void dropdownOption(WebElement ele, List<WebElement> options, String value)
			throws InterruptedException {
		Thread.sleep(4000);
		ele.click();
		for (int i = 0; i < options.size(); i++) {
			if (options.get(i).getText().equalsIgnoreCase(value)) {
				Thread.sleep(4000);

				options.get(i).click();
				break;
			}
		}
	}

	// if selenium click method is not work we can use this
	public static void safeClick(WebDriver driver, By locator) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

		wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));

		wait.until(ExpectedConditions.elementToBeClickable(locator));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
		element.click();
	}

	// driver Number selection
	public static void selectFirstSuggestion(WebDriver driver, By inputBoxLocator, String textToType,
			By suggestionsLocator) {
		WebElement inputBox = driver.findElement(inputBoxLocator);
		inputBox.clear();
		inputBox.sendKeys(textToType);

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		List<WebElement> suggestions = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionsLocator));

		if (!suggestions.isEmpty()) {
			suggestions.get(0).click();
		} else {
			throw new RuntimeException("No suggestions found for input: " + textToType);
		}
	}

	// Transport selection at Dispatch

	public static void selectFirstSuggestionFromDropdown(WebDriver driver, By dropdownLocator, By inputBoxLocator,
			String textToType, By suggestionLocator) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
		dropdown.click();

		WebElement inputBox = wait.until(ExpectedConditions.visibilityOfElementLocated(inputBoxLocator));
		inputBox.clear();
		inputBox.sendKeys(textToType);

		List<WebElement> suggestions = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionLocator));

		if (!suggestions.isEmpty()) {
			suggestions.get(0).click();
		} else {
			throw new RuntimeException("No suggestions found for input: " + textToType);
		}
	}

	// add two miniutes time for delivery
	public static String addMinutesToTime(String timeStr, int minutesToAdd) {
		try {
			// Trim whitespace and ensure formatting
			timeStr = timeStr.trim();

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
			LocalTime time = LocalTime.parse(timeStr, formatter);

			LocalTime updatedTime = time.plusMinutes(minutesToAdd);
			return updatedTime.format(formatter);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("Invalid time format, expected 'hh:mm a', got: " + timeStr, e);
		}
	}

	// upload file utility method

	public static void uploadFile(WebDriver driver, WebElement fileInput, String relativeFilePath) {
		try {
			File file = new File(relativeFilePath);
			String absolutePath = file.getAbsolutePath();

			if (!file.exists()) {
				throw new RuntimeException("File does not exist at: " + absolutePath);
			}

			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
			wait.until(ExpectedConditions.visibilityOf(fileInput));
			wait.until(ExpectedConditions.elementToBeClickable(fileInput));

			fileInput.sendKeys(absolutePath);
			System.out.println("File uploaded: " + absolutePath);
		} catch (Exception e) {
			System.out.println("File upload failed: " + e.getMessage());
			throw new RuntimeException("Upload failed", e);
		}
	}
	
	public static String generateRandomSixDigitNumber() {
	    int number = 100000 + new java.util.Random().nextInt(900000);
	    return String.valueOf(number);
	}
	
	
	//used for the select Consignorcode and service
	public static void selectDropDownBySearchingWithInputText(WebDriver driver,By dropdownLocator, By inputLocator, By suggestionLocator,
			String searchText, String expectedOption) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		try {
			WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
			try {
				dropdown.click();
			} catch (ElementClickInterceptedException e) {
			//waitForOverlayToDisappear();
				try {
					wait.until(ExpectedConditions.invisibilityOfElementLocated(
							By.xpath("//ul[contains(@class,'ui-autocomplete') and contains(@style,'display: none')]")));
				} catch (TimeoutException ignored) {
				}
				
				
				
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdown);
			}
		} catch (TimeoutException e) {
			throw new RuntimeException("Dropdown is not clickable: " + dropdownLocator);
		}

		WebElement inputBox = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
		inputBox.clear();
		inputBox.sendKeys(searchText);

		wait.until(ExpectedConditions.visibilityOfElementLocated(suggestionLocator));
		List<WebElement> suggestions = driver.findElements(suggestionLocator);

		boolean found = false;
		for (WebElement suggestion : suggestions) {
			if (suggestion.isDisplayed()) {
				String suggestionText = suggestion.getText().trim();
				if (suggestionText.equalsIgnoreCase(expectedOption.trim())) {
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", suggestion);
					try {
						suggestion.click();
					} catch (ElementClickInterceptedException e) {
						((JavascriptExecutor) driver).executeScript("arguments[0].click();", suggestion);
					}
					found = true;
					break;
				}
			}
		}

		if (!found) {
			throw new NoSuchElementException("Suggestion not found: " + expectedOption);
		}
	}



//random method for the units   
	public static String getRandomUnitValue() {
		int random = (int) (Math.random() * 9) + 1;
		return String.valueOf(random);
	}

// random method for the weight
	public static String getRandomWeightValue() {
		int multiplier = (int) (Math.random() * 9) + 1;
		return String.valueOf(multiplier * 100);
	}

// Utility method for the Pickup Request Number Getting	
	public static String getRequestNumber(WebDriver driver, String textelement) {
		try {

			WebElement messageElement = driver.findElement(By.xpath(textelement));

			String messageText = messageElement.getText();

			Pattern pattern = Pattern.compile("R\\d{8}");
			Matcher matcher = pattern.matcher(messageText);

			if (matcher.find()) {
				return matcher.group(0); // Return the matched request number
			} else {
				return "";
			}
		} catch (Exception e) {
			System.out.println("Error extracting request number: " + e.getMessage());
			return "";
		}
	}

	// vehicle number generator for ptl flow
	public static String generateRandomVehicleNumber() {
		String prefix = "MH04MH";
		int randomDigits = (int) (Math.random() * 9000) + 1000;
		return prefix + randomDigits;
	}
	
	// Method for Generating Reference Number
	 public static String generateReferenceNumber() {
	        Random random = new Random();
	        int randomNumber = random.nextInt(1000); // 0 to 999
	        return String.format("TestRak%03d", randomNumber);
	    }
	
    // Page Refresh Method
	 public static boolean waitForDispatchText(By locator, String expectedText, int maxAttempts) throws InterruptedException {
		    for (int i = 0; i < maxAttempts; i++) {
		    	WebDriverWait wait=new WebDriverWait(DriverInitialization.getDriver(), Duration.ofSeconds(30));
		        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		        String text = btn.getAttribute("title"); // or alt/original-title
		        if (text != null && text.equalsIgnoreCase(expectedText)) {
		            return true;
		        }
		        DriverInitialization.getDriver().navigate().refresh();
		        Thread.sleep(3000);
		    }
		    return false;
		}

	// wantedly Refresh o page use This method 
	 public static void refreshUntilElementHasText(WebDriver driver) {
		    while (true) {
		        try {
		            WebElement element = driver.findElement(By.xpath("(//table//tr//td[5])[1]"));
		            String text = element.getText().trim();
		            if (!text.isEmpty() && text.equalsIgnoreCase("Completed")) {
		                System.out.println("✅ Element text found: " + text);
		                break;
		            }
		        } catch (Exception e) {
		            // Ignore and try again
		        }

		        driver.navigate().refresh();
		        try {
		            Thread.sleep(1000); // Wait 1 second between refreshes
		        } catch (InterruptedException e) {
		            e.printStackTrace();
		        }
		        
		    }
		    }
	
	 
	 //Scroll the page using below methods
	 public static void scrollToTop(WebDriver driver) {
		    JavascriptExecutor js = (JavascriptExecutor) driver;
		    js.executeScript("window.scrollTo(0, 0);");
		}

		public static void scrollToBottom(WebDriver driver) {
		    JavascriptExecutor js = (JavascriptExecutor) driver;
		    js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
		}

		public static void scrollToElement(WebDriver driver, WebElement element) {
		    JavascriptExecutor js = (JavascriptExecutor) driver;
		    js.executeScript("arguments[0].scrollIntoView(true);", element);
		}
	 
		public static void hardRefreshMultipleTimes(int times) {
		        try {
		            Robot robot = new Robot();

		            for (int i = 0; i < times; i++) {
		                // Press Ctrl + F5
		                robot.keyPress(KeyEvent.VK_CONTROL);
		                robot.keyPress(KeyEvent.VK_F5);

		                // Release keys
		                robot.keyRelease(KeyEvent.VK_F5);
		                robot.keyRelease(KeyEvent.VK_CONTROL);

		                System.out.println("Performed hard refresh #" + (i + 1));

		                // Wait between refreshes (adjust delay if needed)
		                Thread.sleep(3000); // 3 seconds
		            }

		        } catch (Exception e) {
		            System.err.println("Failed to perform hard refresh: " + e.getMessage());
		        }
		    }
		
		// window handling method
		
		public static void switchToChildWindow(WebDriver driver) {
		    String parentWindow = driver.getWindowHandle();
		    Set<String> allWindows = driver.getWindowHandles();

		    for (String windowHandle : allWindows) {
		        if (!windowHandle.equals(parentWindow)) {
		            driver.switchTo().window(windowHandle);
		            System.out.println("Switched to child window: " + driver.getTitle());
		            return;
		        }
		    }

		    System.out.println(" No child window found.");
		}
		 public static void switchToParentWindow(WebDriver driver, String parentWindowHandle) {
		        driver.switchTo().window(parentWindowHandle);
		        System.out.println(" Switched back to parent window: " + driver.getTitle());
		    }
		 
		 public static boolean isAlertPresent(WebDriver driver) {
		        try {
		            driver.switchTo().alert();
		            return true;
		        } catch (NoAlertPresentException ex) {
		            return false;
		        }
		    }

		    public static  void acceptAlert(WebDriver driver) {
		        
		            Alert alert = driver.switchTo().alert();
		            System.out.println("Accepting alert: " + alert.getText());
		            alert.accept();
		        } 
		

		    public void dismissAlert(WebDriver driver) {
		       
		            Alert alert = driver.switchTo().alert();
		            System.out.println("Dismissing alert: " + alert.getText());
		            alert.dismiss();
		        } 
		

		    public String getAlertText(WebDriver driver) {
		            return driver.switchTo().alert().getText();
		        } 
		    
	 public static boolean clickElementByTextMatch(List<WebElement> elements, String expectedText) {
	        for (WebElement element : elements) {
	            if (element != null) {
	                String actualText = element.getText().trim();
	                if (actualText.equalsIgnoreCase(expectedText.trim())) {
	                    element.click();
	                    System.out.println("Clicked on element with text: " + actualText);
	                    return true;
	                }
	            }
	        }
	        System.out.println("No element found with text: " + expectedText);
	        return false;
	    }
}
		    
		 

