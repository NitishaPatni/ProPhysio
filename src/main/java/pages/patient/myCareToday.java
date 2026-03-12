package pages.patient;

import core.ButtonActions;
import core.scrollPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class myCareToday
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final newComplaint diagram;
    private final scrollPage scroll;
    private final ButtonActions buttonActions;

    public myCareToday(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.diagram = new newComplaint(driver, index);
        this.scroll = new scrollPage(driver);
        this.buttonActions = new ButtonActions(driver);
    }


    //TODAY STATS (SAFE)
    private boolean isStatValue(String value)
    {
        return value != null && value.matches("\\d+\\s*/\\s*\\d+");
    }

    private boolean isLabel(String text)
    {
        return text != null && (text.contains("Sessions Completed") ||
                text.contains("Routines Completed") || text.contains("Compliance Score"));
    }

    private void printMapped(String label, List<String> values)
    {
        // Business rule mapping
        switch (label)
        {
            case "Sessions Completed" ->
                    System.out.println("📊 Sessions Completed : " + values.get(1));

            case "Routines Completed" ->
                    System.out.println("📊 Routines Completed : " + values.get(0));

            case "Compliance Score" ->
                    System.out.println("📊 Compliance Score : " + values.get(values.size() - 1));
        }
    }

    public void myAssessment()
    {
        List<WebElement> allViews = driver.findElements(AppiumBy.className("android.view.View"));

        List<String> values = new ArrayList<>();
        Set<String> labels = new HashSet<>();

        // Step 1: collect labels & values
        for (WebElement el : allViews)
        {
            String text = el.getText();
            String contentDesc = el.getAttribute("content-desc");

            if (isStatValue(contentDesc))
            {
                values.add(contentDesc.trim());
            }

            if (isLabel(text))
            {
                labels.add(text.trim());
            }
        }

        // Step 2: print mapped stats
        System.out.println("📊 My Care → Today Stats");

        printMapped("Sessions Completed", values);
        printMapped("Routines Completed", values);
        printMapped("Compliance Score", values);
    }

    //NEW COMPLAINT
    public void clickNewComplaint(JSONObject flow)
    {
        String actionValue = flow.getOrDefault("myCareAction", "").toString();

        if (!"new complaint".equalsIgnoreCase(actionValue))
        {
            System.out.println("ℹ New Complaint skipped");
            return;
        }

        By newComplaintBtn = AppiumBy.accessibilityId("New Complaint");
        By newComplaintText = AppiumBy.xpath("//*[contains(@text,'New Complaint')]");
        try
        {
            scroll.scrollUntilVisible(newComplaintBtn, 2);

            WebElement btn = !driver.findElements(newComplaintBtn).isEmpty()
                    ? wait.until(ExpectedConditions.elementToBeClickable(newComplaintBtn))
                    : wait.until(ExpectedConditions.elementToBeClickable(newComplaintText));

            btn.click();
            System.out.println("✅ Clicked New Complaint");
        }
        catch (Exception e)
        {
            throw new RuntimeException("❌ Failed to click New Complaint", e);
        }
    }

    private void waitForPage()
    {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.accessibilityId("New Complaint")),
                ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath("//*[contains(@text,'New Complaint')]"))
        ));

        System.out.println("✅ New Complaint page opened");
    }

    private void selectPainLevel(String level)
    {
        if (level.isBlank()) return;

        try
        {
            driver.findElement(AppiumBy.accessibilityId("Select pain level")).click();

            By painLevelOption = AppiumBy.xpath(
                    "//*[normalize-space(@text)='" + level + "' " +
                            "or normalize-space(@content-desc)='" + level + "']");

            wait.until(ExpectedConditions.elementToBeClickable(painLevelOption)).click();
            System.out.println("✅ Pain Level selected: " + level);
        }
        catch (Exception e)
        {
            System.out.println("⚠ Pain Level selection failed");
        }
    }

    private void enterDescription(String text)
    {
        if (text.isBlank()) return;

        try
        {
            WebElement desc =
                    wait.until(ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("android.widget.EditText")));

            desc.click();
            desc.sendKeys(text);
            System.out.println("✅ Description entered");
        }
        catch (Exception e)
        {
            System.out.println("⚠ Description field not found");
        }
    }

    private void addPainArea(String painArea, String painNote) throws Exception
    {
        if (painArea == null || painArea.isBlank())
        {
            System.out.println("⚠ No pain areas provided, skipping");
            return;
        }

        WebElement addButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Add")));

        addButton.click();

        diagram.completebodypartselection(painArea, painNote);
    }

    public void addingNewComplaint(JSONObject flow) throws Exception
    {
        waitForPage();

        selectPainLevel(flow.getOrDefault("painLevel", "").toString());
        enterDescription(flow.getOrDefault("complaintDescription", "").toString());

        String painArea = flow.getOrDefault("painAreas", "").toString();
        String painNote = flow.getOrDefault("painNote", "").toString();

        addPainArea(painArea, painNote);

        buttonActions.clickDone();
        buttonActions.clickSubmit();

        System.out.println("✅ New Complaint submitted");
    }

    public void completeMyCareTodayflow(JSONObject flow) throws Exception
    {
        myAssessment();

        String actionValue = flow.getOrDefault("myCareAction", "").toString();
        //System.out.println("🧪 DEBUG myCareAction = [" + actionValue + "]");

        if ("new complaint".equalsIgnoreCase(actionValue))
        {
            clickNewComplaint(flow);
            addingNewComplaint(flow);
        }
        else
        {
            System.out.println("ℹ No Today action to perform");
        }
    }
}
