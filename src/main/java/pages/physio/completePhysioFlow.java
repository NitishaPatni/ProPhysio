package pages.physio;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ScreenshotManager;

import java.time.Duration;

public class completePhysioFlow
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private int currentIndex;

    public completePhysioFlow(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.currentIndex = i;
    }
    // ✅ Collect validation errors (to be thrown at the end)
    private final StringBuilder validationErrors = new StringBuilder();

    //Locator
    private final String firstNameXpath = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.EditText[1]";
    private final String lastNameXpath  = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.EditText[2]";
    private final String phoneXpath     = "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.EditText[3]";
    private final String sendOtpXpath   = "//android.widget.Button[@content-desc=\"Send OTP\"]";
    private final String appErrorXpath = "//android.widget.TextView[contains(@text,'member') or contains(@text,'login') or contains(@text,'Please')]";
    private final String sendOtpErrorXpath = "//android.widget.TextView[" +
            "contains(@text,'already') or " + "contains(@text,'exist') or " +
            "contains(@text,'login') or " + "contains(@text,'failed') or " +
            "contains(@text,'error') or " + "contains(@text,'Try')" + "]";

    //Helper: type text
    private void typeText(String xpath, String value, String label)
    {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
        field.click();
        field.clear();
        field.sendKeys(value);
        System.out.println("✅ Entered " + label + ": " + value);
    }

    // ======================= VALIDATION LOGGING =======================
    private void logValidationError(String field, String message)
    {
        String formatted = "❌ " + field + " → " + message;
        validationErrors.append(formatted).append("\n");
        System.out.println(formatted);
    }

    private boolean validateName(String value, String field)
    {
        if (value == null || value.trim().isEmpty())
        {
            logValidationError(field, "cannot be blank");
            return false;
        }

        String trimmedValue = value.trim();

        if (trimmedValue.length() > 200)
        {
            logValidationError(field, "cannot exceed 200 characters");
            return false;
        }

        if (trimmedValue.length() < 2)
        {
            logValidationError(field, "must be ≥ 2 characters");
            return false;
        }

        // Allow alphabets with spaces anywhere
        if (!trimmedValue.matches("[A-Za-z ]+"))
        {
            logValidationError(field, "must contain alphabets and spaces only");
            return false;
        }

        return true;
    }


    private boolean validatePhone(String number)
    {
        if (number == null || number.trim().isEmpty())
        {
            logValidationError("Phone", "cannot be blank");
            return false;
        }
        if (!number.matches("\\d{10}"))
        {
            logValidationError("Phone", "must be exactly 10 digits");
            return false;
        }
        return true;
    }

    private void captureAppErrorIfPresent()
    {
        try
        {
            // Short wait – error may or may not appear
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

            WebElement errorMsg = shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(AppiumBy.xpath(appErrorXpath)));
            String errorText = errorMsg.getText();

            // ✅ Print to console
            System.out.println("🚨 APP ERROR MESSAGE: " + errorText);

            // 📸 Screenshot
            String ss = ScreenshotManager.snapNow(driver, "APP_ERROR");

            // ❌ Fail test
            throw new RuntimeException(
                    "Signup Failed – App Error Displayed:\n" + errorText + "\n📸 Screenshot: " + ss);
        }
        catch (org.openqa.selenium.TimeoutException e)
        {
            // ✅ No app error appeared – continue normally
            System.out.println("✅ No app-level error message displayed");
        }
    }

    // ======================= FIELD ENTRY =======================
    public void enterFirstName(String first)
    {
        if (validateName(first, "First Name"))
            typeText(firstNameXpath, first, "First Name");
    }

    public void enterLastName(String last)
    {
        if (validateName(last, "Last Name"))
            typeText(lastNameXpath, last, "Last Name");
    }

    public void enterPhoneNumber(String phone)
    {
        if (validatePhone(phone))
            typeText(phoneXpath, phone, "Phone Number");
    }

    private void validateSendOtpResponse()
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(8));

        if (driver.findElements(AppiumBy.xpath(
                "//*[contains(@text,'already') or " + "contains(@text,'exist') or " + "contains(@text,'login')]")).size() > 0)
        {
            String errorMsg = driver.findElement(AppiumBy.xpath(
                    "//*[contains(@text,'already') or " + "contains(@text,'exist') or " +
                            "contains(@text,'login')]")).getText();

            // ✅ 1️⃣ PRINT ERROR FIRST
            System.out.println("❌ SIGNUP FAILED:");
            System.out.println("[ALREADY_REGISTERED]");
            System.out.println(errorMsg);

            // ✅ 2️⃣ THEN TAKE SCREENSHOT
            ScreenshotManager.snapNow(driver, "SEND_OTP_BACKEND_REJECT");

            // ✅ 3️⃣ THROW CLEAN EXCEPTION (NO SCREENSHOT TALK)
            throw new RuntimeException("[ALREADY_REGISTERED]\n");
        }
    }

    // ======================= MAIN SIGNUP METHOD =======================
    public void fillUserDetailsAndSendOtp(String first, String last, String phone)
    {
        enterFirstName(first);
        enterLastName(last);
        enterPhoneNumber(phone);

        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(sendOtpXpath))).click();
        System.out.println("➡ Send OTP Clicked");

        // 🔴 CRITICAL CHECK (this fixes your issue)
        validateSendOtpResponse();

        // ❌ REMOVE these (no longer needed)
        captureAppErrorIfPresent();
        try
        {
            Thread.sleep(1200);
        } catch (InterruptedException ignored) {}

        //Check for app error message
        captureAppErrorIfPresent();

        // 🚨 If validation errors exist, fail test WITH screenshot
        if (validationErrors.length() > 0)
        {
            String ss = ScreenshotManager.snapNow(driver, "VALIDATION_ERRORS");
            throw new RuntimeException(
                    "Signup Failed – Validation Error(s):\n" + validationErrors + "\n📸 Screenshot: " + ss);
        }

    }
}
