package pages.patient;

import core.ButtonActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class assessmentHealthPage
{

    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final ButtonActions buttonActions;
    private int currentIndex;

    // ✅ Constructor
    public assessmentHealthPage(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.buttonActions = new ButtonActions(driver);
        this.currentIndex = i;
    }

    // ✅ Click multiple options using native Android scrolling (NO swipeGesture)
    private int clickMultipleWithScroll(String csvOptions, String optionType)
    {
        List<String> options = Arrays.asList(csvOptions.split("\\s*,\\s*"));
        int successCount = 0;

        for (String option : options) {System.out.println("➡ Trying to select " + optionType + ": " + option);

            try
            {
                // ✅ UiAutomator2 native scrolling - CRASH PROOF
                String uiScrollableCmd =
                        "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(" + "new UiSelector().description(\"" + option + "\"));";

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
    // ================= SKIP HELPERS =================
    private String skipAfter()
    {
        String value = jsonReader.get(currentIndex, "skipAfter");
        return value == null ? "none" : value.trim().toLowerCase();
    }

    private boolean shouldSkipAfter(String pageKey)
    {
        return skipAfter().equals(pageKey.toLowerCase());
    }

    private void clickSkipAndExit()
    {
        WebElement skip = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Skip")));
        skip.click();
        System.out.println("⏭ Flow skipped after current page");
    }

    // === STEP 2: Goals ===
    private void selectGoals(String goalsCSV) throws Exception
    {
        System.out.println("🎯 Selecting Goals...");
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//*[contains(@content-desc,'Goal')]")));

        if (goalsCSV == null || goalsCSV.trim().isEmpty())
        {
            throw new Exception("❌ ERROR: Goal selection is required.\n➡ No goal value provided.");
        }

        int selectedCount = clickMultipleWithScroll(goalsCSV, "Goal");

        WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Next")));

        String enabledState = nextBtn.getAttribute("enabled");
        if (enabledState.equals("false")) {
            throw new Exception("❌ ERROR: NEXT button is DISABLED.\n➡ Goal must be selected.\n➡ Provided: " + goalsCSV);
        }

        nextBtn.click();
        Thread.sleep(800);
        System.out.println("✅ Goals step completed.");
    }

    // === STEP 3: Food Preferences ===
    private void selectFoodPreferences(String foodCSV) throws Exception {

        System.out.println("🍽 Selecting Food Preferences...");
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//*[contains(@content-desc,'Food') or contains(@content-desc,'Preference')]")));

        if (foodCSV == null || foodCSV.trim().isEmpty()) {
            throw new Exception("❌ ERROR: Food Preference selection is required.\n➡ No food preference provided.");
        }

        int selectedCount = clickMultipleWithScroll(foodCSV, "Food Preference");

        WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Next")));

        if (nextBtn.getAttribute("enabled").equals("false")) {
            throw new Exception("❌ ERROR: NEXT button DISABLED.\n➡ You must select food preference.\n➡ Provided: " + foodCSV);
        }

        nextBtn.click();
        Thread.sleep(800);
        System.out.println("✅ Food Preference step completed.");
    }

    // === STEP 5: Daily consumption ===
    private void selectDailyItems(String itemsCSV) throws Exception {

        System.out.println("🥗 Selecting Daily Consumption Items...");
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//*[contains(@content-desc,'Tag items') or contains(@content-desc,'daily basis')]")));

        if (itemsCSV == null || itemsCSV.trim().isEmpty()) {
            throw new Exception("❌ ERROR: Daily Consumption selection is required.\n➡ No items provided.");
        }

        int selectedCount = clickMultipleWithScroll(itemsCSV, "Daily Item");

        WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Next")));

        if (nextBtn.getAttribute("enabled").equals("false")) {
            throw new Exception("❌ ERROR: NEXT button DISABLED.\n➡ You must select Daily Consumption item.\n➡ Provided: " + itemsCSV);
        }

        nextBtn.click();
        Thread.sleep(800);
        System.out.println("✅ Daily Consumption step completed.");
    }

    // === STEP 6: Water Intake ===
    private WebElement findFirstCounterRow()
    {
        List<WebElement> rows = driver.findElements(AppiumBy.className("android.view.View"));

        for (WebElement row : rows)
        {
            Rectangle r = row.getRect();

            // Counter rows are wide horizontal containers
            if (r.getWidth() > driver.manage().window().getSize().width * 0.8
                    && r.getHeight() < 200 && row.isDisplayed())
            {
                return row;
            }
        }

        throw new RuntimeException("❌ Counter row not found");
    }

    private WebElement findPlusButtonFromRow()
    {
        WebElement row = findFirstCounterRow();

        List<WebElement> children = row.findElements(AppiumBy.androidUIAutomator("new UiSelector().clickable(true)"));

        if (children.isEmpty())
            throw new RuntimeException("❌ No clickable elements in counter row");

        // PLUS is the LAST clickable in the row
        return children.get(children.size() - 1);
    }

    private WebElement findMinusButtonFromRow()
    {
        WebElement row = findFirstCounterRow();

        List<WebElement> children = row.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().clickable(true)"));

        if (children.isEmpty())
            throw new RuntimeException("❌ No clickable elements in counter row");

        // MINUS is the FIRST clickable in the row
        return children.get(0);
    }

    private void selectWaterIntake(String waterIntake) throws Exception
    {
        System.out.println("💧 Selecting Water Intake...");

        // Let Compose finish rendering
        Thread.sleep(1500);

        // Handle NOT SURE
        if ("Not Sure".equalsIgnoreCase(waterIntake))
        {
            driver.findElement(AppiumBy.accessibilityId("Not Sure")).click();

            //buttonActions.clickNext();
            System.out.println("🤷 Selected Not Sure");
            return;
        }

        int target;
        try
        {
            target = Integer.parseInt(waterIntake);
        }
        catch (NumberFormatException e)
        {
            throw new Exception("❌ Invalid waterIntake value: " + waterIntake);
        }

        if (target <= 0)
            throw new Exception("❌ waterIntake must be > 0");

        WebElement plus = findPlusButtonFromRow();

        for (int i = 0; i < target; i++)
        {
            plus.click();
            Thread.sleep(250);
        }

        System.out.println("💧 Water intake set to: " + target);

        buttonActions.clickNext();
        System.out.println("✅ Water Intake step completed.");
    }

    // === STEP 7: ExercisePreference ===
    private void selectExercisePreference(String preference) throws Exception
    {
        System.out.println("🏃 Selecting Exercise Preference...");
        Thread.sleep(1200);

        if ("SKIP".equalsIgnoreCase(preference))
        {
            driver.findElement(AppiumBy.accessibilityId("Skip")).click();
            System.out.println("⏭ Exercise Preference skipped");
            return;
        }

        List<WebElement> clickables = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().clickable(true)")
        );

        List<WebElement> options = new java.util.ArrayList<>();

        for (WebElement el : clickables)
        {
            Rectangle r = el.getRect();

            if (r.getWidth() > driver.manage().window().getSize().width * 0.7
                    && r.getHeight() < 200
                    && el.isDisplayed())
            {
                options.add(el);
            }
        }

        if (options.size() < 2)
            throw new RuntimeException("❌ Exercise options not found");

        WebElement optionToSelect;

        if ("ONE_SITTING".equalsIgnoreCase(preference))
        {
            optionToSelect = options.get(0);
        }
        else if ("SPREAD_THROUGH_DAY".equalsIgnoreCase(preference))
        {
            optionToSelect = options.get(1);
        }
        else
        {
            throw new Exception("❌ Invalid exercisePreference: " + preference);
        }

        optionToSelect.click();
        System.out.println("✅ Exercise preference selected: " + preference);

        WebElement nextBtn = driver.findElement(AppiumBy.accessibilityId("Next"));
        nextBtn.click();
        System.out.println("➡ Next clicked");
    }

    // === STEP 8: Exercise Time Selection ===
    private void tapAt(int x, int y)
    {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    private void selectExerciseTime(String exerciseTime) throws Exception
    {
        System.out.println("⏰ Selecting Exercise Time...");
        Thread.sleep(1500); // allow Compose to settle

        // Handle NOT SURE
        if ("Not Sure".equalsIgnoreCase(exerciseTime))
        {
            driver.findElement(AppiumBy.accessibilityId("Not Sure")).click();

            //buttonActions.clickSubmit();
            System.out.println("🤷 Exercise time skipped");
            return;
        }

        // Parse target time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime targetTime;

        try
        {
            targetTime = LocalTime.parse(exerciseTime, formatter);
        }
        catch (Exception e)
        {
            throw new Exception("❌ Invalid exerciseTime format. Use HH:mm (e.g. 12:30)");
        }

        Dimension size = driver.manage().window().getSize();
        int centerX = size.width / 2;
        int centerY = size.height / 2;

        // Left / Right tap zones
        int leftTapX  = (int) (size.width * 0.25);
        int rightTapX = (int) (size.width * 0.75);

        // Y coordinate where time wheel is visible
        int wheelY = (int) (size.height * 0.55);

        // Try to read current time (best effort)
        LocalTime currentTime = null;
        try
        {
            WebElement timeEl = driver.findElement(
                    AppiumBy.androidUIAutomator(
                            "new UiSelector().textMatches(\"\\\\d{2}:\\\\d{2}\")")
            );
            currentTime = LocalTime.parse(timeEl.getText(), formatter);
        }
        catch (Exception ignored)
        {
            System.out.println("ℹ Could not read current time, moving blindly");
        }

        int steps;

        if (currentTime != null)
        {
            steps = (int) Duration.between(currentTime, targetTime).toMinutes() / 30;
        }
        else
        {
            // Blind scroll: assume max 24 steps (12 hours)
            steps = 24;
        }

        int taps = Math.abs(steps);
        boolean moveForward = steps >= 0;

        for (int i = 0; i < taps; i++)
        {
            if (moveForward)
                tapAt(rightTapX, wheelY);
            else
                tapAt(leftTapX, wheelY);

            Thread.sleep(300);
        }

        System.out.println("⏰ Exercise time set to: " + exerciseTime);

        buttonActions.clickSubmit();
        System.out.println("➡ Submit clicked");
    }

    // === STEP 9: Summary ===
    private void summaryPage() throws Exception
    {
        System.out.println("📝 Loading Summary Page...");
        Thread.sleep(1500);
        System.out.println("✅ Summary page reached.");
    }


    // === MAIN EXECUTION FLOW ===
    public boolean completeAssessmentFlow() throws Exception {

        System.out.println("🚀 Starting Full Assessment Flow...");

        String goal = jsonReader.get(currentIndex, "assessmentGoal");
        String foodPrefer = jsonReader.get(currentIndex, "foodPreferences");
        String dailyItems = jsonReader.get(currentIndex, "dailyItems");
        String waterIntake = jsonReader.get(currentIndex, "waterIntake");
        String exercisePreference = jsonReader.get(currentIndex, "exercisePreference");
        String exerciseTime = jsonReader.get(currentIndex, "exerciseTime");

        // ===== STEP 2: GOALS =====
        selectGoals(goal);
        Thread.sleep(600);
        if (shouldSkipAfter("goals"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== STEP 3: FOOD PREFERENCES =====
        selectFoodPreferences(foodPrefer);
        Thread.sleep(600);
        if (shouldSkipAfter("foodPreferences"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== STEP 5: DAILY ITEMS =====
        selectDailyItems(dailyItems);
        Thread.sleep(600);
        if (shouldSkipAfter("dailyItems"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== STEP 6: WATER INTAKE =====
        selectWaterIntake(waterIntake);
        Thread.sleep(600);
        if (shouldSkipAfter("waterIntake"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== STEP 7: EXERCISE PREFERENCE =====
        selectExercisePreference(exercisePreference);
        Thread.sleep(600);
        if (shouldSkipAfter("exercisePreference"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== STEP 8: EXERCISE TIME =====
        selectExerciseTime(exerciseTime);
        Thread.sleep(600);
        if (shouldSkipAfter("exerciseTime"))
        {
            clickSkipAndExit();
            return true;
        }

        // ===== STEP 9: SUMMARY =====
        summaryPage();
        buttonActions.clickDone();

        System.out.println("🎉 Assessment Flow Completed Successfully!");
        return false;
    }
}
