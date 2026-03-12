package utils;

import core.baseTest;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InstantSnap {

    public static String snapIfAnyError(String logicalName) {
        try {
            WebDriverWait wait = new WebDriverWait(baseTest.driver, Duration.ofSeconds(2));

            // ✅ 1. TOAST CHECK (highest priority)
            try {
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath("//android.widget.Toast")
                ));
                return snapNow(logicalName + "_TOAST");
            } catch (Exception ignored) {}

            // ✅ 2. Common Android popup dialog (error)
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.xpath("//*[contains(@resource-id,'message') or contains(@text,'error') or contains(@text,'failed')]")
                ));
                return snapNow(logicalName + "_UIERROR");
            } catch (Exception ignored) {}

            // ✅ 3. Red validation error (TextView with error color)
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.xpath("//*[contains(@text,'!') or @content-desc='error']")
                ));
                return snapNow(logicalName + "_VALIDATION");
            } catch (Exception ignored) {}

            return ""; // No error found

        } catch (Exception e) {
            return "";
        }
    }


    /** 📸 Take screenshot immediately */
    public static String snapNow(String name) {
        try {
            byte[] image = ((TakesScreenshot) baseTest.driver).getScreenshotAs(OutputType.BYTES);
            String folder = "test-output/screenshots";
            new File(folder).mkdirs();

            String path = folder + "/" + name + "_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyy_HHmmss")) + ".png";

            Files.write(new File(path).toPath(), image);

            return GoogleDriverUpload.uploadScreenshot(path);

        } catch (Exception e) {
            return "";
        }
    }
}
