package utils;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.OutputType;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotManager {

    private static int screenshotCounter = 1;

    public static int getScreenshotCount() {
        return screenshotCounter - 1;
    }

    public static String snapNow(AppiumDriver driver, String reason) {

        try {
            String filename = "SS_" + (screenshotCounter++) + "_" + reason;

            File src = driver.getScreenshotAs(OutputType.FILE);

            String localFolder = "test-output/screenshots";
            new File(localFolder).mkdirs();

            String path = localFolder + "/" + filename + "_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyy_HHmmss")) + ".png";

            Files.copy(src.toPath(), new File(path).toPath());

            System.out.println("📸 Screenshot Saved: " + path);

            return GoogleDriverUpload.uploadScreenshot(path);

        } catch (Exception e) {
            System.out.println("❌ Screenshot capture failed " + e.getMessage());
            return "";
        }
    }
}
