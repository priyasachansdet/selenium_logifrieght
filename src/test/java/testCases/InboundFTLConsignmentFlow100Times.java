package testCases;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.aventstack.extentreports.Status;

import base.BaseTest;
import configproperties.PropertiesFileReader;
import pageobjects.BookingsPage;
import pageobjects.ConsignmentPage;
import pageobjects.CreatePickUpRequestPage;
import pageobjects.DashBoardPage;
import pageobjects.DispatchPage;
import pageobjects.FTLchallanPage;
import pageobjects.PlannerLanePageObjects;
import pageobjects.RecordDeliveryPage;
import pageobjects.TripPage;
import utils.CommonUtils;
import utils.DataProviderManager;
import utils.ExtentTestManager;

public class InboundFTLConsignmentFlow100Times extends BaseTest {

    private final int runCount;

    // ✔ Constructor used ONLY by Factory
    public InboundFTLConsignmentFlow100Times(int runCount) {
        this.runCount = runCount;
    }

    @BeforeClass
    public void beforeClass() {
        System.out.println("Starting Run #: " + runCount);
//        ExtentTestManager.getTest()
//                .log(Status.INFO, "Starting Run #: " + runCount);
    }


    // -------------------- PAGE OBJECTS --------------------
    private DashBoardPage dashboardpage;
    private BookingsPage bookingspage;
    private ConsignmentPage consignmentpage;
    private CreatePickUpRequestPage createpickupRequestpage;
    private PlannerLanePageObjects plannerpage;
    private TripPage trippage;
    private FTLchallanPage ftlchallanPage;
    private DispatchPage dispatchpage;
    private RecordDeliveryPage recorddeliverypage;

    // -------------------- VARIABLES --------------------
    private int invoice;
    private String lrvalue;
    private String dispatchConfirmationtext;
    private String tripStatus;
    private String deliveryStatus;

    // -------------------- COMBINED DATA PROVIDER --------------------
    @DataProvider(name = "fullFTLData")
    public static Object[][] fullFTLData() throws IOException {
        Object[][] consignmentData = DataProviderManager.getIbConsignmentData();
        Object[][] plannerData = DataProviderManager.getFTLPlannerData();
        Object[][] challanData = DataProviderManager.getFTLChallanData();

        int totalRuns = consignmentData.length; // assume all have same size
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

    // -------------------- FULL FTL FLOW TEST --------------------
    @Test(dataProvider = "fullFTLData")
    public void fullFTLFlow(Map<String, String> data) throws InterruptedException {
        loginAndConsignmentCreation(data);
        createTripInPlannerLane(data);
        createChallanForFTLtrip(data);
        dispatchFTLTrip(data);
        FTLRecordDelivery(data);
    }

    // -------------------- HELPER METHODS --------------------
    private void loginAndConsignmentCreation(Map<String, String> data) throws InterruptedException {
        dashboardpage = new DashBoardPage(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        bookingspage = new BookingsPage(driver, logger);
        createpickupRequestpage = new CreatePickUpRequestPage(driver, logger);

        dashboardpage.switchCompany(PropertiesFileReader.getProperty("inbound"));
        ExtentTestManager.getTest().log(Status.INFO, "Switched company to: " + PropertiesFileReader.getProperty("inbound"));
        Thread.sleep(2000);

        dashboardpage.clickOnbookings();
        bookingspage.clickOnConsignments();
        consignmentpage.clickONCreateConsignment();

        consignmentpage.selectConsignmentType(data.get("ConsignmentType"));
        consignmentpage.selectRequestByforIB(data.get("RequestBy"));

        invoice = CommonUtils.generateSixDigitNumber();
        consignmentpage.enterInvoiceInput(invoice);

        consignmentpage.selectConsignee(data.get("ConsigneeFacility"));
        consignmentpage.selectConsignor(data.get("ConsignorFacility"));

        createpickupRequestpage.selectUsingSelectClass(driver, data.get("service"));
        createpickupRequestpage.selectVehicleForFTLflow(data.get("Vehicle"), data.get("Vehicle"));

        consignmentpage.selectDescription(data.get("Description"), data.get("Description"));
        consignmentpage.enterreferenceInputbox(data.get("Reference"));
        createpickupRequestpage.enterUnits();
        consignmentpage.enterWeight(CommonUtils.getRandomWeightValue());

        consignmentpage.clickSubmitbtn();

        dashboardpage.searchinputField(String.valueOf(invoice));
        lrvalue = consignmentpage.getInboundLRNumber();

        // ✅ Add LR to centralized BaseTest list
        BaseTest.allLRValues.add(lrvalue);

        Assert.assertEquals(String.valueOf(invoice), consignmentpage.getProductInvoiceNumber());
    }

    private void createTripInPlannerLane(Map<String, String> data) throws InterruptedException {
        dashboardpage = new DashBoardPage(driver, logger);
        plannerpage = new PlannerLanePageObjects(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        trippage = new TripPage(driver, logger);

        plannerpage.clickOnPlannerButton();
        plannerpage.selectDeliveryLane();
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

            plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
            plannerpage.clikOnCreateTripInPopup();

            dashboardpage.searchinputField(lrvalue);
            String tripNumber = consignmentpage.getTripNumberText();

            Assert.assertNotNull(tripNumber);
            Assert.assertFalse(tripNumber.isEmpty());
            Assert.assertTrue(tripNumber.matches("M\\d+"));

            consignmentpage.clickTripNumber();
        }
    }

        private void createChallanForFTLtrip (Map < String, String > data) throws InterruptedException {
            trippage = new TripPage(driver, logger);
            ftlchallanPage = new FTLchallanPage(driver, logger);

            driver.navigate().refresh();
            Thread.sleep(5000);

            trippage.clickOnEditVehicleCategory();
            trippage.selectVechileCatogory(data.get("vehicleCategory"));
            Thread.sleep(3000);
            trippage.clickOntheChallan();

            ftlchallanPage.selectTransporter(data.get("Transporter"));
            ftlchallanPage.enterVehicleNumber(CommonUtils.generateRandomVehicleNumber());
            ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));
            Thread.sleep(2000);
            ftlchallanPage.clickONSubmitButton();
        }

        private void dispatchFTLTrip (Map < String, String > data) throws InterruptedException {
            dispatchpage = new DispatchPage(driver, logger);

            driver.navigate().refresh();
            Thread.sleep(5000);

            dispatchpage.clickonConfirmToDispatch();
            dispatchpage.clickingOnDispatchButton();
            dispatchpage.enterReportedByTextSafe("Automation");

            dispatchpage.clickOnDispatchTripSubmitButton();

            String dispatchText = dispatchpage.getDispatchedTextSafe();

            Assert.assertTrue(dispatchText.contains("Dispatched"));
        }

        private void FTLRecordDelivery (Map < String, String > data) throws InterruptedException {
            recorddeliverypage = new RecordDeliveryPage(driver, logger);
            dashboardpage = new DashBoardPage(driver, logger);
            dashboardpage.searchinputField(lrvalue);
            String tripNumber = consignmentpage.getTripNumberText();

            Assert.assertNotNull(tripNumber);
            Assert.assertFalse(tripNumber.isEmpty());
            Assert.assertTrue(tripNumber.matches("M\\d+"));

            consignmentpage.clickTripNumber();
            Thread.sleep(30000);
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
