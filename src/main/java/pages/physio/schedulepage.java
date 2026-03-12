package pages.physio;

import core.ButtonActions;
import core.scrollPage;
import helper.selectslot;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

public class schedulepage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final scrollPage Scroller;
    private final ButtonActions buttonActions;
    private final physioRequestPage requestPage;

    public schedulepage(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.currentIndex = i;
        this.buttonActions = new ButtonActions(driver);
        this.Scroller = new scrollPage(driver);
        this.requestPage = new physioRequestPage(driver);
    }

    private Map<String, Object> scheduleData;

    public void loadScheduleData(Map<String, Object> data)
    {
        this.scheduleData = data;
    }

    // locators
    private final By addButton = By.xpath("//android.widget.Button");
    private final By searchBar = By.className("android.widget.EditText");
    private final By nextButton = By.xpath("//android.widget.Button[@content-desc='Next' or @text='Next']");

    // W3C pointer helpers
    private Sequence createTap(int x, int y)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        return tap;
    }

    private Sequence createSwipe(int startX, int startY, int endX, int endY, int durationMs)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(durationMs), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        return swipe;
    }

    private void performSequence(Sequence seq)
    {
        driver.perform(Collections.singletonList(seq));
    }

    private void tapExact(WebElement el)
    {
        int x = el.getLocation().getX() + el.getSize().getWidth() / 2;
        int y = el.getLocation().getY() + el.getSize().getHeight() / 2;
        performSequence(createTap(x, y));
    }

    private void tapAt(int x, int y)
    {
        performSequence(createTap(x, y));
    }

    private void swipeAbsolute(int sx, int sy, int ex, int ey, int ms)
    {
        performSequence(createSwipe(sx, sy, ex, ey, ms));
    }

    // Container helpers
    private WebElement getSlotsContainer()
    {
        // Based on your XML: the first scrollable android.view.View is the date/slot container.
        return driver.findElement(By.xpath("//android.view.View[@scrollable='true'][1]"));
    }

    private void scrollInsideContainerDown()
    {
        try
        {
            WebElement c = getSlotsContainer();
            int startX = c.getLocation().getX() + c.getSize().getWidth() / 2;
            int startY = c.getLocation().getY() + (int) (c.getSize().getHeight() * 0.78);
            int endY = c.getLocation().getY() + (int) (c.getSize().getHeight() * 0.22);
            swipeAbsolute(startX, startY, startX, endY, 350);
            System.out.println("↕ Inner container scrolled DOWN");
        } catch (Exception e)
        {
            System.out.println("⚠ scrollInsideContainerDown failed: " + e.getMessage());
        }
    }

    private void scrollInsideContainerUp()
    {
        try
        {
            WebElement c = getSlotsContainer();
            int startX = c.getLocation().getX() + c.getSize().getWidth() / 2;
            int startY = c.getLocation().getY() + (int) (c.getSize().getHeight() * 0.22);
            int endY = c.getLocation().getY() + (int) (c.getSize().getHeight() * 0.78);
            swipeAbsolute(startX, startY, startX, endY, 350);
            System.out.println("↕ Inner container scrolled UP");
        } catch (Exception e)
        {
            System.out.println("⚠ scrollInsideContainerUp failed: " + e.getMessage());
        }
    }

    private boolean didNavigatePastNext()
    {
        try
        {
            // If Next still exists on the screen, we did NOT navigate
            driver.findElement(AppiumBy.accessibilityId("Next"));
            return false;  // still on same page
        } catch (Exception e) {
            return true;   // Next not found → navigated to next page
        }
    }

    private void smallScrollToCenterElement(WebElement el)
    {
        try
        {
            Dimension size = driver.manage().window().getSize();
            int screenCenterY = size.height / 2;
            int elCenterY = el.getLocation().getY() + el.getSize().getHeight() / 2;
            int diff = elCenterY - screenCenterY;
            if (Math.abs(diff) < 30) return;

            WebElement c = getSlotsContainer();
            int startX = c.getLocation().getX() + c.getSize().getWidth() / 2;
            int startY = elCenterY;
            int endY = screenCenterY;
            swipeAbsolute(startX, startY, startX, endY, 300);
            System.out.println("↕ Aligned element to center inside container");
        } catch (Exception e)
        {
            System.out.println("⚠ smallScrollToCenterElement failed: " + e.getMessage());
        }
    }

    // Date formatter
    private String normalizeDate(String input) throws Exception
    {
        String[] formats = {"dd/MM/yy","dd-MM-yy","dd/MM/yyyy","dd-MM-yyyy",
                "dd MMM yyyy","dd MMM yy","yyyy-MM-dd"};
        LocalDate parsed = null;
        for (String f : formats)
        {
            try
            { parsed = LocalDate.parse(input, DateTimeFormatter.ofPattern(f));
                break;
            }
            catch (Exception ignored) {}
        }
        if (parsed == null) throw new Exception("Invalid date format: " + input);
        int day = parsed.getDayOfMonth();
        String suffix = (day >= 11 && day <= 13) ? "th" :
                (day % 10 == 1) ? "st" :
                        (day % 10 == 2) ? "nd" :
                                (day % 10 == 3) ? "rd" : "th";
        return day + suffix + " " + parsed.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " +
                parsed.getYear();
    }

    // Step 1 - Click On Add button
    private void clickAddButton() throws Exception
    {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addButton));
        btn.click();
        System.out.println("🟢 Add button clicked");
    }

    // Step 2 - Select Appointment Type
    private void selectAppointmentType() throws Exception
    {
        if (scheduleData == null) {
            throw new Exception("⚠ scheduleData not loaded. Call loadScheduleData() first.");
        }

        String typeFromJson = String.valueOf(scheduleData.get("appointmentType"));

        if (typeFromJson == null || typeFromJson.isEmpty())
            throw new Exception("appointmentType missing in schedule JSON");

        String formatted = typeFromJson.equalsIgnoreCase("online") ? "Online" : "Offline";

        By typeBtn = By.xpath("//android.widget.Button[@content-desc='" + formatted + "' or @text='" + formatted + "']");
        WebElement Appbtn = wait.until(ExpectedConditions.elementToBeClickable(typeBtn));
        Appbtn.click();

        System.out.println("🟢 Appointment Type Selected: " + formatted);
    }


    // Step 3 - Select Patient Name
    public void selectPatientAndContinue() throws Exception
    {
        String patientName = String.valueOf(scheduleData.get("patientName"));
        System.out.println("👤 Patient selection started");


        if (patientName != null && !patientName.trim().isEmpty())
        {
            WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBar));
            searchBox.clear();
            searchBox.sendKeys(patientName.trim());
            Thread.sleep(800);

            boolean found = false;
            for (int i = 0; i < 18 && !found; i++)
            {
                found = findAndClickPatient(patientName.trim());
                if (!found)
                {
                    // scroll inside container to reveal more patients if required
                    swipeScreenDown();
                    Thread.sleep(300);
                }
            }
            if (!found) throw new Exception("❌ Patient NOT found → " + patientName);
        } else
        {
            selectFirstAvailablePatient();
        }

        // Next reliably
        clickNextReliable();
    }

    private boolean findAndClickPatient(String name)
    {
        try
        {
            By locator = By.xpath("//android.widget.RadioButton[contains(@content-desc,'" + name + "') or contains(@text,'" + name + "')]");
            WebElement radio = wait.until(ExpectedConditions.elementToBeClickable(locator));
            tapExact(radio);
            Thread.sleep(350);
            if (!isPatientSelected(radio))
            {
                // small offset tap as fallback
                tapAt(radio.getLocation().getX() + 20, radio.getLocation().getY() + 20);
            }
            System.out.println("🟢 Patient selected: " + name);
            return true;
        } catch (Exception e)
        {
            return false;
        }
    }

    private void swipeScreenDown()
    {
        Dimension s = driver.manage().window().getSize();
        int centerX = s.width / 2;
        int startY  = (int)(s.height * 0.80);
        int endY    = (int)(s.height * 0.30);

        swipeAbsolute(centerX, startY, centerX, endY, 50);
        System.out.println("📜 Patient screen swiped DOWN");
    }

    private void selectFirstAvailablePatient() throws Exception
    {
        List<WebElement> radios = driver.findElements(AppiumBy.className("android.widget.RadioButton"));
        if (!radios.isEmpty()) {
            tapExact(radios.get(0));
            Thread.sleep(300);
            System.out.println("🟢 Default patient selected");
        } else
        {
            throw new Exception("❌ No patient available to select");
        }
    }

    private boolean isPatientSelected(WebElement radio)
    {
        try
        {
            return "true".equalsIgnoreCase(radio.getAttribute("checked"));
        }
        catch (Exception e)
        {
            return false;
        }
    }

    // Reliable Next click (finds visible Next and taps it)
    private void clickNextReliable() throws Exception
    {
        By locator = AppiumBy.accessibilityId("Next");
        WebElement nextBtn = null;

        for (int attempt = 0; attempt < 8; attempt++)
        {
            try
            {
                List<WebElement> all = driver.findElements(locator);
                for (int i = all.size() - 1; i >= 0; i--)
                {
                    WebElement cand = all.get(i);
                    if (cand.isDisplayed()) { nextBtn = cand;
                        break;
                    }
                }
                if (nextBtn != null) break;
            } catch (Exception ignored) {}
            // bring Next into view by scrolling container a bit
            try
            {
                Scroller.scrollDown();
            } catch (Exception ignored)
            {
                scrollInsideContainerDown();
            }
            Thread.sleep(250);
        }
        if (nextBtn == null) throw new Exception("❌ Next button not found after scrolling");

        // ensure fully visible in screen bounds
        for (int i = 0; i < 4; i++)
        {
            if (isElementFullyVisible(nextBtn)) break;
            try
            {
                Scroller.scrollDown();
            } catch (Exception ignored)
            {
                scrollInsideContainerDown();
            }
            Thread.sleep(200);
        }

        tapExact(nextBtn);
        Thread.sleep(700);
        System.out.println("🟢 Reliable Next tapped!");
    }

    private boolean isElementFullyVisible(WebElement el)
    {
        int y = el.getLocation().getY();
        int h = el.getSize().getHeight();
        int screenH = driver.manage().window().getSize().height;
        return y >= 0 && (y + h) <= screenH;
    }

    // Final flow
    public void completeScheduleFlow(int index)
    {
        try {
            System.out.println("\n🚀 Starting Schedule Flow...");
            Thread.sleep(800);

            Map<String, Object> sched = jsonReader.getObject(currentIndex, "schedule");

            if (sched == null)
            {
                throw new Exception("❌ schedule JSON object missing for index " + currentIndex);
            }

            loadScheduleData(sched);

            String req = String.valueOf(sched.get("request")).toLowerCase();
            selectslot slot = new selectslot(driver, index);

            System.out.println("🔍 Schedule request: " + req);

            // ---- BRANCH 1 → ADD APPOINTMENT ----
            if (req.equals("add")) {

                clickAddButton();
                selectAppointmentType();
                selectPatientAndContinue();

                // ✅ LOAD schedule data into helper
                slot.loadScheduleData(scheduleData);

                // ✅ NOW safe to select slot
                slot.selectSlotAndContinue();

                buttonActions.clickConfirm();

                System.out.println("🎉 Schedule Flow Completed Successfully!\n");
            }

            // ---- BRANCH 2 → OPEN SECTION (no booking) ----
            else if (req.contains("section")) {

                String section = String.valueOf(sched.get("openSection"));
                requestPage.clickSectionArrow(section, currentIndex);

                System.out.println("🎉 Section Opened Successfully!\n");
            }

            else {
                throw new Exception("❌ Unknown schedule request: " + req);
            }

        }
        catch (Exception e)
        {
            System.out.println("⛔ Schedule Flow Failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}

