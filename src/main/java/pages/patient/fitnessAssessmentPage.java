package pages.patient;


import core.ButtonActions;
import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import java.time.Duration;
import java.util.*;


public class fitnessAssessmentPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final ButtonActions buttonActions;
    private final scrollPage scroll;

    private final By seekBars = AppiumBy.className("android.widget.SeekBar");
    private final By continueBtn = AppiumBy.accessibilityId("Continue");
    private final By skipBtn = AppiumBy.accessibilityId("Skip");

    public fitnessAssessmentPage(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.buttonActions = new ButtonActions(driver);
        this.scroll = new scrollPage(driver);
    }

    // ================= SKIP HELPERS =================
    private String skipAfter()
    {
        String v = jsonReader.get(currentIndex, "skipAfter");
        return v == null ? "none" : v.trim().toLowerCase();
    }

    private boolean shouldSkipAfter(String page)
    {
        return skipAfter().equals(page.toLowerCase());
    }

    private void clickSkipAndExit()
    {
        WebElement skip = wait.until(ExpectedConditions.elementToBeClickable(skipBtn));
        skip.click();
        System.out.println("⏭ Fitness flow skipped");
    }

    // ✅ TAP ON SLIDER — STABLE & DOES NOT TRIGGER BACK GESTURE
    private void tapOnSlider(WebElement slider, double percentage)
    {
        Rectangle rect = slider.getRect();
        int tapX = rect.getX() + (int) (rect.getWidth() * percentage);
        int tapY = rect.getY() + (rect.getHeight() / 2);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), tapX, tapY));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
    }

    // ✅ Fallback tap (when slider is not SeekBar but custom view)
    private void tapAtPoint(int x, int y)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
    }

    // ✅ Scroll to label ("Morning", "Afternoon", etc.)
    private void scrollTo(String label)
    {
        try
        {
            driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))" + ".scrollIntoView(new UiSelector().descriptionContains(\"" + label + "\"))"));
        } catch (Exception e)
        {
            driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))" + ".scrollIntoView(new UiSelector().textContains(\"" + label + "\"))"));
        }
    }

    // ✅ SET SLIDER VALUE (tap nearest slider to label)
    private void setSliderValue(String label, String jsonKey) throws Exception
    {
        System.out.println("➡ Setting: " + label);
        scrollTo(label);
        double percent = Double.parseDouble(jsonReader.get(currentIndex, jsonKey));

        // Find the label element first
        WebElement labelElement = driver.findElement(AppiumBy.xpath("//*[contains(@content-desc,'" + label + "') or contains(@text,'" + label + "')]"));
        Rectangle labelRect = labelElement.getRect();
        int labelCenterY = labelRect.getY() + (labelRect.getHeight() / 2);

        // Find all seekBars and match nearest by Y to the label
        List<WebElement> sliders = driver.findElements(seekBars);
        WebElement nearestSlider = null;
        int minDistance = Integer.MAX_VALUE;
        for (WebElement slider : sliders)
        {
            Rectangle sliderRect = slider.getRect();
            int sliderCenterY = sliderRect.getY() + (sliderRect.getHeight() / 2);
            int distance = Math.abs(sliderCenterY - labelCenterY);
            if (distance < minDistance)
            {
                minDistance = distance;
                nearestSlider = slider;
            }
        }
        if (nearestSlider != null)
        {
            tapOnSlider(nearestSlider, percent);
            System.out.println(" ✅ " + label + " → " + percent);
        } else
        {
            // ✅ Fallback if no slider found (custom slider)
            int x = (int) (driver.manage().window().getSize().width * percent);
            int y = labelRect.getY() + 120;
            tapAtPoint(x, y);
            System.out.println(" ✅ " + label + " (fallback) → " + percent);
        }
    }

    // ✅ Click multiple options using native Android scrolling (NO swipeGesture)
    private int clickMultipleWithScroll(String csvOptions, String optionType)
    {
        List<String> options = Arrays.asList(csvOptions.split("\\s*,\\s*"));
        int successCount = 0;
        for (String option : options)
        {
            System.out.println("➡ Trying to select " + optionType + ": " + option);
            try
            {
                // ✅ UiAutomator2 native scrolling - CRASH PROOF
                String uiScrollableCmd = "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(" + "new UiSelector().description(\"" + option + "\"));";
                WebElement element = driver.findElement(AppiumBy.androidUIAutomator(uiScrollableCmd));
                element.click();
                System.out.println("✅ " + optionType + " selected: " + option);
                successCount++;
            } catch (Exception e)
            {
                System.out.println("❌ ERROR: " + optionType + " not found: '" + option + "'");
            }
        }
        return successCount;
    }

    // Reusable "Continue" click inside this page class
    private void clickContinue()
    {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
        if (!btn.getAttribute("enabled").equalsIgnoreCase("true"))
        {
            throw new IllegalStateException("Continue button is disabled.");
        }
        btn.click();
        System.out.println("➡ Clicked \"Continue\"");
    }

    // ✅ PAGE 1: FITNESS LEVEL (single slider)
    private void fitnessLevelPage() throws Exception
    {
        System.out.println("📌 Page 1: Fitness Level");
        double percent = Double.parseDouble(jsonReader.get(currentIndex, "fitnessLevel"));
        WebElement slider = wait.until(ExpectedConditions.presenceOfElementLocated(seekBars));
        tapOnSlider(slider, percent);
        wait.until(ExpectedConditions.elementToBeClickable(continueBtn)).click();
        System.out.println("✅ Fitness Level Submitted\n");
    }


    // ✅ PAGE 2: DAILY ACTIVITY (4 sliders)
    private void dailyActivityPage() throws Exception
    {
        System.out.println("📌 Page 2: Daily Activity");
        setSliderValue("Morning", "morningActivity");
        setSliderValue("Afternoon", "afternoonActivity");
        setSliderValue("Evening", "eveningActivity");
        setSliderValue("Night", "nightActivity");
        wait.until(ExpectedConditions.elementToBeClickable(continueBtn)).click();
        System.out.println("✅ Daily Activity Submitted\n");
    }


    // ✅ PAGE 3: Select Health Condition
    private void selectHealthCondition(String healthCSV) throws Exception
    {
        System.out.println("\n📌 Page 3: Health Conditions");
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//*[contains(@content-desc,'Tell us about your health')]")));
        if (healthCSV == null || healthCSV.trim().isEmpty())
        {
            throw new Exception("❌ ERROR: Health Condition selection is required.\n➡ No Health Condition provided.");
        }
        List<String> conditions = Arrays.asList(healthCSV.split("\\s*,\\s*"));
        int selectedCount = 0;

        for (String condition : conditions)
        {
            System.out.println("➡ Selecting: " + condition);
            try
            {
                // ✅ Scroll until visible
                String uiScrollableCmd = "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(" + "new UiSelector().descriptionContains(\"" + condition + "\"));";
                WebElement label = driver.findElement(AppiumBy.androidUIAutomator(uiScrollableCmd));

                // ✅ The checkbox is AFTER the label in this UI tree → use following-sibling
                WebElement checkBox = label.findElement(By.xpath(".//android.widget.CheckBox"));
                checkBox.click();
                selectedCount++;
                System.out.println("✅ Selected: " + condition);
            } catch (Exception e)
            {
                System.out.println("❌ NOT FOUND (xpath-sibling fallback): " + condition);
                try {
                    // ✅ Backup: click the whole row if checkbox not clickable
                    driver.findElement(AppiumBy.xpath("//*[contains(@content-desc,'" + condition + "')]")).click();
                    System.out.println("✅ Selected via fallback tap: " + condition);
                    selectedCount++;
                } catch (Exception ignored) {}
            }
        }
        if (selectedCount == 0)
        {
            throw new Exception("\n❌ ERROR: No matching health options selected.\n➡ JSON provided: " + healthCSV);
        }
        clickContinue();
        System.out.println("✅ Health Condition Submitted\n");
    }

    //Summary Page
    private void summaryPage() throws Exception
    {
        System.out.println("📝 Loading Summary Page...");
        Thread.sleep(1500);
        System.out.println("✅ Summary page reached.");
    }

    //✅ MAIN FLOW (called from MainFlowTest)
    public boolean completeFitnessAssessment() throws Exception
    {
        System.out.println("🚀 Starting Fitness Assessment Flow...");

        // ===== PAGE 1 =====
        if (driver.findElements(seekBars).size() == 1)
        {
            fitnessLevelPage();
            Thread.sleep(600);
            if (shouldSkipAfter("fitnessLevel"))
            {
                clickSkipAndExit();
                return true;
            }
        }

        // ===== PAGE 2 =====
        dailyActivityPage();
        Thread.sleep(600);
        if (shouldSkipAfter("dailyActivity"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== UPLOAD REPORT =====
        uploadHealthReport reportUpload = new uploadHealthReport(driver, currentIndex);
        reportUpload.completeUploadReport();
        Thread.sleep(600);
        if (shouldSkipAfter("uploadReport"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== HEALTH CONDITION =====
        String condition = jsonReader.get(currentIndex, "healthCondition");
        selectHealthCondition(condition);
        Thread.sleep(600);
        if (shouldSkipAfter("healthCondition"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== PAIN DIAGRAM =====
        bodyDiagram diagram = new bodyDiagram(driver, currentIndex);
        diagram.completebodypartselection(
                AppiumBy.xpath("//*[contains(@content-desc,'Where are you experiencing pain')]"), "Pain Body Map");
        if (!scroll.scrollToDone())
        {
            throw new RuntimeException("❌ Done button not reachable");
        }
        buttonActions.clickDone();

        System.out.println("🎉 Fitness Assessment Completed!");
        return false;   // 🔥 NOT SKIPPED
    }
}
