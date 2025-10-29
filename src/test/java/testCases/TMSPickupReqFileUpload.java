package testCases;

import base.BaseTest;
import com.aventstack.extentreports.Status;
import configproperties.PropertiesFileReader;
import org.apache.poi.ss.formula.functions.T;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.DashBoardPage;
import pageobjects.UploadPage;
import utils.CommonUtils;
import utils.DataProviderManager;
import utils.ExcelUtils;
import utils.ExtentTestManager;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class TMSPickupReqFileUpload extends BaseTest {

    public DashBoardPage dashboardpage;
    public UploadPage uploadpage;
    public String filepath;
    @Test(dataProvider = "AsobPCusingUfData", dataProviderClass = DataProviderManager.class)
    public void uploadFileTest(Map<String, String> data) throws IOException, InterruptedException {
        dashboardpage=new DashBoardPage(driver,logger);
        dashboardpage.switchCompany(PropertiesFileReader.getProperty("outbound"));
       // ExtentTestManager.getTest().log(Status.INFO, "Switched company to: " + PropertiesFileReader.getProperty("outbound"));
        Thread.sleep(4000);
        uploadpage=new UploadPage(driver, logger);
        dashboardpage.clickOnuploadFileIcon();
        uploadpage.selectTransaction(data.get("Transaction"));
        Thread.sleep(2000);
        uploadpage.selectShipper(data.get("shipper"));
        Thread.sleep(2000);
        filepath=PropertiesFileReader.getProperty("upload.Create_Pickup.file.path");
        Thread.sleep(5000);
//        ExcelUtils.updateExcel(filepath, filepath);
//        List<String> invoices = ExcelUtils.getGeneratedInvoiceNumbers();

        uploadpage.fileUpload(filepath);
        Thread.sleep(2000);
        uploadpage.clickUploadBtn();
        uploadpage.validateUploadResult();
//        uploadpage.clickONstatusButton();

        String Intialstatus = uploadpage.getCompletedStatus();
        System.out.println(Intialstatus);
        Thread.sleep(5000);
        if(!Intialstatus.equals("Completed")) {
            CommonUtils.refreshPageNTimes(driver, 3);
        }
        String status = uploadpage.getCompletedStatus();
        Assert.assertEquals(status, "Completed", "Status mismatch");
        boolean noError = uploadpage.handleErrorFileStatus();
        Assert.assertTrue(noError, "Error file should be empty");
    }
}