package pages.patient;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class sessionReportPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;

    public sessionReportPage(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ================= REPORT FIELDS =================

    private void printPatientCompliance()
    {
        // Not exposed in accessibility tree
        System.out.println("Patient Compliance  : ❌ Not accessible via automation");
    }

    private void printPatientSatisfaction()
    {
        // Not exposed in accessibility tree
        System.out.println("Patient Satisfaction: ❌ Not accessible via automation");
    }

    private void printRecoveryStatus()
    {
        List<WebElement> yesNoButtons =
                driver.findElements(AppiumBy.className("android.widget.Button"));

        for (WebElement btn : yesNoButtons)
        {
            String desc = btn.getAttribute("content-desc");
            if ("Yes".equalsIgnoreCase(desc))
            {
                System.out.println("Recovery            : Yes");
                return;
            }
            if ("No".equalsIgnoreCase(desc))
            {
                System.out.println("Recovery            : No");
                return;
            }
        }

        System.out.println("Recovery            : Not Found");
    }

    private void scrollToSessionNotes()
    {
        driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector().textContains(\"Session Notes\"))"));
    }

    private String readSessionNotes()
    {
        try
        {
            scrollToSessionNotes();

            WebElement notes = driver.findElement(AppiumBy.androidUIAutomator(
                            "new UiSelector().textContains(\"Great\")"));

            return notes.getText().trim();
        }
        catch (Exception e)
        {
            return "❌ Not accessible via automation";
        }
    }

    private String readSessionNoteAttachmentName()
    {
        try
        {
            List<WebElement> texts =
                    driver.findElements(AppiumBy.className("android.widget.TextView"));

            for (WebElement tv : texts)
            {
                String txt = tv.getText();
                if (txt != null && txt.trim().matches(".*\\.(jpg|png|jpeg|pdf)"))
                {
                    return txt.trim();
                }
            }
        }
        catch (Exception ignored) {}

        return "❌ Attachment not accessible via automation";
    }

    private void printSessionNotes()
    {
        List<WebElement> texts = driver.findElements(AppiumBy.className("android.widget.TextView"));

        if (texts.isEmpty())
        {
            System.out.println("Session Notes       : ❌ Not accessible via automation");
            return;
        }

        // Print the LAST meaningful text (most likely notes)
        for (int i = texts.size() - 1; i >= 0; i--)
        {
            String txt = texts.get(i).getText();
            if (txt != null && txt.trim().length() > 3)
            {
                System.out.println("Session Notes       : " + txt.trim());
                return;
            }
        }

        System.out.println("Session Notes       : ❌ Not accessible via automation");
    }

    public void navigateBackToMyDoc()
    {
        try
        {
            WebElement backButton = driver.findElement(AppiumBy.accessibilityId("Back"));

            backButton.click();
            System.out.println("🔙 Navigated back to My Doc page");
        }
        catch (Exception e)
        {
            System.out.println("❌ Failed to click Back button, trying device back");
            driver.navigate().back();
        }
    }

    // ================= PUBLIC API =================

    public void printSessionReportDetails()
    {
        System.out.println("📄 -------- Session Report Details --------");

        printPatientCompliance();
        printRecoveryStatus();
        printPatientSatisfaction();
        System.out.println("Session Notes       : " + readSessionNotes());
        System.out.println("Session Note Attachment : " + readSessionNoteAttachmentName());

        System.out.println("📄 ----------------------------------------");
        navigateBackToMyDoc();
    }

}
