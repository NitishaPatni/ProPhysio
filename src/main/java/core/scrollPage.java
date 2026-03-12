package core;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.By;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class scrollPage {

    private final AppiumDriver driver;

    public scrollPage(AppiumDriver driver) {
        this.driver = driver;
    }

    private WebElement getInnerContainer()
    {
        return driver.findElement(
                AppiumBy.androidUIAutomator("new UiSelector().scrollable(true)"));
    }

    public void swipeUpFullPage()
    {
        Dimension size = driver.manage().window().getSize();

        int startX = size.width / 2;
        int startY = (int) (size.height * 0.8);
        int endY   = (int) (size.height * 0.2);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(700),
                PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }

    public boolean scrollToDone()
    {
        By done = AppiumBy.accessibilityId("Done");
        String prevSource = "";

        for (int i = 0; i < 8; i++) {

            if (!driver.findElements(done).isEmpty()) {
                System.out.println("✔ Done visible");
                return true;
            }

            String currentSource = driver.getPageSource();
            if (currentSource.equals(prevSource)) {
                System.out.println("⛔ Reached bottom of page");
                return false;
            }
            prevSource = currentSource;

            swipeUpFullPage();
        }
        return false;
    }

    public void scrollTillEndOfPage()
    {
        int maxScrolls = 6;   // tune if needed (usually 4–6 is enough)

        for (int i = 0; i < maxScrolls; i++)
        {
            try
            {
                swipeUpFullPage(); // finger up → page down
                System.out.println("⬇ scrollPage → scrolling to end (" + (i + 1) + ")");
                Thread.sleep(800);
            }
            catch (Exception e)
            {
                System.out.println("⚠ scrollPage → scroll interrupted, stopping");
                return;
            }
        }

        System.out.println("✅ scrollPage → reached bottom (fixed scroll strategy)");
    }

    public void forceScrollDownTillEnd()
    {
        Dimension size = driver.manage().window().getSize();

        int safeX = (int) (size.width * 0.95); // right edge
        int startY = (int) (size.height * 0.75);
        int endY   = (int) (size.height * 0.25);

        int maxScrolls = 10;   // enough to pass diagram + reach bottom

        for (int i = 0; i < maxScrolls; i++)
        {
            try
            {
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ZERO,
                        PointerInput.Origin.viewport(), safeX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(800),
                        PointerInput.Origin.viewport(), safeX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(List.of(swipe));

                System.out.println("⬇ EDGE scroll down (" + (i + 1) + ")");
                Thread.sleep(900);

                // 🔴 Escape hatch: once diagram is gone, we are safe
                if (driver.findElements(
                        AppiumBy.xpath("//*[contains(@content-desc,'Quick')]")).size() > 0)
                {
                    System.out.println("✅ Quick Links section reached");
                    return;
                }
            }
            catch (Exception e)
            {
                System.out.println("⚠ Scroll interrupted, stopping");
                return;
            }
        }

        System.out.println("⚠ Max scroll limit reached");
    }

    public boolean scrollUntilVisible(By locator, int maxScrolls)
    {
        Dimension size = driver.manage().window().getSize();
        int previousPageSourceLength = 0;

        for (int i = 0; i < maxScrolls; i++)
        {
            if (!driver.findElements(locator).isEmpty())
            {
                System.out.println("✔ Element visible after scroll #" + i);
                return true;
            }

            String pageSource = driver.getPageSource();
            if (pageSource.length() == previousPageSourceLength)
            {
                System.out.println("⛔ Reached end of scroll");
                return false;
            }
            previousPageSourceLength = pageSource.length();
            scrollDown();
        }
        return false;
    }

    public void scrollDown()
    {
        try
        {
            swipeUpFullPage(); // swipe UP → page scrolls DOWN
            //System.out.println("⬇ scrollPage → SAFE scroll DOWN (W3C)");
            //Thread.sleep(600);
        }
        catch (Exception e)
        {
            System.out.println("⚠ scrollPage → scroll skipped (UI unstable)");
        }
    }

    public void scrollUp()
    {
        try
        {
            WebElement container = getInnerContainer();
            ((JavascriptExecutor) driver).executeScript("mobile: scrollGesture", Map.of(
                            "elementId", ((RemoteWebElement) container).getId(), "direction", "up", "percent", 0.85));
            System.out.println("↕ scrollPage → INNER scroll UP");
        } catch (Exception e)
        {
            System.out.println("⚠ scrollPage UP failed: " + e.getMessage());
        }
    }

    public void scrollUntilTextVisible(String text)
    {
        for (int i = 0; i < 8; i++)
        {
            try
            {
                driver.findElement(By.xpath("//*[@content-desc='" + text + "']"));
                return;
            } catch (Exception ignored) {}
            scrollDown();
        }
    }

    public boolean scrollUntilXpathVisible(By locator)
    {
        int maxScroll = 12;

        for (int i = 0; i < maxScroll; i++)
        {
            if (!driver.findElements(locator).isEmpty())
            {
                System.out.println("✔ Element found after scroll #" + i);
                return true;
            }
            scrollDown();
        }
        return false;
    }

    public boolean scrollToText(String text)
    {
        try
        {
            driver.findElement(AppiumBy.androidUIAutomator(
                            "new UiScrollable(new UiSelector().scrollable(true))" +
                                    ".scrollIntoView(new UiSelector().textContains(\"" + text + "\"));"));
            System.out.println("✅ Scrolled to: " + text);
            return true;
        } catch (Exception e)
        {
            System.out.println("⚠ Could not scroll to: " + text + " (may already be visible)");
            return false;
        }
    }

    public boolean isFullyVisible(WebElement el)
    {
        int y = el.getRect().y;
        int h = el.getRect().height;
        int screenH = driver.manage().window().getSize().height;
        return y >= 0 && (y + h) <= screenH;
    }

    public void scrollIntoViewIfNeeded(WebElement el)
    {
        try
        {
            if (!isFullyVisible(el))
            {
                ((JavascriptExecutor) driver).executeScript("mobile: scrollGesture",
                        Map.of("direction", "down", "percent", 0.7));
                Thread.sleep(300);
            }
        } catch (Exception ignored) {}
    }
}
