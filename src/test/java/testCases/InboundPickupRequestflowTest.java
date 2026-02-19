//package testCases;
//
//import java.util.Map;
//
//import org.openqa.selenium.support.ui.WebDriverWait;
//import org.testng.Assert;
//import org.testng.annotations.Listeners;
//import org.testng.annotations.Test;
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
//
//public class InboundPickupRequestflowTest extends BaseTest {
//
//	public DashBoardPage dashboardpage;
//	public BookingsPage bookingspage;
//	public ConsignmentPage consignmentpage;
//	public int invoiceNumber;
//	public String consignmentSuccessMessage;
//	public String tripsuccessMessage;
//	public String tripNumber;
//	public String lrvalue;
//	public String deliveryStatus;
//	public String dispatchConfirmationtext;
//	public PlannerLanePageObjects plannerpage;
//	public TripPage trippage;
//	public FTLchallanPage ftlchallanPage;
//	WebDriverWait wait;
//	public DispatchPage dispatchpage;
//	public RecordDeliveryPage recorddeliverypage;
//	public CreatePickUpRequestPage createpickupRequestpage;
//	public String PRsuccessMessage;
//
//	@Test(dataProvider = "IBpickupRqData", dataProviderClass = DataProviderManager.class)
//	public void LoginINtoApplicationAndCreatePickUpRequestTest(Map<String, String> data) throws InterruptedException {
//
//		dashboardpage = new DashBoardPage(driver, logger);
//		consignmentpage = new ConsignmentPage(driver, logger);
//		bookingspage = new BookingsPage(driver, logger);
//		createpickupRequestpage = new CreatePickUpRequestPage(driver, logger);
//
//		dashboardpage.switchCompany(PropertiesFileReader.getProperty("inbound"));
//		CommonUtils.setZoom(driver, 80);
//		dashboardpage.clickOnbookings();
//		bookingspage.clickOnCreatePickupRequestButton();
//		createpickupRequestpage.selectRequestType(data.get("RequestType"));
//		createpickupRequestpage.selectShipper(data.get("shipper"));
//		createpickupRequestpage.selectConsignee(data.get("Consigneecode"), data.get("Consignee"));
//		createpickupRequestpage.selectConsignorcode(data.get("Consignorcode"), data.get("Consignor"));
//		createpickupRequestpage.selectService(data.get("Service"));
//		createpickupRequestpage.enterWeight();
//		createpickupRequestpage.selectDescription(data.get("Descriptiontext"), data.get("Description"));
//		Thread.sleep(3000);
//		createpickupRequestpage.enterUnits();
//		Thread.sleep(3000);
//		createpickupRequestpage.clickONCreateButton();
//		PRsuccessMessage = createpickupRequestpage.getSuccessMessage();
//		System.out.println(PRsuccessMessage);
//		Assert.assertTrue(createpickupRequestpage.successMessageisDisplayed());
//
//	}
//
//
//
//
//
//}
