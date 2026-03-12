package pages.patient;

import core.scrollPage;
import helper.chatPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Collections;

public class recentActivities
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final sessionReportPage report;
    private final chatPage message;
    private final scrollPage scroll;

    public recentActivities(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.report = new sessionReportPage(driver);
        this.message = new chatPage(driver, index);
        this.scroll = new scrollPage(driver);
    }

    private void scrollToText(String text)
    {
        driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiScrollable(new UiSelector().scrollable(true))" +
                                ".scrollIntoView(new UiSelector().textContains(\"" + text + "\"))"));
    }

    private void tapElementCenter(WebElement element)
    {
        String bounds = element.getAttribute("bounds");
        // bounds format: [x1,y1][x2,y2]

        String[] parts = bounds.replace("[", "").replace("]", ",").split(",");
        int x1 = Integer.parseInt(parts[0]);
        int y1 = Integer.parseInt(parts[1]);
        int x2 = Integer.parseInt(parts[2]);
        int y2 = Integer.parseInt(parts[3]);

        int centerX = (x1 + x2) / 2;
        int centerY = (y1 + y2) / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(java.time.Duration.ZERO,
                PointerInput.Origin.viewport(), centerX, centerY));
        tap.addAction(finger.createPointerDown(0));
        tap.addAction(finger.createPointerUp(0));

        driver.perform(Collections.singletonList(tap));
    }

    private void clickActivityByText(String text)
    {
        System.out.println("🔍 Clicking Recent Activity Button: " + text);

        By activityButton = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\")" +
                        ".descriptionContains(\"" + text + "\")");

        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(activityButton));
        button.click();

        System.out.println("🟢 Clicked Recent Activity: " + text);
    }



    public void completeActivitiesFlow(JSONObject flow)
    {
        String activityType = flow.get("activityType").toString().trim().toLowerCase();

        System.out.println("➡ Handling Recent Activity: " + activityType);
        String visibleText;

        switch (activityType)
        {
            case "report":
            case "reports":
                clickActivityByText("Report");
                report.printSessionReportDetails();
                return;

            case "message":
            case "messages":
                clickActivityByText("Messages");
                message.executeChatFlow(flow);
                break;

            case "prescription":
            case "prescriptions":
                clickActivityByText("Prescriptions");
                break;


            default:
                throw new IllegalArgumentException("❌ Unknown activityType: " + activityType);
        }
    }
}
