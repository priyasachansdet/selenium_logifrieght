package base;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import configproperties.PropertiesFileReader;
import pageobjects.*;
import utils.*;

/**
 * BaseOutboundFlowTest provides reusable test steps shared between
 * BulkReconcileTest and TMSReviseCustomeChargesFileUploadTest.
 *
 * It covers the common outbound flow:
 *   1. Login & Create Consignment
 *   2. Planner Lane Selection
 *   3. Create Challan
 *   4. Dispatch Trip
 *   5. Record Delivery
 *
 * Subclasses must implement the module-specific step (e.g. bulkreconcile or
 * reviseCustomerChargesFileUpload) and declare the correct @Test dependency chain.
 */
public abstract class BaseOutboundFlowTest extends BaseTest {

    // ── Page Objects ──────────────────────────────────────────────────────────
    public DashBoardPage dashboardpage;
    public BookingsPage bookingspage;
    public ConsignmentPage consignmentpage;
    public TripPage trippage;
    public PlannerLanePageObjects plannerpage;
    public FTLchallanPage ftlchallanPage;
    public DispatchPage dispatchpage;
    public RecordDeliveryPage recorddeliverypage;
    public UploadPage uploadpage;

    // ── Test Data ─────────────────────────────────────────────────────────────
    public int invoiceNumber;
    public String consignmentSuccessMessage;
    public String tripNumber;
    public String lrvalue;
    public String deliveryStatus;
    public String dispatchConfirmationtext;

    public WebDriverWait wait;
    public ExtentTest test;

    // =========================================================================
    // STEP 1 – Login & Create Consignment
    // =========================================================================
    @Test(dataProvider = "ConsignmentData", dataProviderClass = DataProviderManager.class)
    public void LoginINtoApplicationAndCreateConsignmentTest(Map<String, String> data) throws InterruptedException {
        test = ExtentTestManager.getTest();
        if (test == null) {
            throw new IllegalStateException(
                    "ExtentTest was not initialized. Make sure ExtentReportManager is registered as a listener.");
        }
        test.log(Status.INFO, "<b><span style='color:green;'>Starting ConsignmentCreationTest</span></b>");

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        dashboardpage   = new DashBoardPage(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        bookingspage    = new BookingsPage(driver, logger);

        // Switch Company
        dashboardpage.switchCompany(PropertiesFileReader.getProperty("outbound"));
        ExtentTestManager.getTest().log(Status.INFO,
                "Switched company to: " + PropertiesFileReader.getProperty("outbound"));
        Thread.sleep(4000);

        // Navigate to Bookings → Consignments
        dashboardpage.clickOnbookings();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");
        Thread.sleep(4000);

        bookingspage.clickOnConsignments();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Consignments");
        Thread.sleep(4000);

        // Create Consignment
        consignmentpage.clickONCreateConsignment();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Consignment");
        Thread.sleep(4000);
        CommonUtils.setZoom(driver, 80);

        // Requested By
        consignmentpage.selectRequestedBy(data.get("RequestBy"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Requested By: " + data.get("RequestBy"));
        Assert.assertNotNull(data.get("RequestBy"), "Requested By field is null.");

        invoiceNumber = CommonUtils.generateSixDigitNumber();
        consignmentpage.enterInvoiceInput(invoiceNumber);
        ExtentTestManager.getTest().log(Status.INFO,
                "Entered Invoice Number: <b><span style='color:green;'>" + invoiceNumber + "</span></b>");

        String invoiceAmount = consignmentpage.enterRandomInvoiceAmount();
        System.out.println("Generated Invoice Amount: " + invoiceAmount);
        Thread.sleep(4000);
        ExtentTestManager.getTest().log(Status.INFO,
                "Entered Invoice Amount: <b><span style='color:green;'>" + invoiceAmount + "</span></b>");

        // Consignor Facility
        consignmentpage.selectConsignor(data.get("ConsignorFacility"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignor Facility: " + data.get("ConsignorFacility"));
        Assert.assertNotNull(data.get("ConsignorFacility"), "Consignor facility is null.");

        // Consignee Facility
        consignmentpage.selectConsignee(data.get("ConsigneeFacility"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignee Facility: " + data.get("ConsigneeFacility"));
        Assert.assertNotNull(data.get("ConsigneeFacility"), "Consignee facility is null.");

        // Service Option
        consignmentpage.clickServiceOption();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Service Option dropdown");
        Thread.sleep(4000);
        consignmentpage.selectServiceOption(driver, data.get("ServiceOption"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Service Option: " + data.get("ServiceOption"));
        Assert.assertNotNull(data.get("ServiceOption"), "Service Option is null.");

        // Description
        consignmentpage.selectDescription(data.get("DesSearchText"), data.get("Description"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Description: " + data.get("Description"));
        Assert.assertNotNull(data.get("Description"), "Description field is null.");

        // Reference
        consignmentpage.enterreferenceInputbox(data.get("Reference"));
        ExtentTestManager.getTest().log(Status.INFO, "Entered Reference: " + data.get("Reference"));

        // Units
        consignmentpage.enterUnits(data.get("units"));
        ExtentTestManager.getTest().log(Status.INFO, "Entered Units: " + data.get("units"));
        Assert.assertTrue(Integer.parseInt(data.get("units")) > 0, "Units must be greater than zero.");

        // Submit
        consignmentpage.clickSubmitbtn();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit button");

        // Capture and Assert success message
        consignmentSuccessMessage = CommonUtils.getConsignmentMessageText(driver);
        lrvalue = CommonUtils.consignmentNumber;

        ExtentTestManager.getTest().log(Status.INFO,
                "Consignment Created with LR Number: <b><span style='color:green;'>" + lrvalue + "</span></b>");
        ExtentTestManager.getTest().log(Status.INFO, "Success Message: " + consignmentSuccessMessage);

        Assert.assertFalse(consignmentSuccessMessage.isEmpty(),
                "Consignment creation failed: Success message is empty.");
        Assert.assertTrue(lrvalue != null && !lrvalue.isEmpty(),
                "LR Number was not generated properly.");
    }

    // =========================================================================
    // STEP 2 – Planner Lane Selection
    // =========================================================================
    @Test(dependsOnMethods = "LoginINtoApplicationAndCreateConsignmentTest",
          dataProvider = "plannerData", dataProviderClass = DataProviderManager.class)
    public void plannerLaneSelectionTest(Map<String, String> data) throws InterruptedException {

        dashboardpage   = new DashBoardPage(driver, logger);
        plannerpage     = new PlannerLanePageObjects(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        trippage        = new TripPage(driver, logger);

        dashboardpage.clickOnbookings();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");

        plannerpage.clickOnPlannerButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Planner button");

        plannerpage.selectDeliveryLane();
        ExtentTestManager.getTest().log(Status.INFO, "Selected Delivery Lane");

        String searchValue = PropertiesFileReader.getProperty("searchValue");

        if (searchValue != null && !searchValue.trim().isEmpty()) {
            plannerpage.searchForLr(searchValue);
            ExtentTestManager.getTest().log(Status.INFO,
                    "Searched using Search Value from config: <b><span style='color:green;'>"
                            + searchValue + "</span></b>");
            plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
            ExtentTestManager.getTest().log(Status.INFO,
                    "Created Trip using LR: <b><span style='color:green;'>" + lrvalue + "</span></b>");
        } else {
            plannerpage.selectShipper(data.get("shipper"));
            ExtentTestManager.getTest().log(Status.INFO, "Selected Shipper: " + data.get("shipper"));
            plannerpage.selectOrigin(data.get("origin"));
            ExtentTestManager.getTest().log(Status.INFO, "Selected Origin: " + data.get("origin"));
            plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
            ExtentTestManager.getTest().log(Status.INFO,
                    "Searched for LR and created trip in Planner Lane using LR: <b><span style='color:green;'>"
                            + lrvalue + "</span></b>");
        }

        plannerpage.clikOnCreateTripInPopup();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Trip in Popup");
        Thread.sleep(3000);

        dashboardpage.searchinputField(lrvalue);
        ExtentTestManager.getTest().log(Status.INFO,
                "Searched LR in search field: <b><span style='color:green;'>" + lrvalue + "</span></b>");

        String tripNumber = consignmentpage.getTripNumberText();
        ExtentTestManager.getTest().log(Status.INFO,
                "Retrieved Trip Number: <b><span style='color:green;'>" + tripNumber + "</span></b>");

        Assert.assertNotNull(tripNumber, "Trip number should not be null");
        Assert.assertFalse(tripNumber.isEmpty(), "Trip number should not be empty");
        Assert.assertTrue(tripNumber.matches("M\\d+"),
                "Trip number should start with 'M' followed by digits");

        consignmentpage.clickTripNumber();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Trip Number");
    }

    // =========================================================================
    // STEP 3 – Create Challan
    // =========================================================================
    @Test(dependsOnMethods = "plannerLaneSelectionTest",
          dataProvider = "challanData", dataProviderClass = DataProviderManager.class)
    public void createChallanForTheTripTest(Map<String, String> data) throws InterruptedException {
        trippage      = new TripPage(driver, logger);
        ftlchallanPage = new FTLchallanPage(driver, logger);

        Thread.sleep(10000);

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

    // =========================================================================
    // STEP 4 – Dispatch Trip  (dependency is set by subclass via @Test override)
    // =========================================================================
    public void performDispatchTrip() throws InterruptedException {
        dispatchpage = new DispatchPage(driver, logger);

        Thread.sleep(10000);
        driver.navigate().refresh();
        ExtentTestManager.getTest().log(Status.INFO, "Page refreshed");

        dashboardpage.searchinputField(lrvalue);
        ExtentTestManager.getTest().log(Status.INFO,
                "Searched LR in search field: <b><span style='color:green;'>" + lrvalue + "</span></b>");

        consignmentpage.clickTripNumber();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Trip Number");
        Thread.sleep(8000);

        dispatchpage.clickonConfirmToDispatch();
        dispatchpage.clickOnDispatchButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Button");

        dispatchpage.enterReportedByText("Automation Test");
        ExtentTestManager.getTest().log(Status.INFO, "Entered Reported By text: Automation Test");

        dispatchpage.clickOnDispatchTripSubmitButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Trip Submit Button");
        Thread.sleep(6000);

        dispatchConfirmationtext = dispatchpage.getDispatchedText();
        ExtentTestManager.getTest().log(Status.INFO,
                "Dispatch confirmation text retrieved: " + dispatchConfirmationtext);

        Assert.assertTrue(dispatchConfirmationtext.contains("Dispatched"),
                "Dispatch confirmation text does not contain 'Dispatched'. Actual text: "
                        + dispatchConfirmationtext);
    }

    // =========================================================================
    // STEP 5 – Record Delivery  (called by subclass after dispatch)
    // =========================================================================
    public void performRecordDelivery() throws InterruptedException {
        recorddeliverypage = new RecordDeliveryPage(driver, logger);
        dashboardpage      = new DashBoardPage(driver, logger);

        Thread.sleep(18000);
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

        Assert.assertTrue(recorddeliverypage.isConsignmentDelivered(driver),
                "Consignment is not delivered.");
        deliveryStatus = recorddeliverypage.getStatusText();
        ExtentTestManager.getTest().log(Status.INFO, "Delivery status text: " + deliveryStatus);

        dashboardpage.clickOnLogoutButton();
    }
}

