package pages.patient;

import core.scrollPage;
import helper.chatPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.TouchAction;
import io.appium.java_client.touch.offset.ElementOption;
import io.appium.java_client.touch.offset.PointOption;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BottomNavBar;
import utils.jsonReader;

import java.time.Duration;
import java.util.List;

import static core.baseTest.driver;

public class patientDashboardPage {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final scrollPage Scroller;
    private final bookPhysioAppointment appointments;
    private final BottomNavBar bottomNav;
    private final myCare MyCare;
    private final messageTabPage message;
    private final chatPage chat;

    public patientDashboardPage(AppiumDriver driver, int currentIndex)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.Scroller = new scrollPage(driver);
        this.appointments = new bookPhysioAppointment(driver, currentIndex);
        this.bottomNav = new BottomNavBar(driver);
        this.MyCare = new myCare(driver, currentIndex);
        this.message = new messageTabPage(driver, currentIndex);
        this.chat = new chatPage(driver, currentIndex);
    }

    // Locators
    private final String myCare = "My Care\\nTab 2 of 4";
    private final String chatPhysio = "//android.widget.Button[@content-desc=\"Messages Tab 4 of 4";
    private final String appointment = "//android.widget.Button[@content-desc=\"Appointments\"]";
    private final String completeProfile = "Complete Your Profile\nGet personalized health programs";

    // Methods
    public void clickCompleteYourProfile()
    {
        try {
            // Use XPath contains() to handle line breaks or formatting differences
            WebElement profileButton = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[contains(@content-desc, 'Complete Your Profile')]")));
            profileButton.click();
            System.out.println("✅ Clicked 'Complete Your Profile'");
        } catch (Exception e) {
            System.out.println("❌ Could not click 'Complete Your Profile': " + e.getMessage());
        }
    }

    public void clickMyCare()
    {
        bottomNav.clickTab(2, // My Care tab
                AppiumBy.accessibilityId("My Care"), // element on My Care page
                5);
    }

    public void clickMyDoc()
    {
        try {
            Dimension size = driver.manage().window().getSize();

            // Bottom nav has 4 tabs → My Doc is the 3rd tab
            // These ratios match real human tap area
            int x = (int) (size.width * 0.625); // center of 3rd tab
            int y = (int) (size.height * 0.94); // bottom nav height

            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 1);

            tap.addAction(finger.createPointerMove(Duration.ZERO,
                    PointerInput.Origin.viewport(), x, y));
            tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

            driver.perform(List.of(tap));

            // ✅ Real verification: Dashboard must disappear
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.invisibilityOfElementLocated(
                            AppiumBy.accessibilityId("Welcome")));

            System.out.println("✅ My Doc page opened successfully");

        } catch (Exception e)
        {
            System.out.println("❌ Failed to open My Doc page");
            throw e;
        }
    }

    public void clickMessages(int index)
    {
        try
        {
            Dimension size = driver.manage().window().getSize();

            // Bottom nav → 4 tabs
            // Messages = 4th tab
            int x = (int) (size.width * 0.875); // center of 4th tab
            int y = (int) (size.height * 0.94); // bottom nav height

            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 1);

            tap.addAction(finger.createPointerMove(Duration.ZERO,
                    PointerInput.Origin.viewport(), x, y));
            tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

            driver.perform(List.of(tap));

            // ✅ Verify Messages page opened
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Messages")));

            System.out.println("✅ Messages page opened successfully");

        }
        catch (Exception e)
        {
            System.out.println("❌ Failed to open Messages page");
            throw e;
        }

        // 2️⃣ Handle Message tab logic (doctor search / plus)
        message.completeMessageAndChatFlow();
    }

    public void clickBookAppointment()
    {
        // If button is visible, click it directly without scrolling
        if (driver.findElements(AppiumBy.accessibilityId("Appointments")).size() > 0)
        {
            driver.findElement(AppiumBy.accessibilityId("Appointments")).click();
            System.out.println("✅ Clicked Appointments (no scroll needed)");
            return;
        }
        Scroller.scrollToText("Appointments");
        WebElement AppointmentButton = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(appointment)));
        AppointmentButton.click();
        System.out.println("✅ Clicked 'Book Appointment'");
    }

    public boolean isDashboardDisplayed()
    {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Welcome")),
                    ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Complete Your Profile\nGet personalized health programs"))));
            System.out.println("✅ Patient Dashboard loaded successfully");
            return true;
        } catch (Exception e)
        {
            System.out.println("❌ Dashboard not visible!");
            return false;
        }
    }

    public void navigateTo(String option, int i) throws Exception
    {
        if (option == null)
        {
            System.out.println("❌ navigateTo received null value!");
            return;
        }

        // Clean up input: remove extra spaces, handle case sensitivity
        String cleanOption = option.trim().toLowerCase().replaceAll("\\s+", " ");

        System.out.println("🔍 navigateTo received (normalized): [" + cleanOption + "]");

        switch (cleanOption)
        {
            case "profile":
            case "complete your profile":
                clickCompleteYourProfile();
                break;

            case "my care":
            case "My Care":
                clickMyCare();
                //MyCare.completeMyCareFlow(i);
                break;

            case "My Doc" :
            case "my doc" :
                clickMyDoc();
                break;

            case "message":
            case "messages":
            case "chat":
            case "chat with physios":
                clickMessages(i);
                break;


            case "appointment":
            case "book appointment":
                clickBookAppointment();
                appointments.completeAppointmentFlow(i);
                break;

            default:
                System.out.println("❌ Unknown dashboard action: " + cleanOption);
        }
    }

}
