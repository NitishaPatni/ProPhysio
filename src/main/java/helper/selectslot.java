package helper;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

public class selectslot
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;

    public selectslot(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.currentIndex = i;
    }

    // Holds nested JSON data from "schedule" object
    private Map<String, Object> scheduleData;

    public void loadScheduleData(Map<String, Object> data)
    {
        this.scheduleData = data;
    }

    //Shifting Slots
    public void selectSlotAndContinue() throws Exception
    {
        if (scheduleData == null)
        {
            throw new Exception("❌ scheduleData not loaded — call loadScheduleData() first");
        }
        String rawDate = String.valueOf(scheduleData.get("appointmentDate"));
        String slotTime = String.valueOf(scheduleData.get("slotTime"));

        String normalizedDate = normalizeDate(rawDate);
        WebElement dateBlock = scrollAndSelectDate(normalizedDate);
        Thread.sleep(800);

        WebElement matchedSlot = null;
        Set<String> seenSlots = new HashSet<>(); // ✅ track already compared slots
        boolean reachedEnd = false;

        for (int i = 0; i < 15; i++)
        {
            matchedSlot = findSlotButtonInLockedDate(dateBlock, slotTime);
            if (matchedSlot != null) break; // ✅ stop when found

            // ✅ Detect end of scrolling (no new slots shown)
            if (seenSlots.containsAll(getVisibleSlotTimes(dateBlock)))
            {
                reachedEnd = true;
                break;
            }

            // save seen slot start times so we don't re-print
            seenSlots.addAll(getVisibleSlotTimes(dateBlock));

            // scroll inner container
            scrollInsideDateBlockDown(dateBlock);
            Thread.sleep(400);
        }
        if (reachedEnd)
            throw new Exception("❌ Reached end, slot does NOT exist for this date");

        if (matchedSlot == null)
            throw new Exception("❌ Slot NOT found for correct date → " + slotTime);

        // book the slot
        tapExact(matchedSlot);
        waitForNextEnabled();
        clickNextReliableForSlot();
        System.out.println("🎉 Correct Slot booked → " + slotTime);
    }

    private void waitForNextEnabled() throws Exception
    {
        By locator = AppiumBy.accessibilityId("Next");
        for (int i = 0; i < 25; i++)
        {
            try
            {
                WebElement next = driver.findElement(locator);
                if (next.isDisplayed() && next.isEnabled())
                {
                    System.out.println("🟢 Next is ENABLED!");
                    return;
                }
            } catch (Exception ignored) {}
            Thread.sleep(200);
        }
        throw new Exception("❌ Next never enabled — slot not confirmed");
    }

    private void scrollInsideDateBlockDown(WebElement dateBlock)
    {
        int x = dateBlock.getLocation().getX() + dateBlock.getSize().getWidth() / 2;
        int startY = dateBlock.getLocation().getY() + (int)(dateBlock.getSize().getHeight() * 0.80);
        int endY = dateBlock.getLocation().getY() + (int)(dateBlock.getSize().getHeight() * 0.20);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(350), PointerInput.Origin.viewport(), x, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
        System.out.println("↕ Scrolled inside date block (PM reveal safe)");
    }

    private WebElement scrollAndSelectDate(String normalizedDate) throws Exception
    {
        By dateLocator = AppiumBy.accessibilityId(normalizedDate);
        WebElement dateEl = null;

        for (int i = 0; i < 18; i++)  // increased scroll depth
        {
            try {
                WebElement d = driver.findElement(dateLocator);
                if (d.isDisplayed()) {
                    dateEl = d;
                    tapExact(d);
                    System.out.println("🟢 Date found and tapped!");
                    return d;  // ✅ return immediately after tapping
                }
            } catch (Exception ignored) {}

            // ✅ scroll DOWN inside the main container to reach bottom
            scrollInsideContainerDown();
            Thread.sleep(300);
        }
        throw new Exception("❌ Exact date not found even after full scroll → " + normalizedDate);
    }

    private Set<String> getVisibleSlotTimes(WebElement dateBlock)
    {
        Set<String> times = new HashSet<>();
        List<WebElement> slotButtons = dateBlock.findElements(By.xpath(".//android.widget.Button"));

        for (WebElement btn : slotButtons)
        {
            if (!btn.isDisplayed()) continue;

            String d = btn.getAttribute("content-desc");
            if (d == null) continue;

            String normalized = d.split("\n")[0].toLowerCase()
                    .replaceAll("\\s+", " ").trim();

            times.add(normalized);
        }
        return times;
    }


    private void clickNextReliableForSlot() throws Exception
    {
        By locator = AppiumBy.accessibilityId("Next");
        WebElement nextBtn = null;

        // STEP 1 — find visible Next (Compose creates duplicates)
        for (int i = 0; i < 8; i++)
        {
            try
            {
                List<WebElement> all = driver.findElements(locator);
                for (int k = all.size() - 1; k >= 0; k--)
                {
                    if (all.get(k).isDisplayed())
                    {
                        nextBtn = all.get(k);
                        break;
                    }
                }
                if (nextBtn != null) break;
            } catch (Exception ignored) {}

            scrollInsideContainerDown();
            Thread.sleep(250);
        }
        if (nextBtn == null)
            throw new Exception("❌ Next not found");

        System.out.println("🟢 Next located, ensuring visibility...");

        // STEP 2 — make sure the button is fully visible
        for (int i = 0; i < 4; i++)
        {
            if (isElementFullyVisible(nextBtn)) break;
            scrollInsideContainerDown();
            Thread.sleep(200);
        }

        // Get mid-point
        int cx = nextBtn.getLocation().getX() + nextBtn.getSize().getWidth() / 2;
        int cy = nextBtn.getLocation().getY() + nextBtn.getSize().getHeight() / 2;

        // STEP 3 — Try parent wrapper (Compose clickable box)
        try
        {
            WebElement parent = nextBtn.findElement(By.xpath("./.."));
            tapAt(parent.getLocation().getX() + parent.getSize().getWidth() / 2,
                    parent.getLocation().getY() + parent.getSize().getHeight() / 2);
            Thread.sleep(600);

            if (didNavigatePastNext())
            {
                System.out.println("🟢 Next clicked via parent wrapper");
                return;
            }
        } catch (Exception ignored) {}

        // STEP 4 — Tap button center directly
        try
        {
            tapAt(cx, cy);
            Thread.sleep(600);
            if (didNavigatePastNext())
            {
                System.out.println("🟢 Next clicked directly");
                return;
            }
        } catch (Exception ignored) {}

        // STEP 5 — Compose safe zone (TOP 25% of button)
        try
        {
            int safeY = nextBtn.getLocation().getY() + (int)(nextBtn.getSize().getHeight() * 0.25);
            tapAt(cx, safeY);
            Thread.sleep(600);
            if (didNavigatePastNext())
            {
                System.out.println("🟢 Compose-safe hit-zone worked");
                return;
            }
        } catch (Exception ignored) {}

        // STEP 6 — Fallback: tap ABOVE the button (40px)
        try
        {
            int aboveY = Math.max(5, nextBtn.getLocation().getY() - 40);
            tapAt(cx, aboveY);
            Thread.sleep(700);

            if (didNavigatePastNext())
            {
                System.out.println("🟢 Above-button overlay hit worked");
                return;
            }
        } catch (Exception ignored) {}
        throw new Exception("❌ Next button did NOT respond after all safe tap attempts");
    }

    private boolean didNavigatePastNext()
    {
        try
        {
            // If Next still exists on the screen, we did NOT navigate
            driver.findElement(AppiumBy.accessibilityId("Next"));
            return false;  // still on same page
        } catch (Exception e) {
            return true;   // Next not found → navigated to next page
        }
    }

    private boolean isElementFullyVisible(WebElement el)
    {
        int y = el.getLocation().getY();
        int h = el.getSize().getHeight();
        int screenH = driver.manage().window().getSize().height;
        return y >= 0 && (y + h) <= screenH;
    }

    private String normalizeDate(String input) throws Exception
    {
        String[] formats = {"dd/MM/yy","dd-MM-yy","dd/MM/yyyy","dd-MM-yyyy",
                "dd MMM yyyy","dd MMM yy","yyyy-MM-dd"};
        LocalDate parsed = null;
        for (String f : formats)
        {
            try
            { parsed = LocalDate.parse(input, DateTimeFormatter.ofPattern(f));
                break;
            }
            catch (Exception ignored) {}
        }
        if (parsed == null) throw new Exception("Invalid date format: " + input);
        int day = parsed.getDayOfMonth();
        String suffix = (day >= 11 && day <= 13) ? "th" :
                (day % 10 == 1) ? "st" :
                        (day % 10 == 2) ? "nd" :
                                (day % 10 == 3) ? "rd" : "th";
        return day + suffix + " " + parsed.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " +
                parsed.getYear();
    }

    private void scrollInsideContainerDown()
    {
        try
        {
            WebElement c = getSlotsContainer();
            int startX = c.getLocation().getX() + c.getSize().getWidth() / 2;
            int startY = c.getLocation().getY() + (int) (c.getSize().getHeight() * 0.78);
            int endY = c.getLocation().getY() + (int) (c.getSize().getHeight() * 0.22);
            swipeAbsolute(startX, startY, startX, endY, 350);
            System.out.println("↕ Inner container scrolled DOWN");
        } catch (Exception e)
        {
            System.out.println("⚠ scrollInsideContainerDown failed: " + e.getMessage());
        }
    }

    private void performSequence(Sequence seq)
    {
        driver.perform(Collections.singletonList(seq));
    }

    private Sequence createTap(int x, int y)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        return tap;
    }

    private Sequence createSwipe(int startX, int startY, int endX, int endY, int durationMs)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(durationMs), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        return swipe;
    }

    private void tapExact(WebElement el)
    {
        int x = el.getLocation().getX() + el.getSize().getWidth() / 2;
        int y = el.getLocation().getY() + el.getSize().getHeight() / 2;
        performSequence(createTap(x, y));
    }

    private void tapAt(int x, int y)
    {
        performSequence(createTap(x, y));
    }

    private void swipeAbsolute(int sx, int sy, int ex, int ey, int ms)
    {
        performSequence(createSwipe(sx, sy, ex, ey, ms));
    }

    // Container helpers
    private WebElement getSlotsContainer()
    {
        // Based on your XML: the first scrollable android.view.View is the date/slot container.
        return driver.findElement(By.xpath("//android.view.View[@scrollable='true'][1]"));
    }

    private WebElement findSlotButtonInLockedDate(WebElement dateBlock, String slotTime)
    {
        try
        {
            // Normalize JSON slot
            String target = slotTime.toLowerCase()
                    .replaceAll("\\s+", " ").trim();

            List<WebElement> slotButtons = dateBlock.findElements(By.xpath(".//android.widget.Button"));

            for (WebElement btn : slotButtons)
            {
                if (!btn.isDisplayed()) continue;

                String desc = btn.getAttribute("content-desc");
                if (desc == null) continue;

                // UI content-desc contains full slot text
                String uiText = desc.split("\n")[0].toLowerCase()
                        .replaceAll("\\s+", " ").trim();

                System.out.println("COMPARE SLOT → UI: [" + uiText + "] | Target: [" + target + "]");

                if (uiText.equals(target))
                {
                    System.out.println("🎯 EXACT SLOT MATCHED → " + uiText);
                    return btn;
                }
            }
        } catch (Exception e)
        {
            System.out.println("⚠ Slot lookup failed: " + e.getMessage());
        }
        return null;
    }

}
