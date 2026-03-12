package pages.physio;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ScreenshotManager;
import utils.jsonReader;

import java.time.Duration;
import java.util.Collections;
import java.util.regex.Pattern;

public class addPeopleButton
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int index;

    private final By patientButton = AppiumBy.accessibilityId("Patient");
    private final By otherButton = AppiumBy.accessibilityId("Other");

    public addPeopleButton(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.index= i;
    }
    public void clickonPatientButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(patientButton));
        driver.findElement(patientButton).click();
        System.out.println("Adding People");
    }

    public void clickonOthersButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(otherButton));
        driver.findElement(otherButton).click();
        System.out.println("Adding Others");
    }

    //------------ ADD PEOPLE FLOW -----------//

    // ---------- Add New Patient Page Locators ----------

    // Text fields (order-based, safest for Compose UI)
    private final By firstNameField  = By.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View[2]/android.view.View[2]/android.view.View/android.widget.EditText[1]");
    private final By lastNameField   = By.xpath("(//android.widget.EditText)[2]");
    private final By mobileField     = By.xpath("(//android.widget.EditText)[3]");
    private final By emailField      = By.xpath("(//android.widget.EditText)[4]");

    // Gender dropdown
    private final By genderDropdown = AppiumBy.accessibilityId("Male");

    // Next / Cancel buttons
    private final By nextButton      = AppiumBy.accessibilityId("Next");
    private final By cancelButton    = AppiumBy.accessibilityId("Cancel");

    private void require(String value, String field)
    {
        if (value == null || value.trim().isEmpty())
            throw new RuntimeException("❌ " + field + " is mandatory");
    }

    private void validateName(String value, String field)
    {
        require(value, field);
        if (!value.matches("[a-zA-Z ]{2,50}"))
            throw new RuntimeException("❌ Invalid " + field + ": " + value);
    }

    private void validateMobile(String mobile)
    {
        require(mobile, "Mobile");
        if (!mobile.matches("[6-9]\\d{9}"))
            throw new RuntimeException("❌ Invalid Mobile number: " + mobile);
    }

    private void validateEmail(String email)
    {
        require(email, "Email");
        if (!Pattern.matches("^[A-Za-z0-9+_.-]+@(.+)$", email))
            throw new RuntimeException("❌ Invalid Email format: " + email);
    }

    private void validateGender(String gender)
    {
        require(gender, "Gender");
        if (!gender.equalsIgnoreCase("male") &&
                !gender.equalsIgnoreCase("female") &&
                !gender.equalsIgnoreCase("other"))
            throw new RuntimeException("❌ Invalid Gender: " + gender);
    }

    private void type(By locator, String value, String label)
    {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        field.click();

        // DO NOT clear() for Compose
        field.sendKeys(value);

        // 🔐 VERIFY text actually entered
        String entered = field.getText();
        if (!entered.contains(value))
        {
            throw new RuntimeException("❌ Failed entering " + label + " | Expected: " + value + " | Found: " + entered);
        }

        System.out.println("✔ " + label + " entered: " + entered);

        // small wait for Compose state commit
        try { Thread.sleep(400); } catch (InterruptedException ignored) {}
    }

    private void hideKeyboardSafely()
    {
        try
        {
            driver.navigate().back();   // hides keyboard in 99% cases
            System.out.println("⌨ Keyboard dismissed using BACK");
            Thread.sleep(500);
        }
        catch (Exception ignored) {}
    }

    private void scrollDownSlightly()
    {
        int h = driver.manage().window().getSize().height;
        int w = driver.manage().window().getSize().width;

        int startX = w / 2;
        int startY = (int) (h * 0.75);
        int endY   = (int) (h * 0.45);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(400),
                PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }

    private void tapCenter(By locator)
    {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

        int x = el.getLocation().getX() + el.getSize().getWidth() / 2;
        int y = el.getLocation().getY() + el.getSize().getHeight() / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    private void selectGender(String gender)
    {
        try
        {
            System.out.println("🧪 Selecting Gender = " + gender);

            // 1️⃣ Tap Gender field (open dropdown)
            By genderField = AppiumBy.accessibilityId("Male");
            tapCenter(genderField);
            System.out.println("⬇ Gender dropdown opened");

            Thread.sleep(500); // allow dropdown animation

            // 2️⃣ Locate option using content-desc (Compose-safe)
            By option = By.xpath(
                    "//*[contains(@content-desc,'" + gender + "') or contains(@text,'" + gender + "')]");

            // 3️⃣ Tap option using coordinates (NOT click)
            tapCenter(option);
            System.out.println("✔ Gender selected: " + gender);

            Thread.sleep(400); // allow Compose state commit
        }
        catch (Exception e)
        {
            ScreenshotManager.snapNow(driver, "GENDER_SELECT_FAILED");
            throw new RuntimeException("❌ Gender selection failed → " + e.getMessage());
        }
    }

    private void completeAddNewPatientForm(JSONObject data)
    {
        try
        {
            System.out.println("🧍 Filling Add New Patient form with validations");
            if (data == null || data.isEmpty())
                throw new RuntimeException("❌ patientDetails object missing in JSON");

            System.out.println("🧍 Filling Add New Patient form with validations");
            System.out.println("DEBUG patientData = " + data);

            String firstName = String.valueOf(data.get("firstName")).trim();
            String lastName  = String.valueOf(data.get("lastName")).trim();
            String mobile    = String.valueOf(data.get("mobile")).trim();
            String email     = String.valueOf(data.get("email")).trim();
            String gender    = String.valueOf(data.get("gender")).trim();


            // VALIDATIONS (your existing ones stay)
            validateName(firstName, "First Name");
            validateName(lastName, "Last Name");
            validateMobile(mobile);
            validateEmail(email);
            validateGender(gender);

            // FORM FILL (Compose-safe)
            type(firstNameField, firstName, "First Name");
            type(lastNameField, lastName, "Last Name");
            type(mobileField, mobile, "Mobile");
            type(emailField, email, "Email");

            selectGender(gender);

            //hideKeyboardSafely();

            // CLICK NEXT
            wait.until(ExpectedConditions.elementToBeClickable(nextButton)).click();
            System.out.println("➡ Next clicked");

        }
        catch (Exception e)
        {
            ScreenshotManager.snapNow(driver, "ADD_PATIENT_FAILED");
            throw new RuntimeException("❌ Add Patient Failed → " + e.getMessage());
        }
    }

    public void completeAddPeopleFlow(JSONArray flows)
    {
        if (flows == null || flows.isEmpty())
            throw new RuntimeException("❌ addPeopleFlow missing or empty");

        for (int i = 0; i < flows.size(); i++)
        {
            JSONObject flow = (JSONObject) flows.get(i);

            Object actionObj = flow.get("addAction");
            if (actionObj == null)
                throw new RuntimeException("❌ addAction missing at index " + i);

            String tab = actionObj.toString().trim().toLowerCase();
            System.out.println("➡ Executing add People flow [" + i + "] : " + tab);

            switch(tab)
            {
                case "patient" :
                case "Patient" :
                    clickonPatientButton();
                    JSONObject patientData = (JSONObject) flow.get("patientDetails");
                    if (patientData == null)
                        throw new RuntimeException("❌ patientDetails missing in JSON");

                    completeAddNewPatientForm(patientData);
                    break;

                case "others" :
                case "Others" :
                    clickonOthersButton();
                    break;

                default:
                    throw new RuntimeException("❌ Unknown button action: " + tab);
            }
        }
    }
}
