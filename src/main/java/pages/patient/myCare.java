package pages.patient;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.TouchAction;
import io.appium.java_client.touch.offset.PointOption;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import java.time.Duration;
import java.util.Map;

public class myCare
{

    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final myCareToday today;
    private final int currentIndex;
    private final myCarePlan plan;
    private final myCareReport reports;

    // Locators (Compose-safe: text based)
    protected final By myCareTitle = AppiumBy.xpath("//*[contains(@text,'My Care')]");
    protected final By todayTab   = AppiumBy.accessibilityId("Today\\nTab 1 of 3");
    protected final By planTab    = AppiumBy.accessibilityId("Plan\\nTab 2 of 3");
    protected final By reportsTab = AppiumBy.accessibilityId("Reports\\nTab 3 of 3");

    public myCare(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.today = new myCareToday(driver, index);
        this.currentIndex = index;
        this.plan = new myCarePlan(driver, index);
        this.reports = new myCareReport(driver, index);
    }

     public void openMyCarePlanTab()
    {
        System.out.println("➡ Opening My Care tab : plan");

        // 🔴 Locate Plan tab by text OR content-desc
        By planTab = AppiumBy.xpath(
                "//*[contains(@text,'Plan') or contains(@content-desc,'Plan')]");

        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(planTab));
        tab.click();

        System.out.println("✅ Clicked Plan tab");

    }

    public void openReportsTab()
    {
        System.out.println("➡ Opening My Care tab : Reports");

        // 🔴 Locate Plan tab by text OR content-desc
        By planTab = AppiumBy.xpath(
                "//*[contains(@text,'Reports') or contains(@content-desc,'Reports')]");

        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(planTab));
        tab.click();

        System.out.println("✅ Clicked Reports tab");  // Plan → Reports
    }

    public void completeMyCareFlow()
    {
        JSONArray flows = jsonReader.getArray(currentIndex, "myCareFlows");

        if (flows.isEmpty())
        {
            throw new RuntimeException("❌ myCareFlows array is missing or empty");
        }

        for (int i = 0; i < flows.size(); i++)
        {
            JSONObject flow = (JSONObject) flows.get(i);

            String tab = flow.get("myCareTab").toString().trim().toLowerCase();
            System.out.println("➡ Executing My Care flow [" + i + "] : " + tab);

            switch (tab)
            {
                case "today":
                    try
                    {
                        today.completeMyCareTodayflow(flow);
                    } catch (Exception e)
                    {
                        throw new RuntimeException(e);
                    }
                    break;

                case "plan":
                    openMyCarePlanTab();
                    plan.completeMyCarePlanflow(flow);
                    break;

                case "reports":
                    openReportsTab();
                    reports.completeMyCareReportflow(flow);
                    break;

                default:
                    throw new RuntimeException("❌ Unknown My Care tab: " + tab);
            }
        }
    }

}
