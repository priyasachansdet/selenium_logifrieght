//package testCases;
//
//import java.io.IOException;
//import java.util.List;
//import java.util.Map;
//
//import org.testng.Assert;
//import org.testng.annotations.Test;
//
//import base.BaseTest;
//import configproperties.PropertiesFileReader;
//import pageobjects.DashBoardPage;
//import pageobjects.UploadPage;
//import utils.CommonUtils;
//import utils.DataProviderManager;
//import utils.ExcelUtils;
//
//public class ConsignmentCreationUsingUploadFile extends BaseTest {
//
//	public DashBoardPage dashboardpage;
//    public UploadPage uploadpage;
//    public String filepath;
//	@Test(dataProvider = "AsobCCusingufData", dataProviderClass = DataProviderManager.class)
//	public void uploadFileTest(Map<String, String> data) throws IOException, InterruptedException {
//
//	dashboardpage=new DashBoardPage(driver,logger);
//	uploadpage=new UploadPage(driver, logger);
//	dashboardpage.clickOnuploadFileIcon();
//	uploadpage.selectTransaction(data.get("Transaction"));
//	uploadpage.selectShipper(data.get("shipper"));
//	filepath=PropertiesFileReader.getProperty("upload.asob.consignments.creation.file.path");
//
//	// comment the below becuase utility method is updated as per remaing comapnies test
//	//ExcelUtils.updateExcel(filepath, filepath);
//	//List<String> invoices = ExcelUtils.getGeneratedInvoiceNumbers();
//	ExcelUtils.updateDeliveryAndInvoiceNumbersInPlace(filepath);
//	uploadpage.fileUpload(filepath);
//	uploadpage.clickUploadBtn();
//	uploadpage.clickONstatusButton();
//
//	String Intialstatus = uploadpage.getCompletedStatus();
//	System.out.println(Intialstatus);
//	Thread.sleep(5000);
//	if(!Intialstatus.equals("Completed")) {
//		CommonUtils.refreshUntilElementHasText(driver);
//	}
//	String status = uploadpage.getCompletedStatus();
//	Assert.assertEquals(status, "Completed", "Status mismatch");
//	boolean noError = uploadpage.handleErrorFileStatus();
//	Assert.assertTrue(noError, "Error file should be empty");
//}
//}