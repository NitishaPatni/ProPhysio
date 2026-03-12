package pages.patient;

import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.util.*;

public class newComplaint {

    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;

    private final By continueBtn = AppiumBy.accessibilityId("Continue");
    private final By noteTextBox = AppiumBy.className("android.widget.EditText");
    private final By saveBtn = AppiumBy.accessibilityId("Save");

    public newComplaint(AppiumDriver driver, int index) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
    }

    public enum BodyPart
    {
        CHEST(0.50, 0.25),
        CORE(0.64, 0.40),
        UPPER_LEG(0.64, 0.60),
        //LEFT_KNEE(0.64, 0.70),
        LOWER_LEG(0.64, 0.725),
        //LEFT_FOOT(0.64, 0.825),
      //  RIGHT_KNEE(0.39, 0.70),
        //RIGHT_FOOT(0.36, 0.825),
        RIGHT_LOWER_LEG(0.36, 0.725),
        //LEFT_ARM(0.79, 0.33),
        LEFT_ELBOW(0.79, 0.38),
        //RIGHT_ARM(0.21, 0.33),
        RIGHT_ELBOW(0.21, 0.38),
        LEFT_FOOT(0.36, 0.825),
        RIGHT_FOOT(0.64, 0.825),
        LEFT_KNEE(0.36, 0.70),
        RIGHT_KNEE(0.64, 0.70),
        LEFT_ARM(0.21, 0.33),
        RIGHT_ARM(0.79, 0.33);


        public final double x, y;
        BodyPart(double x, double y) { this.x = x; this.y = y; }
    }

    // ✅ Wait for Unity canvas (robust version)
    private WebElement waitForUnityCanvasReady()
    {
        long start = System.currentTimeMillis();
        WebElement candidate = null;
        List<String> possibleClasses = Arrays.asList("com.unity3d.player.UnityPlayer",
                "android.view.SurfaceView", "android.view.View");

        while (System.currentTimeMillis() - start < 20000)
        {
            for (String cls : possibleClasses)
            {
                for (WebElement el : driver.findElements(AppiumBy.className(cls)))
                {
                    int h = el.getRect().height;
                    if (el.isDisplayed() && h > 400)
                    {
                        System.out.println("🟩 Canvas ready (" + cls + ", height=" + h + ")");
                        return el;
                    }
                    candidate = el;
                }
            }
            try
            {
                Thread.sleep(500);
            }
            catch (InterruptedException ignored)
            {}
        }

        if (candidate != null)
        {
            System.out.println("⚠ Using fallback canvas height=" + candidate.getRect().height);
            return candidate;
        }
        throw new RuntimeException("❌ Unity canvas not found after waiting 20 s");
    }

    // ✅ Tapping functions (unchanged)
    private WebElement getBodyCanvasElement()
    {
        for (WebElement el : driver.findElements(AppiumBy.className("com.unity3d.player.UnityPlayer")))
        {
            if (el.isDisplayed() && el.getRect().height > 400) return el;
        }
        for (WebElement el : driver.findElements(AppiumBy.className("android.view.SurfaceView")))
        {
            if (el.isDisplayed() && el.getRect().height > 400) return el;
        }
        return driver.findElement(AppiumBy.xpath("(//android.view.View)[last()]"));
    }

    private void tapOnBodyDiagram(double xPercent, double yPercent) throws InterruptedException
    {
        WebElement body = getBodyCanvasElement();
        Rectangle rect = body.getRect();

        int tapX = rect.getX() + (int)(rect.getWidth() * xPercent);
        int tapY = rect.getY() + (int)(rect.getHeight() * yPercent);

        Map<String, Object> tapParams = new HashMap<>();
        tapParams.put("x", tapX);
        tapParams.put("y", tapY);
        tapParams.put("duration", 50);
        ((JavascriptExecutor) driver).executeScript("mobile: clickGesture", tapParams);

        Thread.sleep(800);
    }

    private void tapOnBodyDiagramMirrored(double xPercent, double yPercent) throws InterruptedException
    {
        tapOnBodyDiagram(1 - xPercent, yPercent);
    }

    // ✅ Main selection method
    private void selectBodyPart(String noteText, boolean mirror, String... partNames) throws Exception
    {
        System.out.println("➡ Starting selection for " + Arrays.toString(partNames));

        List<BodyPart> validParts = new ArrayList<>();
        for (String name : partNames)
        {
            try
            {
                validParts.add(BodyPart.valueOf(name.trim().toUpperCase()));
            } catch (IllegalArgumentException e)
            {
                System.out.println("⚠ Invalid body part name skipped: " + name);
            }
        }

        for (BodyPart part : validParts)
        {
            System.out.println("\n🟩 Selecting " + part.name());
            try
            {
               // if (mirror) tapOnBodyDiagramMirrored(part.x, part.y);
                //else tapOnBodyDiagram(part.x, part.y);

                if (requiresMirroring(part)) {
                    tapOnBodyDiagramMirrored(part.x, part.y);
                } else {
                    tapOnBodyDiagram(part.x, part.y);
                }


                WebElement confirmBubble = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.xpath("//*[contains(@content-desc,'confirm') or contains(@text,'confirm')]")));
                confirmBubble.click();

                WebElement noteBox = wait.until(ExpectedConditions.visibilityOfElementLocated(noteTextBox));
                noteBox.click();
                Thread.sleep(300);
                driver.executeScript("mobile: type", ImmutableMap.of("text", noteText));
                System.out.println("✏ Typed note → " + noteText);

                wait.until(ExpectedConditions.elementToBeClickable(saveBtn)).click();
                System.out.println("💾 Saved note for " + part.name());

                // Wait for overlay and canvas reload
                try
                {
                    WebElement toast = driver.findElement(AppiumBy.xpath(
                            "//*[contains(@content-desc,'Pain point added successfully') or contains(@text,'Pain point added successfully')]"));
                    new WebDriverWait(driver, Duration.ofSeconds(8)).until(ExpectedConditions.invisibilityOf(toast));
                    Thread.sleep(2000);
                } catch (Exception e)
                {
                    Thread.sleep(1000);
                }

                for (int retry = 0; retry < 2; retry++)
                {
                    try
                    {
                        waitForUnityCanvasReady();
                        break;
                    } catch (Exception e)
                    {
                        if (retry == 1) throw e;
                        Thread.sleep(2000);
                    }
                }
                System.out.println("✅ Completed selection for: " + part.name());
            } catch (Exception e)
            {
                System.out.println("❌ Error selecting " + part.name() + ": " + e.getMessage());
            }
        }
    }

    private boolean requiresMirroring(BodyPart part) {
        return part.name().startsWith("LEFT") || part.name().startsWith("RIGHT");
    }

    // ✅ Continue button click
    private void clickContinue() throws InterruptedException
    {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(continueBtn));
        Rectangle rect = btn.getRect();
        int tapX = rect.getX() + rect.getWidth() / 2;
        int tapY = rect.getY() + rect.getHeight() / 2;

        Map<String, Object> tap = new HashMap<>();
        tap.put("x", tapX);
        tap.put("y", tapY);
        tap.put("duration", 80);
        ((JavascriptExecutor) driver).executeScript("mobile: clickGesture", tap);
        Thread.sleep(1000);
    }

    // ✅ JSON-driven body selection (UPDATED to use painNote)
    private void selectPainAreas(String painCSV, String noteCSV) throws Exception
    {
        System.out.println("📌 Page: Pain Body Map : ");

        if (painCSV == null || painCSV.isBlank())
        {
            System.out.println("⚠ No pain areas provided, skipping");
            clickContinue();
            return;
        }

        String[] painParts = Arrays.stream(painCSV.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .toArray(String[]::new);

        String[] notes = (noteCSV != null && !noteCSV.isBlank())
                ? noteCSV.split(",")
                : new String[painParts.length];

        System.out.println("🩻 Selected parts: " + Arrays.toString(painParts));

        for (int i = 0; i < painParts.length; i++)
        {
            String noteText =
                    (i < notes.length && !notes[i].isBlank())
                            ? notes[i].trim()
                            : "Automated note";

            selectBodyPart(noteText, false, painParts[i]);
        }

        System.out.println("✅ Completed Pain Area Page");
    }

    public void completebodypartselection(String painAreaCSV, String painNoteCSV) throws Exception
    {
        selectPainAreas(painAreaCSV, painNoteCSV);
    }
}
