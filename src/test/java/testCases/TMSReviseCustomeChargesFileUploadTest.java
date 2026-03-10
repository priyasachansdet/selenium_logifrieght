package testCases;

import java.io.File;
import java.time.Duration;
import java.util.Map;
import org.testng.annotations.Test;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import base.BaseTest;
import configproperties.PropertiesFileReader;
import pageobjects.*;
import utils.*;

@Listeners(ExtentReportManager.class)
public class TMSReviseCustomeChargesFileUploadTest  extends BaseTest {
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
    public static final String MODULE_NAME = "Revise Customer Charges Through File Upload Module";
    public UploadPage uploadpage;

    @Test(dataProvider = "ConsignmentData", dataProviderClass = DataProviderManager.class)
    public void LoginINtoApplicationAndCreateConsignmentTest(Map<String, String> data) throws InterruptedException {
        test = ExtentTestManager.getTest();
        if (test == null) {
            throw new IllegalStateException(
                    "ExtentTest was not initialized. Make sure ExtentReportManager is registered as a listener.");
        }

        test.log(Status.INFO, "<b><span style='color:green;'>Starting ConsignmentCreationTest</span></b>");
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        dashboardpage = new DashBoardPage(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        bookingspage = new BookingsPage(driver, logger);


        // Switch Company
        dashboardpage.switchCompany(PropertiesFileReader.getProperty("outbound"));
        ExtentTestManager.getTest().log(Status.INFO, "Switched company to: " + PropertiesFileReader.getProperty("outbound"));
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
        ExtentTestManager.getTest().log(Status.INFO, "Entered Invoice Number: <b><span style='color:green;'>" + invoiceNumber + "</span></b>");
        String invoiceAmount = consignmentpage.enterRandomInvoiceAmount();
        System.out.println("Generated Invoice Amount: " + invoiceAmount);
        Thread.sleep(4000);
        ExtentTestManager.getTest().log(Status.INFO, "Entered Invoice Amount: <b><span style='color:green;'>" + invoiceAmount + "</span></b>");
        // (Invoice step intentionally skipped — as per your request)
       // ExtentTestManager.getTest().log(Status.INFO, "<b><span style='color:orange;'>Skipped entering Invoice Number</span></b>");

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

        ExtentTestManager.getTest().log(Status.INFO, "Consignment Created with LR Number: <b><span style='color:green;'>" + lrvalue + "</span></b>");
        ExtentTestManager.getTest().log(Status.INFO, "Success Message: " + consignmentSuccessMessage);

        // Final assertions
        Assert.assertFalse(consignmentSuccessMessage.isEmpty(), "Consignment creation failed: Success message is empty.");
        Assert.assertTrue(lrvalue != null && !lrvalue.isEmpty(), "LR Number was not generated properly.");
    }
 //   @Test(dependsOnMethods = "LoginINtoApplicationAndCreateConsignmentTest")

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
            ExtentTestManager.getTest().log(Status.INFO,
                    "Selected Shipper: " + data.get("shipper"));

            plannerpage.selectOrigin(data.get("origin"));
            ExtentTestManager.getTest().log(Status.INFO,
                    "Selected Origin: " + data.get("origin"));

            plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
            ExtentTestManager.getTest().log(Status.INFO,
                    "Searched for LR and created trip in Planner Lane using LR: <b><span style='color:green;'>"
                            + lrvalue + "</span></b>");
        }


//        plannerpage.selectShipper(data.get("shipper"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Shipper: " + data.get("shipper"));
//
//        plannerpage.selectOrigin(data.get("origin"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Origin: " + data.get("origin"));
//
//        plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
//        ExtentTestManager.getTest().log(Status.INFO, "Searched for LR and created trip in Planner Lane using LR: <b><span style='color:green;'>" + lrvalue + "</span></b>");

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
    //Revise Customer Charges through File Upload
    @Test(dependsOnMethods = "plannerLaneSelectionTest")
    public void reviseCustomerChargesFileUpload() throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        uploadpage = new UploadPage(driver, logger);
        plannerpage = new PlannerLanePageObjects(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        trippage = new TripPage(driver, logger);


        ExtentTestManager.getTest().log(Status.INFO,
                "<b><span style='color:green;'>Starting Revise Customer Rate File Upload Test</span></b>");

        // ✅ Navigate to Home
        dashboardpage.clickOnHomeMenu();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Home menu");
        Thread.sleep(3000);

        // ✅ Navigate to Upload section
        dashboardpage.clickOnuploadFileIcon();
        ExtentTestManager.getTest().log(Status.INFO, "Navigated to upload file section");

        // ✅ Read transaction & shipper
        String transaction = PropertiesFileReader.getProperty("upload.transaction.type2");
        String shipper = PropertiesFileReader.getProperty("upload.shipper.name");
        uploadpage.selectTransaction(transaction);
        Thread.sleep(2000);
        uploadpage.selectShipper(shipper);
        Thread.sleep(3000);
        // ✅ Fetch consignment number from previous test (static variable)
        String consignmentValue = lrvalue;
        int freightCharge = ExcelUtils.updateLRandCharges(consignmentValue);

        // ✅ Update Excel with both values
        ExcelUtils.updateLRandCharges (consignmentValue);
         ExtentTestManager.getTest().log(Status.INFO,
                "Updated Excel with Consignment.");

        // ✅ Upload the updated Excel
        String filepath = PropertiesFileReader.getProperty("upload.bulk.recompute.customer.file.path");
        uploadpage.fileUpload(filepath);
        ExtentTestManager.getTest().log(Status.INFO, "File selected for upload: " + filepath);

        Thread.sleep(2000);
        uploadpage.clickUploadBtn();
        uploadpage.clickONstatusButton();

        // 🕒 Capture and wait for completion
        String initialStatus = uploadpage.getCompletedStatus();
        ExtentTestManager.getTest().log(Status.INFO, "Initial Status: " + initialStatus);

        Thread.sleep(9000);
        if (!"Completed".equalsIgnoreCase(initialStatus)) {
            CommonUtils.refreshPageNTimes(driver, 3);
            ExtentTestManager.getTest().log(Status.INFO, "Upload in progress... refreshing page.");
        }

        String status = uploadpage.getCompletedStatus();
        Assert.assertEquals(status, "Completed", "Upload status mismatch!");

        boolean noError = uploadpage.handleErrorFileStatus();
        Assert.assertTrue(noError, "Error file should be empty");
      //  int freightCharge = ExcelUtils.updateLRandCharges(consignmentValue);

        System.out.println("Updated Freight Charge: " + freightCharge);

        ExtentTestManager.getTest().log(Status.PASS, "✅ File upload verified successfully!");
        ExtentTestManager.getTest().log(Status.INFO,
                "<b><span style='color:blue;'>Consignment Number:</span></b> " + consignmentValue);
        ExtentTestManager.getTest().log(Status.INFO,
                "<b><span style='color:blue;'>Consignment Value:</span></b> " + freightCharge);
    }


    @Test(dependsOnMethods = "reviseCustomerChargesFileUpload")
    public void dispatchTripTest() throws InterruptedException {
        dispatchpage = new DispatchPage(driver,logger);

        Thread.sleep(10000);
        test.log(Status.INFO, "<b><span style='color:green;'>Starting OutBound_DispatchTripTest</span></b>");

        driver.navigate().refresh();
        ExtentTestManager.getTest().log(Status.INFO, "Page refreshed");
        dashboardpage.searchinputField(lrvalue);
        ExtentTestManager.getTest().log(Status.INFO, "Searched LR in search field: <b><span style='color:green;'>" + lrvalue + "</span></b>");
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
