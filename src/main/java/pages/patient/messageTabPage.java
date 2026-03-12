package pages.patient;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;

import org.openqa.selenium.By;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;
import java.time.Duration;
import java.util.Collections;
import java.util.List;


public class messageTabPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;

    public messageTabPage(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
    }
    // ---------- MESSAGES TAB LOCATORS ----------
    private final By messagesHeader = AppiumBy.accessibilityId("Messages");
    private final By plusButton = AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.Button[1]");

    // ---------- CHAT LOCATORS (Compose-safe) ----------
    private final By sendButton = AppiumBy.xpath("//android.view.View[contains(@content-desc,'Send')]");

    // ---------- PAGE WAITS ----------
    private void waitForMessagesPage()
    {
        wait.until(ExpectedConditions.visibilityOfElementLocated(messagesHeader));
        System.out.println("✅ Messages tab opened");
    }

    private void waitForChatScreen()
    {
        wait.until(ExpectedConditions.presenceOfElementLocated(sendButton));
        System.out.println("✅ Chat screen ready");
    }

    private void debugVisibleTextViews()
    {
        System.out.println("🧪 DEBUG: Listing visible TextViews");
        List<WebElement> textViews = driver.findElements(AppiumBy.className("android.widget.TextView"));
        for (WebElement tv : textViews) { String text = tv.getText(); if (text != null && !text.trim().isEmpty())
        {
            System.out.println("🧾 TextView → [" + text + "]");
        }
        }
    }
    // ---------- MESSAGES TAB ACTIONS ----------
    private void openDoctorChatOrClickPlus(String doctorName)
    {
        System.out.println("🔍 Looking for chat with doctor: " + doctorName);
        String partialName = doctorName.split(" ")[0];
        try
        {
            WebElement chatRow = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.view.View[contains(@content-desc,'" + partialName + "')]")));
            chatRow.click();
            System.out.println("✅ Opened chat with " + doctorName);
            // 🔥 HARD STABILIZATION for Compose navigation
            try
            {
                Thread.sleep(1500); // 1.5 seconds – REQUIRED
            } catch (InterruptedException ignored) {}
        } catch (Exception e)
        {
            System.out.println("➕ Chat not found, clicking Plus");
            debugVisibleTextViews();
            clickPlusButton();
            String physioName = jsonReader.get(currentIndex, "physioName").trim();
            searchAndSelectPhysio(physioName);
        }
    }
    private void clickPlusButton()
    {
        WebElement plus = wait.until(ExpectedConditions.elementToBeClickable(plusButton));
        plus.click();
        System.out.println("🟢 Plus button clicked");
    }

    // ---------- CHAT ACTIONS ----------
    private void sendMessage(String message)
    {
        System.out.println("✍️ Sending message: " + message);

        // 1️⃣ Click the message input field explicitly
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(
                AppiumBy.xpath( "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.EditText[2]")));
        input.click();
        System.out.println("🖱️ Input field clicked");

        // Small wait for focus + keyboard
        try
        {
            Thread.sleep(600);
        } catch (InterruptedException ignored) {}

        // 2️⃣ Type into the ACTIVE focused elemen
        driver.switchTo().activeElement().sendKeys(message);
        System.out.println("⌨️ Message typed");

        // Small stabilization
        try
        {
            Thread.sleep(400);
        } catch (InterruptedException ignored) {}

        // 3️⃣ Click Send button
        WebElement send = wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.xpath( "//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.Button")));
        send.click();

        // 4️⃣ Verify message appears in chat
        wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + message + "\")")));
        System.out.println("🟢 Message sent successfully");
    }

    // ---------- MAIN FLOW METHODS ----------
    private void openMessagesAndDoctorChat()
    {
        waitForMessagesPage();
        String doctorName = jsonReader.get(currentIndex, "physioName");
        if (doctorName == null || doctorName.trim().isEmpty())
        {
            throw new RuntimeException("❌ doctorName missing in JSON");
        }
        doctorName = doctorName.trim();
        System.out.println("👨‍⚕ Doctor from JSON: " + doctorName);
        openDoctorChatOrClickPlus(doctorName);
    }

    public void executeChatFlowFromJson()
    {
        System.out.println("🔥 ENTERED executeChatFlowFromJson()");
        Object chatFlowRootObj = jsonReader.getObject(currentIndex, "myChatFlowRoot");
        if (chatFlowRootObj == null)
        {
            System.out.println("❌ myChatFlowRoot is NULL");
            return;
        }
        if (!(chatFlowRootObj instanceof java.util.Map))
        {
            System.out.println("❌ myChatFlowRoot is not a Map: " + chatFlowRootObj.getClass());
            return;
        }

        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> chatFlowRoot = (java.util.Map<String, Object>) chatFlowRootObj;
        Object flowObj = chatFlowRoot.get("myChatFlow");
        if (flowObj == null)
        {
            System.out.println("❌ myChatFlow key missing in JSON");
            return;
        }

        if (!(flowObj instanceof java.util.List))
        {
            System.out.println("❌ myChatFlow is not a List: " + flowObj.getClass());
            return;
        }

        @SuppressWarnings("unchecked")
        java.util.List<java.util.Map<String, Object>> chatFlows = (java.util.List<java.util.Map<String, Object>>) flowObj;
        if (chatFlows.isEmpty())
        {
            System.out.println("ℹ myChatFlow is empty");
            return;
        }

        for (int i = 0; i < chatFlows.size(); i++)
        {
            System.out.println("🔥 LOOP ITERATION " + i);
            java.util.Map<String, Object> chatFlow = chatFlows.get(i);
            String action = String.valueOf(chatFlow.get("chatAction")).trim() .replaceAll("\\s+", " ").toLowerCase();
            System.out.println("🧪 action = [" + action + "]");
            if (action.contains("send"))
            {
                System.out.println("🔥 CALLING sendMessage()");
                sendMessage(String.valueOf(chatFlow.get("message")).trim());
            }
            else
            {
                System.out.println("❌ Unknown chatAction: [" + action + "]");
            }
        }
    }
    //Search Physio name after clicking on Plus Button and open
    private void waitForChatToOpen(String physioName)
    {
        System.out.println("⏳ Waiting for chat to open for: " + physioName);

        // Chat header usually contains physio name
        By chatHeader = AppiumBy.xpath( "//android.view.View[contains(@content-desc,'" + physioName + "') or " + "contains(@text,'" + physioName + "')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(chatHeader));
        System.out.println("✅ Chat screen opened");
    }

    private void tapPhysioFromSearchResults(String physioName)
    {
        System.out.println("🎯 Attempting to tap physio from search results");

        // Wait for filtered physio result to appear (Compose-safe
        WebElement nameText = wait.until( ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath(
                "//android.view.View[contains(@content-desc,'" + physioName + "')]")));

        // Calculate center of the rendered text
        int x = nameText.getRect().x + nameText.getRect().width / 2;
        int y = nameText.getRect().y + nameText.getRect().height / 2;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
        System.out.println("✅ Physio tapped by coordinates → " + physioName);
    }

    private void searchAndSelectPhysio(String physioName)
    {
        System.out.println("🔎 Searching physio: " + physioName);
        WebElement search = wait.until(ExpectedConditions.elementToBeClickable( AppiumBy.xpath(
                "//android.widget.EditText")));
        search.click();
        driver.switchTo().activeElement().sendKeys(physioName);
        System.out.println("⌨️ Physio name typed");

        // Allow Compose to filter results
        try
        {
            Thread.sleep(800);
        } catch (InterruptedException ignored) {}
        // 🔥 ACTUAL SELECTION (not ENTER)
        tapPhysioFromSearchResults(physioName);

        // 🔥 Verify navigation REALLY happened
        waitForChatToOpen(physioName);
    }

    // ---------- PUBLIC ENTRY POINT ----------
    public void completeMessageAndChatFlow()
    {
        openMessagesAndDoctorChat();
        executeChatFlowFromJson();
    }
 }