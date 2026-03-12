package helper;

import core.ButtonActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class paymentPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final ButtonActions button;

    public paymentPage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        this.button = new ButtonActions(driver);
    }

    private final By continueBtn = AppiumBy.accessibilityId("Continue");

    // Since COD is already selected by default — no need to click anything else
    public void completePayment()
    {
        System.out.println("💳 Payment Page Loaded (COD already selected)");

        wait.until(ExpectedConditions.elementToBeClickable(continueBtn)).click();

        System.out.println("➡️ Continue clicked on Payment page");
    }
}

