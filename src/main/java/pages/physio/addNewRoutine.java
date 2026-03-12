package pages.physio;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class addNewRoutine
{
    AppiumDriver driver;
    WebDriverWait wait;

    public addNewRoutine(AppiumDriver driver)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void completeAddNewRoutineFlow()
    {

    }
}
