//package testCases;
//import java.util.Map;
//
//import org.openqa.selenium.support.ui.WebDriverWait;
//import org.testng.Assert;
//import org.testng.annotations.Listeners;
//import org.testng.annotations.Test;
//import com.aventstack.extentreports.Status;
//
//import base.BaseTest;
//import configproperties.PropertiesFileReader;
//import pageobjects.*;
//import utils.*;
//import base.BaseTest;
//import configproperties.PropertiesFileReader;
//import pageobjects.BookingsPage;
//import pageobjects.ConsignmentPage;
//import pageobjects.CreatePickUpRequestPage;
//import pageobjects.DashBoardPage;
//import pageobjects.DispatchPage;
//import pageobjects.FTLchallanPage;
//import pageobjects.PlannerLanePageObjects;
//import pageobjects.RecordDeliveryPage;
//import pageobjects.TripPage;
//import utils.CommonUtils;
//import utils.DataProviderManager;
//import utils.ExcelUtils;
//
//@Listeners(ExtentReportManager.class)
//public class AssignInvoiceFileUploadforPickupTest extends BaseTest {
//    public DashBoardPage dashboardpage;
//    public BookingsPage bookingspage;
//    public ConsignmentPage consignmentpage;
//    public int invoiceNumber;
//    public String consignmentSuccessMessage;
//    public String tripsuccessMessage;
//    public String tripNumber;
//    public String lrvalue;
//    public String deliveryStatus;
//    public String dispatchConfirmationtext;
//    public PlannerLanePageObjects plannerpage;
//    public TripPage trippage;
//    public FTLchallanPage ftlchallanPage;
//    WebDriverWait wait;
//    public DispatchPage dispatchpage;
//    public RecordDeliveryPage recorddeliverypage;
//    public CreatePickUpRequestPage createpickupRequestpage;
//    public String PRsuccessMessage;
//    public UploadPage uploadpage;
//    //    public String filepath;
//    public String tripStatus;
//    private String consignmentValue;
//
//
//    @Test(dataProvider = "IBpickupRqData", dataProviderClass = DataProviderManager.class)
//    public void LoginINtoApplicationAndCreatePickUpRequestTest(Map<String, String> data) throws InterruptedException {
//
//        dashboardpage = new DashBoardPage(driver, logger);
//        consignmentpage = new ConsignmentPage(driver, logger);
//        bookingspage = new BookingsPage(driver, logger);
//        createpickupRequestpage = new CreatePickUpRequestPage(driver, logger);
//
//        dashboardpage.switchCompany(PropertiesFileReader.getProperty("inbound"));
//        CommonUtils.setZoom(driver, 80);
//        dashboardpage.clickOnbookings();
//        bookingspage.clickOnCreatePickupRequestButton();
//        createpickupRequestpage.selectRequestType(data.get("RequestType"));
//        createpickupRequestpage.selectShipper(data.get("shipper"));
//        createpickupRequestpage.selectConsignee(data.get("Consigneecode"), data.get("Consignee"));
//        createpickupRequestpage.selectConsignorcode(data.get("Consignorcode"), data.get("Consignor"));
//        createpickupRequestpage.selectService(data.get("Service"));
//        createpickupRequestpage.enterWeight();
//        createpickupRequestpage.selectDescription(data.get("Descriptiontext"), data.get("Description"));
//        Thread.sleep(3000);
//        createpickupRequestpage.enterUnits();
//        Thread.sleep(3000);
//        createpickupRequestpage.clickONCreateButton();
//        PRsuccessMessage = createpickupRequestpage.getSuccessMessage();
//        System.out.println(PRsuccessMessage);
//        Assert.assertTrue(createpickupRequestpage.successMessageisDisplayed());
//
//    }
//    @Test(dependsOnMethods = "LoginINtoApplicationAndCreatePickUpRequestTest")
//    public void fetchConsignmentNumberForPickupRequest() throws InterruptedException {
//
//        bookingspage = new BookingsPage(driver, logger);
//
//        // Extract only the pickup request number (e.g., "R38728141")
//        String pickupRequestNumber = "";
//        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(R\\d+)").matcher(PRsuccessMessage);
//        if (matcher.find()) {
//            pickupRequestNumber = matcher.group(1);
//        }
//
//        if (pickupRequestNumber.isEmpty()) {
//            throw new RuntimeException("Failed to extract Pickup Request Number from success message: " + PRsuccessMessage);
//        }
//
//        System.out.println("Extracted Pickup Request Number: " + pickupRequestNumber);
//        ExtentTestManager.getTest().log(Status.INFO,
//                "<br><b><span style='color:blue;'>Pickup Code:</span></b> " + pickupRequestNumber);
//        logger.info("Extracted Pickup Request Number: " + pickupRequestNumber);
//
//        // Navigate to Pickup Requests → By Request
//        bookingspage.clickOnPickupRequests();
//        bookingspage.clickOnByPickupRequests();
//
//        Thread.sleep(5000);
//
//        // Fetch consignment number dynamically using the pickupRequestNumber
//        lrvalue = bookingspage.getConsignmentNumber(pickupRequestNumber);
//
//// ✅ Fix — assign LR value to consignmentValue
//        consignmentValue = lrvalue;
//
//// ✅ Safe null/empty validation
//        Assert.assertNotNull(consignmentValue, "Consignment number is null!");
//        Assert.assertFalse(consignmentValue.trim().isEmpty(), "Consignment number not found!");
//
//
//    }
//    @Test(dependsOnMethods ="fetchConsignmentNumberForPickupRequest" )
//    public void assignInvoiceFileUpload() throws InterruptedException {
//
//        dashboardpage = new DashBoardPage(driver, logger);
//        uploadpage = new UploadPage(driver, logger);
//        plannerpage = new PlannerLanePageObjects(driver, logger);
//        consignmentpage = new ConsignmentPage(driver, logger);
//        trippage = new TripPage(driver, logger);
//
//        ExtentTestManager.getTest().log(Status.INFO,
//                "<b><span style='color:green;'>Starting Assign Invoice File Upload Test</span></b>");
//
//        // ✅ Navigate to Home
//        dashboardpage.clickOnHomeMenu();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Home menu");
//        Thread.sleep(3000);
//
//        // ✅ Navigate to Upload section
//        dashboardpage.clickOnuploadFileIcon();
//        ExtentTestManager.getTest().log(Status.INFO, "Navigated to upload file section");
//
//        // ✅ Read transaction & shipper
//        String transaction = PropertiesFileReader.getProperty("upload.transaction.type2");
//        String shipper = PropertiesFileReader.getProperty("upload.shipper.name");
//        uploadpage.selectTransaction(transaction);
//        Thread.sleep(2000);
//        uploadpage.selectShipper(shipper);
//        Thread.sleep(3000);
//
//        // ✅ Generate new invoice number
//        String invoiceNumber = String.valueOf(CommonUtils.generateSixDigitNumber());
//        ExtentTestManager.getTest().log(Status.INFO,
//                "Generated Invoice Number: <b><span style='color:green;'>" + invoiceNumber + "</span></b>");
//
//        // ✅ Fetch consignment number from previous test (static variable)
//        String consignmentValue = lrvalue;
//        ExtentTestManager.getTest().log(Status.INFO,
//                "Fetched Consignment Number: <b><span style='color:blue;'>" + consignmentValue + "</span></b>");
//
//        // ✅ Update Excel with both values
//        ExcelUtils.updateConsignmentAndInvoice(consignmentValue, invoiceNumber);
//        ExtentTestManager.getTest().log(Status.INFO,
//                "Updated Excel with Consignment and Invoice Number.");
//
//        // ✅ Upload the updated Excel
//        String filepath = PropertiesFileReader.getProperty("upload.consignments.assign.invoice.file.path");
//        uploadpage.fileUpload(filepath);
//        ExtentTestManager.getTest().log(Status.INFO, "File selected for upload: " + filepath);
//
//        Thread.sleep(2000);
//        uploadpage.clickUploadBtn();
//        uploadpage.clickONstatusButton();
//
//        // 🕒 Capture and wait for completion
//        String initialStatus = uploadpage.getCompletedStatus();
//        ExtentTestManager.getTest().log(Status.INFO, "Initial Status: " + initialStatus);
//
//        Thread.sleep(5000);
//        if (!"Completed".equalsIgnoreCase(initialStatus)) {
//            CommonUtils.refreshPageNTimes(driver, 3);
//            ExtentTestManager.getTest().log(Status.INFO, "Upload in progress... refreshing page.");
//        }
//
//        String status = uploadpage.getCompletedStatus();
//        Assert.assertEquals(status, "Completed", "Upload status mismatch!");
//
//        boolean noError = uploadpage.handleErrorFileStatus();
//        Assert.assertTrue(noError, "Error file should be empty");
//
//        ExtentTestManager.getTest().log(Status.PASS, "✅ File upload verified successfully!");
//        ExtentTestManager.getTest().log(Status.INFO,
//                "<b><span style='color:blue;'>Consignment Number:</span></b> " + consignmentValue +
//                        "<br><b><span style='color:blue;'>Invoice Number:</span></b> " + invoiceNumber);
//    }
//
//    @Test(dependsOnMethods = "assignInvoiceFileUpload", dataProvider = "IBptlPlannerData",dataProviderClass = DataProviderManager.class )
//    public void createTripInPlannerLaneTest(Map<String, String> data) throws InterruptedException {
//
//        dashboardpage = new DashBoardPage(driver,logger);
//        plannerpage = new PlannerLanePageObjects(driver,logger);
//        consignmentpage = new ConsignmentPage(driver,logger);
//        trippage = new TripPage(driver,logger);
//
//        // PTLPlannerData
//        dashboardpage.clickOnbookings();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");
//
//        plannerpage.clickOnPlannerButton();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Planner button");
//
//        plannerpage.selectDeliveryLane();
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Delivery Lane");
//
//        plannerpage.selectShipper(data.get("shipper"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Shipper: " + data.get("shipper"));
//
//        //  plannerpage.selectOrigin(data.get("origin"));
//        //  ExtentTestManager.getTest().log(Status.INFO, "Selected Origin: " + data.get("origin"));
//
//        plannerpage.searchForLrandCreateTripInPlannerLane(consignmentValue);
//        ExtentTestManager.getTest().log(Status.INFO, "Searched for LR and created trip in Planner Lane using LR: <b><span style='color:green;'>" + consignmentValue + "</span></b>");
//
//        plannerpage.clikOnCreateTripInPopup();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Trip in Popup");
//
//        Thread.sleep(3000);
//
//        dashboardpage.searchinputField(consignmentValue);
//        ExtentTestManager.getTest().log(Status.INFO, "Searched LR in search field: <b><span style='color:green;'>" + consignmentValue + "</span></b>");
//
//        String tripNumber = consignmentpage.getTripNumberText();
//        ExtentTestManager.getTest().log(Status.INFO, "Retrieved Trip Number: <b><span style='color:green;'>" + tripNumber + "</span></b>");
//
//        Assert.assertNotNull(tripNumber, "Trip number should not be null");
//        Assert.assertFalse(tripNumber.isEmpty(), "Trip number should not be empty");
//        Assert.assertTrue(tripNumber.matches("M\\d+"), "Trip number should start with 'M' followed by digits");
//
//        consignmentpage.clickTripNumber();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Trip Number");
//    }
//
//    @Test(dependsOnMethods = "createTripInPlannerLaneTest",dataProvider = "IBPTLChallanData",dataProviderClass = DataProviderManager.class )
//    public void createChallanForPTLtrip(Map<String, String> data) throws InterruptedException {
//        trippage = new TripPage(driver,logger);
//        ftlchallanPage = new FTLchallanPage(driver,logger);
//
//        driver.navigate().refresh();
//
//        Thread.sleep(10000);
//
//        trippage.clickOnEditVehicleCategory();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Edit Vehicle Category");
//
//        trippage.selectVechileCatogory(data.get("vehicleCategory"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Vehicle Category: " + data.get("vehicleCategory"));
//
//        Thread.sleep(10000);
//
//        trippage.clickOntheChallan();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on the Challan");
//
//        Thread.sleep(3000);
//
//        ftlchallanPage.selectTransporter(data.get("Transporter"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Transporter: " + data.get("Transporter"));
//
//        Thread.sleep(3000);
//
//        ftlchallanPage.enterVehicleNumber(CommonUtils.generateRandomVehicleNumber());
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Vehicle Number: " + data.get("vehicleNo"));
//
//        Thread.sleep(6000);
//
//        ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Driver Number: " + data.get("DriverNumber"));
//
//        Thread.sleep(3000);
//
//        ftlchallanPage.clickONSubmitButton();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit Button");
//    }
//
//    @Test(dependsOnMethods = "createChallanForPTLtrip")
//    public void dispatchPTLTrip() throws InterruptedException {
//
//        dispatchpage = new DispatchPage(driver,logger);
//
//        Thread.sleep(10000);
//
//        dispatchpage. clickonConfirmToDispatch();
//        Thread.sleep(10000);
//        driver.navigate().refresh();
//
//        dispatchpage.clcikOnDispatchButton();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Button");
//        Thread.sleep(6000);
//
//        dispatchpage.enterReportedByText("Automation Test");
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Reported By text: Automation Test");
//
//        dispatchpage.clickOnDispatchTripSubmitButton();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Trip Submit Button");
//        Thread.sleep(6000);
//
//        dispatchConfirmationtext = dispatchpage.getDispatchedText();
//        ExtentTestManager.getTest().log(Status.INFO, "Dispatch confirmation text retrieved: <b><span style='color:green;'>" + dispatchConfirmationtext + "</span></b>");
//
//        Assert.assertTrue(
//                dispatchConfirmationtext.contains("Dispatched"),
//                "Dispatch confirmation text does not contain 'Dispatched'. Actual text: " + dispatchConfirmationtext
//        );
//
//
//
//    }
//    @Test(dependsOnMethods = "dispatchPTLTrip")
//    public void FtlRecordDeleiveryTest() throws InterruptedException {
//
//        recorddeliverypage = new RecordDeliveryPage(driver,logger);
//        dashboardpage=new DashBoardPage(driver, logger);
//        Thread.sleep(20000);
//        driver.navigate().refresh();
//        Thread.sleep(5000);
//
//        recorddeliverypage.clickOnRecordDeliveryButton();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Record Delivery button");
//
//        recorddeliverypage.updateDeliveryTimeByTwoMinutes();
//        ExtentTestManager.getTest().log(Status.INFO, "Updated delivery time by two minutes");
//
//        Thread.sleep(4000);
//
//        recorddeliverypage.selectCheckBox();
//        ExtentTestManager.getTest().log(Status.INFO, "Selected the checkbox");
//
//        Thread.sleep(4000);
//
//        recorddeliverypage.clickOnSubmitButton();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit button");
//        Assert.assertTrue(recorddeliverypage.isConsignmentDelivered(driver), "Consignment is not delivered.");
//
//        deliveryStatus = recorddeliverypage.getStatusText() ;
//        ExtentTestManager.getTest().log(Status.INFO, "Delivery status text: " + deliveryStatus);
//
//        tripStatus=recorddeliverypage.getTripColsedText();
//        ExtentTestManager.getTest().log(Status.INFO, "Trip status text: " + tripStatus);
//
//        Assert.assertTrue(tripStatus.contains("Closed"), "Trip status does not contain 'Closed'");
//
//        dashboardpage.clickOnLogoutButton();
//    }
//
//
//
//
//
//}
//
//
