package pages.patient;

import core.ButtonActions;
import helper.chatPage;
import helper.selectslot;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class historyPage
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final bookPhysioAppointment appointment;
    private final ButtonActions buttonActions;
    private final chatPage message;

    public historyPage(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.currentIndex = index;
        this.appointment = new bookPhysioAppointment(driver, index);
        this.buttonActions = new ButtonActions(driver);
        this.message = new chatPage(driver, index);
    }

    public void historyPageflow(JSONObject myDocFlow)
    {
        JSONArray historyFlows = (JSONArray) myDocFlow.get("myHistoryFlow");

        if (historyFlows == null || historyFlows.isEmpty())
        {
            System.out.println("ℹ No History Page flows to execute");
            return;
        }

        for (int i = 0; i < historyFlows.size(); i++)
        {
            JSONObject historyFlow = (JSONObject) historyFlows.get(i);
            String action = historyFlow.get("myHistoryAction").toString().trim().toLowerCase();

            System.out.println("➡ Executing History flow [" + i + "]: " + action);

            switch (action)
            {
                case "book now":
                    bookappointmentflow(historyFlow);
                    break;

                default:
                    throw new IllegalArgumentException("❌ Unknown MyHistory action: " + action);
            }
        }
    }

    public void selectAppointmentType(JSONObject historyFlow)
    {
        String typeFromJson = historyFlow.get("appointmentType").toString().trim();

        System.out.println("RAW appointmentType = [" + typeFromJson + "]");

        String formatted = typeFromJson.equalsIgnoreCase("online") ? "Online" : "Offline";

        By typeBtn = By.xpath("//android.widget.Button[@content-desc='" + formatted + "' or @text='" + formatted + "']");
        WebElement Appbtn = wait.until(ExpectedConditions.elementToBeClickable(typeBtn));
        Appbtn.click();

        System.out.println("🟢 Appointment Type Selected: " + formatted);
    }

    public void bookappointmentflow(JSONObject historyFlow)
    {
        appointment.clickBookNow();
        selectAppointmentType(historyFlow);

        // ✅ BUILD scheduleData map FROM historyFlow
        Map<String, Object> scheduleData = new HashMap<>();
        scheduleData.put("appointmentDate", historyFlow.get("appointmentDate").toString().trim());

        scheduleData.put("slotTime", historyFlow.get("slotTime").toString().trim());

        // ✅ LOAD schedule data
        selectslot slot = new selectslot(driver, currentIndex);
        slot.loadScheduleData(scheduleData);

        // ✅ Select slot
        try {
            slot.selectSlotAndContinue();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        buttonActions.clickConfirm();
    }

    public void completeHistoryPageFlow(JSONObject myDocFlow)
    {
        historyPageflow(myDocFlow);
    }
}
