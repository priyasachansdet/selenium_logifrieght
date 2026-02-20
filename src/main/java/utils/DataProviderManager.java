package utils;

import java.io.File;
import java.io.IOException;

import org.testng.annotations.DataProvider;

public class DataProviderManager {
	
	public static String manualPath = System.getProperty("user.dir") + File.separator + "testData" + File.separator + "OutboundLogifrieghtTestData.xlsx";
	
	public static String uploadpath = System.getProperty("user.dir") + File.separator + "testData" + File.separator + "uploadFilesTestData.xlsx";

	public static String pickupReqDataPath = System.getProperty("user.dir") + File.separator + "testData" + File.separator + "PickupRequestData.xlsx";
	
	public static String InBoundConsignmentDatapath = System.getProperty("user.dir") + File.separator + "testData" + File.separator + "InboundFTLConsignmentData.xlsx";

	public static String MllTestDataPath = System.getProperty("user.dir") + File.separator + "testData" + File.separator + "MlltestData.xlsx";

	public static String InboundPTLTestDataPath = System.getProperty("user.dir") + File.separator + "testData" + File.separator + "InboundPTLtestData.xlsx";

	
	
//DataProvider for Consignment Creation (ASOB)	
	
@DataProvider(name = "ConsignmentData")
public Object[][] getConsignmentTestData() throws IOException {
    return ExcelUtils.getTestData(manualPath, "OBconsignmentData");
}  

//Dataprovider for Mll pfizer consignment creaation (MLL pfizer)
@DataProvider(name = "pfizerConsignmentusingUpload")
public Object[][] getpfizerConsignmentDataforUpload() throws IOException {
    return ExcelUtils.getTestData(uploadpath, "pfizerConsignmentusingUpload");
} 


//Dataprovider for Planner Selection (ASOB)

@DataProvider(name="plannerData")
public Object[][] getPlannerSelectionData() throws IOException{
	
	return ExcelUtils.getTestData(manualPath, "plannerData");
}


//DataProvider for ChallanCreation (ASOB)
@DataProvider(name="challanData")
public Object[][] getChallanData() throws IOException{
	
	return ExcelUtils.getTestData(manualPath, "challanData");

}

//DataProvider Dropdown selection for ASOB Consignment creation
@DataProvider(name="AsobCCusingufData")
public Object[][] getASOBselectionData() throws IOException{
	
	return ExcelUtils.getTestData(uploadpath, "AsobCCusingufData");

}

	//DataProvider Dropdown selection for ASOB Pickup creation
	@DataProvider(name="AsobPCusingUfData")
	public Object[][] getASOBPickupselectionData() throws IOException{
		return ExcelUtils.getTestData(uploadpath, "AsobPickupCusingUfData");

	}

//Dataprovider for PickRequest Creation 

@DataProvider(name="IBpickupRqData")
public Object[][] getPickupRequestData() throws IOException{
	
	return ExcelUtils.getTestData(pickupReqDataPath, "IBpickupRqData");

}

//Inbound FTL Consignment DataProviders


@DataProvider(name="IBFTLconsignmentData")
public static Object[][] getIbConsignmentData() throws IOException{
	
	return ExcelUtils.getTestData(InBoundConsignmentDatapath, "IBFTLConsignmentData");

}

@DataProvider(name="FTLPlannerData")
public static Object[][] getFTLPlannerData() throws IOException{
	
	return ExcelUtils.getTestData(InBoundConsignmentDatapath, "FTLPlannerData");

}

@DataProvider(name="FTLChallanData")
public static Object[][] getFTLChallanData() throws IOException{
	
	return ExcelUtils.getTestData(InBoundConsignmentDatapath, "FTLChallanData");

}

//MLLDataProviders 

//for Consignment Creation
@DataProvider(name="MllConsignmentData")
public Object[][] getMLLConsignmentData() throws IOException{
	
	return ExcelUtils.getTestData(MllTestDataPath, "MllConsignmentData");

}
//for planner Selection
@DataProvider(name="MllPlannerData")
public Object[][] getMLLPlannerData() throws IOException{
	
	return ExcelUtils.getTestData(MllTestDataPath, "MllPlannerData");
}

//for Challan Creation
@DataProvider(name="MllChallanData")
public Object[][] getMLLChallanData() throws IOException{
	
	return ExcelUtils.getTestData(MllTestDataPath, "MllChallanData");
}

//DataProvider for InBoundPTL 


//PTL ConsignmentData
@DataProvider(name="IBPtlConsignmentData")
public Object[][] getPTLConsignmentData() throws IOException{
	return ExcelUtils.getTestData(InboundPTLTestDataPath, "IBPtlConsignmentData");

}

//PTLPlannerData
@DataProvider(name="IBptlPlannerData")
public Object[][] getPTLPlannerData() throws IOException{
	return ExcelUtils.getTestData(InboundPTLTestDataPath, "IBptlPlannerData");

}

//PTLChallanData
@DataProvider(name="IBPTLChallanData")
public Object[][] getPTLChallanData() throws IOException{
	return ExcelUtils.getTestData(InboundPTLTestDataPath, "IBPTLChallanData");

}

}
