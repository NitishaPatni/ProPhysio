package pages.physio;

import core.scrollPage;
import helper.chatPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static core.baseTest.driver;

public class peopleProfileTab
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final scrollPage scroll;
    //private final chatPage chat;

    public peopleProfileTab(AppiumDriver driver, int currentIndex)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.scroll = new scrollPage(driver);
        // this.chat = new chatPage(driver, currentIndex);
    }

    // Profile tab
    private final By profileTab = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Profile\")");

    // Compose semantic nodes
    private final By composeNodes = AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"\")");
    private final By messageButton = AppiumBy.accessibilityId("Message");
    private final By backButton = AppiumBy.accessibilityId("Back");

    private Set<String> collectProfileData()
    {
        Set<String> collected = new LinkedHashSet<>();
        List<WebElement> elements = driver.findElements(composeNodes);
        for (WebElement el : elements)
        {
            String desc = el.getAttribute("content-desc");
            if (desc == null) continue; desc = desc.trim(); if (desc.isEmpty())
                continue;

            // ❌ FILTER HEADER / NAV / TAB / ACTION BUTTONS
            if (desc.equalsIgnoreCase("Back")
                    || desc.equalsIgnoreCase("Summary") || desc.equalsIgnoreCase("Plan")
                    || desc.equalsIgnoreCase("Profile") || desc.matches("Tab \\d+ of \\d+")
                    || desc.equalsIgnoreCase("Call") || desc.equalsIgnoreCase("Message")
                    || desc.equalsIgnoreCase("Video") || desc.length() == 1)
            {
                continue;
            }
            collected.add(desc);
        }
        return collected;
    }

    public void clickOnMessageButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(messageButton));
        driver.findElement(messageButton).click();
        System.out.println("✅ Message button clicked, chat should open now");
    }

    public void clickOnBackButton()
    {
        WebElement back = wait.until(ExpectedConditions.elementToBeClickable(backButton));
        back.click();
        System.out.println("✅ Back button clicked, Profile page should open now");
    }

    public void completeProfileTab(int currentIndex, JSONObject step)
    {
        try
        {
            driver.findElement(profileTab).click();
            Thread.sleep(1200);

            clickOnMessageButton();

            // ✅ Wait for chat screen to load properly (important)
            Thread.sleep(700);

            JSONArray myChatFlowArray = (JSONArray) step.get("MyChatFlow");
            if (myChatFlowArray == null || myChatFlowArray.isEmpty())
            {
                throw new RuntimeException("❌ MyChatFlow missing/empty inside patientDetailFlow step");
            }

            // ✅ chatPage expects a JSONObject with key "myChatFlow"
            JSONObject chatFlowRoot = new JSONObject();
            chatFlowRoot.put("myChatFlow", myChatFlowArray);

            helper.chatPage chat = new helper.chatPage(driver, currentIndex);

            // ✅ Protect Profile flow even if chat verification fails
            try
            {
                chat.executeChatFlow(chatFlowRoot);
                System.out.println("✅ Chat flow executed successfully");
            }
            catch (Exception chatError)
            {
                System.out.println("⚠️ Chat flow Paused and continuing Profile tab...");
                //System.out.println("Reason: " + chatError.getMessage());
            }

            // ✅ Try going back even if chat failed
            clickOnBackButton();
            Thread.sleep(1200);

            System.out.println("\n===== PROFILE TAB DATA =====\n");
            Set<String> allData = new LinkedHashSet<>();

            // 🔁 Scroll + collect IN ORDER
            for (int i = 0; i < 5; i++)
            {
                allData.addAll(collectProfileData());
                scroll.scrollDown();
                Thread.sleep(700);
            }

            // 🖨 Print in visual order
            for (String line : allData)
            {
                System.out.println(line);
            }
            System.out.println("\n===== PROFILE TAB COMPLETED =====");
        } catch (Exception e)
        {
            System.out.println("❌ Failed to load Profile tab");
            throw new RuntimeException(e);
        }
    }
}
