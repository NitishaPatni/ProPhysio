package pages.physio;

import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import java.util.ArrayList;

public class peoplePlantab
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final scrollPage scroll;

    public peoplePlantab(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.scroll = new scrollPage(driver);
    }

    // Compose exposes text via content-desc
    private final By composeNodes = AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"\")");

    // Plan tab (text is exposed via content-desc)
    private final By planTab = AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Plan\")");

    private void scrollToBottom()
    {
        for (int i = 0; i < 4; i++)
        {
            try
            {
                scroll.scrollDown();
                Thread.sleep(800);
            }
            catch (Exception ignored) {}
        }
    }

    private void printHighlightedRepeatDays()
    {
        System.out.println("\nRepeat on days:");

        List<WebElement> elements =
                driver.findElements(By.xpath("//*"));

        List<String> days = new ArrayList<>();

        for (WebElement el : elements)
        {
            String text = el.getText();
            if (text == null || text.trim().isEmpty())
                continue;

            text = text.trim();

            // ONLY full day names are highlighted
            if (text.equalsIgnoreCase("Monday")
                    || text.equalsIgnoreCase("Tuesday")
                    || text.equalsIgnoreCase("Wednesday")
                    || text.equalsIgnoreCase("Thursday")
                    || text.equalsIgnoreCase("Friday")
                    || text.equalsIgnoreCase("Saturday")
                    || text.equalsIgnoreCase("Sunday"))
            {
                if (!days.contains(text))
                {
                    days.add(text);
                }
            }
        }

        if (days.isEmpty())
        {
            System.out.println("No repeat days selected");
        }
        else
        {
            System.out.println(String.join(", ", days));
        }
    }

    private void printRoutinesWithRepeatDays()
    {
        System.out.println("\n===== PAST ROUTINES =====");

        // 🔑 IMPORTANT: use composeNodes, NOT //*
        List<WebElement> elements = driver.findElements(composeNodes);

        String currentRoutine = null;
        List<String> repeatDays = new ArrayList<>();
        boolean collectingDays = false;

        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            String text = el.getText();

            desc = desc != null ? desc.trim() : "";
            text = text != null ? text.trim() : "";

            // ---- ROUTINE TITLE ----
            if (!desc.isEmpty() && desc.startsWith("Routine By"))
            {
                if (currentRoutine != null)
                {
                    printRoutine(currentRoutine, repeatDays);
                }

                currentRoutine = desc;
                repeatDays.clear();
                collectingDays = true;
                continue;
            }

            if (!collectingDays)
                continue;

            // ---- STOP when circles appear ----
            if (text.equalsIgnoreCase("Repeat on days"))
            {
                collectingDays = false;
                continue;
            }

            // ---- COLLECT ONLY FULL DAY NAMES ----
            if (isDay(text))
            {
                repeatDays.add(text);
            }
        }

        if (currentRoutine != null)
        {
            printRoutine(currentRoutine, repeatDays);
        }
    }


    private boolean isDay(String text)
    {
        return text.equalsIgnoreCase("Monday")
                || text.equalsIgnoreCase("Tuesday")
                || text.equalsIgnoreCase("Wednesday")
                || text.equalsIgnoreCase("Thursday")
                || text.equalsIgnoreCase("Friday")
                || text.equalsIgnoreCase("Saturday")
                || text.equalsIgnoreCase("Sunday");
    }

    private void printRoutine(String routine, List<String> days)
    {
        System.out.println("\nRoutine: " + routine);

        if (days.isEmpty())
        {
            //System.out.println("Repeat Days: Not available");
        }
        else
        {
            printRepeatDaysInline(days);
        }
    }

    private void printRepeatDaysInline(List<String> highlightedDays)
    {
        // ANSI codes for bold
        final String BOLD = "\u001B[1m";
        final String RESET = "\u001B[0m";

        // Order as shown in UI
        String[] shortDays = {"M", "T", "W", "T", "F", "S", "S"};
        String[] fullDays  = {
                "Monday", "Tuesday", "Wednesday",
                "Thursday", "Friday", "Saturday", "Sunday"
        };

        StringBuilder line = new StringBuilder();

        for (int i = 0; i < shortDays.length; i++)
        {
            if (highlightedDays.contains(fullDays[i]))
            {
                line.append(BOLD).append(shortDays[i]).append(RESET);
            }
            else
            {
                line.append(shortDays[i]);
            }

            if (i < shortDays.length - 1)
            {
                line.append(" ");
            }
        }

        System.out.println("Repeat on days: " + line);
    }

    private void printCurrentPlan()
    {
        System.out.println("\n===== CURRENT PLAN =====");

        String days = "";
        String start = "";
        String end = "";
        List<String> equipment = new ArrayList<>();

        String lastLabel = "";
        boolean equipmentSection = false;

        // 🔑 ONE SAFE FULL TREE READ (only once)
        List<WebElement> elements = driver.findElements(By.xpath("//*"));

        for (WebElement el : elements)
        {
            String text = el.getText();
            String desc = el.getAttribute("content-desc");

            text = text != null ? text.trim() : "";
            desc = desc != null ? desc.trim() : "";

            // Prefer visible text, fallback to content-desc
            String value = !text.isEmpty() ? text : desc;
            if (value.isEmpty())
                continue;

            // -------- LABELS --------
            if (value.equalsIgnoreCase("No. of days:"))
            {
                lastLabel = "days";
                continue;
            }
            if (value.equalsIgnoreCase("Start:"))
            {
                lastLabel = "start";
                continue;
            }
            if (value.equalsIgnoreCase("End:"))
            {
                lastLabel = "end";
                continue;
            }

            // -------- VALUES (ORDER BASED) --------
            if (lastLabel.equals("days") && days.isEmpty() && value.matches("\\d+"))
            {
                days = value;
                lastLabel = "";
                continue;
            }

            if (lastLabel.equals("start") && start.isEmpty()
                    && value.matches("\\d{2}-\\d{2}-\\d{4}"))
            {
                start = value;
                lastLabel = "";
                continue;
            }

            if (lastLabel.equals("end") && end.isEmpty()
                    && value.matches("\\d{2}-\\d{2}-\\d{4}"))
            {
                end = value;
                lastLabel = "";
                continue;
            }

            // -------- EQUIPMENT --------
            if (value.equalsIgnoreCase("Equipment Required"))
            {
                equipmentSection = true;
                continue;
            }

            if (equipmentSection)
            {
                if (value.equalsIgnoreCase("Past Routines"))
                {
                    equipmentSection = false;
                }
                else
                {
                    equipment.add(value);
                }
            }
        }

        // -------- OUTPUT --------
        System.out.println("No. of days: " + days);
        System.out.println("Start: " + start);
        System.out.println("End: " + end);

        System.out.println("Equipment Required:");
        if (equipment.isEmpty())
        {
            System.out.println("None");
        }
        else
        {
            equipment.forEach(e -> System.out.println("- " + e));
        }
    }

    public void completePlanTab()
    {
        try
        {
            // 1️⃣ Switch to Plan tab
            driver.findElement(planTab).click();
            Thread.sleep(1200);

            System.out.println("\n===== PLAN TAB DATA =====");

            printCurrentPlan();

            scrollToBottom();
            //printHighlightedRepeatDays();
            printRoutinesWithRepeatDays();
            System.out.println("\n===== PLAN TAB COMPLETED =====");
        }
        catch (Exception e)
        {
            System.out.println("❌ Failed to load Plan tab");
            throw new RuntimeException(e);
        }
    }
}
