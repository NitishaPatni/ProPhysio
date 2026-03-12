package core;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ButtonActions
{
    private final AppiumDriver driver;
    public static WebDriverWait wait = null;

    // Constructor
    public ButtonActions(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ===== Click "Next" =====
    public void clickNext()
    {
        try
        {
            System.out.println("⏳ Waiting for 'Next' button to become clickable...");

            WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.Button[@content-desc='Next']")));

            for (int i = 0; i < 6; i++)
            {
                if (nextBtn.isEnabled()) break;
                Thread.sleep(1000);
            }

            if (nextBtn.isEnabled())
            {
                nextBtn.click();
                System.out.println("➡ Clicked 'Next' button");
            } else
            {
                System.out.println("⚠️ 'Next' button stayed disabled.");
            }

        } catch (Exception e)
        {
            System.out.println("⚠️ 'Next' button not found — " + e.getMessage());
        }
    }

    // ===== Click "Submit" =====
    public void clickSubmit()
    {
        try
        {
            WebElement submitBtn = wait.until( ExpectedConditions.elementToBeClickable(AppiumBy.xpath("//android.widget.Button[@content-desc='Submit']")));
            submitBtn.click();
            System.out.println("✅ Clicked 'Submit'");
        } catch (Exception e)
        {
            System.out.println("⚠️ Submit button not found — " + e.getMessage());
        }
    }

    // ===== Click "Done" =====
    public void clickDone()
    {
        try {
            System.out.println("➡ Looking for 'Done' button...");
            WebElement doneBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath("//android.widget.Button[@content-desc='Done']")));
            doneBtn.click();
            System.out.println("✅ Clicked 'Done'");
        } catch (Exception e)
        {
            System.out.println("❌ Done button not found — " + e.getMessage());
        }
    }

    public static void clickContinue()
    {
        try
        {
            WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath("//android.widget.Button[@content-desc='Continue']")));
            continueBtn.click();
            System.out.println("✅ Clicked Continue");
        } catch (Exception e)
        {
            System.out.println("⚠️ Continue button not found — " + e.getMessage());
        }
    }
    public static void clickConfirm()
    {
        try
        {
            WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath("//android.widget.Button[@content-desc='Confirm']")));
            confirmBtn.click();
            System.out.println("✅ Clicked Confirm");
        } catch (Exception e)
        {
            System.out.println("⚠️ Confirm button not found — " + e.getMessage());
        }
    }

}

