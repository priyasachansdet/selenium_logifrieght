//package testCases;
//
//import java.util.Map;
//
//import org.openqa.selenium.support.ui.WebDriverWait;
//import org.testng.Assert;
//import org.testng.annotations.Listeners;
//import org.testng.annotations.Test;
//
//import com.aventstack.extentreports.Status;
//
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
//import utils.ExtentReportManager;
//import utils.ExtentTestManager;
//
//@Listeners(ExtentReportManager.class)
//public class MLLConsginmentCreationAndDeliveryTest extends BaseTest
//{
//
//
//	public DashBoardPage dashboardpage;
//	public BookingsPage bookingspage;
//	public ConsignmentPage consignmentpage;
//	public int invoice;
//	public String consignmentSuccessMessage;
//	public String tripsuccessMessage;
//	public String tripNumber;
//	public String lrvalue;
//	public String deliveryStatus;
//	public String dispatchConfirmationtext;
//	public PlannerLanePageObjects plannerpage;
//	public TripPage trippage;
//	public FTLchallanPage ftlchallanPage;
//    WebDriverWait wait;
//    public DispatchPage dispatchpage;
//    public RecordDeliveryPage recorddeliverypage;
//	public CreatePickUpRequestPage createpickupRequestpage;
//	public String PRsuccessMessage;
//    public String RefNo;
//    public String tripStatus;
//    public String Lrweight;
//    public String referenceNumber;
//
//
//    @Test(dataProvider = "MllConsignmentData", dataProviderClass = DataProviderManager.class)
//    public void LoginAndConsignmentCreationTest(Map<String, String> data) throws InterruptedException {
//
//        dashboardpage = new DashBoardPage(driver, logger);
//        consignmentpage = new ConsignmentPage(driver, logger);
//        bookingspage = new BookingsPage(driver, logger);
//        createpickupRequestpage = new CreatePickUpRequestPage(driver, logger);
//
//        dashboardpage.switchCompany(PropertiesFileReader.getProperty("Mll"));
//        ExtentTestManager.getTest().log(Status.INFO,   "<span style='color:green;'>Switched company to: " + PropertiesFileReader.getProperty("Mll") + "</span>");
//        Thread.sleep(4000);
//
//        dashboardpage.clickOnbookings();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Bookings");
//
//        bookingspage.clickOnConsignments();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Consignments");
//
//        consignmentpage.clickONCreateConsignment();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Consignment");
//
//        consignmentpage.selectConsignmentType(data.get("ConsignmentType"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignment Type: " + data.get("ConsignmentType"));
//        Thread.sleep(4000);
//
//        consignmentpage.selectRequestByforIB(data.get("RequestBy"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Request By: " + data.get("RequestBy"));
//        Thread.sleep(4000);
//
//        invoice = CommonUtils.generateSixDigitNumber();
//        consignmentpage.enterInvoiceInput(invoice);
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Invoice: <b><span style='color:green;'>" + invoice + "</span></b>");
//        Thread.sleep(4000);
//
//        consignmentpage.selectConsignor(data.get("ConsignorFacility"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignor Facility: " + data.get("ConsignorFacility"));
//        Thread.sleep(4000);
//
//        consignmentpage.selectConsignee(data.get("ConsigneeFacility"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignee Facility: " + data.get("ConsigneeFacility"));
//        Thread.sleep(4000);
//
//        // createpickupRequestpage.selectServiceforIB(data.get("service"));
//        createpickupRequestpage.selectUsingSelectClass(driver, data.get("service"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Service: " + data.get("service"));
//        Thread.sleep(4000);
//
//        createpickupRequestpage.selectVehicleForFTLflow(data.get("Vehicle"), data.get("Vehicle"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Vehicle: " + data.get("Vehicle"));
//
//        Lrweight=CommonUtils.getRandomWeightValue();
//
//        consignmentpage.enterLrWeight(Lrweight);
//
//        consignmentpage.selectDescription(data.get("Description"), data.get("Description"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Description: " + data.get("Description"));
//        Thread.sleep(4000);
//
//        referenceNumber=CommonUtils.generateReferenceNumber();
//
//        consignmentpage.enterreferenceInputbox(referenceNumber);
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Reference: " +referenceNumber);
//        Thread.sleep(4000);
//
//        createpickupRequestpage.enterUnits();
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Units");
//        Thread.sleep(4000);
//
//        consignmentpage.enterWeight(Lrweight);
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Random Weight");
//        Thread.sleep(4000);
//
//        consignmentpage.clickSubmitbtn();
//        ExtentTestManager.getTest().log(Status.INFO, "Clicked Submit Button");
//        Thread.sleep(4000);
//
//        dashboardpage.searchinputField(String.valueOf(invoice));
//        ExtentTestManager.getTest().log(Status.INFO, "Searched for Invoice: <b><span style='color:green;'>" + invoice + "</span></b>");
//
//        System.out.println("Invoice Number:==" + String.valueOf(invoice));
//
//        lrvalue = consignmentpage.getInboundLRNumber();
//        ExtentTestManager.getTest().log(Status.INFO, "Retrieved LR Number: <b><span style='color:green;'>" + lrvalue + "</span></b>");
//
//        System.out.println("LR Number is==" + lrvalue);
//
//        Assert.assertEquals(String.valueOf(invoice), consignmentpage.getProductInvoiceNumber());
//    }
//
//
//    @Test(dependsOnMethods = "LoginAndConsignmentCreationTest" ,dataProvider = "MllPlannerData", dataProviderClass = DataProviderManager.class)
//	public void createTripInPlannerLaneTest(Map<String, String> data) throws InterruptedException {
//
//		 dashboardpage = new DashBoardPage(driver,logger);
//	        plannerpage = new PlannerLanePageObjects(driver,logger);
//	        consignmentpage = new ConsignmentPage(driver,logger);
//	        trippage = new TripPage(driver,logger);
//
//	       // PTLPlannerData
//
//	        plannerpage.clickOnPlannerButton();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Planner button");
//
//	        plannerpage.selectDeliveryLane();
//	        ExtentTestManager.getTest().log(Status.INFO, "Selected Delivery Lane");
//
//	        plannerpage.selectShipper(data.get("Shipper"));
//	        ExtentTestManager.getTest().log(Status.INFO, "Selected Shipper: " + data.get("Shipper"));
//
//	      //  plannerpage.selectOrigin(data.get("origin"));
//	      //  ExtentTestManager.getTest().log(Status.INFO, "Selected Origin: " + data.get("origin"));
//
//	        plannerpage.searchForLrandCreateTripInPlannerLane(lrvalue);
//	        ExtentTestManager.getTest().log(Status.INFO, "Searched for LR and created trip in Planner Lane using LR: <b><span style='color:green;'>" + lrvalue + "</span></b>");
//
//	        plannerpage.clikOnCreateTripInPopup();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Create Trip in Popup");
//
//	        Thread.sleep(3000);
//
//	        dashboardpage.searchinputField(lrvalue);
//	        ExtentTestManager.getTest().log(Status.INFO, "Searched LR in search field: <b><span style='color:green;'>" + lrvalue + "</span></b>");
//
//	        String tripNumber = consignmentpage.getTripNumberText();
//	        ExtentTestManager.getTest().log(Status.INFO, "Retrieved Trip Number: <b><span style='color:green;'>" + tripNumber + "</span></b>");
//
//	        Assert.assertNotNull(tripNumber, "Trip number should not be null");
//	        Assert.assertFalse(tripNumber.isEmpty(), "Trip number should not be empty");
//	        Assert.assertTrue(tripNumber.matches("M\\d+"), "Trip number should start with 'M' followed by digits");
//
//	        consignmentpage.clickTripNumber();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Trip Number");
//	}
//
//    @Test(dependsOnMethods = "createTripInPlannerLaneTest",dataProvider = "MllChallanData",dataProviderClass = DataProviderManager.class )
//	public void createChallanForMLL_FTLtripTest(Map<String, String> data) throws InterruptedException {
//		    trippage = new TripPage(driver,logger);
//	        ftlchallanPage = new FTLchallanPage(driver,logger);
//
//	        driver.navigate().refresh();
//
//	        Thread.sleep(10000);
//
//	        trippage.clickOnEditVehicleCategory();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Edit Vehicle Category");
//
//	        trippage.selectVechileCatogory(data.get("vehicleCategory"));
//	        ExtentTestManager.getTest().log(Status.INFO, "Selected Vehicle Category: " + data.get("vehicleCategory"));
//
//	        Thread.sleep(10000);
//
//	        trippage.clickOntheChallan();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on the Challan");
//
//	        Thread.sleep(3000);
//
//	        ftlchallanPage.selectTransporter(data.get("Transporter"));
//	        ExtentTestManager.getTest().log(Status.INFO, "Selected Transporter: " + data.get("Transporter"));
//
//	        Thread.sleep(3000);
//
//	        ftlchallanPage.enterVehicleNumber(CommonUtils.generateRandomVehicleNumber());
//	        ExtentTestManager.getTest().log(Status.INFO, "Entered Vehicle Number: " +CommonUtils.generateRandomVehicleNumber());
//
//	        Thread.sleep(6000);
//
//	        ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));
//	        ExtentTestManager.getTest().log(Status.INFO, "Selected Driver Number: " + data.get("DriverNumber"));
//
//	        Thread.sleep(3000);
//
//	        ftlchallanPage.clickONSubmitButton();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit Button");
//	}
//
//    @Test(dependsOnMethods = "createChallanForMLL_FTLtripTest")
//	public void dispatchMLl_FTLTripTest() throws InterruptedException {
//
//		 dispatchpage = new DispatchPage(driver,logger);
//
//	        Thread.sleep(10000);
//	        ExtentTestManager.getTest().log(Status.INFO, "Retrieved Trip Number: <b><span style='color:green;'>" +  driver.getTitle() + "</span></b>");
//
//	        driver.navigate().refresh();
//	        Thread.sleep(6000);
//
//	        dispatchpage. clickonConfirmToDispatch();
//	        Thread.sleep(10000);
//	        driver.navigate().refresh();
//
//	        dispatchpage.clickOnDispatchButton();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Button");
//	        Thread.sleep(6000);
//
//	        dispatchpage.enterReportedByText("Automation Test");
//	        ExtentTestManager.getTest().log(Status.INFO, "Entered Reported By text: Automation Test");
//
//	        dispatchpage.clickOnDispatchTripSubmitButton();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on Dispatch Trip Submit Button");
//	        Thread.sleep(6000);
//
//	        dispatchConfirmationtext = dispatchpage.getDispatchedText();
//	        ExtentTestManager.getTest().log(Status.INFO, "Dispatch confirmation text retrieved: " + dispatchConfirmationtext);
//
//	        Assert.assertTrue(
//	            dispatchConfirmationtext.contains("Dispatched"),
//	            "Dispatch confirmation text does not contain 'Dispatched'. Actual text: " + dispatchConfirmationtext
//	        );
//
//	}
//    @Test(dependsOnMethods = "dispatchMLl_FTLTripTest")
//    public void recordDeliveryForMLL_FTLTripTest() throws InterruptedException {
//
// 	   recorddeliverypage = new RecordDeliveryPage(driver,logger);
// 	   dashboardpage=new DashBoardPage(driver, logger);
//        Thread.sleep(8000);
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
//}
