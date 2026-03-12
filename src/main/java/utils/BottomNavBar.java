package utils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.TouchAction;
import io.appium.java_client.touch.offset.ElementOption;
import io.appium.java_client.touch.offset.PointOption;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class BottomNavBar
{
    private final AppiumDriver driver;

    public BottomNavBar(AppiumDriver driver)
    {
        this.driver = driver;
    }

    public void clickTab(int tabIndex, By expectedElement,   // element that proves navigation
            int timeoutSeconds)
    {
        // 1️⃣ UiAutomator
        try {
            clickByUiAutomator(tabIndex);
            if (verifyNavigation(expectedElement, timeoutSeconds))
            {
                System.out.println("✅ Navigation confirmed via UiAutomator");
                return;
            }
            System.out.println("⚠ UiAutomator click ignored by app");
        } catch (Exception ignored) {}

        // 2️⃣ TouchAction
        try {
            tapByCoordinates(tabIndex);
            if (verifyNavigation(expectedElement, timeoutSeconds))
            {
                System.out.println("✅ Navigation confirmed via coordinates");
                return;
            }
        } catch (Exception ignored) {}

        // 3️⃣ ADB (FINAL & REAL)
        tapByADB(tabIndex);
        if (!verifyNavigation(expectedElement, timeoutSeconds))
        {
            throw new RuntimeException("❌ Bottom navigation failed after all methods");
        }
        System.out.println("✅ Navigation confirmed via ADB");
    }

    private boolean verifyNavigation(By expectedElement, int timeoutSeconds)
    {
        try
        {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(expectedElement));
            return true;
        } catch (Exception e)
        {
            return false;
        }
    }

    // -------------------- INTERNAL METHODS --------------------
    private void clickByUiAutomator(int tabIndex)
    {
        WebElement tab = driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiSelector().clickable(true).index(" + (tabIndex - 1) + ")"));
        tab.click();
        System.out.println("✅ Bottom tab clicked via UiAutomator");
    }

    private void tapByTouchAction(int tabIndex)
    {
        WebElement tab = driver.findElements(
                AppiumBy.xpath("//*[@clickable='true']")).get(tabIndex - 1);
        new TouchAction<>((PerformsTouchActions) driver).tap(ElementOption.element(tab)).perform();

        System.out.println("✅ Bottom tab tapped via TouchAction");
    }

    private void tapByCoordinates(int tabIndex)
    {
        Dimension size = driver.manage().window().getSize();

        int totalTabs = 4; // adjust if needed
        int y = (int) (size.height * 0.94);

        int tabWidth = size.width / totalTabs;
        int x = (tabWidth * (tabIndex - 1)) + (tabWidth / 2);

        new TouchAction<>((PerformsTouchActions) driver).tap(PointOption.point(x, y)).perform();

        System.out.println("✅ Bottom tab tapped via coordinates");
    }

    private void tapByADB(int tabIndex)
    {
        try
        {
            Dimension size = driver.manage().window().getSize();

            int totalTabs = 4;
            int y = (int) (size.height * 0.94);

            int tabWidth = size.width / totalTabs;
            int x = (tabWidth * (tabIndex - 1)) + (tabWidth / 2);

            Runtime.getRuntime().exec("adb shell input tap " + x + " " + y);

            System.out.println("✅ Bottom tab tapped via ADB");
        } catch (Exception e)
        {
            throw new RuntimeException("❌ BottomNavUtil failed", e);
        }
    }
}
