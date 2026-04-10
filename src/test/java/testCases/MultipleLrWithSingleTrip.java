package testCases;

import java.time.Duration;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import org.testng.annotations.Test;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import base.BaseTest;
import configproperties.PropertiesFileReader;
import pageobjects.*;
import utils.*;
@Listeners(ExtentReportManager.class)
public class MultipleLrWithSingleTrip extends BaseTest {
    //Here we will create multiple LR's and then we will try to add those LR's in single trip and then we will try to dispatch that trip and then we will try to record delivery for that trip.
        public DashBoardPage dashboardpage;
        public BookingsPage bookingspage;
        public ConsignmentPage consignmentpage;
        public PlannerLanePageObjects plannerpage;
        public TripPage trippage;
        public FTLchallanPage ftlchallanPage;
        public DispatchPage dispatchpage;
        public RecordDeliveryPage recorddeliverypage;
        public UploadPage uploadpage;

        public String consignmentSuccessMessage;
        public String dispatchConfirmationtext;
        public String deliveryStatus;
        public String tripNumber;

        public static List<String> lrList = new ArrayList<>();

        WebDriverWait wait;
        ExtentTest test;

        public static final String MODULE_NAME = "Assign Invoice with LR creation to Deliver Module";



        @Test(dataProvider = "ConsignmentData", dataProviderClass = DataProviderManager.class)
        public void LoginINtoApplicationAndCreateConsignmentTest(Map<String, String> data) throws InterruptedException {

            test = ExtentTestManager.getTest();

            wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            dashboardpage = new DashBoardPage(driver, logger);
            consignmentpage = new ConsignmentPage(driver, logger);
            bookingspage = new BookingsPage(driver, logger);

            lrList.clear();

            dashboardpage.switchCompany(PropertiesFileReader.getProperty("outbound"));
            Thread.sleep(4000);

            int numberOfLR = PropertiesFileReader.getIntProperty("consignment.count", 1);
            test.log(Status.INFO, "Configured consignment count: " + numberOfLR);

            for (int i = 1; i <= numberOfLR; i++) {

                test.log(Status.INFO,"Creating Consignment Iteration : " + i);
                dashboardpage.clickOnbookings();
                Thread.sleep(4000);

                bookingspage.clickOnConsignments();
                Thread.sleep(4000);
                consignmentpage.clickONCreateConsignment();
                Thread.sleep(4000);

                CommonUtils.setZoom(driver, 80);

                consignmentpage.selectRequestedBy(data.get("RequestBy"));
                consignmentpage.selectConsignor(data.get("ConsignorFacility"));
                consignmentpage.selectConsignee(data.get("ConsigneeFacility"));

                consignmentpage.clickServiceOption();
                Thread.sleep(2000);

                consignmentpage.selectServiceOption(driver, data.get("ServiceOption"));

                consignmentpage.selectDescription(data.get("DesSearchText"), data.get("Description"));

                consignmentpage.enterreferenceInputbox(data.get("Reference"));

                consignmentpage.enterUnits(data.get("units"));

                consignmentpage.clickSubmitbtn();

                Thread.sleep(4000);

                consignmentSuccessMessage = CommonUtils.getConsignmentMessageText(driver);

                String lrvalue = CommonUtils.consignmentNumber;

                lrList.add(lrvalue);

                test.log(Status.INFO,"LR Generated : " + lrvalue);

                Assert.assertFalse(consignmentSuccessMessage.isEmpty(), "Consignment creation failed");

            }

            test.log(Status.INFO,"Total LR Created : " + lrList.size());
        }



    @Test(dependsOnMethods = "LoginINtoApplicationAndCreateConsignmentTest")
    public void assignInvoiceFileUpload() throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        uploadpage = new UploadPage(driver, logger);

        dashboardpage.clickOnHomeMenu();
        Thread.sleep(3000);

        dashboardpage.clickOnuploadFileIcon();

        String transaction = PropertiesFileReader.getProperty("upload.transaction.type2");
        String shipper = PropertiesFileReader.getProperty("upload.shipper.name");

        uploadpage.selectTransaction(transaction);
        uploadpage.selectShipper(shipper);

        Assert.assertFalse(lrList.isEmpty(), "No LR generated to assign invoice.");

        // Update Excel with LR and Invoice numbers
        List<String> updatedInvoices = ExcelUtils.updateConsignmentsAndInvoice(lrList, null);

        ExtentTestManager.getTest().log(Status.INFO,
                "Updated assign-invoice upload file with " + lrList.size() + " LR(s)");

        // Print LR → Invoice mapping
        for (int i = 0; i < lrList.size(); i++) {

            ExtentTestManager.getTest().log(
                    Status.INFO,
                    "<b>LR Number:</b> " + lrList.get(i) +
                            " | <b>Invoice Number:</b> " + updatedInvoices.get(i)
            );
        }

        String filepath = PropertiesFileReader.getProperty("upload.consignments.assign.invoice.file.path");

        uploadpage.fileUpload(filepath);

        uploadpage.clickUploadBtn();
        uploadpage.clickONstatusButton();

        Thread.sleep(5000);

        // Capture status
        String initialStatus = uploadpage.getCompletedStatus();

        ExtentTestManager.getTest().log(Status.INFO, "Initial Status: " + initialStatus);

        Thread.sleep(5000);

        if (!"Completed".equalsIgnoreCase(initialStatus)) {

            CommonUtils.refreshPageNTimes(driver, 3);

            ExtentTestManager.getTest().log(Status.INFO,
                    "Upload in progress... refreshing page.");
        }

        String status = uploadpage.getCompletedStatus();

        Assert.assertEquals(status, "Completed", "Upload status mismatch!");

        boolean noError = uploadpage.handleErrorFileStatus();

        Assert.assertTrue(noError, "Error file should be empty");

        // Final Summary Log
        String lrNumbers = String.join(", ", lrList);
        String invoiceNumbers = String.join(", ", updatedInvoices);

        ExtentTestManager.getTest().log(Status.PASS,
                "File upload verified successfully!");

        ExtentTestManager.getTest().log(Status.INFO,
                "<b><span style='color:blue;'>Consignment Numbers:</span></b> " + lrNumbers +
                        "<br><b><span style='color:blue;'>Invoice Numbers:</span></b> " + invoiceNumbers);
    }
    @Test(dependsOnMethods = "assignInvoiceFileUpload",
            dataProvider = "plannerData",
            dataProviderClass = DataProviderManager.class)
    public void plannerLaneSelectionTest(Map<String, String> data) throws InterruptedException {

        dashboardpage = new DashBoardPage(driver, logger);
        plannerpage = new PlannerLanePageObjects(driver, logger);
        consignmentpage = new ConsignmentPage(driver, logger);
        trippage = new TripPage(driver, logger);

//        test.log(Status.INFO,
//                "<b><span style='color:green;'>Starting OutBound_plannerLaneSelectionTest</span></b>");

        dashboardpage.clickOnbookings();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");

        plannerpage.clickOnPlannerButton();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Planner button");

        plannerpage.selectDeliveryLane();
        ExtentTestManager.getTest().log(Status.INFO, "Selected Delivery Lane");

        // search with lane else go to manual lane selection
        String searchValue = PropertiesFileReader.getProperty("searchValue");

        if (searchValue != null && !searchValue.trim().isEmpty()) {

            plannerpage.searchForLr(searchValue);

            ExtentTestManager.getTest().log(Status.INFO,
                    "Searched using Search Value from config: <b><span style='color:green;'>"
                            + searchValue + "</span></b>");

            plannerpage.searchForLrandCreateTripInPlannerLane2(lrList);

            ExtentTestManager.getTest().log(Status.INFO,
                    "Created Trip using LRs: <b><span style='color:green;'>"
                            + String.join(",", lrList) + "</span></b>");

        } else {

            plannerpage.selectShipper(data.get("shipper"));
            ExtentTestManager.getTest().log(Status.INFO,
                    "Selected Shipper: " + data.get("shipper"));

            plannerpage.selectOrigin(data.get("origin"));
            ExtentTestManager.getTest().log(Status.INFO,
                    "Selected Origin: " + data.get("origin"));

            plannerpage.searchForLrandCreateTripInPlannerLane2(lrList);

            ExtentTestManager.getTest().log(Status.INFO,
                    "Searched for LRs and created trip in Planner Lane using: <b><span style='color:green;'>"
                            + String.join(",", lrList) + "</span></b>");
        }
        Thread.sleep(9000);
        plannerpage.clikOnCreateTripInPopup();
        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Trip in Popup");

       // dashboardpage.searchinputField(lrList);
      //  ExtentTestManager.getTest().log(Status.INFO, "Searched LR in search field: <b><span style='color:green;'>" + lrvalue + "</span></b>");
         consignmentpage.clickOnTripNumberInCard();
//
//        String tripNumber = consignmentpage.getTripNumberText();
//        ExtentTestManager.getTest().log(Status.INFO, "Retrieved Trip Number: <b><span style='color:green;'>" + tripNumber + "</span></b>");
//
//        ExtentTestManager.getTest().log(Status.INFO,
//                "Retrieved Trip Number: <b><span style='color:green;'>"
//                        + tripNumber + "</span></b>");
//
//        Assert.assertNotNull(tripNumber, "Trip number should not be null");
//
//        Assert.assertFalse(tripNumber.isEmpty(), "Trip number should not be empty");
//
//        Assert.assertTrue(tripNumber.matches("M\\d+"),
//                "Trip number should start with 'M' followed by digits");
//
//        consignmentpage.clickTripNumber();

        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Trip Number");
    }

    @Test(dependsOnMethods = "plannerLaneSelectionTest",
                dataProvider= "challanData",
                dataProviderClass = DataProviderManager.class)
        public void createChallanForTheTripTest(Map<String, String> data) throws InterruptedException {

            trippage = new TripPage(driver, logger);
            ftlchallanPage = new FTLchallanPage(driver, logger);

            Thread.sleep(8000);

            trippage.clickOnEditVehicleCategory();
            Thread.sleep(9000);
            trippage.selectVechileCatogory(data.get("vehicleCategory"));
            Thread.sleep(8000);
            trippage.clickOntheChallan();
             Thread.sleep(9000);
            ftlchallanPage.selectTransporter(data.get("Transporter"));

            ftlchallanPage.enterVehicleNumber(data.get("vehicleNo"));

            ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));

            ftlchallanPage.clickONSubmitButton();
        }



        @Test(dependsOnMethods = "createChallanForTheTripTest")
        public void dispatchTripTest() throws InterruptedException {

            dispatchpage = new DispatchPage(driver, logger);

            driver.navigate().refresh();

            dispatchpage.clickonConfirmToDispatch();

            dispatchpage.clickOnDispatchButton();

            dispatchpage.enterReportedByText("Automation Test");

            dispatchpage.clickOnDispatchTripSubmitButton();

            Thread.sleep(6000);

            dispatchConfirmationtext = dispatchpage.getDispatchedText();

            Assert.assertTrue(dispatchConfirmationtext.contains("Dispatched"));
        }



        @Test(dependsOnMethods = "dispatchTripTest")
        public void /**/recordDeliveryTest() throws InterruptedException {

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

            recorddeliverypage.selectAllCheckBoxClick();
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