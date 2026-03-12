package pages.physio;

import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class peopleSummaryTab
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final scrollPage scroll;
    private final By viewAllBtn = AppiumBy.accessibilityId("View all");

    public peopleSummaryTab(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.scroll = new scrollPage(driver);
    }

    private final By composeNodes = AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"\")");

    private static class PersonalDetails
    {
        String name = "";
        String details = "";
        String lastSession = "";
    }

    private PersonalDetails extractPersonalDetails(List<WebElement> elements)
    {
        PersonalDetails pd = new PersonalDetails();
        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null || desc.trim().isEmpty())
                continue;
            desc = desc.trim();

            // Name
            if (pd.name.isEmpty()
                    && desc.length() > 5
                    && !desc.contains("/")
                    && !desc.toLowerCase().contains("session")
                    && !desc.contains(",")
                    && !desc.toLowerCase().contains("tab")
                    && !desc.equalsIgnoreCase("summary")
                    && !desc.equalsIgnoreCase("plan")
                    && !desc.equalsIgnoreCase("profile"))
            {
                pd.name = desc;
            }

            // Details (F 27, Location)
            else if (pd.details.isEmpty() && desc.contains(","))
            {
                pd.details = desc;
            }

            // Last session
            else if (pd.lastSession.isEmpty()
                    && desc.toLowerCase().startsWith("last session"))
            {
                pd.lastSession = desc;
            }
        }
        return pd;
    }

    private List<String> extractStats(List<WebElement> elements)
    {
        List<String> stats = new ArrayList<>();
        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null || desc.trim().isEmpty())
                continue;

            desc = desc.trim();
            if (desc.matches("\\d+/\\d+"))
            {
                stats.add(desc);
            }
        }
        return stats;
    }

    private void printTrendsDateWise(List<WebElement> elements)
    {
        System.out.println("\n===== TRENDS =====\n");

        List<String> dates = new ArrayList<>();
        boolean trendsSectionReached = false;

        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null || desc.trim().isEmpty())
                continue;

            desc = desc.trim();

            // Start after Trends header
            if (desc.equalsIgnoreCase("Trends"))
            {
                trendsSectionReached = true;
                continue;
            }

            if (!trendsSectionReached)
                continue;

            // Stop when leaving trends section
            if (desc.equalsIgnoreCase("Last Assigned Routine"))
                break;

            // Match dates like "11th Dec", "2nd Jan"
            if (desc.matches("\\d{1,2}(st|nd|rd|th)\\s[A-Za-z]{3}"))
            {
                dates.add(desc);
            }
        }

        if (dates.isEmpty())
        {
            System.out.println("Trends data not available");
            return;
        }

        // Alternate: Even = Recovery (Teal), Odd = Pain (Yellow)
        for (int i = 0; i < dates.size(); i++)
        {
            if (i % 2 == 0)
            {
                System.out.println(dates.get(i) + " - Recovery");
            }
            else
            {
                System.out.println(dates.get(i) + " - Pain");
            }
        }
    }

    private void printAssignedRoutine(List<WebElement> elements)
    {
        System.out.println("\n===== LAST ASSIGNED ROUTINE =====\n");

        boolean routineSectionReached = false;

        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null || desc.trim().isEmpty())
                continue;

            desc = desc.trim();

            if (desc.equalsIgnoreCase("Last Assigned Routine"))
            {
                routineSectionReached = true;
                continue;
            }

            if (routineSectionReached
                    && desc.toLowerCase().startsWith("routine by"))
            {
                System.out.println("Assigned Routine: " + desc);
                return;
            }
        }

        System.out.println("Assigned Routine: Not available");
    }

    private void printRecentComplaint(List<WebElement> elements)
    {
        System.out.println("\n===== RECENT COMPLAINT =====\n");

        boolean complaintSectionReached = false;

        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null || desc.trim().isEmpty())
                continue;

            desc = desc.trim();

            if (desc.equalsIgnoreCase("Recent Complaint"))
            {
                complaintSectionReached = true;
                continue;
            }

            if (complaintSectionReached
                    && desc.toLowerCase().contains("complaint"))
            {
                System.out.println("Recent Complaint: " + desc);
                return;
            }
        }

        System.out.println("Recent Complaint: Not available");
    }

    public void completeSummaryTab()
    {
        try
        {
            // Let Compose UI settle
            Thread.sleep(1500);

            List<WebElement> elements = driver.findElements(composeNodes);

            PersonalDetails personalDetails = extractPersonalDetails(elements);
            List<String> stats = extractStats(elements);

            System.out.println("\n===== PERSONAL DETAILS =====\n");
            System.out.println("Name: " + personalDetails.name);
            System.out.println("Details: " + personalDetails.details);
            System.out.println("Last Session: " + personalDetails.lastSession);

            System.out.println("\n===== STATS =====\n");
            for (String stat : stats)
            {
                System.out.println("Stat Value: " + stat);
            }

            printTrendsDateWise(elements);

            // Scroll down to Routine & Complaint section
            scroll.scrollDown();

            // Re-fetch elements AFTER scroll
            elements = driver.findElements(composeNodes);
            printAssignedRoutine(elements);
            printRecentComplaint(elements);

            System.out.println("\n===== SUMMARY TAB COMPLETED =====");
        }
        catch (Exception e)
        {
            System.out.println("❌ People summary screen not loaded");
            throw new RuntimeException(e);
        }
    }
}
