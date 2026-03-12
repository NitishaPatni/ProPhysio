package pages.patient;

import core.ButtonActions;
import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.awt.*;
import java.time.Duration;
import java.util.List;

public class myCareReport
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final scrollPage scroll;
    private final ButtonActions action;

    public myCareReport(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.scroll = new scrollPage(driver);
        this.action = new ButtonActions(driver);
    }

    private void waitForReportsScreenStable()
    {
        By anyReportCard = AppiumBy.className("android.view.View");

        wait.until(driver -> driver.findElements(anyReportCard).size() > 5);

        // Small buffer for Compose layout
        try { Thread.sleep(400); } catch (InterruptedException ignored) {}

        System.out.println("✅ Reports screen stable");
    }

    public void clickLatestReport()
    {
        By reportCard = AppiumBy.className("android.view.View");

        wait.until(driver -> driver.findElements(reportCard).size() > 0);

        WebElement firstReport = driver.findElements(reportCard).get(0);
        firstReport.click();

        System.out.println("✅ Clicked latest report");

        // 🔴 CRITICAL: allow UI to settle before any further command
        waitForReportScreenStable();
    }

    private void waitForReportScreenStable()
    {
        try
        {
            // Wait for ANY view on report screen to exist
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(driver -> driver.findElements(
                            AppiumBy.className("android.view.View")).size() > 3);

            Thread.sleep(600); // buffer for Compose transition
            System.out.println("✅ Report screen stable");
        }
        catch (Exception e)
        {
            System.out.println("⚠ Report screen stability wait skipped");
        }
    }

    private void clickReportByDate(String expectedTitle)
    {
        System.out.println("➡ Looking for report: " + expectedTitle);

        waitForReportsScreenStable();

        String dateOnly = expectedTitle.replaceAll(".*for ", "");
        int maxScrolls = 5;

        for (int i = 0; i <= maxScrolls; i++)
        {
            List<WebElement> reports = driver.findElements(
                    AppiumBy.xpath("//*[contains(@text,'" + dateOnly + "') or " +
                                    "contains(@content-desc,'" + dateOnly + "')]"));

            System.out.println("🔍 Found reports count: " + reports.size());

            if (!reports.isEmpty())
            {
                WebElement reportTitle = reports.get(0);
                reportTitle.click();

                System.out.println("✅ Clicked report: " + expectedTitle);
                waitForReportScreenStable();
                return;
            }

            scroll.scrollDown();
        }

        throw new RuntimeException("❌ Report not found: " + expectedTitle);
    }


    private void validateReportScreenOpened()
    {
        By reportHeader = AppiumBy.xpath("//*[contains(@text,'Report')]");

        wait.until(ExpectedConditions.presenceOfElementLocated(reportHeader));

        System.out.println("✅ Report screen opened");
    }

    public void completeMyCareReportflow(JSONObject flow)
    {
        String expectedReportName = jsonReader.get(currentIndex, "reportName");

        if (expectedReportName == null || expectedReportName.isBlank())
        {
            System.out.println("ℹ No report name provided, clicking latest report");
            clickLatestReport();
            validateReportScreenOpened();
            return;
        }

        clickReportByDate(expectedReportName);

    }
}
