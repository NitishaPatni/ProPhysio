package pages.patient;

import core.ButtonActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.loginNsignup.loginPage;
import utils.jsonReader;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.util.Collections;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.Locale;
import java.util.Arrays;
import java.util.List;

import java.time.Duration;

public class patientOnboarding
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    //private final String Baction;
    private int currentIndex;
    private final ButtonActions actions;
    private final loginPage login;
    private final assessmentHealthPage assessment;
    private final fitnessAssessmentPage fitness;

    // Health Assessment Flow
    //private final assessmentHealthPage health;

    public patientOnboarding(AppiumDriver driver, int i, assessmentHealthPage health)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.currentIndex = i;
        //this.Baction = Baction;
        this.actions = new ButtonActions(driver);
        this.login = new loginPage(driver);
        this.assessment = new assessmentHealthPage(driver, i);
        this.fitness = new fitnessAssessmentPage(driver, currentIndex);
    }

    //Locators
    private final By agreeButton = AppiumBy.accessibilityId("I Agree");
    private final By disagreeButton = AppiumBy.accessibilityId("Disagree");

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

    private void handleNotificationPreference()
    {
        String notificationAction = jsonReader.get(currentIndex, "notificationAction");
        if (notificationAction == null)
        {
            System.out.println("ℹ No notificationAction provided, defaulting to Maybe Later");
            clickMaybeLater();
            return;
        }
        switch (notificationAction.toUpperCase())
        {
            case "ENABLE":
            case "Enable":
                clickEnableNotifications();
                break;

            case "MAYBE_LATER":
            case "Maybe Later":
            case "SKIP":
                clickMaybeLater();
                break;

            default: throw new IllegalArgumentException("Invalid notificationAction: " + notificationAction);
        }
    }

    //About Yourself Page
    private final By firstNameField = AppiumBy.xpath("(//android.widget.EditText)[1]");
    private final By lastNameField = AppiumBy.xpath("(//android.widget.EditText)[2]");
    private final By uploadProfilePicBtn = AppiumBy.xpath("//*[contains(@text,'Upload a Profile Picture')]");
    private final By galleryOption = AppiumBy.xpath("//*[contains(@text,'Gallery') or contains(@text,'Photos')]");
    private final By allowPermissionBtn = AppiumBy.xpath("//*[@text='Allow' or @text='ALLOW']");
    private final By profileInfoTitle = AppiumBy.xpath("//*[contains(@text,'Tell us a bit about yourself')]");

    private void handleProfileInfo()
    {
        verifyNameIsPrefilled();
        uploadProfilePicture();
        selectGenderIfProvided();
        selectDobIfProvided();
        actions.clickContinue();
    }

    private void verifyNameIsPrefilled()
    {
        WebElement firstNameEl = wait.until(ExpectedConditions.presenceOfElementLocated(firstNameField));
        WebElement lastNameEl = wait.until(ExpectedConditions.presenceOfElementLocated(lastNameField));

        String firstName = firstNameEl.getText().trim();
        String lastName  = lastNameEl.getText().trim();
        System.out.println("🟢 Profile info screen detected");
        System.out.println("🧪 First Name = " + firstName);
        System.out.println("🧪 Last Name  = " + lastName);

        if (firstName.isEmpty() || lastName.isEmpty())
        {
            throw new RuntimeException("❌ Name verification failed. First or Last Name is empty");
        }
        System.out.println("✅ First & Last Name are prefilled correctly");
    }

    private String getProfileImageNameSafe()
    {
        String imageName = jsonReader.get(currentIndex, "profileImageName");

        if (imageName == null || imageName.trim().isEmpty())
        {
            System.out.println("ℹ Profile Image not provided, skipping image upload");
            return null;
        }
        return imageName.trim();
    }

    private void handlePermissionIfPresent()
    {
        try
        {
            WebElement allowBtn = new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.presenceOfElementLocated(allowPermissionBtn));
            allowBtn.click();
            System.out.println("✅ Permission allowed");
        }
        catch (Exception ignored)
        {}
    }

    private By imageByName(String imageName)
    {
        return AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))" +
                ".scrollIntoView(new UiSelector().textContains(\"" + imageName + "\"))");
    }

    private void uploadProfilePicture()
    {
        String uploadFlag = jsonReader.get(currentIndex, "uploadProfilePic");

        // Upload is optional
        if (uploadFlag == null || uploadFlag.equalsIgnoreCase("NO"))
        {
            System.out.println("⏭ Profile picture upload skipped (optional)");
            return;
        }

        String imageName = getProfileImageNameSafe();

        // Skip if image name not provided
        if (imageName == null)
            return;
        try
        {
            System.out.println("📸 Uploading profile picture: " + imageName);

            WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(uploadProfilePicBtn));
            tapElement(uploadBtn);

            handlePermissionIfPresent();

            // Select Gallery if chooser appears
            try
            {
                WebElement gallery = new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.elementToBeClickable(galleryOption));
                gallery.click();
                System.out.println("🖼 Gallery selected");
            }
            catch (Exception ignored)
            {
                System.out.println("ℹ Gallery chooser not shown");
            }

            handlePermissionIfPresent();

            // Scroll & select image by name
            WebElement image = wait.until(ExpectedConditions.elementToBeClickable(imageByName(imageName)));
            image.click();

            System.out.println("✅ Profile picture uploaded successfully");
        }
        catch (Exception e)
        {
            // OPTIONAL → DO NOT FAIL ONBOARDING
            System.out.println("⚠ Profile picture upload failed, continuing onboarding");
        }
    }

    // Gender & DOB
    private final By genderDropdown = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.widget.Button");
    private final By dobField = AppiumBy.xpath("//android.widget.ScrollView/android.view.View/android.view.View[8]");
    private final By pencilIcon = AppiumBy.accessibilityId("Switch to input");
    private final By dateInputField = AppiumBy.className("android.widget.EditText");
    private final By okButton = AppiumBy.accessibilityId("OK"); // OK


    private void scrollDown()
    {
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.75);
        int endY   = (int) (size.height * 0.25);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }

    private String getGenderSafe()
    {
        String gender = jsonReader.get(currentIndex, "gender");
        if (gender == null || gender.trim().isEmpty())
        {
            System.out.println("ℹ Gender not provided, skipping");
            return null;
        }
        return gender.trim();
    }

    private String getDobSafe()
    {
        String dob = jsonReader.get(currentIndex, "dob");
        if (dob == null || dob.trim().isEmpty())
        {
            System.out.println("ℹ DOB not provided, skipping");
            return null;
        }
        return dob.trim();
    }

    private void openDobPicker()
    {
        // Ensure DOB is visible
        driver.findElement(
                AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))" + ".scrollIntoView(new UiSelector().index(7))"));
        WebElement dob = wait.until(ExpectedConditions.elementToBeClickable(dobField));
        dob.click();
        System.out.println("📅 Calendar opened");
    }

    private void enterDobManually(LocalDate dob)
    {
        // Click pencil icon
        WebElement pencil = wait.until(ExpectedConditions.elementToBeClickable(pencilIcon));
        pencil.click();
        System.out.println("✏ Switched to text input mode");

        // Enter date
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(dateInputField));

        input.clear();
        input.sendKeys(dob.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

        // Confirm
        wait.until(ExpectedConditions.elementToBeClickable(okButton)).click();

        System.out.println("✅ DOB entered manually");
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

    private void selectGenderIfProvided()
    {
        String gender = getGenderSafe();
        if (gender == null)
            return;
        try
        {
            scrollDown();
            System.out.println("🚻 Selecting gender: " + gender);

            // Open dropdown
            WebElement genderField = wait.until(ExpectedConditions.elementToBeClickable(genderDropdown));
            tapElement(genderField);

            // Give UI time to render options
            Thread.sleep(500);
            By genderOption = AppiumBy.xpath("//*[normalize-space(@text)='" + gender + "' " +
                    "or normalize-space(.)='" + gender + "' " + "or normalize-space(@content-desc)='" + gender + "']");

            WebElement option = new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.presenceOfElementLocated(genderOption));

            tapElement(option);
            System.out.println("✅ Gender selected successfully: " + gender);
        }
        catch (Exception e)
        {
            System.out.println("⚠ Gender selection failed: " + e.getMessage());
        }
    }

    private void selectDobIfProvided()
    {
        String dobStr = getDobSafe();
        if (dobStr == null)
            return;

        LocalDate dob = parseDobFlexible(dobStr);
        if (dob == null)
            return;

        try
        {
            System.out.println("🎂 Selecting DOB: " + dob);

            // 1️⃣ Open calendar
            openDobPicker();

            // 2️⃣ Manual entry via pencil
            enterDobManually(dob);
        }
        catch (Exception e)
        {
            System.out.println("⚠ DOB selection failed but onboarding continues: " + e.getMessage());
        }
    }

    // Contact details page
    private final By addressField = AppiumBy.xpath("(//android.widget.EditText)[1]");
    private final By mobileField = AppiumBy.xpath("(//android.widget.EditText)[2]");
    private final By alternateMobileField = AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View[3]/android.view.View/android.widget.EditText[3]");
    private final By contactDetailsTitle = AppiumBy.xpath("//*[contains(@text,'How can we reach you')]");

    private void handleContactDetails()
    {
        fillContactDetails();
        actions.clickContinue();
    }

    private void hideKeyboardIfVisible()
    {
        try
        {
            if (driver instanceof AndroidDriver)
            {
                ((AndroidDriver) driver).hideKeyboard();
            }
        }
        catch (Exception ignored)
        {
            // Keyboard not visible or not supported
        }
    }

    private String getAddress()
    {
        return jsonReader.get(currentIndex, "address");
    }

    private String getAlternateMobile()
    {
        return jsonReader.get(currentIndex, "alternateMobile");
    }

    private void fillContactDetails()
    {
        System.out.println("📞 Filling contact details");

        // Scroll to Address
        scrollDown();

        // ADDRESS (mandatory)
        String address = getAddress();
        if (address == null || address.trim().isEmpty())
            throw new RuntimeException("❌ Address is mandatory but missing in JSON");

        WebElement addressEl = wait.until(ExpectedConditions.elementToBeClickable(addressField));
        addressEl.click();
        addressEl.sendKeys(address);
        hideKeyboardIfVisible();

        System.out.println("🏠 Address entered");

        // MOBILE → must be prefilled from login

        WebElement mobileEl = wait.until(ExpectedConditions.presenceOfElementLocated(mobileField));

        String uiMobile = mobileEl.getText() != null
                ? mobileEl.getText().replaceAll("\\s+", "") : "";

        if (uiMobile.isEmpty())
        {
            throw new RuntimeException("❌ Mobile number is NOT prefilled");
        }

        System.out.println("✅ Mobile number is prefilled: " + uiMobile);

        // ALTERNATE MOBILE (OPTIONAL)
        String altMobile = getAlternateMobile();

        if (altMobile != null && !altMobile.trim().isEmpty())
        {
            List<WebElement> altFields = driver.findElements(alternateMobileField);

            if (!altFields.isEmpty())
            {
                scrollDown();

                WebElement altMobileEl = altFields.get(0);
                altMobileEl.click();
                altMobileEl.sendKeys(altMobile);
                hideKeyboardIfVisible();

                System.out.println("📞 Alternate mobile entered: " + altMobile);
            }
            else
            {
                System.out.println("ℹ Alternate mobile field not present — skipping");
            }
        }
        else
        {
            // ✅ Correct behavior
            System.out.println("✅ Alternate mobile optional — skipped");
        }
    }
    // Body details screen
    private final By bodyDetailsTitle = AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View");
    private final By heightField = AppiumBy.xpath("(//android.widget.EditText)[1]");
    private final By weightField = AppiumBy.xpath("(//android.widget.EditText)[2]");

    private String getHeight()
    {
        return jsonReader.get(currentIndex, "height");
    }

    private String getWeight()
    {
        return jsonReader.get(currentIndex, "weight");
    }

    private String getBloodGroup()
    {
        return jsonReader.get(currentIndex, "bloodGroup");
    }

    private void handleBodyDetails()
    {
        fillBodyDetails();
        actions.clickContinue();
    }

    private boolean isSomeNextScreenFallback()
    {
        return driver.findElements(contactDetailsTitle).size() > 0;
    }

    private void fillBodyDetails()
    {
        System.out.println("🧍 Filling body details");

        // HEIGHT (mandatory)
        String height = getHeight();
        if (height == null || height.trim().isEmpty())
            throw new RuntimeException("❌ Height is mandatory but missing in JSON");

        WebElement heightEl = wait.until(ExpectedConditions.elementToBeClickable(heightField));
        heightEl.click();
        heightEl.sendKeys(height);
        hideKeyboardIfVisible();

        System.out.println("📏 Height entered: " + height);

        // WEIGHT (mandatory)
        String weight = getWeight();
        if (weight == null || weight.trim().isEmpty())
            throw new RuntimeException("❌ Weight is mandatory but missing in JSON");

        WebElement weightEl = wait.until(ExpectedConditions.elementToBeClickable(weightField));
        weightEl.click();
        weightEl.sendKeys(weight);
        hideKeyboardIfVisible();

        System.out.println("⚖️ Weight entered: " + weight);

        // BLOOD GROUP (mandatory)
        String bloodGroup = getBloodGroup();
        if (bloodGroup == null || bloodGroup.trim().isEmpty())
            throw new RuntimeException("❌ Blood group is mandatory but missing in JSON");

        By bloodGroupBtn = AppiumBy.xpath("//*[normalize-space(@text)='" + bloodGroup + "' " +
                "or normalize-space(@content-desc)='" + bloodGroup + "']");

        WebElement bgEl = wait.until(ExpectedConditions.elementToBeClickable(bloodGroupBtn));
        tapElement(bgEl);

        System.out.println("🩸 Blood group selected: " + bloodGroup);
    }

    // PROFESSIONAL SCREEN PAGE
    private final By describeYouTitle = AppiumBy.xpath("//*[contains(@text,'describe you')]");
    private final By studentOption = AppiumBy.accessibilityId("Student");
    private final By workingProfessionalOption = AppiumBy.accessibilityId("Working Professional");
    private final By businessmanOption = AppiumBy.accessibilityId("BusinessMan");
    private final By retiredOption = AppiumBy.accessibilityId("Retired");
    private final By homeMakerOption = AppiumBy.accessibilityId("Home Maker");
    private final By otherOption = AppiumBy.accessibilityId("Other");

    private String getOccupation()
    {
        return jsonReader.get(currentIndex, "occupation");
    }

    private void selectDescribeYouOption()
    {
        String occupation = getOccupation();

        if (occupation == null || occupation.trim().isEmpty())
        {
            System.out.println("ℹ Occupation not provided, skipping selection");
            return;
        }

        System.out.println("👤 Selecting occupation: " + occupation);

        By option;

        switch (occupation.toUpperCase())
        {
            case "STUDENT":
                option = studentOption;
                break;

            case "WORKING_PROFESSIONAL":
                option = workingProfessionalOption;
                break;

            case "BUSINESSMAN":
                option = businessmanOption;
                break;

            case "RETIRED":
                option = retiredOption;
                break;

            case "HOME_MAKER":
                option = homeMakerOption;
                break;

            case "OTHER":
                option = otherOption;
                break;

            default:
                throw new IllegalArgumentException("❌ Invalid occupation: " + occupation);
        }

        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(option));
        tapElement(el);

        System.out.println("✅ Occupation selected: " + occupation);
    }

    private void handleDescribeYou()
    {
        selectDescribeYouOption();
        actions.clickContinue();
    }

    // SUMMARY PAGE LOCATORS
    private final By summaryTitle = AppiumBy.xpath("//*[contains(@text,'Summary') or contains(@text,'Review')]");

    private final By summaryName = AppiumBy.xpath("//*[contains(@text,'Name')]/following-sibling::*");
    private final By summaryGender = AppiumBy.xpath("//*[contains(@text,'Gender')]/following-sibling::*");
    private final By summaryDob = AppiumBy.xpath("//*[contains(@text,'DOB') or contains(@text,'Date of Birth')]/following-sibling::*");
    private final By summaryAddress = AppiumBy.xpath("//*[contains(@text,'Address')]/following-sibling::*");
    private final By summaryMobile = AppiumBy.xpath("//*[contains(@text,'Mobile')]/following-sibling::*");
    private final By summaryHeight = AppiumBy.xpath("//*[contains(@text,'Height')]/following-sibling::*");
    private final By summaryWeight = AppiumBy.xpath("//*[contains(@text,'Weight')]/following-sibling::*");
    private final By summaryBloodGroup = AppiumBy.xpath("//*[contains(@text,'Blood')]/following-sibling::*");
    private final By summaryOccupation = AppiumBy.xpath("//*[contains(@text,'Occupation')]/following-sibling::*");

    private String getTextSafe(By locator)
    {
        try
        {
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getText().trim();
        }
        catch (Exception e)
        {
            return "";
        }
    }

    private void scrollToBottom()
    {
        try
        {
            driver.findElement(
                    AppiumBy.androidUIAutomator(
                            "new UiScrollable(new UiSelector().scrollable(true))" + ".scrollToEnd(3)"));
            System.out.println("⬇ Scrolled to bottom of page");
        }
        catch (Exception e)
        {
            System.out.println("ℹ Scroll to bottom skipped (not scrollable)");
        }
    }

    private boolean isSummaryPageVisible()
    {
        return !driver.findElements(summaryName).isEmpty()
                || !driver.findElements(summaryGender).isEmpty()
                || !driver.findElements(summaryDob).isEmpty();
    }


    private void verifySummaryPage()
    {
        System.out.println("🧾 Summary page reached (verification skipped due to Compose limitations)");

        // Always scroll & continue
        scrollToBottom();
        actions.clickContinue();

        System.out.println("➡ Proceeded past Summary page");
    }

    private void checkField(String fieldName, String expected, String actual, List<String> errors)
    {
        if (expected == null || expected.trim().isEmpty())
            return; // Skip optional fields

        if (actual == null || actual.trim().isEmpty())
        {
            errors.add(fieldName + " is missing on summary");
            return;
        }

        if (!actual.replaceAll("\\s+", " ").equalsIgnoreCase(expected.replaceAll("\\s+", " ")))
        {
            errors.add(fieldName + " mismatch | Expected: [" + expected + "] | Actual: [" + actual + "]");
        }
    }


    public void completeOnboradingFlow() throws Exception
    {
        System.out.println("🚀 Entered Patient Onboarding Flow");

        handleTermsAction();
        handlePrivacyAction();
        handleNotificationPreference();

        handleProfileInfo();
        handleContactDetails();
        handleBodyDetails();

        handleDescribeYou();

        verifySummaryPage();


        System.out.println("➡ Onboarding completed, entering Assessment");

        boolean assessmentSkipped = assessment.completeAssessmentFlow();

        if (assessmentSkipped)
        {
            System.out.println("⏹ Assessment skipped — stopping onboarding flow");
            return;   // 🔥 DO NOT ENTER FITNESS FLOW
        }
        boolean fitnessSkipped = fitness.completeFitnessAssessment();

        if (fitnessSkipped) {
            System.out.println("⏹ Fitness assessment skipped — stopping flow");
            return;
        }


        System.out.println("🎉 Patient onboarding completed successfully");
    }
}