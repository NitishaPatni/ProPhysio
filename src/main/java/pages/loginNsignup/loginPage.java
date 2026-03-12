
package pages.loginNsignup;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class loginPage
{
    public static String loggedInMobile;
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public loginPage(AppiumDriver driver)
    {
        this.driver = (AndroidDriver) driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ⬇️ Locators
    private final By loginBtnHome = AppiumBy.accessibilityId("Login");
    private final By mobNumField  = AppiumBy.className("android.widget.EditText");
    private final By getOtpBtn    = AppiumBy.xpath("//android.widget.Button[@content-desc='Get OTP' or @text='Get OTP']");

    // ✅ Validate mobile number before login
    private String validateMobileNumber(String num)
    {
        if (num == null || num.trim().isEmpty())
            throw new IllegalArgumentException("❌ Mobile number cannot be empty");

        // Remove formatting
        num = num.replace("+91", "").replace(" ", "").replace("-", "");

        if (!num.matches("\\d+"))
            throw new IllegalArgumentException("❌ Mobile number must contain digits only");

        if (num.length() != 10)
            throw new IllegalArgumentException("❌ Mobile number must be exactly 10 digits");

        if (num.startsWith("0"))
            throw new IllegalArgumentException("❌ Mobile number cannot start with 0");

        System.out.println("✅ Mobile number validated: " + num);
        return num;
    }

    // ✅ Navigate to login page
    private void openLoginScreen()
    {
        try
        {
            WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(loginBtnHome));
            loginButton.click();
            System.out.println("✅ Login screen opened");
        } catch (Exception e)
        {
            System.out.println("⚠️ Login button not found — maybe already on login screen");
        }
    }

    // ✅ Enter mobile number
    private void enterMobileNumber(String mobileNumber)
    {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(mobNumField));
        field.clear();
        field.click();
        field.sendKeys(mobileNumber);
        System.out.println("📱 Entered Mobile Number: " + mobileNumber);
    }

    // ✅ Click "Get OTP"
    private boolean clickGetOtpButton()
    {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(getOtpBtn));
        button.click();
        System.out.println("⏭ Clicked Get OTP");

        // Check error message after clicking
        return !isMobileNumberInvalid();
    }

    // ✅ Detect unregistered mobile number toast/popup
    private boolean isMobileNumberInvalid()
    {
        try {
            WebDriverWait toastWait = new WebDriverWait(driver, Duration.ofSeconds(4));

            WebElement toast = toastWait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//*[contains(@text,'not') or contains(@content-desc,'not')]")));
            System.out.println("❌ " + toast.getAttribute("text"));
            return true;

        } catch (Exception ignored) {}

        // fallback: popup message
        try
        {
            WebElement error = driver.findElement(By.xpath("//*[contains(@text,'not registered') or contains(@content-desc,'not registered')]"));
            System.out.println("❌ " + error.getText());
            return true;
        } catch (Exception ignored) {}

        return false;
    }

    // ✅ FINAL LOGIN FLOW
    // ✅ FINAL LOGIN FLOW with error message return
    public String performLogin(String mobileNumber)
    {
        try
        {
            String validatedNumber = validateMobileNumber(mobileNumber);

            loggedInMobile = validatedNumber;

            openLoginScreen();
            Thread.sleep(500);

            enterMobileNumber(validatedNumber);

            boolean success = clickGetOtpButton();

            if (!success) {
                String msg = "🚫 Login failed — mobile number not registered!";
                System.out.println(msg);

                driver.terminateApp(driver.getCapabilities().getCapability("appium:appPackage").toString());
                return msg;
            }

            return "✅ OTP sent successfully";

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());

            // Optional app close
            driver.terminateApp(driver.getCapabilities().getCapability("appium:appPackage").toString());

            return e.getMessage(); // ⬅️ Return validation error from JSON input
        } catch (Exception e) {
            return "❌ Unexpected Error: " + e.getMessage();
        }
    }

}
