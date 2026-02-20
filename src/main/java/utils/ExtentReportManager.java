package utils;

import java.awt.Desktop;
import java.io.File;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import configproperties.PropertiesFileReader;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import base.DriverInitialization;

public class ExtentReportManager implements ITestListener, ISuiteListener {

    private static ExtentReports report;
    private static ExtentSparkReporter sparkReporter;
    private static String reportName;
    private WebDriver driver;
    private static ExtentReportManager instance;

    private static Map<String, ExtentTest> parentTests = new HashMap<>();

    public static ExtentReportManager getInstance() {
        if (instance == null) {
            instance = new ExtentReportManager();
        }
        return instance;
    }
    
    
  

    @Override
    public void onStart(ISuite suite) {
        if (report == null) {
            String timestamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
            reportName = "Logifrieght Test--" + timestamp + ".html";

            String reportPath = System.getProperty("user.dir") + File.separator + "TestExecutionReports" + File.separator + reportName;
            sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setDocumentTitle("Logifrieght Automation TestReport");
            sparkReporter.config().setReportName("Logifrieght Automation TestReport");
            sparkReporter.config().setTheme(Theme.STANDARD);

            report = new ExtentReports();
            report.attachReporter(sparkReporter);

            report.setSystemInfo("Application", "LogiFrieght");
            report.setSystemInfo("Environment", "QA");
            report.setSystemInfo("User", System.getProperty("user.name") + " " + PropertiesFileReader.getProperty("email.username"));
        }
    }

    //Entire Test class
    @Override
    public void onStart(ITestContext context) {
        Class<?> testClass = context.getAllTestMethods()[0].getRealClass();
        String moduleName = testClass.getSimpleName(); 

        try {
            Field moduleField = testClass.getField("MODULE_NAME");
            moduleName = (String) moduleField.get(null);  
        } catch (NoSuchFieldException | IllegalAccessException e) {
            System.err.println("MODULE_NAME field not found in " + testClass.getName() + ", using class name as module");
        }

        String testName = context.getName();
        ExtentTest parent = report.createTest("Module: " + moduleName);
        parentTests.put(testName, parent);

        report.setSystemInfo("Module", moduleName);
    }


    // Called for each test method start in class
    @Override
    public void onTestStart(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        String testName = result.getTestContext().getName();

        ExtentTest parent = parentTests.get(testName);
        if (parent != null) {
            ExtentTest child = parent.createNode(methodName);
            ExtentTestManager.setTest(child);
        } else {
            ExtentTest test = report.createTest(methodName);
            ExtentTestManager.setTest(test);
        }

    }

    
    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "<b><span style='color:green;'>" + result.getMethod().getMethodName() + " executed successfully.</span></b>");
        } else {
            System.err.println("ExtentTest is null in onTestSuccess for: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test == null) {
            System.err.println("ExtentTest is null in onTestFailure for: " + result.getMethod().getMethodName());
            return;
        }

        test.log(Status.FAIL, "Test Failed: " + result.getMethod().getMethodName());
        test.log(Status.INFO, result.getThrowable() != null ? result.getThrowable().getMessage() : "No exception message.");

        try {
            WebDriver driver = DriverInitialization.getDriver();  

            String screenshotPath = CommonUtils.captureScreenshot(driver, result.getMethod().getMethodName());
            if (screenshotPath != null) {
                test.addScreenCaptureFromPath(screenshotPath);
            } else {
                test.log(Status.WARNING, "Screenshot path is null. Screenshot not attached.");
            }
        } catch (Exception e) {
            test.log(Status.WARNING, "Screenshot capture failed: " + e.getMessage());
        }
    }



    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test Skipped: " + result.getMethod().getMethodName());
            if (result.getThrowable() != null) {
                test.log(Status.INFO, result.getThrowable().getMessage());
            }
        } else {
            System.err.println("ExtentTest is null in onTestSkipped for: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (report != null) {
            report.flush();
            try {
                File reportFile = new File(System.getProperty("user.dir") + File.separator + "TestExecutionReports" + File.separator + reportName);
                // Optionally open the report automatically
                if (Desktop.isDesktopSupported()) {
                   Desktop.getDesktop().browse(reportFile.toURI());
               }
            } catch (Exception e) {
                System.err.println("Failed to open report: " + e.getMessage());
            }
        }
    }

    public static String getReportFilePath() {
        return System.getProperty("user.dir") + File.separator + "TestExecutionReports" + File.separator + reportName;
    }
    
    
    public ExtentReports getExtentReports() {
        if (report == null) {
            // initialize report same as onStart(ISuite)
            String timestamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
            reportName = "Logifrieght Test--" + timestamp + ".html";

            String reportPath = System.getProperty("user.dir") + File.separator + "TestExecutionReports" + File.separator + reportName;
            sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setDocumentTitle("Logifrieght Automation TestReport");
            sparkReporter.config().setReportName("Logifrieght Automation TestReport");
            sparkReporter.config().setTheme(Theme.STANDARD);

            report = new ExtentReports();
            report.attachReporter(sparkReporter);

            report.setSystemInfo("Application", "LogiFrieght");
            report.setSystemInfo("Environment", "QA");
            report.setSystemInfo("User", System.getProperty("user.name") + " - P.Rakesh");
        }
        return report;
    }

}
