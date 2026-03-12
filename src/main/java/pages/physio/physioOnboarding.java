package pages.physio;

import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;
import io.appium.java_client.android.AndroidDriver;


import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class physioOnboarding {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private int currentIndex;
    private final scrollPage scroll;
    private final physioDashboardPage dashboard;

    public physioOnboarding(AppiumDriver driver, int i)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.currentIndex = i;
        this.scroll = new scrollPage(driver);
        this.dashboard = new physioDashboardPage(driver, i);
    }

    private final By profileScreen = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Sign-Up\")");
    private final By workplaceScreen = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Workplace\")");
    private final By dashboardScreen = AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View");
    private final By aboutYouScreen = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"About you\")");

    private boolean isProfileStepActive()
    {
        return isScreenVisible(profileScreen);
    }

    private boolean isScreenVisible(By locator)
    {
        try
        {
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e)
        {
            return false;
        }
    }

    // ------ FLOW FOR PROFILE PAGE ----- //
    //Locator
    private final By firstNameField = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.EditText\").instance(0)");
    private final By lastNameField = AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.EditText\").instance(1)");
    private final By createProfileBtn = AppiumBy.accessibilityId("Create Profile");
    private final By emailXpath = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[3]");
    private final By passwordXpath = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[4]");
    private final By reEnterPasswordField = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[5]");

    private void scrollToTop()
    {
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" + ".scrollToBeginning(1)"));
    }

    private void verifyNameIsPrefilled()
    {
        scrollToTop();

        WebElement firstNameEl = wait.until(ExpectedConditions.presenceOfElementLocated(firstNameField));
        WebElement lastNameEl = wait.until(ExpectedConditions.presenceOfElementLocated(lastNameField));

        String firstName = firstNameEl.getText();
        String lastName = lastNameEl.getText();

        System.out.println("🧪 First Name = " + firstName);
        System.out.println("🧪 Last Name  = " + lastName);

        if (firstName == null || firstName.trim().isEmpty()
                || lastName == null || lastName.trim().isEmpty())
        {
            throw new RuntimeException("❌ Physio onboarding failed: First or Last Name not pre-filled");
        }
        System.out.println("✅ Physio name fields are pre-filled");
    }

    //Helper: type text
    private void typeText(By locator, String value, String label) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        field.click();
        field.clear();
        field.sendKeys(value);
        System.out.println("✅ Entered " + label + ": " + value);
    }

    // Validations
    private final StringBuilder validationErrors = new StringBuilder();

    private void logValidationError(String field, String message)
    {
        String formatted = "❌ " + field + " → " + message;
        validationErrors.append(formatted).append("\n");
        System.out.println(formatted);
    }

    private boolean validateEmail(String email)
    {
        if (email == null || email.trim().isEmpty())
        {
            logValidationError("Email", "cannot be blank");
            return false;
        }
        if (email.length() > 200)
        {
            logValidationError("Email", "cannot exceed 200 characters");
            return false;
        }
        String regex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(regex))
        {
            logValidationError("Email", "invalid format");
            return false;
        }
        return true;
    }

    private boolean validatePassword(String password)
    {
        if (password == null || password.trim().isEmpty())
        {
            logValidationError("Password", "cannot be blank");
            return false;
        }
        String regex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).{8,}$";
        if (!password.matches(regex))
        {
            logValidationError("Password", "must be 8+, include uppercase, number & special char");
            return false;
        }
        return true;
    }

    private boolean validateReEnterPassword(String password, String rePassword)
    {
        if (rePassword == null || rePassword.trim().isEmpty())
        {
            logValidationError("Re-Enter Password", "cannot be blank");
            return false;
        }
        if (!password.equals(rePassword)) {
            logValidationError("Re-Enter Password", "does not match Password");
            return false;
        }
        return true;
    }

    public void enterEmailId(String email)
    {
        if (validateEmail(email))
        {
            typeText(emailXpath, email, "Email ID");
        }
    }

    private void scrollToReEnterPassword()
    {
        driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))" +
                ".scrollIntoView(new UiSelector().className(\"android.widget.EditText\").instance(4))"));
    }

    public void enterPassword(String password)
    {
        if (validatePassword(password))
        {
            typeText(passwordXpath, password, "Password");
        }
    }

    private void enterReEnterPassword(String password, String rePassword)
    {
        // 🔽 scroll first
        scrollToReEnterPassword();

        if (validateReEnterPassword(password, rePassword))
        {
            typeText(reEnterPasswordField, rePassword, "Re-Enter Password");
        }
    }

    private void submitProfile()
    {
        try
        {
            ((AndroidDriver) driver).hideKeyboard();
        } catch (Exception ignored) {}
        wait.until(ExpectedConditions.presenceOfElementLocated(createProfileBtn)).click();
        System.out.println("✅ Create Profile clicked");
    }

    private boolean isProfileAlreadyCompleted()
    {
        return !isScreenVisible(profileScreen);
    }

    private void completeProfileStepIfRequired()
    {
        validationErrors.setLength(0);

        // 🚨 HARD GUARD
        if (!isProfileStepActive())
        {
            System.out.println("⏭ Profile form not active, skipping profile logic");
            return;
        }

        if (isProfileAlreadyCompleted())
        {
            System.out.println("⏭ Profile already completed");
            return;
        }

        verifyNameIsPrefilled();

        String email = jsonReader.get(currentIndex, "emailId");
        String password = jsonReader.get(currentIndex, "password");
        String rePassword = jsonReader.get(currentIndex, "reEnterPassword");

        if (!isFieldFilled(emailXpath))
        {
            enterEmailId(email);
        }

        if (!isFieldFilled(passwordXpath))
        {
            enterPassword(password);
        }

        if (!isFieldFilled(reEnterPasswordField))
        {
            enterReEnterPassword(password, rePassword);
        }

        if (validationErrors.length() > 0)
        {
            throw new RuntimeException("❌ Profile validation failed:\n" + validationErrors);
        }
        submitProfile();
        System.out.println("✅ Profile step completed");
    }


    // ------ FLOW FOR WORKPLACE PAGE ----- //
    private final By addressField = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[1]");
    private final By contactNumberField = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[2]");
    private final By chargesPerHourField = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[3]");
    private final By currencyDropdown = AppiumBy.accessibilityId("Preferred currency");
    private final By aboutYouBtn = AppiumBy.accessibilityId("About You");

    // VALIDATION
    private void logError(String field, String msg)
    {
        String err = "❌ " + field + " → " + msg;
        validationErrors.append(err).append("\n");
        System.out.println(err);
    }

    private boolean validateAddress(String address)
    {
        if (address == null || address.trim().isEmpty())
        {
            logError("Address", "cannot be empty");
            return false;
        }
        if (address.length() < 5 || address.length() > 250)
        {
            logError("Address", "length must be between 5 and 250 characters");
            return false;
        }
        return true;
    }

    private boolean validateContact(String number)
    {
        if (number == null || number.trim().isEmpty())
        {
            logError("Contact Number", "cannot be empty");
            return false;
        }
        if (!number.matches("^[0-9]{10,15}$")) {
            logError("Contact Number", "must be 10–15 digits");
            return false;
        }
        return true;
    }

    private boolean validateCharges(String charges)
    {
        if (charges == null || charges.trim().isEmpty())
        {
            logError("Charges per hour", "cannot be empty");
            return false;
        }
        if (!charges.matches("^[0-9]{1,6}$"))
        {
            logError("Charges per hour", "must be numeric and <= 6 digits");
            return false;
        }
        return true;
    }

    private boolean validateCurrency(String currency)
    {
        if (currency == null || currency.trim().isEmpty())
        {
            logError("Currency", "must be selected");
            return false;
        }
        return true;
    }

    // HELPERS
    private boolean isWorkplaceAlreadyCompleted()
    {
        return !isScreenVisible(workplaceScreen);
    }

    private void safeTap(By locator)
    {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        el = wait.until(ExpectedConditions.visibilityOf(el));

        int centerX = el.getRect().x + (el.getRect().width / 2);
        int centerY = el.getRect().y + (el.getRect().height / 2);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        Sequence tap = new Sequence(finger, 1).addAction(finger.createPointerMove(
                        Duration.ZERO, PointerInput.Origin.viewport(),
                        centerX, centerY)).addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    // ✅ Overload #2 — WebElement
    private void safeTap(WebElement el)
    {
        el = wait.until(ExpectedConditions.visibilityOf(el));

        int centerX = el.getRect().x + el.getRect().width / 2;
        int centerY = el.getRect().y + el.getRect().height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        centerX,
                        centerY))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    private void typeNumeric(By locator, String value, String label)
    {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));

        // 1️⃣ Focus the field
        el.click();
        try
        {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {}

        // 2️⃣ Clear existing value
        el.clear();

        // 3️⃣ Type DIGIT BY DIGIT (Compose-safe)
        for (char c : value.toCharArray())
        {
            el.sendKeys(String.valueOf(c));
            try
            {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {}
        }
        System.out.println("✅ " + label + " entered: " + value);
    }

    private void waitForScreenChange()
    {
        try
        {
            Thread.sleep(2000); // Compose navigation settle time
        } catch (InterruptedException ignored) {}
    }

    private boolean isFieldFilled(By locator)
    {
        try
        {
            String text = driver.findElement(locator).getText();
            return text != null && !text.trim().isEmpty() && !text.toLowerCase().contains("enter");
        } catch (Exception e)
        {
            return false;
        }
    }

    private void type(By locator, String value, String label)
    {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        el.click();
        el.clear();
        el.sendKeys(value);
        System.out.println("✅ " + label + " entered: " + value);
    }

    private By currencyOption(String currency)
    {
        return AppiumBy.accessibilityId(currency);
    }

    public void completeWorkplaceAndPayment()
    {
        validationErrors.setLength(0);
        if (isWorkplaceAlreadyCompleted())
        {
            System.out.println("⏭ Workplace step already completed (button not present)");
            return;
        }
        try
        {
            System.out.println("🚀 Workplace / Payment page loaded");

            String address = jsonReader.get(currentIndex, "address");
            String contact = jsonReader.get(currentIndex, "contactNumber");
            String charges = jsonReader.get(currentIndex, "chargesPerHour");
            String currency = jsonReader.get(currentIndex, "currency");

            // -------- Workplace --------

            if (!isFieldFilled(addressField))
            {
                if (validateAddress(address))
                {
                    type(addressField, address, "Address");
                }
            } else {
                System.out.println("⏭ Address already filled");
            }

            if (!isFieldFilled(contactNumberField))
            {
                if (validateContact(contact))
                {
                    type(contactNumberField, contact, "Contact Number");
                }
            } else
            {
                System.out.println("⏭ Contact number already filled");
            }

            // -------- Payment -------- //
            if (!isFieldFilled(chargesPerHourField))
            {
                if (validateCharges(charges))
                {
                    typeNumeric(chargesPerHourField, charges, "Charges per hour");
                }
            } else {
                System.out.println("⏭ Charges already filled");
            }
            scroll.scrollDown();
            if (validateCurrency(currency))
            {
                System.out.println("⬇ Opening currency dropdown");
                safeTap(currencyDropdown);
                Thread.sleep(800);

                System.out.println("👉 Selecting currency by accessibility id: " + currency);
                safeTap(AppiumBy.accessibilityId(currency));

                // ❌ DO NOT press back here (causes UiAutomator crash)
                Thread.sleep(500);

                System.out.println("✅ Currency selected (Compose-managed dropdown)");
            }

            // -------- Final Validation -------- //
            if (validationErrors.length() > 0)
            {
                throw new RuntimeException("❌ Workplace / Payment validation failed:\n" + validationErrors);
            }
            /* ---------- NAVIGATE TO ABOUT YOU ---------- */
            try
            {
                ((AndroidDriver) driver).hideKeyboard();
            } catch (Exception ignored) {}

            System.out.println("👉 Attempting to click About You");
            safeTap(aboutYouBtn);

            System.out.println("➡️ Navigated to About You page");
        } catch (Exception e)
        {
            System.out.println("❌ Workplace / Payment flow failed");
            e.printStackTrace();
            //throw e;
        }
    }

    // -------- ABOUT YOU --------
    private final By educationAddBtn = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.view.View[5]/android.view.View/android.widget.EditText");
    private final By certificatesBtn = AppiumBy.accessibilityId("Certificates");
    // About You
    private final By aboutYouInput = AppiumBy.xpath("//android.widget.EditText[@text='']");

    // Education
    private final By educationInput = AppiumBy.xpath(
            "//android.widget.ScrollView/android.view.View/android.view.View[3]/android.view.View/android.widget.EditText");
    // Speciality
    private final By specialityInput = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.view.View[5]/android.view.View/android.widget.EditText");

    private final By experienceInput =AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText");
    private final By specialityAddBtn =
            AppiumBy.xpath("//android.widget.ScrollView//android.view.View[@clickable='true'][2]");

    // -------- LANGUAGE --------
    private final By languageDropdown = AppiumBy.accessibilityId("Select your preferred language,");

    // Language options use accessibility id (as you mentioned earlier)
    private By languageOption(String language)
    {
        return AppiumBy.accessibilityId(language);
    }

    private void selectLanguage(String language) throws InterruptedException
    {
        System.out.println("⬇ Opening Language dropdown");
        safeTap(languageDropdown);
        Thread.sleep(800);

        By option = languageOption(language);
        System.out.println("👉 Selecting language: " + language);
        safeTap(option);

        // ⏳ Allow Compose to commit state
        Thread.sleep(700);

        // ❌ DO NOT press back unless dropdown stays open
        System.out.println("✅ Language selected: " + language);
    }

    private WebElement findLastComposeInput(By locator)
    {
        WebElement last = null;
        for (int i = 0; i < 6; i++)
        {
            List<WebElement> els = driver.findElements(locator);

            if (!els.isEmpty())
            {
                last = els.get(els.size() - 1);

                // ✅ Stop scrolling once element is visible
                if (last.isDisplayed())
                {
                    return last;
                }
            }

            // ⬇ Scroll ONLY if not found yet
            scroll.scrollDown();
            try { Thread.sleep(400); } catch (InterruptedException ignored) {}
        }

        if (last == null) {
            throw new RuntimeException("❌ Experience input not found");
        }

        return last;
    }



    private void typeComposeStable(By locator, String value, String label)
    {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));

        // 1️⃣ Focus
        el.click();
        try
        {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {}

        // 2️⃣ Clear
        el.clear();
        try
        {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {}

        // 3️⃣ Send FULL TEXT AT ONCE
        el.sendKeys(value);

        // 4️⃣ HARD WAIT for Compose validation
        try
        {
            Thread.sleep(1200);
        } catch (InterruptedException ignored) {}

        // 5️⃣ VERIFY text really stayed
        String entered = el.getText();
        if (entered == null || entered.length() < value.length())
        {
            throw new RuntimeException("❌ " + label + " incomplete. Expected length=" +
                            value.length() + ", Found=" + (entered == null ? 0 : entered.length()));
        }

        System.out.println("✅ " + label + " entered fully: " + entered);
    }

    private WebElement findComposeInput(By locator) {
        for (int i = 0; i < 5; i++) {
            try {
                List<WebElement> els = driver.findElements(locator);
                if (!els.isEmpty()) {
                    return els.get(0);
                }
            } catch (Exception ignored) {}

            scroll.scrollDown();
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        }
        throw new RuntimeException("❌ Compose input not found: " + locator);
    }

    public void completeAboutYouIfRequired() throws InterruptedException
    {
        System.out.println("🚀 About You page loaded");

        String about      = jsonReader.get(currentIndex, "aboutYou");
        String education  = jsonReader.get(currentIndex, "education");
        String speciality = jsonReader.get(currentIndex, "speciality");
        String experience = jsonReader.get(currentIndex, "experience");
        String language   = jsonReader.get(currentIndex, "language");

        /* ---------- STEP 1: ABOUT YOU (MANDATORY FIRST) ---------- */
        typeComposeStable(aboutYouInput, about, "About You");

        // ⏳ Let validation disappear
        Thread.sleep(800);

        /* ---------- EDUCATION ---------- */
        System.out.println("➡ Moving to Education input");

        WebElement edu = findComposeInput(educationInput);
        safeTap(edu);
        Thread.sleep(300);

        edu.sendKeys(education);
        System.out.println("✅ Education entered: " + education);

        safeTap(educationAddBtn);
        Thread.sleep(600);


        /* ---------- SPECIALITY ---------- */
        System.out.println("➡ Moving to Speciality input");

        WebElement spec = findComposeInput(specialityInput);
        safeTap(spec);
        Thread.sleep(300);

        spec.sendKeys(speciality);
        System.out.println("✅ Speciality entered: " + speciality);

       // safeTap(specialityAddBtn);
       // Thread.sleep(600);

        /* ---------- EXPERIENCE ---------- */
        System.out.println("➡ Moving to Experience input");

        WebElement exp = findLastComposeInput(experienceInput);
        safeTap(exp);
        Thread.sleep(300);

        exp.clear();
        Thread.sleep(200);

        exp.sendKeys(experience);
        Thread.sleep(600);

        System.out.println("✅ Experience entered: " + experience);

        /* ---------- STEP 4: LANGUAGE (CRITICAL) ---------- */
        scroll.scrollDown();
        selectLanguage(language);

        /* ---------- STEP 5: CONTINUE ---------- */
        System.out.println("👉 Navigating to Certificates");
        safeTap(certificatesBtn);

        System.out.println("➡️ Navigated to Certificates");
    }

    // -------- CERTIFICATES SCREEN --------
    private final By certificatesScreen =
            AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Certification\")");

    private final By certificateNameInput = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[1]");

    private final By issuingOrgInput = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.EditText[2]");

    private final By issueDateInput = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.view.View[5]");

    // Optional upload (skipped for now)
    private final By nextBtn = AppiumBy.accessibilityId("Next");

    private void openIssueDatePicker() throws InterruptedException
    {
        System.out.println("⬇ Opening Issue Date picker");
        safeTap(issueDateInput);
        Thread.sleep(1200); // allow picker animation
    }

    private void tapEditButton() throws InterruptedException
    {
        System.out.println("✏ Opening manual date entry");

        // Compose Material DatePicker edit icon
        WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Switch to input")));
        safeTap(editBtn);
        Thread.sleep(800);
    }

    private void enterIssueDateManually(String date) throws InterruptedException
    {
        tapEditButton();

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.className("android.widget.EditText")));
        input.click();
        Thread.sleep(300);

        input.clear();
        Thread.sleep(200);

        input.sendKeys(date);   // e.g. 10/05/2005 or 2005-05-10
        Thread.sleep(500);

        System.out.println("✅ Issue Date typed: " + date);

        // Confirm
        safeTap(AppiumBy.accessibilityId("OK"));
        Thread.sleep(800);
    }


    private boolean tryEnterDateManually(LocalDate date)
    {
        try
        {
            By editIcon = AppiumBy.xpath(
                    "//*[@content-desc='Edit' or @content-desc='Switch to text input mode']");

            WebElement edit = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.presenceOfElementLocated(editIcon));

            safeTap(edit);
            Thread.sleep(500);

            WebElement input = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            AppiumBy.className("android.widget.EditText")));

            input.clear();

            String formatted = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            input.sendKeys(formatted);

            Thread.sleep(400);

            safeTap(AppiumBy.accessibilityId("OK"));
            Thread.sleep(600);

            System.out.println("✅ Issue Date entered manually: " + formatted);
            return true;
        }
        catch (Exception e)
        {
            System.out.println("⚠ Manual entry not available, falling back to calendar");
            return false;
        }
    }

    private String getIssueDateSafe()
    {
        try
        {
            return jsonReader.get(currentIndex, "issueDate");
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private void selectDateFromCalendar(LocalDate date) throws InterruptedException
    {
        System.out.println("📆 Selecting Issue Date via calendar");

        // Select YEAR
        safeTap(AppiumBy.accessibilityId(String.valueOf(date.getYear())));
        Thread.sleep(500);

        // Select DAY (Material calendar uses day number as text)
        safeTap(AppiumBy.xpath(
                "//android.view.View[@text='" + date.getDayOfMonth() + "']"));

        Thread.sleep(400);

        safeTap(AppiumBy.accessibilityId("OK"));
        Thread.sleep(600);

        System.out.println("✅ Issue Date selected via calendar: " + date);
    }

    private LocalDate parseDobFlexible(String dob)
    {
        List<DateTimeFormatter> formats = Arrays.asList(
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("MM-dd-yyyy"),
                DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("MM/dd/yyyy"),
                DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("MMM dd yyyy", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("MMMM dd, yyyy", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH));

        for (DateTimeFormatter f : formats)
        {
            try
            {
                return LocalDate.parse(dob.trim(), f);
            }
            catch (Exception ignored) {}
        }
        System.out.println("⚠ Unable to parse DOB: " + dob);
        return null;
    }

    private void selectIssueDateIfProvided()
    {
        String issueDateStr = getIssueDateSafe();
        if (issueDateStr == null)
            return;

        try
        {
            System.out.println("📅 Selecting Issue Date (manual): " + issueDateStr);

            openIssueDatePicker();
            enterIssueDateManually(issueDateStr);

        }
        catch (Exception e)
        {
            System.out.println("⚠ Issue Date entry failed but onboarding continues: " + e.getMessage());
        }
    }

    public void completeCertificatesIfRequired() throws InterruptedException
    {
        System.out.println("🚀 Certificates page loaded");

        String certName = jsonReader.get(currentIndex, "certificateName");
        String issuer   = jsonReader.get(currentIndex, "OrgName");
        //String issueDate = jsonReader.get(currentIndex, "issueDate");

        /* ---------- CERTIFICATE NAME (MANDATORY) ---------- */
        typeComposeStable(certificateNameInput, certName, "Certificate Name");
        Thread.sleep(500);

        /* ---------- ISSUING ORGANISATION ---------- */
        typeComposeStable(issuingOrgInput, issuer, "Issuing Organisation");
        Thread.sleep(500);

        /* ---------- ISSUE DATE ---------- */
        // ❌ Date picker automation is unstable in Compose
        // ✅ Skip unless product mandates selection
        System.out.println("⚠ Issue Date skipped (Compose date picker)");
        selectIssueDateIfProvided();


        /* ---------- NEXT ---------- */
        System.out.println("👉 Navigating to next onboarding step");
        safeTap(nextBtn);

        System.out.println("➡️ Certificates step completed");
    }

    //------ TERMS AND PRIVACY POLICY------//

    //Locators
    private final By agreeButton = AppiumBy.accessibilityId("I Agree");
    private final By disagreeButton = AppiumBy.accessibilityId("Disagree");

    // Terms & Privacy screens
    private final By termsScreen =
            AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Terms\")");

    private final By privacyScreen =
            AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Privacy\")");

    private final By privacyTitle = AppiumBy.xpath("//*[contains(@text,'Privacy')]");

    private void waitForNextScreenAfterTermsOrPrivacy()
    {
        System.out.println("⏳ Waiting for next onboarding screen...");

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(15));

        w.until(driver -> isScreenVisible(privacyScreen)
                        || isNotificationScreen() || isSubscriptionScreen() || isScreenVisible(dashboardScreen));
    }

    public void clickAgreeButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(agreeButton));
        driver.findElement(agreeButton).click();
        System.out.println("➡ Condition Accepted");
    }

    public void clickDisAgreeButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(disagreeButton));
        driver.findElement(disagreeButton).click();
        System.out.println("➡ Condition Rejected");
    }

    private void handleTermsAction()
    {
        String termsAction = jsonReader.get(currentIndex, "termsAction");

        if (termsAction == null)
            throw new IllegalArgumentException("termsAction cannot be null");

        switch (termsAction.toUpperCase())
        {
            case "AGREE":
                clickAgreeButton();
                break;

            case "DISAGREE":
                clickDisAgreeButton();
                break;

            default:
                throw new IllegalArgumentException("Invalid termsAction: " + termsAction);
        }
    }

    //PRIVACY POLICY SCREEN
    private void handlePrivacyAction()
    {
        String privacyAction = jsonReader.get(currentIndex, "privacyAction");

        if (privacyAction == null)
            throw new IllegalArgumentException("privacyAction cannot be null");

        switch (privacyAction.toUpperCase())
        {
            case "AGREE":
                clickAgreeButton();
                break;

            case "DISAGREE":
                clickDisAgreeButton();
                break;

            default:
                throw new IllegalArgumentException("Invalid privacyAction: " + privacyAction);
        }
    }

    //NOTIFICATION PREFERENCE SCREEN
    private final By enableNotificationsBtn = AppiumBy.accessibilityId("Enable");
    private final By maybeLaterBtn = AppiumBy.accessibilityId("Maybe Later");
    private final By notificationtitle = AppiumBy.xpath("//*[contains(@text,'track') or contains(@text,'stay on track')]");

    // Notification Preference screen
    private final By notificationScreen =
            AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View");

    private void tapElement(WebElement element)
    {
        int centerX = element.getRect().getX() + (element.getRect().getWidth() / 2);
        int centerY = element.getRect().getY() + (element.getRect().getHeight() / 2);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
    }

    private void clickEnableNotifications()
    {
        WebElement enableBtn = wait.until(ExpectedConditions.presenceOfElementLocated(enableNotificationsBtn));
        tapElement(enableBtn);
        System.out.println("🔔 Notifications enabled (tap)");
    }

    private void clickMaybeLater()
    {
        WebElement maybeLater = wait.until(ExpectedConditions.presenceOfElementLocated(maybeLaterBtn));
        tapElement(maybeLater);
        System.out.println("⏭ Notifications skipped (tap)");
    }

    private boolean isNotificationScreen()
    {
        try
        {
            return !driver.findElements(enableNotificationsBtn).isEmpty()
                    || !driver.findElements(maybeLaterBtn).isEmpty();
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private void handleNotificationPreference()
    {
        System.out.println("🔔 Handling Notification Preference");

        String notificationAction = jsonReader.get(currentIndex, "notificationAction");

        if (notificationAction == null)
        {
            System.out.println("ℹ notificationAction missing → defaulting to Maybe Later");
            clickMaybeLater();
            return;
        }

        switch (notificationAction.trim().toUpperCase())
        {
            case "ENABLE":
                clickEnableNotifications();
                break;

            case "MAYBE_LATER":
            case "SKIP":
            case "LATER":
                clickMaybeLater();
                break;

            default:
                System.out.println("⚠ Invalid notificationAction → defaulting to Maybe Later");
                clickMaybeLater();
        }
    }


    //--------SUBSCRIPTION PAGE -------//
    private final By subcribeNow = AppiumBy.accessibilityId("Subscribe Now");
    private final By laterButton = AppiumBy.accessibilityId("Later");

    private final By subscriptionScreen =AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(4)");

    private boolean isSubscriptionScreen()
    {
        try
        {
            return !driver.findElements(subcribeNow).isEmpty()
                    && !driver.findElements(laterButton).isEmpty();
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private void clickSubscribeNowBtn()
    {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(subcribeNow));
        tapElement(btn);
        System.out.println("💳 Subscription started");
    }

    private void clickLaterBtn()
    {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(laterButton));
        tapElement(btn);
        System.out.println("⏭ Subscription skipped");
    }

    private void subscribePlanScreen()
    {
        System.out.println("💳 Handling Subscription Screen");

        String subscribeAction = jsonReader.get(currentIndex, "planAction");

        if (subscribeAction == null)
        {
            System.out.println("ℹ planAction missing → defaulting to Later");
            clickLaterBtn();
            return;
        }

        switch (subscribeAction.trim().toUpperCase())
        {
            case "SUBSCRIBE":
            case "SUBSCRIBE NOW":
                clickSubscribeNowBtn();
                break;

            case "LATER":
            case "SKIP":
                clickLaterBtn();
                break;

            default:
                System.out.println("⚠ Invalid planAction → defaulting to Later");
                clickLaterBtn();
        }
    }


    // ------ MAIN FLOW -------- //
    public void completeOnboardingFlow()
    {
        try
        {
            System.out.println("🚀 Starting Physio onboarding flow (sequential)");
            int safetyCounter = 0;

            while (safetyCounter < 5)
            {
                safetyCounter++;

                // 🔹 PROFILE
                if (isScreenVisible(profileScreen))
                {
                    System.out.println("🧭 Profile screen detected");
                    completeProfileStepIfRequired();
                    waitForScreenChange();
                    continue;
                }

                // 🔹 WORKPLACE
                if (isScreenVisible(workplaceScreen))
                {
                    System.out.println("🧭 Workplace screen detected");
                    completeWorkplaceAndPayment();
                    waitForScreenChange();
                    continue;
                }

                if (isScreenVisible(aboutYouScreen))
                {
                    System.out.println("🧭 About You screen detected");
                    completeAboutYouIfRequired();
                    waitForScreenChange();
                    continue;
                }

                if (isScreenVisible(certificatesScreen))
                {
                    System.out.println("🧭 Certificates screen detected");
                    completeCertificatesIfRequired();
                    waitForScreenChange();
                    continue;
                }

                // 🔹 TERMS
                if (isScreenVisible(termsScreen))
                {
                    System.out.println("📜 Terms screen detected");
                    handleTermsAction();
                    // 🔒 WAIT UNTIL TERMS IS GONE
                    waitForNextScreenAfterTermsOrPrivacy();
                    continue;
                }

                if (isScreenVisible(privacyScreen))
                {
                    System.out.println("🔐 Privacy screen detected");
                    handlePrivacyAction();
                    // 🔒 WAIT UNTIL PRIVACY IS GONE
                    waitForNextScreenAfterTermsOrPrivacy();
                    continue;
                }

                // 🔹 NOTIFICATION SCREEN
                if (isNotificationScreen())
                {
                    System.out.println("🔔 Notification Enable Screen detected");
                    handleNotificationPreference();
                    waitForScreenChange();
                    continue;
                }

                // 🔹 SUBSCRIPTION SCREEN
                if (isSubscriptionScreen())
                {
                    System.out.println("💳 Subscription Screen detected");
                    subscribePlanScreen();

                    // 🔑 HARD WAIT for dashboard after final onboarding step
                    WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(20));
                    w.until(d -> isScreenVisible(dashboardScreen));

                    System.out.println("🏠 Dashboard reached after subscription");
                    // DO NOT continue onboarding loop
                }

                // 🔹 DASHBOARD
                if (isScreenVisible(dashboardScreen))
                {
                    System.out.println("🏠 Dashboard reached");

                    if (dashboard.isDisplayed())
                    {
                        String dashboardAction = jsonReader.get(currentIndex, "dashboardAction");
                        if (dashboardAction != null && !dashboardAction.trim().isEmpty())
                        {
                            dashboard.executeDashboardActions();
                          // System.out.println("➡ Dashboard action executed: " + dashboardAction);
                        }
                        else
                        {
                            System.out.println("ℹ No dashboardAction provided, staying on dashboard");
                        }
                    }
                    return;
                }

                Thread.sleep(1000);
            }
            throw new RuntimeException("❌ Onboarding did not reach dashboard");
        } catch (Exception e)
        {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}

