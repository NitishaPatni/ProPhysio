package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager
{
    private static ExtentReports extent;

    public static ExtentReports getInstance()
    {
        if (extent == null)
        {
            createInstance("test-output/ExtentReport.html");
        }
        return extent;
    }

    public static ExtentReports createInstance(String filePath)
    {

        ExtentSparkReporter spark = new ExtentSparkReporter(filePath);
        spark.config().setReportName("Automation Test Report");
        spark.config().setDocumentTitle("Execution Report");

        extent = new ExtentReports();
        extent.attachReporter(spark);

        return extent;
    }
}
