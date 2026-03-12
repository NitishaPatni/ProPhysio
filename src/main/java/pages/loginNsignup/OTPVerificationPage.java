package pages.loginNsignup;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.io.IOException;
import java.text.ParseException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class OTPVerificationPage
{
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final String otp;


    public OTPVerificationPage(AppiumDriver driver, int currentIndex) throws Exception {
        this.driver = (AndroidDriver) driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.otp = jsonReader.get(currentIndex, "otp");
    }

    private final String otpSuccessXpath =
            "//*[contains(@text,'Welcome') or contains(@text,'Home') or contains(@text,'Profile')]";

    private final String otpErrorXpath =
            "//*[contains(@text,'Invalid') or contains(@text,'Incorrect') or contains(@text,'expired') or contains(@text,'OTP')]";

    // ✅ Enter OTP (Multiple or Single OTP Fields)

    private void enterOtpInFields(String otp, List<WebElement> otpBoxes) throws InterruptedException
    {
        if (otpBoxes.size() > 1 && otp.length() == otpBoxes.size())
        {
            for (int i = 0; i < otpBoxes.size(); i++)
            {
                WebElement box = otpBoxes.get(i);
                box.click();
                Thread.sleep(120);

                try
                {
                    box.sendKeys(String.valueOf(otp.charAt(i)));
                    System.out.println("✅ Entered digit: " + otp.charAt(i));
                } catch (Exception e)
                {
                    enterUsingMobileType(String.valueOf(otp.charAt(i)));
                }
            }

        } else
        {   // Single OTP EditText

            WebElement box = otpBoxes.get(0);
            box.click();
            Thread.sleep(200);

            try
            {
                box.sendKeys(otp);
                System.out.println("✅ OTP entered in single field");
            } catch (Exception e)
            {
                enterUsingMobileType(otp);
            }
        }
    }

    // ✅ Fallback typing functions

    private void enterUsingMobileType(String text)
    {
        try
        {
            ((JavascriptExecutor) driver).executeScript("mobile: type", Map.of("text", text));
        } catch (Exception e)
        {
            enterViaADB(text);
        }
    }

    private void enterViaADB(String text)
    {
        try
        {
            driver.executeScript("mobile: shell", Map.of(
                    "command", "input",
                    "args", List.of("text", text)
            ));
        } catch (Exception e)
        {
            sendKeyEvents(text);
        }
    }

    private void sendKeyEvents(String otp)
    {
        for (char c : otp.toCharArray())
        {
            driver.pressKey(new KeyEvent(mapKey(c)));
        }
    }

    private AndroidKey mapKey(char digit)
    {
        return switch (digit) {
            case '0' -> AndroidKey.DIGIT_0;
            case '1' -> AndroidKey.DIGIT_1;
            case '2' -> AndroidKey.DIGIT_2;
            case '3' -> AndroidKey.DIGIT_3;
            case '4' -> AndroidKey.DIGIT_4;
            case '5' -> AndroidKey.DIGIT_5;
            case '6' -> AndroidKey.DIGIT_6;
            case '7' -> AndroidKey.DIGIT_7;
            case '8' -> AndroidKey.DIGIT_8;
            case '9' -> AndroidKey.DIGIT_9;
            default -> AndroidKey.UNKNOWN;
        };
    }

    private void hideKeyboard()
    {
        try { driver.hideKeyboard();
        }
        catch (Exception ignored) {}
    }

    // ✅ Tap Verify button
    private void clickVerifyButtonIfPresent()
    {
        List<WebElement> verifyBtns = driver.findElements(
                AppiumBy.xpath("//android.widget.Button[contains(@content-desc,'Verify') or contains(@text,'Verify')]"));

        if (!verifyBtns.isEmpty())
        {
            verifyBtns.get(0).click();
            System.out.println("👉 Tap: VERIFY OTP");
        }
        else
        {
            System.out.println("ℹ No Verify button found – assuming auto-verification");
        }
    }

    // ✅ Detect Incorrect OTP Toast

    private boolean isIncorrectOTPToastShown()
    {
        try
        {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));

            WebElement toast = shortWait.until(ExpectedConditions.presenceOfElementLocated( AppiumBy.xpath("//*[contains(@text,'Incorrect') or contains(@text,'Invalid') or contains(@text,'try again')]")));
            System.out.println("❌ Incorrect OTP → " + toast.getAttribute("text"));
            return true;
        } catch (Exception ignored)
        {
            return false;
        }
    }

    // ✅ Detect if OTP screen is still visible (screen did not navigate)

    private boolean isStillOnOTPPage()
    {
        try
        {
            driver.findElement(AppiumBy.xpath("//*[contains(@text,'Enter OTP') or contains(@content-desc,'OTP')]"));
            return true; // still on OTP screen → OTP failed
        } catch (Exception ignored)
        {
            return false; // screen changed → OTP success
        }
    }

    // ✅ Redirect to Login screen after incorrect OTP

    private void redirectToLoginScreen() throws InterruptedException
    {

        System.out.println("➡ Redirecting to Login screen...");

        // Try clicking back UI button first
        try
        {
            WebElement backBtn = driver.findElement(AppiumBy.accessibilityId("Back"));
            backBtn.click();
            Thread.sleep(600);
            return;
        } catch (Exception ignored) {}

        // Try Android back key
        try
        {
            driver.pressKey(new KeyEvent(AndroidKey.BACK));
            Thread.sleep(600);
            return;
        } catch (Exception ignored) {}

        // Final fallback: restart app to land on login screen
        String appPackage = driver.getCapabilities().getCapability("appium:appPackage").toString();
        System.out.println("🚨 Restarting app to return to login...");
        driver.terminateApp(appPackage);
        Thread.sleep(1500);
        driver.activateApp(appPackage);
    }

    // ✅ MAIN OTP FLOW
    public boolean enterOtpAndVerify(int i) throws  InterruptedException
    {
        System.out.println("Entering OTP: " + otp);

        try {
            List<WebElement> otpFields = driver.findElements(AppiumBy.className("android.widget.EditText"));

            if (otpFields.isEmpty())
            {
                throw new Exception("OTP EditText not found!");
            }

            // ✅ Always click the field before typing
            otpFields.get(0).click();
            Thread.sleep(300);

            enterOtpInFields(otp, otpFields);

            // ✅ Now click verify
            clickVerifyButtonIfPresent();

        } catch (Exception ex) {
            System.out.println("❌ OTP Verification failed: " + ex.getMessage());
            return false;
        }

        // Wait for next screen to load or toast message to appear
        Thread.sleep(2000);

        // ✅ Check toast error
        if (isIncorrectOTPToastShown())
        {
            redirectToLoginScreen();
            return false;
        }

        // ✅ Check screen did not change (still on OTP screen)
        if (driver.findElements(AppiumBy.xpath(otpSuccessXpath)).size() > 0)
        {
            System.out.println("✅ OTP verified successfully – landed on next screen");
            return true;
        }

        if (isStillOnOTPPage())
        {
            System.out.println("❌ OTP failed — still on OTP screen");
            redirectToLoginScreen();
            return false;
        }

        System.out.println("✅ OTP verified successfully!");
        return true;
    }
}
