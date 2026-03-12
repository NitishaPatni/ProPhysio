package pages.loginNsignup;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class signupPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;

    //Constructor for Login
    public signupPage(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ✅ Locators
    private final By Patient = AppiumBy.xpath("//android.widget.Button[@content-desc=\"Patient\"]");
    private final By Physio = AppiumBy.xpath("//android.widget.Button[@content-desc=\"Physio\"]");
    private final By Login = AppiumBy.xpath("//android.widget.Button[@content-desc=\"Login\"]");

    // ✅ Universal method to start flow (based on JSON data)
    public void startFlow(String userType, String action) {
        switch (userType.toLowerCase()) {
            case "patient":
                wait.until(ExpectedConditions.visibilityOfElementLocated(Patient)).click();
                handlePatientFlow(action);
                break;
            case "physio":
                wait.until(ExpectedConditions.visibilityOfElementLocated(Physio)).click();
                handlePhysioFlow(action);
                break;
            case "login":
                wait.until(ExpectedConditions.visibilityOfElementLocated(Login)).click();
                handleLoginFlow();
                break;
            default:
                throw new IllegalArgumentException("Invalid userType: " + userType);
        }
    }

    // 🩺 Example Flow Handlers (You can expand these)
    private void handlePatientFlow(String action)
    {
        if (action.equalsIgnoreCase("signup"))
        {
            System.out.println("Starting Patient Signup flow...");
            // TODO: Add Patient Signup steps here
        } else
        {
            System.out.println("Starting Patient Login flow...");
            // TODO: Add Patient Login steps here
        }
    }

    private void handlePhysioFlow(String action)
    {
        if (action.equalsIgnoreCase("signup"))
        {
            System.out.println("Starting Physio Signup flow...");
            // TODO: Add Physio Signup steps here
        } else
        {
            System.out.println("Starting Physio Login flow...");
            // TODO: Add Physio Login steps here
        }
    }

    private void handleLoginFlow()
    {
        System.out.println("Starting General Login flow...");
        // TODO: Add Login steps here
    }
}

