package testCases;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.Status;

import base.BaseTest;
import configproperties.PropertiesFileReader;
import pageobjects.*;
import utils.CommonUtils;
import utils.DataProviderManager;
import utils.ExtentTestManager;

public class BulkLRCreationForOutbound extends BaseTest {

    private final int runCount;

    // Constructor used if running with Factory
    public BulkLRCreationForOutbound(int runCount) {
        this.runCount = runCount;
    }

    @BeforeClass
    public void beforeClass() {
        System.out.println("Starting Run #: " + runCount);
    }

    // -------------------- PAGE OBJECTS --------------------

    private DashBoardPage dashboardpage;
    private BookingsPage bookingspage;
    private ConsignmentPage consignmentpage;
    private PlannerLanePageObjects plannerpage;
    private TripPage trippage;
    private FTLchallanPage ftlchallanPage;
    private DispatchPage dispatchpage;
    private RecordDeliveryPage recorddeliverypage;

    // -------------------- VARIABLES --------------------

    private int invoiceNumber;
    private String lrvalue;
    private String tripNumber;
    private String dispatchConfirmationtext;
    private String deliveryStatus;
    private String tripStatus;

    // -------------------- COMBINED DATA PROVIDER --------------------

    @DataProvider(name = "fullOutboundData")
    public static Object[][] fullOutboundData() throws IOException {

        DataProviderManager dp = new DataProviderManager();

        Object[][] consignmentData = dp.getConsignmentTestData();
        Object[][] plannerData = dp.getPlannerSelectionData();
        Object[][] challanData = dp.getChallanData();

        System.out.println("Consignment rows: " + consignmentData.length);
        System.out.println("Planner rows: " + plannerData.length);
        System.out.println("Challan rows: " + challanData.length);

        int totalRuns = consignmentData.length;
        Object[][] combinedData = new Object[totalRuns][1];

        for (int i = 0; i < totalRuns; i++) {

            Map<String, String> combinedMap = new HashMap<>();

            combinedMap.putAll((Map<String, String>) consignmentData[i][0]);
            combinedMap.putAll((Map<String, String>) plannerData[i][0]);
            combinedMap.putAll((Map<String, String>) challanData[i][0]);

            combinedData[i][0] = combinedMap;
        }

        return combinedData;
    }

    // -------------------- FULL OUTBOUND FLOW --------------------

    @Test(dataProvider = "fullOutboundData")
    public void fullOutboundFlow(Map<String, String> data) throws InterruptedException {

        createConsignment(data);
        createTripInPlanner(data);
        createChallan(data);
        dispatchTrip(data);
        recordDelivery(data);
    }

    // -------------------- STEP 1: CREATE CONSIGNMENT --------------------

    private void createConsignment(Map<String, String> data) throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        bookingspage = new BookingsPage(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);

        dashboardpage.switchCompany(PropertiesFileReader.getProperty("outbound"));
        Thread.sleep(2000);

        dashboardpage.clickOnbookings();
        bookingspage.clickOnConsignments();
        consignmentpage.clickONCreateConsignment();
        CommonUtils.setZoom(driver, 80);

        consignmentpage.selectRequestedBy(data.get("RequestBy"));

        invoiceNumber = CommonUtils.generateSixDigitNumber();
        consignmentpage.enterInvoiceInput(invoiceNumber);

        consignmentpage.selectConsignor(data.get("ConsignorFacility"));
        consignmentpage.selectConsignee(data.get("ConsigneeFacility"));
        Thread.sleep(5000);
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

        consignmentpage.clickSubmitbtn();

        String successMessage = CommonUtils.getConsignmentMessageText(driver);
        lrvalue = CommonUtils.consignmentNumber;

        ExtentTestManager.getTest().log(Status.INFO, "Invoice: " + invoiceNumber);
        ExtentTestManager.getTest().log(Status.INFO, "LR Created: " + lrvalue);

        Assert.assertFalse(successMessage.isEmpty(), "Consignment creation failed.");
    }

    // -------------------- STEP 2: PLANNER --------------------

    private void createTripInPlanner(Map<String, String> data) throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        plannerpage = new PlannerLanePageObjects(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        trippage = new TripPage(driver, logger);

        // test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBound_plannerLaneSelectionTest</span></b>");

        dashboardpage.clickOnbookings();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");
        plannerpage.clickOnPlannerButton();
        plannerpage.selectDeliveryLane();

        //search with lane else go to manual lane selection
        String searchValue = PropertiesFileReader.getProperty("searchValue");

        if (searchValue != null && !searchValue.trim().isEmpty()) {

            // Use search value in search box
            plannerpage.searchForLr(searchValue);

            ExtentTestManager.getTest().log(Status.INFO,
                    "Searched using Search Value from config: <b><span style='color:green;'>"
                            + searchValue + "</span></b>");

            // After search, create trip using lrvalue
            plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);

            ExtentTestManager.getTest().log(Status.INFO,
                    "Created Trip using LR: <b><span style='color:green;'>"
                            + lrvalue + "</span></b>");

        } else {
            plannerpage.selectShipper(data.get("shipper"));
            plannerpage.selectOrigin(data.get("origin"));

            plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
        }
        plannerpage.clikOnCreateTripInPopup();

        dashboardpage.searchinputField(lrvalue);

        tripNumber = consignmentpage.getTripNumberText();

        ExtentTestManager.getTest().log(Status.INFO, "Trip Number: " + tripNumber);

        Assert.assertNotNull(tripNumber);
        Assert.assertFalse(tripNumber.isEmpty());
        Assert.assertTrue(tripNumber.matches("M\\d+"));

        consignmentpage.clickTripNumber();
    }

    // -------------------- STEP 3: CHALLAN --------------------

    private void createChallan(Map<String, String> data) throws InterruptedException {

        trippage = new TripPage(driver, logger);
        ftlchallanPage = new FTLchallanPage(driver,logger);

        Thread.sleep(10000);

        trippage.clickOnEditVehicleCategory();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Edit Vehicle Category");

        trippage.selectVechileCatogory(data.get("vehicleCategory"));
        ExtentTestManager.getTest().log(Status.INFO, "Selected Vehicle Category: " + data.get("vehicleCategory"));

        Thread.sleep(10000);

        trippage.clickOntheChallan();

        ftlchallanPage.selectTransporter(data.get("Transporter"));
        ftlchallanPage.enterVehicleNumber(data.get("vehicleNo"));
        ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));

        ftlchallanPage.clickONSubmitButton();
    }

    // -------------------- STEP 4: DISPATCH --------------------

    private void dispatchTrip(Map<String, String> data) throws InterruptedException {

        dispatchpage = new DispatchPage(driver, logger);

        driver.navigate().refresh();
        Thread.sleep(3000);

        dispatchpage.clickOnDispatchButton();
        dispatchpage.enterReportedByText("Automation");
        dispatchpage.clickOnDispatchTripSubmitButton();

        dispatchConfirmationtext = dispatchpage.getDispatchedText();

        Assert.assertTrue(dispatchConfirmationtext.contains("Dispatched"));
    }

    // -------------------- STEP 5: DELIVERY --------------------

    private void recordDelivery(Map<String, String> data) throws InterruptedException {

        recorddeliverypage = new RecordDeliveryPage(driver, logger);
        dashboardpage = new DashBoardPage(driver, logger);

        ExtentTestManager.getTest().log(Status.INFO,
                "<b><span style='color:green;'>Starting OutBound_recordDeliveryTest</span></b>");

// Now refresh safely
        driver.navigate().refresh();
        Thread.sleep(30000);
        recorddeliverypage.clickOnRecordDeliveryButton();
        Thread.sleep(3000);
        recorddeliverypage.updateDeliveryTimeByTwoMinutes();
        recorddeliverypage.selectCheckBox();
        recorddeliverypage.clickOnSubmitButton();

        Assert.assertTrue(recorddeliverypage.isConsignmentDelivered());

        deliveryStatus = recorddeliverypage.getStatusText();
        tripStatus = recorddeliverypage.getTripColsedText();
        Assert.assertTrue(tripStatus.contains("Closed"));
    }
    }

