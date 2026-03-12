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

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static core.baseTest.driver;

public class myCarePlan
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final scrollPage scroll;
    private final ButtonActions action;

    public myCarePlan(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.scroll = new scrollPage(driver);
        this.action = new ButtonActions(driver);
    }

    private void ensureOnPlanList()
    {
        if (!isOnPlanList())
        {
            safeBack();
        }
    }

    private void safeBack()
    {
        try
        {
            driver.navigate().back();
            Thread.sleep(800);
        }
        catch (Exception ignored) {}
    }

    private boolean isOnPlanList()
    {
        return !driver.findElements(AppiumBy.className("android.widget.ImageView")).isEmpty();
    }

    private boolean isRoutineDetailOpened()
    {
        return !driver.findElements(
                AppiumBy.xpath(
                        "//*[contains(@text,'Day') or " + "contains(@text,'Exercise') or " +
                                "contains(@text,'Completed')]")).isEmpty();
    }

    private void clickRoutineByName()
    {
        String routineName = utils.jsonReader.get(currentIndex, "routineName");

        System.out.println("➡ Looking for routine: " + routineName);

        List<WebElement> cards = driver.findElements(
                AppiumBy.className("android.widget.ImageView"));

        if (cards.isEmpty())
        {
            System.out.println("ℹ No routine cards found");
            return;
        }

        // ✅ If no routine name provided → click first (safe fallback)
        if (routineName == null || routineName.isBlank())
        {
            cards.get(0).click();
            System.out.println("✅ Routine clicked (default first)");
            return;
        }

        // 🔍 Try to match routine name near each card
        for (WebElement card : cards)
        {
            try
            {
                WebElement container = card.findElement(
                        By.xpath("./ancestor::android.view.View[1]"));

                String containerText = container.getText();

                if (containerText != null &&
                        containerText.toLowerCase().contains(routineName.toLowerCase()))
                {
                    card.click();
                    System.out.println("✅ Routine clicked: " + routineName);
                    return;
                }
            }
            catch (Exception ignored) {}
        }

        // ⚠ Fallback if name not matched
        cards.get(0).click();
        System.out.println("⚠ Routine name not matched, clicked first routine");
    }

    public void completeMyCarePlanflow(JSONObject flow)
    {
        clickRoutineByName();
    }
}
