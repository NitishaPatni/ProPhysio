package core;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.MobileCapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URL;

public class baseTest
{
    public static AppiumDriver driver;

    public static void setUp() throws MalformedURLException, InterruptedException {
        // ✅ Capabilities
        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability(MobileCapabilityType.PLATFORM_NAME, "Android");
        caps.setCapability(MobileCapabilityType.DEVICE_NAME, "emulator-5554");
        caps.setCapability(MobileCapabilityType.AUTOMATION_NAME, "UiAutomator2");
        caps.setCapability(MobileCapabilityType.APP, "/Users/nitishapatni/Downloads/ProPhysio Final (1).apk");
        caps.setCapability("appPackage", "com.bigTapp.prophysio");
        caps.setCapability("appActivity", "com.bigTapp.prophysio/.MainActivity");
        caps.setCapability("unicodeKeyboard", true);
        caps.setCapability("resetKeyboard", true);
        caps.setCapability("autoGrantPermissions", true);


        // --- Add Timeout Capabilities here ---
        caps.setCapability("newCommandTimeout", 300);               // 300 seconds (5 min)
        caps.setCapability("uiautomator2ServerLaunchTimeout", 60000); // 60 seconds
        caps.setCapability("uiautomator2ServerInstallTimeout", 60000); // 60 seconds

        // (Optional) Keep session alive between tests
       //caps.setCapability("noReset", true);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), caps);
        System.out.println("App launched successfully!");

    }

    public static void tearDown()
    {
    }
}
