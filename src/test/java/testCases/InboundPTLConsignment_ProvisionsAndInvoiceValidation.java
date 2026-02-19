//package testCases;
//
//import java.util.Map;
//
//import org.openqa.selenium.support.ui.WebDriverWait;
//import org.testng.Assert;
//import org.testng.annotations.Listeners;
//import org.testng.annotations.Test;
//
//import com.aventstack.extentreports.ExtentTest;
//import com.aventstack.extentreports.Status;
//
//import base.BaseTest;
//import configproperties.PropertiesFileReader;
//import pageobjects.BookingsPage;
//import pageobjects.ConsignmentPage;
//import pageobjects.CreatePickUpRequestPage;
//import pageobjects.DashBoardPage;
//import pageobjects.DispatchPage;
//import pageobjects.EditChargesPage;
//import pageobjects.FTLchallanPage;
//import pageobjects.LRpage;
//import pageobjects.LrInvoicePage;
//import pageobjects.PlannerLanePageObjects;
//import pageobjects.PtlChallanPage;
//import pageobjects.RecordDeliveryPage;
//import pageobjects.TripPage;
//import utils.CommonUtils;
//import utils.DataProviderManager;
//import utils.ExtentReportManager;
//import utils.ExtentTestManager;
//
//@Listeners(ExtentReportManager.class)
//public class InboundPTLConsignment_ProvisionsAndInvoiceValidation extends BaseTest{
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
//	public String TotalfreightCharge;
//	public String dispatchConfirmationtext;
//	public String TotalrecivableBalance;
//	public String SAPprovisionText;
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
//	public EditChargesPage editchargePage;
//	public LRpage lrpage;
//    public LrInvoicePage lrInvoicepage;
//    ExtentTest test;
//    public String invoiceTotalAmount;
//    public String summaryBalanceRecivable;
//    public String invoiceSubmittedStatus;
//    public String billingLifeCyclevalue;
//    public PtlChallanPage ptlchallanpage;
//
//    @Test(dataProvider = "IBPtlConsignmentData", dataProviderClass = DataProviderManager.class)
//    public void LoginAndConsignmentCreation(Map<String, String> data) throws InterruptedException {
//
//        dashboardpage = new DashBoardPage(driver, logger);
//        consignmentpage = new ConsignmentPage(driver, logger);
//        bookingspage = new BookingsPage(driver, logger);
//        createpickupRequestpage = new CreatePickUpRequestPage(driver, logger);
//
//        dashboardpage.switchCompany(PropertiesFileReader.getProperty("inbound"));
//        ExtentTestManager.getTest().log(Status.INFO, "Switched company to: <b><span style='color:green;'>" + PropertiesFileReader.getProperty("inbound") + "</span></b>");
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
//        consignmentpage.selectConsignee(data.get("ConsigneeFacility"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignee Facility: " + data.get("ConsigneeFacility"));
//        Thread.sleep(4000);
//
//        consignmentpage.selectConsignor(data.get("ConsignorFacility"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Consignor Facility: " + data.get("ConsignorFacility"));
//        Thread.sleep(4000);
//
//        // createpickupRequestpage.selectServiceforIB(data.get("service"));
//        createpickupRequestpage.selectUsingSelectClass(driver, data.get("service"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Service: " + data.get("service"));
//        Thread.sleep(4000);
//
//      //  createpickupRequestpage.selectVehicleForFTLflow(data.get("Vehicle"), data.get("Vehicle"));
//       // ExtentTestManager.getTest().log(Status.INFO, "Selected Vehicle: " + data.get("Vehicle"));
//
//        consignmentpage.selectDescription(data.get("Description"), data.get("Description"));
//        ExtentTestManager.getTest().log(Status.INFO, "Selected Description: " + data.get("Description"));
//        Thread.sleep(4000);
//
//        consignmentpage.enterreferenceInputbox(data.get("Reference"));
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Reference: " + data.get("Reference"));
//        Thread.sleep(4000);
//
//        createpickupRequestpage.enterUnits();
//        ExtentTestManager.getTest().log(Status.INFO, "Entered Units");
//        Thread.sleep(4000);
//
//        consignmentpage.enterWeight(CommonUtils.getRandomWeightValue());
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
//        Thread.sleep(4000);
//
//
//     // Assert that Edit Charges has a non-zero value and navigation was successful
//        boolean isRatesPresent = dashboardpage.clickOnEditChargesButtonAndGetRatesOfLr();
//        Assert.assertTrue(isRatesPresent, "Expected non-zero balance in LR Edit Charges but found 0.00 or encountered an error.");
//        ExtentTestManager.getTest().log(Status.PASS, "<span style='color:green;'>Rates are present in LR Edit Charges.</span>");
//        System.out.println("Rates are having in LR");
//
//    }
//
//
//	@Test(dataProvider = "IBptlPlannerData",dataProviderClass = DataProviderManager.class )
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
//	        plannerpage.selectShipper(data.get("shipper"));
//	        ExtentTestManager.getTest().log(Status.INFO, "Selected Shipper: " + data.get("shipper"));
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
//	        tripNumber = consignmentpage.getTripNumberText();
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
//	@Test(dependsOnMethods = "createTripInPlannerLaneTest",dataProvider = "IBPTLChallanData",dataProviderClass = DataProviderManager.class )
//	public void createChallanForPTLtrip(Map<String, String> data) throws InterruptedException {
//		 trippage = new TripPage(driver,logger);
//	        ftlchallanPage = new FTLchallanPage(driver,logger);
//	        ptlchallanpage = new PtlChallanPage(driver,logger);
//	        driver.navigate().refresh();
//
//	        Thread.sleep(10000);
//
//	        trippage.clickOntheChallan();
//	        ExtentTestManager.getTest().log(Status.INFO, "Clicked on the Challan");
//
//	        Thread.sleep(3000);
//	        ptlchallanpage.selectTransporter(data.get("Transporter"), data.get("ExpectedTransporter"));
//
//
//	        ptlchallanpage.enterVHCLr(CommonUtils.generateRandomSixDigitNumber());
//
//	        ptlchallanpage.clickOnSubmitButton();
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//			/*
//			 * ftlchallanPage.selectTransporter(data.get("Transporter"));
//			 * ExtentTestManager.getTest().log(Status.INFO, "Selected Transporter: " +
//			 * data.get("Transporter"));
//			 *
//			 * Thread.sleep(3000);
//			 *
//			 * ftlchallanPage.enterVehicleNumber(CommonUtils.generateRandomVehicleNumber());
//			 * ExtentTestManager.getTest().log(Status.INFO, "Entered Vehicle Number: " +
//			 * data.get("vehicleNo"));
//			 *
//			 * Thread.sleep(6000);
//			 *
//			 * ftlchallanPage.selectDriverNumber(data.get("DriverNumber"));
//			 * ExtentTestManager.getTest().log(Status.INFO, "Selected Driver Number: " +
//			 * data.get("DriverNumber"));
//			 *
//			 * Thread.sleep(3000);
//			 *
//			 * ftlchallanPage.clickONSubmitButton();
//			 * ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit Button");
//			 */
//	}
//
//	@Test(dependsOnMethods = "createChallanForPTLtrip")
//	public void dispatchPTLTrip() throws InterruptedException {
//
//		 dispatchpage = new DispatchPage(driver,logger);
//
//	        Thread.sleep(10000);
//
//	        dispatchpage. clickonConfirmToDispatch();
//	        Thread.sleep(10000);
//	        driver.navigate().refresh();
//
//	        dispatchpage.clickingOnDispatchButton();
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
//	        ExtentTestManager.getTest().log(Status.INFO, "Dispatch confirmation text retrieved: <b><span style='color:green;'>" + dispatchConfirmationtext + "</span></b>");
//
//	        Assert.assertTrue(
//	            dispatchConfirmationtext.contains("Dispatched"),
//	            "Dispatch confirmation text does not contain 'Dispatched'. Actual text: " + dispatchConfirmationtext
//	        );
//
//
//
//	}
//      @Test(dependsOnMethods = "dispatchPTLTrip")
//	        public void FtlRecordDeleiveryTest() throws InterruptedException {
//
//	     	   recorddeliverypage = new RecordDeliveryPage(driver,logger);
//	     	   dashboardpage=new DashBoardPage(driver, logger);
//	            Thread.sleep(8000);
//	            driver.navigate().refresh();
//	            recorddeliverypage.clickOnRecordDeliveryButton();
//	            ExtentTestManager.getTest().log(Status.INFO, "Clicked on Record Delivery button");
//	            Thread.sleep(3000);
//	            recorddeliverypage.updateDeliveryTimeByTwoMinutes();
//	            ExtentTestManager.getTest().log(Status.INFO, "Updated delivery time by two minutes");
//
//	            Thread.sleep(4000);
//
//	            recorddeliverypage.selectCheckBox();
//	            ExtentTestManager.getTest().log(Status.INFO, "Selected the checkbox");
//
//	            Thread.sleep(4000);
//
//	            recorddeliverypage.clickOnSubmitButton();
//	            ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit button");
//	            Assert.assertTrue(recorddeliverypage.isConsignmentDelivered(driver), "Consignment is not delivered.");
//
//	            deliveryStatus = recorddeliverypage.getStatusText() ;
//	            ExtentTestManager.getTest().log(Status.INFO, "Delivery status text: " + deliveryStatus);
//
//	            tripStatus=recorddeliverypage.getTripColsedText();
//	            ExtentTestManager.getTest().log(Status.INFO, "Trip status text: " + tripStatus);
//
//	            Assert.assertTrue(tripStatus.contains("Closed"), "Trip status does not contain 'Closed'");
//
//	        }
//
//         @Test(dependsOnMethods = "FtlRecordDeleiveryTest")
//         public void validate_ProvisionsTest() throws InterruptedException {
//             dashboardpage = new DashBoardPage(driver, logger);
//             editchargePage = new EditChargesPage(driver, logger);
//             lrpage = new LRpage(driver, logger);
//
//             Thread.sleep(4000);
//             dashboardpage.searchinputField(lrvalue);
//             ExtentTestManager.getTest().log(Status.INFO, "Searched input field with lrvalue: " + lrvalue);
//             Thread.sleep(4000);
//
//             lrpage.clickOnEditCharges();
//             ExtentTestManager.getTest().log(Status.INFO, "Clicked on Edit Charges");
//             Thread.sleep(4000);
//
//             CommonUtils.scrollToBottom(driver);
//
//             TotalfreightCharge = editchargePage.getTotalFreight();
//             ExtentTestManager.getTest().log(Status.INFO, "<span style='color:green;'>Total freight Charge: " + TotalfreightCharge + "</span>");
//             Thread.sleep(4000);
//
//             TotalrecivableBalance = editchargePage.gettotal_balance_receivable_visible();
//             ExtentTestManager.getTest().log(Status.INFO, "<span style='color:green;'>Total Receivable Balance: " + TotalrecivableBalance + "</span>");
//             Thread.sleep(4000);
//
//             editchargePage.clickOnProvisionsLink();
//             ExtentTestManager.getTest().log(Status.INFO, "Clicked on Provisions link");
//             Thread.sleep(4000);
//
//             editchargePage.validateProvisions(lrvalue, 240, 10);
//             ExtentTestManager.getTest().log(Status.INFO, "Validated provisions with timeout 150 seconds and refresh interval 5 seconds");
//             Thread.sleep(4000);
//
//             SAPprovisionText = editchargePage.getSapProvisionText();
//             ExtentTestManager.getTest().log(Status.INFO, "SAP provision Text: " + SAPprovisionText);
//             System.out.println("SAP provision Text :" + SAPprovisionText);
//
//             ExtentTestManager.getTest().log(Status.INFO, "<span style='color:green;'>Asserting SAP provision text contains: " + SAPprovisionText + "</span>");
//             Assert.assertTrue(SAPprovisionText.contains("SAP -> Received DOC_NUM:"),
//                 "Expected SAP DOC_NUM message not found. Actual: " + SAPprovisionText);
//
//         }
//         @Test(dependsOnMethods = "validate_ProvisionsTest")
//         public void invoiceValidations() {
//             editchargePage = new EditChargesPage(driver, logger);
//             lrInvoicepage = new LrInvoicePage(driver, logger);
//
//             CommonUtils.switchToParentWindow(driver, parentWindow);
//
//             driver.navigate().refresh();
//
//             editchargePage.clickOnTheInvoiceLink();
//             ExtentTestManager.getTest().log(Status.INFO, "Clicked on the Invoice link");
//
//             invoiceTotalAmount = lrInvoicepage.getTotalAmountByLRFromInvoice(lrvalue);
//             ExtentTestManager.getTest().log(Status.INFO, "Fetched Invoice Total Amount for LR: " + lrvalue + " → " + invoiceTotalAmount);
//
//             summaryBalanceRecivable = lrInvoicepage.getInvoiceBalanceReceivableAmount(driver, 10);
//             ExtentTestManager.getTest().log(Status.INFO, "Fetched Summary Balance Receivable from Invoice Page: " + summaryBalanceRecivable);
//
//             double expected = Double.parseDouble(TotalrecivableBalance.replaceAll("[^0-9.]", "").trim());
//             double actual = Double.parseDouble(summaryBalanceRecivable.replaceAll("[^0-9.]", "").trim());
//
//
//             ExtentTestManager.getTest().log(Status.INFO, "<span style='color:green;'>Expected Balance (from Edit Charges): " + expected + "</span>");
//             ExtentTestManager.getTest().log(Status.INFO, "<span style='color:blue;'>Actual Balance (from Invoice Page): " + actual + "</span>");
//
//             Assert.assertEquals(actual, expected, 0.01, " Mismatch in Receivable Balance between summary and invoice table.");
//
//             ExtentTestManager.getTest().log(Status.PASS, "<span style='color:green;'> Receivable balances match as expected.</span>");
//
//
//             String billingLifeCyclevalue = lrInvoicepage.getTheBillingLifeCycle();
//             ExtentTestManager.getTest().log(Status.INFO, "Fetched Billing Cycle value: " + billingLifeCyclevalue);
//
//             if (billingLifeCyclevalue.contains("Monthly")) {
//                 ExtentTestManager.getTest().log(Status.INFO, "Billing Cycle contains 'Monthly', proceeding with invoice preparation.");
//
//                 CommonUtils.refreshUntilElementHasText(driver);
//
//                 lrInvoicepage.clickOnThePrepareInvoicebutton();
//                 ExtentTestManager.getTest().log(Status.INFO, "Clicked on the Prepare Invoice button.");
//
//                 if (CommonUtils.isAlertPresent(driver)) {
//                     ExtentTestManager.getTest().log(Status.INFO, "Alert detected after clicking Prepare Invoice button.");
//                     CommonUtils.acceptAlert(driver);
//                     ExtentTestManager.getTest().log(Status.INFO, "Accepted the alert.");
//                 } else {
//                     ExtentTestManager.getTest().log(Status.INFO, "No alert present after clicking Prepare Invoice button.");
//                 }
//
//                 lrInvoicepage.clickOnSubmitInvoiceAfterPrepare();
//                 ExtentTestManager.getTest().log(Status.INFO, "Clicked on Submit Invoice button after prepare.");
//
//                 lrInvoicepage.enterSubmitNote("Automation Testing");
//                 ExtentTestManager.getTest().log(Status.INFO, "Entered submit note: Automation Testing.");
//
//                 lrInvoicepage.submitInvoiceAfterSubmitNotes();
//                 ExtentTestManager.getTest().log(Status.INFO, "Submitted invoice after entering notes.");
//             }
//
//
//				/*
//				 * lrInvoicepage.clickOnTheEditInvoiceButton();
//				 *
//				 * ExtentTestManager.getTest().log(Status.INFO,
//				 * "Clicked on the Edit Invoice  button");
//				 *
//				 * CommonUtils.waitForLoaderToDisappear(driver, 10);
//				 *
//				 * lrInvoicepage.invoiceDateSelect();
//				 * ExtentTestManager.getTest().log(Status.INFO,
//				 * "Clicked on the Invoice current date for the submitting invoice");
//				 *
//				 *
//				 * lrInvoicepage.submitInvoiceAfterSubmitNotes();
//				 * ExtentTestManager.getTest().log(Status.INFO,
//				 * "Clicked on the Invoice submit button");
//				 *
//				 * CommonUtils.refreshPageNTimes(driver, 5);
//				 */
//
//             invoiceSubmittedStatus = lrInvoicepage.getInvoiceState();
//             ExtentTestManager.getTest().log(Status.INFO, "After submitting invoice, status is: " + invoiceSubmittedStatus);
//
//             try {
//                 Assert.assertEquals(invoiceSubmittedStatus, "Submitted");
//                 ExtentTestManager.getTest().log(Status.PASS,
//                     "<span style='color:green;'> Invoice status is correctly updated as: " + invoiceSubmittedStatus + "</span>");
//             } catch (AssertionError e) {
//                 ExtentTestManager.getTest().log(Status.FAIL,
//                     "<span style='color:red;'> Invoice status is not updated as 'Submitted'. Actual status: " + invoiceSubmittedStatus + " — Test Failed.</span>");
//                 throw e;
//             }
//
//             dashboardpage.clickOnLogoutButton();
//
//
//         }
//
//}