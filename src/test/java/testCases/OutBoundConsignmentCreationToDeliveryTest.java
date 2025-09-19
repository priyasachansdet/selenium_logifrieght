package testCases;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import base.BaseTest;
import configproperties.PropertiesFileReader;
import pageobjects.BookingsPage;
import pageobjects.ConsignmentPage;
import pageobjects.DashBoardPage;
import pageobjects.DispatchPage;
import pageobjects.FTLchallanPage;
import pageobjects.PlannerLanePageObjects;
import pageobjects.RecordDeliveryPage;
import pageobjects.TripPage;
import utils.CommonUtils;
import utils.DataProviderManager;
import utils.ExtentReportManager;
import utils.ExtentTestManager;

@Listeners(ExtentReportManager.class)
public class OutBoundConsignmentCreationToDeliveryTest extends BaseTest {
	
	public DashBoardPage dashboardpage;
	public BookingsPage bookingspage;
	public ConsignmentPage consignmentpage;
	public int invoiceNumber;
	public String consignmentSuccessMessage;
	public String tripsuccessMessage;
	public String tripNumber;
	public String lrvalue;
	public String deliveryStatus;
	public String dispatchConfirmationtext;
	public PlannerLanePageObjects plannerpage;
	public TripPage trippage;
	public FTLchallanPage ftlchallanPage;
    WebDriverWait wait;
    public DispatchPage dispatchpage;
    public RecordDeliveryPage recorddeliverypage;
    ExtentTest test;
    public static final String MODULE_NAME = "OutBound LR creation to Deliver Module";

    
    @Test(dataProvider = "ConsignmentData", dataProviderClass = DataProviderManager.class)
    public void LoginINtoApplicationAndCreateConsignmentTest(Map<String, String> data) throws InterruptedException {
    	test = ExtentTestManager.getTest();
    	if (test == null) {
    	    throw new IllegalStateException(
    	        "ExtentTest was not initialized. Make sure ExtentReportManager is registered as a listener.");
    	}
    	
    	test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBoundConsignmentCreationTest</span></b>");
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        dashboardpage = new DashBoardPage(driver,logger);
        consignmentpage = new ConsignmentPage(driver,logger);
        bookingspage = new BookingsPage(driver,logger);
        
        dashboardpage.switchCompany(PropertiesFileReader.getProperty("outbound"));
        ExtentTestManager.getTest().log(Status.INFO, "Switching company to: " + PropertiesFileReader.getProperty("outbound"));
        Thread.sleep(4000);

        dashboardpage.clickOnbookings();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");
        Thread.sleep(4000);

        bookingspage.clickOnConsignments();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Consignments");
        
        Thread.sleep(4000);
        consignmentpage.clickONCreateConsignment();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Consignment");
        Thread.sleep(4000);

        CommonUtils.setZoom(driver, 80);

        consignmentpage.selectRequestedBy(data.get("RequestBy"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Requested By: " + data.get("RequestBy"));

        invoiceNumber = CommonUtils.generateSixDigitNumber();
        consignmentpage.enterInvoiceInput(invoiceNumber);
        ExtentTestManager.getTest().log(Status.INFO, "Entered Invoice Number: <b><span style='color:green;'>" + invoiceNumber + "</span></b>");

        Thread.sleep(4000);
        
        consignmentpage.selectConsignor(data.get("ConsignorFacility"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignor Facility: " + data.get("ConsignorFacility"));

        Thread.sleep(4000);

        consignmentpage.selectConsignee(data.get("ConsigneeFacility"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignee Facility: " + data.get("ConsigneeFacility"));
       
        consignmentpage.clickServiceOption();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Service Option dropdown");
       
        Thread.sleep(4000);
        
        consignmentpage.selectServiceOption(driver, data.get("ServiceOption"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Service Option: " + data.get("ServiceOption"));

        consignmentpage.selectDescription(data.get("DesSearchText"), data.get("Description"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Description: " + data.get("Description"));

        consignmentpage.enterreferenceInputbox(data.get("Reference"));
        
        
        consignmentpage.enterUnits(data.get("units"));
        ExtentTestManager.getTest().log(Status.INFO, "Entered Units: " + data.get("units"));
        
        consignmentpage.clickSubmitbtn();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit button");

        consignmentSuccessMessage = CommonUtils.getConsignmentMessageText(driver);
        lrvalue = CommonUtils.consignmentNumber;

        ExtentTestManager.getTest().log(Status.INFO, "Consignment Created with LR Number: <b><span style='color:green;'>" + lrvalue + "</span></b>");

        Assert.assertFalse(consignmentSuccessMessage.isEmpty(), "Consignment creation failed: Success message is empty.");
    }

    
    
    @Test(dependsOnMethods = "LoginINtoApplicationAndCreateConsignmentTest", dataProvider = "plannerData", dataProviderClass = DataProviderManager.class)
    public void plannerLaneSelectionTest(Map<String, String> data) throws InterruptedException {

        dashboardpage = new DashBoardPage(driver,logger);
        plannerpage = new PlannerLanePageObjects(driver,logger);
        consignmentpage = new ConsignmentPage(driver,logger);
        trippage = new TripPage(driver,logger);
        
        test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBound_plannerLaneSelectionTest</span></b>");

        dashboardpage.clickOnbookings();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");

        plannerpage.clickOnPlannerButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Planner button");

        plannerpage.selectDeliveryLane();
        ExtentTestManager.getTest().log(Status.INFO, "Selected Delivery Lane");

        plannerpage.selectShipper(data.get("shipper"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Shipper: " + data.get("shipper"));

        plannerpage.selectOrigin(data.get("origin"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Origin: " + data.get("origin"));

        plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
        ExtentTestManager.getTest().log(Status.INFO, "Searched for LR and created trip in Planner Lane using LR: <b><span style='color:green;'>" + lrvalue + "</span></b>");

        plannerpage.clikOnCreateTripInPopup();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Trip in Popup");

        Thread.sleep(3000);

        dashboardpage.searchinputField(lrvalue);
        ExtentTestManager.getTest().log(Status.INFO, "Searched LR in search field: <b><span style='color:green;'>" + lrvalue + "</span></b>");

        String tripNumber = consignmentpage.getTripNumberText();
        ExtentTestManager.getTest().log(Status.INFO, "Retrieved Trip Number: <b><span style='color:green;'>" + tripNumber + "</span></b>");

        Assert.assertNotNull(tripNumber, "Trip number should not be null");
        Assert.assertFalse(tripNumber.isEmpty(), "Trip number should not be empty");
        Assert.assertTrue(tripNumber.matches("M\\d+"), "Trip number should start with 'M' followed by digits");

        consignmentpage.clickTripNumber();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Trip Number");
    }

   @Test(dependsOnMethods = "plannerLaneSelectionTest", dataProvider= "challanData", dataProviderClass = DataProviderManager.class)
    public void createChallanForTheTripTest(Map<String, String> data) throws InterruptedException {
        trippage = new TripPage(driver,logger);
        ftlchallanPage = new FTLchallanPage(driver,logger);

        Thread.sleep(10000);
        test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBound_createChallanForTheTripTest</span></b>");

        trippage.clickOnEditVehicleCategory();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Edit Vehicle Category");

        trippage.selectVechileCatogory(data.get("vehicleCategory"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Vehicle Category: " + data.get("vehicleCategory"));

        Thread.sleep(10000);

        trippage.clickOntheChallan();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on the Challan");

        Thread.sleep(3000);

        ftlchallanPage.selectTransporter(data.get("Transporter"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Transporter: " + data.get("Transporter"));

        Thread.sleep(3000);

        ftlchallanPage.enterVehicleNumber(data.get("vehicleNo"));
        ExtentTestManager.getTest().log(Status.INFO, "Entered Vehicle Number: " + data.get("vehicleNo"));

        Thread.sleep(6000);

        ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Driver Number: " + data.get("DriverNumber"));

        Thread.sleep(3000);

        ftlchallanPage.clickONSubmitButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit Button");
    }

    @Test(dependsOnMethods = "createChallanForTheTripTest")
    public void dispatchTripTest() throws InterruptedException {
        dispatchpage = new DispatchPage(driver,logger);

        Thread.sleep(10000);
        test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBound_DispatchTripTest</span></b>");

        driver.navigate().refresh();
        ExtentTestManager.getTest().log(Status.INFO, "Page refreshed");

        dispatchpage.clickOnDispatchButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Button");

        dispatchpage.enterReportedByText("Automation Test");
        ExtentTestManager.getTest().log(Status.INFO, "Entered Reported By text: Automation Test");

        dispatchpage.clickOnDispatchTripSubmitButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Trip Submit Button");
        Thread.sleep(6000);

        dispatchConfirmationtext = dispatchpage.getDispatchedText();
        ExtentTestManager.getTest().log(Status.INFO, "Dispatch confirmation text retrieved: " + dispatchConfirmationtext);

        Assert.assertTrue(
            dispatchConfirmationtext.contains("Dispatched"),
            "Dispatch confirmation text does not contain 'Dispatched'. Actual text: " + dispatchConfirmationtext
        );
        
    }

   @Test(dependsOnMethods = "dispatchTripTest")
    public void recordDeliveryTest() throws InterruptedException {

        recorddeliverypage = new RecordDeliveryPage(driver,logger);
  	   dashboardpage=new DashBoardPage(driver, logger);

       Thread.sleep(18000);
       test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBound_recordDeliveryTest</span></b>");
       driver.navigate().refresh();

        recorddeliverypage.clickOnRecordDeliveryButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Record Delivery button");

        recorddeliverypage.updateDeliveryTimeByTwoMinutes();
        ExtentTestManager.getTest().log(Status.INFO, "Updated delivery time by two minutes");

        Thread.sleep(4000);

        recorddeliverypage.selectCheckBox();
        ExtentTestManager.getTest().log(Status.INFO, "Selected the checkbox");

        Thread.sleep(4000);

        recorddeliverypage.clickOnSubmitButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit button");
        Assert.assertTrue(recorddeliverypage.isConsignmentDelivered(driver), "Consignment is not delivered.");
        
        deliveryStatus = recorddeliverypage.getStatusText() ;
        ExtentTestManager.getTest().log(Status.INFO, "Delivery status text: " + deliveryStatus);
        
        dashboardpage.clickOnLogoutButton();

    }

	
	
}
