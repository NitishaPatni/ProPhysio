package helper;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import io.appium.java_client.android.AndroidDriver;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class chatPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;

    public chatPage(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
    }

    private final By messageInput = AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.EditText[2]");

    private final By sendButton = AppiumBy.xpath("//android.widget.FrameLayout[@resource-id=\"android:id/content\"]/android.widget.FrameLayout/android.view.View/android.view.View/android.view.View/android.view.View/android.view.View/android.widget.Button");

    private void sendMessage(String message)
    {
        System.out.println("➡ Waiting for message input");
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(messageInput));

        input.click();
        // Send message + trigger IME action explicitly
        input.sendKeys(message);

        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(sendButton));
        button.click();

        // THEN verify message appears
        wait.until(ExpectedConditions.presenceOfElementLocated(MobileBy.AndroidUIAutomator(
                        "new UiSelector().textContains(\"" + message + "\")")));
    }

    public void executeChatFlow(JSONObject chatFlowRoot)
    {
        JSONArray chatFlows = (JSONArray) chatFlowRoot.get("myChatFlow");

        if (chatFlows == null)
        {
            throw new IllegalArgumentException("❌ myChatFlow missing in JSON: " + chatFlowRoot.toJSONString());
        }

        System.out.println("➡ Entered executeChatFlow");

        for (int i = 0; i < chatFlows.size(); i++)
        {
            JSONObject chatFlow = (JSONObject) chatFlows.get(i);
            String action = chatFlow.get("chatAction").toString().trim().toLowerCase();

            System.out.println("➡ Executing Chat flow [" + i + "]: " + action);

            switch (action)
            {
                case "send message":
                    sendMessage(chatFlow.get("message").toString().trim());
                    break;


                default:
                    throw new IllegalArgumentException("❌ Unknown chatAction: " + action);
            }
        }
    }
}
