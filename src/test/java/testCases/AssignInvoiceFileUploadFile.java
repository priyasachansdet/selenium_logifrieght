package testCases;
import java.util.Map;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import com.aventstack.extentreports.Status;

import base.BaseTest;
import configproperties.PropertiesFileReader;
import pageobjects.*;
import utils.*;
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
import utils.ExcelUtils;

@Listeners(ExtentReportManager.class)
public class AssignInvoiceFileUploadFile extends BaseTest {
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
    public CreatePickUpRequestPage createpickupRequestpage;
    public String PRsuccessMessage;
    public UploadPage uploadpage;
    //    public String filepath;

    @Test(dataProvider = "IBpickupRqData", dataProviderClass = DataProviderManager.class)
    public void LoginINtoApplicationAndCreatePickUpRequestTest(Map<String, String> data) throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        bookingspage = new BookingsPage(driver, logger);
        createpickupRequestpage = new CreatePickUpRequestPage(driver, logger);

        dashboardpage.switchCompany(PropertiesFileReader.getProperty("inbound"));
        CommonUtils.setZoom(driver, 80);
        dashboardpage.clickOnbookings();
        bookingspage.clickOnCreatePickupRequestButton();
        createpickupRequestpage.selectRequestType(data.get("RequestType"));
        createpickupRequestpage.selectShipper(data.get("shipper"));
        createpickupRequestpage.selectConsignee(data.get("Consigneecode"), data.get("Consignee"));
        createpickupRequestpage.selectConsignorcode(data.get("Consignorcode"), data.get("Consignor"));
        createpickupRequestpage.selectService(data.get("Service"));
        createpickupRequestpage.enterWeight();
        createpickupRequestpage.selectDescription(data.get("Descriptiontext"), data.get("Description"));
        Thread.sleep(3000);
        createpickupRequestpage.enterUnits();
        Thread.sleep(3000);
        createpickupRequestpage.clickONCreateButton();
        PRsuccessMessage = createpickupRequestpage.getSuccessMessage();
        System.out.println(PRsuccessMessage);
        Assert.assertTrue(createpickupRequestpage.successMessageisDisplayed());

    }
    @Test(dependsOnMethods = "LoginINtoApplicationAndCreatePickUpRequestTest")
    public void fetchConsignmentNumberForPickupRequest() throws InterruptedException {

        bookingspage = new BookingsPage(driver, logger);

        // Extract only the pickup request number (e.g., "R38728141")
        String pickupRequestNumber = "";
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(R\\d+)").matcher(PRsuccessMessage);
        if (matcher.find()) {
            pickupRequestNumber = matcher.group(1);
        }

        if (pickupRequestNumber.isEmpty()) {
            throw new RuntimeException("Failed to extract Pickup Request Number from success message: " + PRsuccessMessage);
        }

        System.out.println("Extracted Pickup Request Number: " + pickupRequestNumber);
        logger.info("Extracted Pickup Request Number: " + pickupRequestNumber);

        // Navigate to Pickup Requests → By Request
        bookingspage.clickOnPickupRequests();
        bookingspage.clickOnByPickupRequests();

        Thread.sleep(5000);

        // Fetch consignment number dynamically using the pickupRequestNumber
        String consignmentValue = bookingspage.getConsignmentNumber(pickupRequestNumber);

        Assert.assertFalse(consignmentValue.isEmpty(), "Consignment number not found!");
        ExcelUtils.updateConsignmentNumber(consignmentValue);


    }
    @Test(dependsOnMethods ="fetchConsignmentNumberForPickupRequest" )
    public void assignInvoiceFileUpload()throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        uploadpage = new UploadPage(driver, logger); // <-- Added
        plannerpage = new PlannerLanePageObjects(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        trippage = new TripPage(driver, logger);

        ExtentTestManager.getTest().log(Status.INFO,
                "<b><span style='color:green;'>Starting Vendor Bulk Recompute File Upload Test</span></b>");

        // ✅ Navigate to Home menu
        dashboardpage.clickOnHomeMenu();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Home menu");
        Thread.sleep(3000); // replace with explicit wait if possible

        // ✅ Navigate to upload file section
        dashboardpage.clickOnuploadFileIcon();
        ExtentTestManager.getTest().log(Status.INFO, "Navigated to upload file section.");

        // ✅ Select transaction & shipper from config.properties
        String transaction = PropertiesFileReader.getProperty("upload.transaction.type2");
        String shipper = PropertiesFileReader.getProperty("upload.shipper.name");
        uploadpage.selectTransaction(transaction);
        Thread.sleep(2000);
        uploadpage.selectShipper(shipper);

        Thread.sleep(4000);
        // ✅ Upload file
        String filepath = PropertiesFileReader.getProperty("upload.consignments.assign.invoice.file.path");

        uploadpage.fileUpload(filepath);
        Thread.sleep(2000);
        uploadpage.clickUploadBtn();
        uploadpage.clickONstatusButton();

        // ✅ Capture initial status
        String initialStatus = uploadpage.getCompletedStatus();
        ExtentTestManager.getTest().log(Status.INFO, "Initial Status: " + initialStatus);

        // ✅ Refresh logic
        Thread.sleep(5000);
        if (!"Completed".equalsIgnoreCase(initialStatus)) {
            CommonUtils.refreshPageNTimes(driver, 3);
            ExtentTestManager.getTest().log(Status.INFO, "Upload in progress... refreshing page.");
        }

        // ✅ Final validation
        String status = uploadpage.getCompletedStatus();
        Assert.assertEquals(status, "Completed", "Status mismatch");
        boolean noError = uploadpage.handleErrorFileStatus();
        Assert.assertTrue(noError, "Error file should be empty");

        ExtentTestManager.getTest().log(Status.PASS, " File upload verified successfully!");
    }

}

