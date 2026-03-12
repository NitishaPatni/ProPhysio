package pages.physio;


import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.json.simple.JSONObject;
import utils.jsonReader;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;

public class physioRequestPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final pendingSessionPage pending;
    private final upcomingSessionPage upcoming;
    private final todaySessionPage today;


    public physioRequestPage(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.pending = new pendingSessionPage(driver);
        this.upcoming = new upcomingSessionPage(driver);
        this.today = new todaySessionPage(driver);
        System.out.println("✔ Schedule screen loaded!");
    }

    // > Arrow buttons for sections
    private final By pendingArrowBtn =
            By.xpath("//android.view.View[contains(@content-desc,'Pending Requests')]");

    By todaysHeader = By.xpath("//android.view.View[contains(@content-desc,\"Today's Sessions\")]");
    By upcomingHeader = By.xpath("//android.view.View[contains(@content-desc,'Upcoming Sessions')]");


    // Scroll utility if element is not in viewport */
    public void tapHeaderTop(WebElement el)
    {
        int x = el.getRect().x + (el.getRect().width / 2);
        int y = el.getRect().y + 60;  // tap top area (near the arrow)

        System.out.println("Tapping at X=" + x + " Y=" + y);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    public void clickPendingRequest()
    {
        WebElement header = wait.until(ExpectedConditions.presenceOfElementLocated(pendingArrowBtn));
        System.out.println("Pending Header Bounds: " + header.getRect());
        tapHeaderTop(header);   // <-- IMPORTANT FIX
        System.out.println("➡ Clicked Pending Requests (Top Header Area)");
    }

    public void clickTodaysSessions()
    {
        System.out.println("🔎 Expanding Today's Sessions...");
        WebElement header = wait.until(ExpectedConditions.presenceOfElementLocated(todaysHeader));
        System.out.println("Today's Header Bounds: " + header.getRect());
        tapHeaderTop(header);
        System.out.println("✔ Today’s Sessions expanded!");
    }

    public void clickUpcomingSessions()
    {
        System.out.println("🔎 Expanding Upcoming Sessions...");
        WebElement header = wait.until(ExpectedConditions.presenceOfElementLocated(upcomingHeader));
        System.out.println("Upcoming Header Bounds: " + header.getRect());
        tapHeaderTop(header);
        System.out.println("✔ Upcoming Sessions expanded!");
    }

    //Click section arrow based on JSON test data
    public void clickSectionArrow(String option, int index) throws Exception
    {
        String cleanOption = option.trim().toLowerCase().replaceAll("\\s+", " ");

        // ⭐ Read patient name from JSON
        String patientName = jsonReader.get(index, "patient");

        System.out.println("🔎 clickSectionArrow received clean option = [" + cleanOption + "]");
        System.out.println("👤 Patient from JSON = " + patientName);

        switch (cleanOption)
        {
            case "pending":
            case "pending request":
            case "pending requests":
                clickPendingRequest();

                // ⭐ After expanding → click patient card
                if (patientName != null && !patientName.isEmpty())
                {
                    pending.completePendingSession(patientName, index);
                }
                break;

            case "today":
            case "today request":
            case "today's sessions":
                clickTodaysSessions();
                // ⭐ After expanding → click patient card
                if (patientName != null && !patientName.isEmpty())
                {
                    today.completeTodaySession(patientName, index);
                }
                break;

            case "upcoming":
            case "upcoming request":
            case "upcoming sessions":
                clickUpcomingSessions();
                // ⭐ After expanding → click patient card
                if (patientName != null && !patientName.isEmpty())
                {
                    upcoming.completeUpcomingSession(patientName, index);
                }
                break;
        }
    }

}
