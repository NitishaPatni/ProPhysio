package pages.physio;

import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.TouchAction;
import io.appium.java_client.touch.offset.PointOption;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

public class peoplePage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int index;
    private final addPeopleButton addbtn;
    private final scrollPage scroll;
    private final peopleDetailPage detail;

    private final By addButton = AppiumBy.xpath("//android.widget.Button");

    public peoplePage(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.index = i;
        this.addbtn = new addPeopleButton(driver, i);
        this.scroll = new scrollPage(driver);
        this.detail = new peopleDetailPage(driver, index);
    }

    public void clickonAddButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(addButton));
        driver.findElement(addButton).click();
        System.out.println("Adding new People Flow started");
    }

    public void clickOnPatientName(String patientName)
    {
        // Wait for list to appear
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.className("android.widget.Button")));
        boolean found = false;
        int maxScrolls = 6;

        for (int i = 0; i < maxScrolls; i++)
        {
            // Try to find element WITHOUT throwing
            List<WebElement> elements = driver.findElements(AppiumBy.androidUIAutomator(
                            "new UiSelector().descriptionContains(\"" + patientName + "\")"));
            if (!elements.isEmpty())
            {
                WebElement element = elements.get(0);

                // Tap using W3C Actions
                Rectangle rect = element.getRect();
                int centerX = rect.getX() + rect.getWidth() / 2;
                int centerY = rect.getY() + rect.getHeight() / 2;

                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence tap = new Sequence(finger, 1);

                tap.addAction(finger.createPointerMove(Duration.ZERO,
                        PointerInput.Origin.viewport(), centerX, centerY));
                tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(tap));

                System.out.println("✅ Clicked patient card: " + patientName);
                found = true;
                break;
            }
            // 🔽 Scroll down manually (Compose-safe)
            scroll.scrollDown();
        }
        if (!found)
        {
            throw new NoSuchElementException("❌ Patient not found after scrolling: " + patientName);
        }
    }

    private void waitForPeopleListToLoad()
    {
        // Wait until at least one patient card is visible
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.className("android.widget.Button")));

        // Small stability wait (UI settle)
        wait.until(driver ->
        {
            List<WebElement> cards = driver.findElements(AppiumBy.className("android.widget.Button"));
            return cards.size() > 0;
        });

        System.out.println("✅ People list loaded");
    }

    public void completePeoplePageFlow()
    {
        JSONArray flows = jsonReader.getArray(index, "MyPeopleFlow");

        if (flows == null  || flows.isEmpty())
        {
            throw new RuntimeException("❌ MyPeopleflow array is missing or empty");
        }

        for (int i = 0; i < flows.size(); i++)
        {
            JSONObject flow = (JSONObject) flows.get(i);

            Object actionObj = flow.get("peopleAction");
            if (actionObj == null)
                throw new RuntimeException("❌ peopleAction missing in MyPeopleFlow[" + i + "]");

            String tab = flow.get("peopleAction").toString().trim().toLowerCase();
            System.out.println("➡ Executing My People flow [" + i + "] : " + tab);

            switch(tab)
            {
                case "Add" :
                case "add" :
                    clickonAddButton();

                    // 🔥 PASS the nested array
                    JSONArray addPeopleFlow = (JSONArray) flow.get("addPeopleFlow");

                    if (addPeopleFlow == null || addPeopleFlow.isEmpty())
                        throw new RuntimeException("❌ addPeopleFlow missing for Add action");

                    addbtn.completeAddPeopleFlow(addPeopleFlow);
                    break;

                case "open" :
                case "Open" :
                    Object patientObj = flow.get("patientName");

                    if (patientObj == null)
                        throw new RuntimeException("❌ patientName missing for open action");

                    String patientName = patientObj.toString().trim();

                    clickOnPatientName(patientName);
                    detail.completePeopleDetailPageFlow();
                    break;

                default:
                    throw new RuntimeException("❌ Unknown people tab: " + tab);
            }
        }
    }
}
