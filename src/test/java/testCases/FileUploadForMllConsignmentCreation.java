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
//public class FileUploadForMllConsignmentCreation extends BaseTest {
//
//
//	public DashBoardPage dashboardpage;
//    public UploadPage uploadpage;
//    public String filepath;
//    public String FirstInvoice;
//	@Test(dataProvider = "pfizerConsignmentusingUpload", dataProviderClass = DataProviderManager.class)
//	public void pfizerLrCreationUsinguploadFileTest(Map<String, String> data) throws IOException, InterruptedException {
//
//		dashboardpage=new DashBoardPage(driver,logger);
//		uploadpage=new UploadPage(driver, logger);
//        dashboardpage.switchCompany(PropertiesFileReader.getProperty("Mll"));
//		dashboardpage.clickOnuploadFileIcon();
//		uploadpage.selectTransaction(data.get("Transaction"));
//		uploadpage.selectShipper(data.get("shipper"));
//		filepath=PropertiesFileReader.getProperty("upload.fizer.consignments.creation.file.path");
//		List<String> invoicenumbers=ExcelUtils.updateDeliveryAndInvoiceNumbersInPlace(filepath);
//		FirstInvoice=invoicenumbers.get(0);
//		System.out.println("FirstInvoice is ---"+FirstInvoice);
//		uploadpage.fileUpload(filepath);
//		uploadpage.clickUploadBtn();
//		uploadpage.clickONstatusButton();
//
//		String Intialstatus = uploadpage.getCompletedStatus();
//		System.out.println(Intialstatus);
//		Thread.sleep(5000);
//		if(!Intialstatus.equals("Completed")) {
//			CommonUtils.refreshUntilElementHasText(driver);
//		}
//		String status = uploadpage.getCompletedStatus();
//		Assert.assertEquals(status, "Completed", "Status mismatch");
//		boolean noError = uploadpage.handleErrorFileStatus();
//		Assert.assertTrue(noError, "Error file should be empty");
//	}
//
//}
