package pages.physio;

import core.scrollPage;
import helper.DateConverter;
import helper.TimeConverter;
import helper.selectslot;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;
import helper.DateConverter;
import helper.TimeConverter;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class pendingSessionPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;

    public pendingSessionPage(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void clickPatient(String patientName, String timeSlot, String date) throws Exception
    {
        String uiDate = DateConverter.toUiFormat(date);
        String uiTime = TimeConverter.toUiFormat(timeSlot);

        String xpath = "//android.view.View" +
                "[contains(@content-desc, \"" + uiDate + "\")]" +
                "[contains(@content-desc, \"" + patientName + "\")]" +
                "[contains(@content-desc, \"" + uiTime + "\")]";

        By patientCard = By.xpath(xpath);

        scrollPage scroller = new scrollPage(driver);

        // Scroll ONLY until the FULL card is detected
        boolean found = scroller.scrollUntilXpathVisible(patientCard);

        if (!found) {
            throw new RuntimeException("❌ Patient card not found after full scroll");
        }

        wait.until(ExpectedConditions.presenceOfElementLocated(patientCard));
        driver.findElement(patientCard).click();

        System.out.println("✔ CLICKED: " + patientName + " | " + uiTime + " | " + uiDate);
    }

    // APPOINTMENT DETAILS SCREEN ACTION BUTTONS
    private final By shiftBtn = AppiumBy.accessibilityId("Shift");
    private final By cancelBtn = AppiumBy.accessibilityId("Cancel");
    private final By joinBtn = AppiumBy.accessibilityId("Join");
    private final By acceptBtn = AppiumBy.accessibilityId("Accept");
    private final By declineBtn = AppiumBy.accessibilityId("Decline");

    // Generic click utility
    private void clickButton(By locator, String name)
    {
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        driver.findElement(locator).click();
        System.out.println("✔ Clicked: " + name);
    }

    // Individual actions
    public void clickShift()
    {
        clickButton(shiftBtn, "Shift");
    }

    public void clickJoinBtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(joinBtn));
        driver.findElement(joinBtn).click();
        System.out.println("Call Initiated to Patient");
    }


    //FLow for Cancelling the appointment
    private final By backBtnReason = AppiumBy.accessibilityId("Back");
    private final By cancelReasonBtn = AppiumBy.accessibilityId("Cancel");
    private final By nextReasonBtn = AppiumBy.accessibilityId("Next");
    private final By submitBtn = AppiumBy.accessibilityId("Submit");

    public void clickCancelReasonNext()
    {
        wait.until(ExpectedConditions.elementToBeClickable(nextReasonBtn));
        driver.findElement(nextReasonBtn).click();
        System.out.println("➡ Cancel reason Submitted");
    }

    public void clickSubmitReasonBtn()
    {
        wait.until(ExpectedConditions.elementToBeClickable(submitBtn));
        driver.findElement(submitBtn).click();
        System.out.println("➡ Decline Reason Submitted");
    }

    private boolean handleCancelErrorToast()
    {
        try
        {
            By toastLocator = By.xpath("//android.widget.Toast");

            if (!driver.findElements(toastLocator).isEmpty())
            {
                String message = driver.findElement(toastLocator).getAttribute("text");
                System.out.println("❗ CANCEL ERROR TOAST DETECTED: " + message);

                // Click the Cancel button on this screen
                wait.until(ExpectedConditions.elementToBeClickable(cancelReasonBtn)).click();
                System.out.println("🔄 Auto-clicked Cancel due to error");

                return true;  // toast found
            }
        } catch (Exception e)
        {
            System.out.println("⚠ Error while handling cancel error toast: " + e.getMessage());
        }
        return false;  // no toast detected
    }

    private boolean validateReason(String reason) {

        if (reason == null || reason.trim().isEmpty()) {
            System.out.println("❌ VALIDATION FAILED: Reason cannot be blank.");
            return false;
        }

        String cleaned = reason.trim();

        if (cleaned.length() < 2) {
            System.out.println("❌ VALIDATION FAILED: Reason must have at least 2 characters.");
            return false;
        }

        if (cleaned.length() > 300) {
            System.out.println("❌ VALIDATION FAILED: Reason cannot exceed 300 characters.");
            return false;
        }

        return true; // All checks passed
    }

    public void clickCancelFlow(String reason) throws Exception
    {
        // Step 1: Click cancel button on appointment details screen
        clickButton(cancelBtn, "Cancel");

        // VALIDATION FIRST
        if (!validateReason(reason))
        {
            System.out.println("⚠ Cancel flow aborted due to validation error.");
            Thread.sleep(1000);
            // Optional: close the screen automatically
            wait.until(ExpectedConditions.elementToBeClickable(cancelReasonBtn)).click();
            System.out.println("🔄 Auto-clicked Cancel due to validation failure.");

            return;
        }

        By reasonField = By.className("android.widget.EditText");
        wait.until(ExpectedConditions.presenceOfElementLocated(reasonField));

        driver.findElement(reasonField).click();
        driver.findElement(reasonField).sendKeys(reason);
        System.out.println("📝 Entered reason from JSON: " + reason);

        clickCancelReasonNext();

        try
        {
            Thread.sleep(1500);
        } catch (Exception ignored) {}

        boolean hadError = handleCancelErrorToast();
        if (!hadError)
        {
            System.out.println("✔ No cancel error detected.");
        }
    }

    //Decline Appointment Flow
    public void clickDeclineFlow(String reason) {

        // Click Decline on appointment details screen
        clickButton(declineBtn, "Decline");

        // Reuse same validation rules
        if (!validateReason(reason)) {
            System.out.println("⚠ Decline flow aborted due to validation error.");

            // auto-close the popup
            wait.until(ExpectedConditions.elementToBeClickable(cancelReasonBtn)).click();
            System.out.println("🔄 Auto-clicked Cancel due to validation failure.");

            return;
        }

        // Same textbox locator used in cancel
        By reasonField = By.className("android.widget.EditText");

        wait.until(ExpectedConditions.presenceOfElementLocated(reasonField));
        driver.findElement(reasonField).click();
        driver.findElement(reasonField).sendKeys(reason);

        System.out.println("📝 Entered decline reason from JSON: " + reason);

        clickSubmitReasonBtn();  // same next button reused

        // Wait for toast
        try
        {
            Thread.sleep(1500);
        } catch (Exception ignored) {}

        boolean hadError = handleCancelErrorToast();

        if (!hadError)
        {
            System.out.println("✔ No decline error detected.");
        }
    }

    //Accept Appointment flow
    public void clickAcceptFlow()
    {
        wait.until(ExpectedConditions.elementToBeClickable(acceptBtn));
        driver.findElement(acceptBtn).click();
        System.out.println("➡ Appointment accepted and Notified to Patient.");
    }

    public void completePendingSession(String patientName, int index) throws Exception
    {
        String timeSlot = jsonReader.get(index, "time").trim();
        String date = jsonReader.get(index, "date").trim();

        clickPatient(patientName, timeSlot, date);
        selectslot slot = new selectslot(driver, index);
        String action = jsonReader.get(index, "next").toLowerCase().trim();
        System.out.println("🔎 Next step from JSON = " + action);

        switch (action)
        {
            case "shift":
                clickShift();
                slot.selectSlotAndContinue();
                break;

            case "cancel":
                String reason = jsonReader.get(index, "reason").trim();
                clickCancelFlow(reason);
                break;

            case "join":
                clickJoinBtn();
                break;

            case "accept":
                clickAcceptFlow();
                break;

            case "decline":
                String declineReason = jsonReader.get(index, "declineReason").trim();
                clickDeclineFlow(declineReason);
                break;

            default:
                System.out.println("⚠ Unknown next action: " + action);
        }
    }
}
