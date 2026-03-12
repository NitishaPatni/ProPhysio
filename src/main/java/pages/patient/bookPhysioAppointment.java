package pages.patient;


import core.ButtonActions;
import core.scrollPage;
import helper.selectslot;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;


import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;


public class bookPhysioAppointment
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final scrollPage Scroller;
    private final ButtonActions buttonActions;

    private final By searchBar = By.className("android.widget.EditText");

    public bookPhysioAppointment(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.Scroller = new scrollPage(driver);
        this.buttonActions = new ButtonActions(driver);
    }

    // ---------- TAP HELPERS ----------
    private Sequence createTap(int x, int y)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        return tap;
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

    // ---------- SCROLL HELPERS ----------
    private WebElement getScrollContainer()
    {
        // This is EXACTLY the container in your XML
        return driver.findElement(By.className("android.widget.ScrollView"));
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

    // ---------- PHYSIO SELECTION ----------
    private boolean findAndClickPhysio(String name)
    {
        try
        {
            List<WebElement> allCards = driver.findElements(By.className("android.widget.ImageView"));
            for (WebElement card : allCards)
            {
                if (!card.isDisplayed()) continue;
                String uiName = Optional.ofNullable(card.getAttribute("content-desc"))
                        .map(d -> d.split("\n")[0].trim()).orElse("");
                System.out.println("CHECKING → UI Name: [" + uiName + "]  | JSON Name: [" + name + "]");
                if (uiName.equalsIgnoreCase(name))
                {
                    tapExact(card);
                    System.out.println("🎯 Physio EXACT MATCHED → " + uiName);
                    return true;
                }
            }
        } catch (Exception e)
        {
            System.out.println("Lookup error → " + e.getMessage());
        }
        return false;
    }

    //Step 1 - Select Physio Name
    public void selectPhysioAndContinue() throws Exception
    {
        String physioName = jsonReader.get(currentIndex, "physioName").trim(); // ✅ Correct key

        if (physioName.isEmpty())
            throw new Exception("❌ JSON name is empty, check JSON key!");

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

    // Step 2 - Click on Book Now button
    public void clickBookNow()
    {
        try
        {
            WebElement bookBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//android.widget.Button[@content-desc='Book Now' and @clickable='true']")));
            try
            {
                bookBtn.click();
                System.out.println("🟢 Clicked Book Now with normal click");
                return;
            } catch (Exception e1)
            {
                System.out.println("⚠ Normal click failed, fallback to tapExact");
            }
            tapExact(bookBtn);
            System.out.println("🟢 Clicked Book Now with tapExact()");
        } catch (Exception e)
        {
            System.out.println("❌ FAILED to click Book Now: " + e.getMessage());
            throw e;
        }
    }

    // Step 3 - Select Appointment Type
    public void selectAppointmentType() throws Exception
    {
        String typeFromJson = jsonReader.get(currentIndex, "appointmentType");

        if (typeFromJson == null || typeFromJson.trim().isEmpty())
            throw new Exception("appointmentType missing in JSON");
        String formatted = typeFromJson.equalsIgnoreCase("online") ? "Online" : "Offline";
        By typeBtn = By.xpath("//android.widget.Button[@content-desc='" + formatted + "' or @text='" + formatted + "']");
        WebElement Appbtn = wait.until(ExpectedConditions.elementToBeClickable(typeBtn));
        Appbtn.click();
        System.out.println("🟢 Appointment Type Selected: " + formatted);
    }

    //Main Flow
    public void completeAppointmentFlow(int index) throws Exception
    {
        selectslot slot = new selectslot(driver, index);
        try
        {
            selectPhysioAndContinue();
            Thread.sleep(600);
            clickBookNow();
            selectAppointmentType();

            // ✅ BUILD scheduleData map
            Map<String, Object> scheduleData = new HashMap<>();
            scheduleData.put("appointmentDate", jsonReader.get(index, "appointmentDate"));
            scheduleData.put("slotTime", jsonReader.get(index, "slotTime"));

            // ✅ LOAD schedule data into helper
            slot.loadScheduleData(scheduleData);

            // ✅ NOW safe to select slot
            slot.selectSlotAndContinue();

            buttonActions.clickConfirm();

            String physioName = jsonReader.get(currentIndex, "physioName");
            System.out.println("🎉 Appointment Booked with " + physioName + " Booked Successfully");
        } catch (Exception e)
        {
            System.out.println("\n⛔ BOOKING FAILED!");
            System.out.println("📢 ERROR MESSAGE → " + e.getMessage());
            throw new RuntimeException(e); // optional if you want the framework to mark it failed too
        }
    }
}









