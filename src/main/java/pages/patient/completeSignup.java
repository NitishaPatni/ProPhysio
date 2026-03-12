package pages.patient;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ScreenshotManager;

import java.time.Duration;

public class completeSignup {

    private final AppiumDriver driver;
    private final WebDriverWait wait;


    // ✅ Collect validation errors (to be thrown at the end)
    private final StringBuilder validationErrors = new StringBuilder();

    public completeSignup(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    }

    // XPaths
    private final String firstNameXpath = "//android.widget.ScrollView/android.view.View/android.widget.EditText[1]";
    private final String lastNameXpath  = "//android.widget.ScrollView/android.view.View/android.widget.EditText[2]";
    private final String phoneXpath     = "//android.widget.ScrollView/android.view.View/android.widget.EditText[3]";
    private final String emailXpath     = "//android.widget.ScrollView/android.view.View/android.widget.EditText[4]";
    private final String passwordXpath  = "//android.widget.ScrollView/android.view.View/android.widget.EditText[5]";
    private final String sendOtpXpath   = "//android.widget.Button[@content-desc='Send OTP' or contains(@text,'Send OTP')]";
    private final String loginButtonXpath = "//android.widget.Button[@content-desc='Login' or contains(@text,'Login')]";
    private final String appErrorXpath = "//android.widget.TextView[contains(@text,'member') or contains(@text,'login') or contains(@text,'Please')]";
    private final String sendOtpErrorXpath = "//android.widget.TextView[" +
                    "contains(@text,'already') or " + "contains(@text,'exist') or " +
                    "contains(@text,'login') or " + "contains(@text,'failed') or " +
                    "contains(@text,'error') or " + "contains(@text,'Try')" + "]";
    private final String alreadyRegisteredXpath =
            "//*[contains(@text,'already registered') or " + "contains(@text,'already exist') or " +
                    "contains(@text,'existing user') or " + "contains(@text,'login instead')]";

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
        if (value.length() > 200)
        {
            logValidationError(field, "cannot exceed 200 characters");
            return false;
        }
        if (value.length() < 2)
        {
            logValidationError(field, "must be ≥ 2 characters");
            return false;
        }
        if (!value.matches("[A-Za-z ]+"))
        {
            logValidationError(field, "must contain alphabets only");
            return false;
        }
        return true;
    }


    private boolean validateEmail(String email)
    {
        if (email == null || email.trim().isEmpty())
        {
            logValidationError("Email", "cannot be blank");
            return false;
        }
        if (email.length() > 200)
        {
            logValidationError("Email", "cannot exceed 200 characters");
            return false;
        }
        String regex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(regex))
        {
            logValidationError("Email", "invalid format");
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

    private boolean validatePassword(String password)
    {
        if (password == null || password.trim().isEmpty())
        {
            logValidationError("Password", "cannot be blank");
            return false;
        }
        String regex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).{8,}$";
        if (!password.matches(regex))
        {
            logValidationError("Password", "must be 8+, include uppercase, number & special char");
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

    public void enterEmailId(String email)
    {
        if (validateEmail(email))
            typeText(emailXpath, email, "Email ID");
    }

    public void enterPhoneNumber(String phone)
    {
        if (validatePhone(phone))
            typeText(phoneXpath, phone, "Phone Number");
    }

    public void enterPassword(String password)
    {
        if (validatePassword(password))
            typeText(passwordXpath, password, "Password");
    }

    // ======================= GENDER SELECT =======================

    public void selectGender(String gender)
    {
        System.out.println("📌 Selecting Gender: " + gender);

        String genderXpath = "//*[contains(@text,'" + gender + "') or contains(@content-desc,'" + gender + "')]";

        try
        {
            WebElement genderOption = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(genderXpath)));
            genderOption.click();
        } catch (Exception e)
        {
            String ss = ScreenshotManager.snapNow(driver, "GENDER_SELECTION");
            throw new RuntimeException("❌ Gender selection failed\n📸 Screenshot: " + ss);
        }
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

    public void fillUserDetailsAndSendOtp(String first, String last, String email, String phone, String password, String gender)
    {
        enterFirstName(first);
        enterLastName(last);
        enterEmailId(email);
        enterPhoneNumber(phone);
        enterPassword(password);
        //selectGender(gender);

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
