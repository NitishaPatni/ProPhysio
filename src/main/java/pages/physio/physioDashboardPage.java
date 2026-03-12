package pages.physio;

import helper.selectslot;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import org.json.simple.JSONArray;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ScreenshotManager;
import utils.jsonReader;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class physioDashboardPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final schedulepage schedule;
    private final int index;

    private final marketPlace market;
    private final selectslot slotHelper;
    private final peoplePage peoples;
    private final routinePage routine;

    private final By scheduleTab = AppiumBy.accessibilityId("Schedule\nTab 2 of 5");
    private final By physioIdentifier =
            MobileBy.AndroidUIAutomator("new UiSelector().descriptionContains(\"Home\")");
    private final By peopleTab = AppiumBy.accessibilityId("People\nTab 3 of 5");
    private final By routineTab = AppiumBy.accessibilityId("Routine\nTab 5 of 5");

    private final By marketPlace = By.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View[1]/android.widget.Button[1]");
    private final By toolbarBack = AppiumBy.accessibilityId("Back");

    public physioDashboardPage(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.schedule = new schedulepage(driver, i);
        this.index = i;

        this.market = new marketPlace(driver, i);
        this.slotHelper = new selectslot(driver, i);
        this.peoples = new peoplePage(driver, i);
        this.routine = new routinePage(driver, index);
    }

    public boolean isDisplayed()
    {
        try
        {
          // WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.visibilityOfElementLocated(physioIdentifier));
            System.out.println("✔ Physio dashboard detected!");
            return true;
        } catch (Exception e)
        {
            System.out.println("❌ Physio dashboard not detected");
            e.printStackTrace(); // temporarily, so you see the real cause
            return false;
        }
    }

    //Click schedule button
    public void clickOnScheduleBtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(scheduleTab));
        driver.findElement(scheduleTab).click();
        System.out.println("➡ Navigated to Schedule Page.");
    }

    public void clickonMarketPlacebtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(marketPlace));
        driver.findElement(marketPlace).click();
        System.out.println("➡ Navigated to Market Place Page.");
    }

    public void clickOnBackbtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(toolbarBack));
        driver.findElement(toolbarBack).click();
    }

    public void clickonPeopleBtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(peopleTab));
        driver.findElement(peopleTab).click();
        System.out.println("➡ Navigated to People Page.");
    }

    public void clickonRoutineBtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(routineTab));
        driver.findElement(routineTab).click();
        System.out.println("➡ Navigated to Routine Page.");
    }


    /* ================= SCHEDULE FLOW ================= */

    private void ScheduleFlow()
    {
        clickOnScheduleBtn();

        Map<String, Object> schedData = jsonReader.getObject(index, "schedule");

        schedule.completeScheduleFlow(index);
        System.out.println("✅ Schedule flow completed");
        clickOnBackbtn();
    }

    /* ================= MARKETPLACE FLOW ================= */

    private void MarketplaceFlow()
    {
        clickonMarketPlacebtn();

        Map<String, Object> marketData = jsonReader.getObject(index, "marketplace");
        if (marketData == null)
            throw new RuntimeException("❌ marketplace object missing in JSON");

        market.loadMarketData(marketData);
        try
        {
            market.completeMarketPlaceFlow();
        } catch (Exception e)
        {
            throw new RuntimeException(e);
        }
        System.out.println("✅ Marketplace flow completed");
        clickOnBackbtn();
        System.out.println("✅ Navigating back to Marketplace page");
        clickOnBackbtn();
    }

    /* ================= PEOPLE FLOW ================= */

    public void PeopleFlow()
    {
        clickonPeopleBtn();

        Map<String, Object> people = jsonReader.getObject(index, "People");
        peoples.completePeoplePageFlow();
    }

    /* ================= ROUTINE FLOW ================= */

    public void RoutineFLow()
    {
        clickonRoutineBtn();
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e)
        {
            e.printStackTrace();
        }
    }

    /* ================= HELPERS ================= */

    private List<String> parseActions(Object rawAction)
    {
        List<String> actions = new ArrayList<>();

        if (rawAction instanceof JSONArray arr)
        {
            for (Object o : arr)
                actions.add(o.toString().trim().toLowerCase());
        }
        else if (rawAction instanceof String s)
        {
            for (String part : s.split(","))
                actions.add(part.trim().toLowerCase());
        }
        return actions;
    }

    public void executeDashboardActions()
    {
        Object rawAction = jsonReader.getAny(index, "dashboardAction");

        List<String> actions = parseActions(rawAction);

        if (actions.isEmpty())
            throw new RuntimeException("No dashboardAction provided in JSON");

        for (String action : actions)
        {
            System.out.println("➡ Executing Physio Action: " + action);

            switch (action.toLowerCase())
            {
                case "marketplace" :
                    MarketplaceFlow();
                    break;

                case "schedule" :
                    ScheduleFlow();
                    break;

                case "people" :
                case "People" :
                    PeopleFlow();
                    break;

                case "routine" :
                case "Routine" :
                    RoutineFLow();
                    routine.completeRoutinePage();
                    break;

                default :
                        System.out.println("⚠ Unknown physio dashboard action: " + action);
            }
        }
    }

}
