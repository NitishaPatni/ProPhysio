package pages.physio;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class routinePage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final addNewRoutine routine;

    public routinePage(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.routine = new addNewRoutine(driver);
    }

    public void clickRoutineByName(String routineName)
    {
        By routine = By.xpath("//android.widget.ImageView[contains(@content-desc,'" + routineName + "')]");
        wait.until(ExpectedConditions.elementToBeClickable(routine)).click();
    }

    public void clickonAddButton()
    {
        By addButton = By.xpath(
                "//android.widget.FrameLayout[@resource-id='android:id/content']" +
                        "/android.widget.FrameLayout/android.view.View/android.view.View" +
                        "/android.view.View/android.view.View/android.view.View" +
                        "/android.view.View[1]/android.widget.Button");

        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
        System.out.println("✅ Add button clicked");
        routine.completeAddNewRoutineFlow();
    }

    /* ================= HELPERS ================= */
    private String getTextOrDesc(WebElement el)
    {
        try
        {
            String txt = el.getText();
            if (txt != null && !txt.trim().isEmpty())
                return txt.trim();

            String desc = el.getAttribute("content-desc");
            if (desc != null && !desc.trim().isEmpty())
                return desc.trim();

            return "";
        }
        catch (Exception e)
        {
            return "";
        }
    }

    private List<String> getAllVisibleTexts()
    {
        List<String> data = new ArrayList<>();

        // ✅ Better for Compose screens
        List<WebElement> nodes = driver.findElements(
                MobileBy.AndroidUIAutomator("new UiSelector().enabled(true)"));

        for (WebElement el : nodes)
        {
            String value = getTextOrDesc(el);
            if (!value.isEmpty())
                data.add(value);
        }
        return data;
    }

    private String extractValueAfterLabel(List<String> texts, String label)
    {
        for (int i = 0; i < texts.size(); i++)
        {
            if (texts.get(i).equalsIgnoreCase(label))
            {
                if (i + 1 < texts.size())
                    return texts.get(i + 1);
            }
        }
        return "N/A";
    }

    private int findIndexContains(List<String> texts, String keyword)
    {
        for (int i = 0; i < texts.size(); i++)
        {
            if (texts.get(i).toLowerCase().contains(keyword.toLowerCase()))
                return i;
        }
        return -1;
    }

    private boolean isNumberOnly(String s)
    {
        return s != null && s.trim().matches("\\d+");
    }

    private boolean isDate(String s)
    {
        // matches: 2026-01-09
        return s != null && s.trim().matches("\\d{4}-\\d{2}-\\d{2}");
    }

    private String getPeriodDays(List<String> texts)
    {
        int idx = findIndexContains(texts, "Number of Day");
        if (idx == -1) return "N/A";

        for (int i = idx + 1; i < texts.size(); i++)
        {
            String val = texts.get(i).trim();
            if (isNumberOnly(val))
                return val;
        }
        return "N/A";
    }

    private String getStartDate(List<String> texts)
    {
        int idx = findIndexContains(texts, "Start");
        if (idx == -1) return "N/A";

        for (int i = idx + 1; i < texts.size(); i++)
        {
            String val = texts.get(i).trim();
            if (isDate(val))
                return val;
        }
        return "N/A";
    }

    private String getEndDate(List<String> texts)
    {
        int idx = findIndexContains(texts, "End");
        if (idx == -1) return "N/A";

        for (int i = idx + 1; i < texts.size(); i++)
        {
            String val = texts.get(i).trim();
            if (isDate(val))
                return val;
        }
        return "N/A";
    }

    private void printPeriodSection(List<String> texts)
    {
        String periodDays = getPeriodDays(texts);
        String start = getStartDate(texts);
        String end = getEndDate(texts);

        System.out.println("✅ Number of days: " + periodDays);
        System.out.println("✅ Start: " + start);
        System.out.println("✅ End: " + end);
    }

    private List<String> extractEquipment(List<String> texts)
    {
        List<String> equipment = new ArrayList<>();
        for (String t : texts)
        {
            String val = t.toLowerCase();
            if (val.contains("kettlebell") || val.contains("dumbbell") ||
                    val.contains("roller") || val.contains("wheel") ||
                    val.contains("band") || val.contains("kg"))
            {
                equipment.add(t);
            }
        }
        return equipment;
    }

    private void printFormattedTimeline(List<String> texts)
    {
        System.out.println("\n✅ Timeline items:");
        // ✅ Collect all timeline-related blocks into one string
        StringBuilder timelineRaw = new StringBuilder();
        for (String t : texts)
        {
            String lower = t.toLowerCase();
            // ✅ timeline messages normally contain these keywords
            if (lower.contains("unable to play audio") ||
                    lower.contains("cool down") ||
                    lower.contains("closing message") ||
                    lower.contains("shruti") ||
                    lower.contains("john doe") ||
                    lower.contains("messages"))
            {
                timelineRaw.append("\n").append(t);
            }
        }
        String raw = timelineRaw.toString().trim();
        if (raw.isEmpty())
        {
            System.out.println("N/A (Timeline block not found)");
            return;
        }

        // ✅ Split by new lines
        String[] lines = raw.split("\\r?\\n");
        List<String> cleaned = new ArrayList<>();
        for (String line : lines)
        {
            if (line != null)
            {
                String s = line.trim();
                if (!s.isEmpty() && !s.equalsIgnoreCase("Messages:") && !s.equalsIgnoreCase("Messages"))
                    cleaned.add(s);
            }
        }

        // ✅ Now parse in blocks: stepNo, time, |, name, message
        int count = 0;
        for (int i = 0; i < cleaned.size(); i++)
        {
            String current = cleaned.get(i);
            if (current.matches("\\d+")) // step number
            {
                count++;
                String stepNo = current;
                String time = (i + 1 < cleaned.size()) ? cleaned.get(i + 1) : "N/A";
                String bar = (i + 2 < cleaned.size()) ? cleaned.get(i + 2) : "";
                String name = (i + 3 < cleaned.size()) ? cleaned.get(i + 3) : "N/A";
                String message = (i + 4 < cleaned.size()) ? cleaned.get(i + 4) : "N/A";

                // ✅ Adjust if "|" is missing
                if (!bar.equals("|"))
                {
                    name = (i + 2 < cleaned.size()) ? cleaned.get(i + 2) : "N/A";
                    message = (i + 3 < cleaned.size()) ? cleaned.get(i + 3) : "N/A";
                }
                System.out.println(stepNo + ". " + time + ", " + name);
                System.out.println(message + "\n");
            }
        }
        if (count == 0)
            System.out.println("N/A (No timeline steps found after parsing)");
    }

    private void printRepeatDaysWithGreenSelected()
    {
        String RESET = "\u001B[0m";
        String GREEN = "\u001B[32m";

        List<WebElement> elements = driver.findElements(By.xpath("//*"));
        List<String> allDays = new ArrayList<>();
        List<String> selectedDays = new ArrayList<>();
        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null) continue;

            desc = desc.trim();
            if (!(desc.equals("M") || desc.equals("T") || desc.equals("W") || desc.equals("F") || desc.equals("S")))
                continue;

            allDays.add(desc);

            String selected = el.getAttribute("selected");
            String checked = el.getAttribute("checked");
            if ("true".equalsIgnoreCase(selected) || "true".equalsIgnoreCase(checked))
            {
                selectedDays.add(desc);
            }
        }
        System.out.print("✅ RepeatDays: [");
        for (int i = 0; i < allDays.size(); i++)
        {
            String day = allDays.get(i);

            if (selectedDays.contains(day))
                System.out.print(GREEN + day + RESET);
            else
                System.out.print(day);

            if (i < allDays.size() - 1)
                System.out.print(", ");
        }
        System.out.println("]");
    }

    /* ================= MAIN FLOW ================= */
    public void completeRoutinePage()
    {
        String addRoutineButton = jsonReader.get(currentIndex, "AddButton");
        System.out.println("✅ Routine from JSON = " + addRoutineButton);
        clickonAddButton();

        // ✅ Click routine from JSON
        String routineName = jsonReader.get(currentIndex, "routineName");
        System.out.println("✅ Routine from JSON = " + routineName);
        clickRoutineByName(routineName);

        // ✅ Wait page loaded (Title on top should appear)
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//android.widget.ImageButton | //android.view.View")));

        // ✅ Fetch all visible values from screen
        List<String> texts = getAllVisibleTexts();

        // ✅ Print structured output
        System.out.println("\n================= ✅ ROUTINE DETAILS =================");

        String title = (texts.size() > 0) ? texts.get(0) : "N/A";

        String description = extractValueAfterLabel(texts, "Description:");

        List<String> equipment = extractEquipment(texts);

        System.out.println("✅ Title: " + title);
        System.out.println("✅ Description: " + description);
        printPeriodSection(texts);
        printRepeatDaysWithGreenSelected();
        System.out.println("✅ Equipment Required: " + (equipment.isEmpty() ? "N/A" : equipment));
        printFormattedTimeline(texts);

        System.out.println("=====================================================\n");
    }
}
