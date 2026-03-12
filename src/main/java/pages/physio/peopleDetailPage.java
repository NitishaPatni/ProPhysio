package pages.physio;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;

public class peopleDetailPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final peopleSummaryTab summary;
    private final peoplePlantab plan;
    private final peopleProfileTab profile;

    public peopleDetailPage(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.summary = new peopleSummaryTab(driver, index);
        this.plan = new peoplePlantab(driver);
        this.profile = new peopleProfileTab(driver, index);
    }

    private final By peopleDetailTabs = AppiumBy.androidUIAutomator(
                         "new UiSelector().text(\"Summary\")");

    public void clickOnPlanTab()
    {
        System.out.println("➡ Opening people tab : plan");

        By planTab = AppiumBy.xpath("//*[contains(@text,'Plan') or contains(@content-desc,'Plan')]");

        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(planTab));
        tab.click();

        System.out.println("✅ Clicked Plan tab");
    }
    public void clickOnProfileTab()
    {
        System.out.println("➡ Opening profile tab : Profile");

        By profileTab = AppiumBy.xpath("//*[contains(@text,'Profile') or contains(@content-desc,'Profile')]");

        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(profileTab));
        tab.click();

        System.out.println("✅ Clicked Profile tab");
    }

    public void completePeopleDetailPageFlow()
    {
        // ✅ Step 1: Get MyPeopleFlow[index]
        JSONObject peopleFlow = (JSONObject) jsonReader.getArray(currentIndex, "MyPeopleFlow")
                        .get(currentIndex);

        // ✅ Step 2: Get patientDetailFlow from inside it
        JSONArray detailFlow = (JSONArray) peopleFlow.get("patientDetailFlow");
        if (detailFlow == null || detailFlow.isEmpty())
        {
            throw new RuntimeException("❌ patientDetailFlow is missing or empty");
        }

        // ✅ Step 3: Execute tabs
        for (int i = 0; i < detailFlow.size(); i++)
        {
            JSONObject step = (JSONObject) detailFlow.get(i);

            String tab = step.get("peopleTabAction").toString().trim().toLowerCase();
            System.out.println("➡ Executing People Detail Flow [" + i + "] : " + tab);

            switch (tab)
            {
                case "summary":
                    summary.completeSummaryTab();
                    break;

                case "plan":
                    clickOnPlanTab();
                    plan.completePlanTab();
                    break;

                case "profile":
                    clickOnProfileTab();
                    profile.completeProfileTab(currentIndex, step);
                    break;

                default:
                    throw new RuntimeException("❌ Unknown People tab: " + tab);
            }
        }
    }
}
