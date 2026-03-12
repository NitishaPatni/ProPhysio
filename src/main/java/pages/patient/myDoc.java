package pages.patient;

import core.scrollPage;
import helper.chatPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class myDoc
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final bookPhysioAppointment appointment;
    private final historyPage history;
    private final chatPage message;
    private final recentActivities activity;
    private final scrollPage scroll;
    private final bookPhysioAppointment physio;

    public myDoc(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.appointment = new bookPhysioAppointment(driver, index);
       this.history = new historyPage(driver, index);
       this.message = new chatPage(driver, index);
       this.activity = new recentActivities(driver, index);
       this.scroll = new scrollPage(driver);
       this.physio = new bookPhysioAppointment(driver, index);
    }

    public void clickHistoryButton()
    {
        WebElement historyButton = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("History")));
        historyButton.click();
        System.out.println("Opened History Page");
    }

    public void clickMessageButton()
    {
        WebElement messageButton = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Message")));
        messageButton.click();
        System.out.println("Opened Message Page");
    }

    public void clickViewAllDoctors()
    {
        System.out.println("🔥 ENTERED clickViewAllDoctors()");


        // 1️⃣ Force scroll down multiple times (required for My Doc)
        for (int i = 0; i < 3; i++)
        {
            scroll.scrollDown();
        }

        System.out.println("🔍 Looking for View all");

        By viewAllLocator = AppiumBy.accessibilityId("View all");
        WebElement viewAll = wait.until(ExpectedConditions.elementToBeClickable(viewAllLocator));
        viewAll.click();

        System.out.println("🟢 Clicked View all button");
    }

    // ---------- PHYSIO SELECTION ----------

    // ---------- SCROLL HELPERS ----------
    private WebElement getScrollContainer()
    {
        // This is EXACTLY the container in your XML
        return driver.findElement(By.className("android.widget.ScrollView"));
    }

    private void tapExact(WebElement el)
    {
        int x = el.getRect().x + el.getRect().width / 2;
        int y = el.getRect().y + el.getRect().height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    private Sequence createSwipe(int startX, int startY, int endX, int endY, int duration)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(duration), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        return swipe;
    }

    private void performSwipe(Sequence swipe)
    {
        driver.perform(Collections.singletonList(swipe));
    }
    private boolean findAndClickPhysio(String name)
    {
        try
        {
            if (name == null || name.trim().isEmpty())
            {
                System.out.println("❌ JSON physio name is empty");
                return false;
            }

            String json = name.toLowerCase().replaceAll("\\s+", " ").trim();

            List<WebElement> allCards = driver.findElements(By.className("android.widget.ImageView"));

            for (WebElement card : allCards)
            {
                if (!card.isDisplayed()) continue;

                String desc = card.getAttribute("content-desc");
                if (desc == null || desc.trim().isEmpty()) continue;

                String uiName = desc.split("\n")[0].toLowerCase()
                        .replaceAll("\\s+", " ").trim();

                System.out.println("CHECKING → UI Name: [" + uiName + "] | JSON Name: [" + json + "]");

                if (uiName.contains(json))
                {
                    // safer tap
                    int x = card.getRect().x + card.getRect().width / 2;
                    int y = card.getRect().y + (int)(card.getRect().height * 0.65);

                    PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                    Sequence tap = new Sequence(finger, 1);
                    tap.addAction(finger.createPointerMove(Duration.ZERO,
                            PointerInput.Origin.viewport(), x, y));
                    tap.addAction(finger.createPointerDown(0));
                    tap.addAction(finger.createPointerUp(0));

                    driver.perform(Collections.singletonList(tap));

                    System.out.println("🎯 Physio MATCHED → " + uiName);
                    return true;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Lookup error → " + e.getMessage());
        }

        return false;
    }


    //Step 1 - Select Physio Name
    private void scrollDownList()
    {
        try
        {
            WebElement container = getScrollContainer();

            int startX = container.getLocation().getX() + container.getSize().getWidth() / 2;
            int startY = container.getLocation().getY() + (int) (container.getSize().getHeight() * 0.80);
            int endY = container.getLocation().getY() + (int) (container.getSize().getHeight() * 0.20);

            performSwipe(createSwipe(startX, startY, startX, endY, 500));
            System.out.println("↕ Scrolled DOWN Physio list");
        } catch (Exception e)
        {
            System.out.println("⚠ scrollDownList failed: " + e.getMessage());
        }
    }
    public void selectPhysioAndContinue(JSONObject flow) throws Exception
    {
        String physioName = flow.get("physioName") != null ? flow.get("physioName").toString().trim() : null;

        System.out.println("🔍 physioName from flow = " + physioName);

        if (physioName == null || physioName.isEmpty())
        {
            throw new Exception("❌ physioName missing in myDocFlow JSON");
        }

        System.out.println("👤 Selecting physio: " + physioName);

        boolean found = false;
        for (int i = 0; i < 15; i++)
        {
            if (findAndClickPhysio(physioName))
            {
                found = true;
                break;
            }
            scrollDownList();
            Thread.sleep(400);
        }
        if (!found)
          throw new Exception("❌ Physio NOT found → " + physioName);
    }

    private void waitForAllDoctorsPage()
    {
        System.out.println("⏳ Waiting for All Doctors page to load");

        // Any element UNIQUE to All Doctors page
        By doctorCard = By.className("android.widget.ImageView");

        wait.until(ExpectedConditions.presenceOfElementLocated(doctorCard));

        System.out.println("✅ All Doctors page loaded");
    }

    public void completeMyDocFlow()
    {
        JSONArray flows = jsonReader.getArray(currentIndex, "myDocFlows");

        if (flows == null || flows.isEmpty())
        {
            System.out.println("ℹ No My Doc flows to execute");
            return;
        }

        for (int i = 0; i < flows.size(); i++)
        {
            JSONObject flow = (JSONObject) flows.get(i);
            String action = flow.get("myDocAction").toString().trim().toLowerCase();

            System.out.println("➡ Executing My Doc flow [" + i + "]: " + action);

            switch (action)
            {
                case "history":
                    clickHistoryButton();
                    historyPage history = new historyPage(driver, currentIndex);
                    history.completeHistoryPageFlow(flow);
                    break;

                case "message" :
                case "chat" :
                    System.out.println("➡ Inside message case");
                    clickMessageButton();
                    message.executeChatFlow(flow);
                    break;

                case "recentactivity":
                    activity.completeActivitiesFlow(flow);
                    break;

                case "viewall" :
                case "ViewAll" :
                    clickViewAllDoctors();
                    waitForAllDoctorsPage();
                    try
                    {
                    selectPhysioAndContinue(flow);
                    } catch (Exception e)
                    {
                        throw new RuntimeException(e);
                    }
                    break;

                default:
                    throw new IllegalArgumentException("❌ Unknown MyDoc action: " + action);
            }
        }
    }
}


