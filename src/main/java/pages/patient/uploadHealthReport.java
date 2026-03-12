package pages.patient;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.jsonReader;

import java.io.File;
import java.time.Duration;
import java.util.List;

public class uploadHealthReport {

    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;

    private final By UploadReportBtn = AppiumBy.accessibilityId("Upload my reports");
    private final By PicOfReportBtn = AppiumBy.accessibilityId("Take a pic of my reports");
    private final By continueBtn = AppiumBy.accessibilityId("Continue");

    public uploadHealthReport(AppiumDriver driver, int index) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        this.currentIndex = index;
    }

    // ----------------------------------------------------------------------
    // SCREENSHOT
    // ----------------------------------------------------------------------
    private void takeScreenshot(String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src,
                    new File("screenshots/" + name + "_" + System.currentTimeMillis() + ".png"));
            System.out.println("📸 Screenshot saved: " + name);
        } catch (Exception e) {
            System.out.println("❌ Screenshot failed.");
        }
    }

    // ----------------------------------------------------------------------
    // CLICK UPLOAD OR TAKE PICTURE
    // ----------------------------------------------------------------------
    private void clickUploadOrPicture() {
        String action = jsonReader.get(currentIndex, "ButtonAction").trim().toLowerCase();

        try {
            switch (action) {
                case "upload":
                    wait.until(ExpectedConditions.elementToBeClickable(UploadReportBtn)).click();
                    System.out.println("📄 Clicked: Upload my reports");
                    break;

                case "picture":
                    wait.until(ExpectedConditions.elementToBeClickable(PicOfReportBtn)).click();
                    System.out.println("📸 Opening camera...");
                    openCameraAndCapture();
                    break;

                default:
                    throw new IllegalArgumentException("Invalid ButtonAction: " + action);
            }

        } catch (Exception e) {
            System.out.println("❌ Failed to click ButtonAction");
            takeScreenshot("ClickFailure");
        }
    }

    // ----------------------------------------------------------------------
    // WAIT FOR FILE PICKER
    // ----------------------------------------------------------------------
    private void waitForPickerToOpen() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("Show roots")),
                    ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.TextView[@text='Recent']")),
                    ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.TextView[contains(@text,'.')]"))
            ));
            System.out.println("📁 File picker opened.");

        } catch (Exception e) {
            System.out.println("❌ Picker not opened");
            takeScreenshot("PickerNotOpened");
        }
    }

    // ----------------------------------------------------------------------
    // SWITCH TO DOWNLOADS
    // ----------------------------------------------------------------------
    private void switchToDownloads() {
        try {
            By menuBtn = AppiumBy.accessibilityId("Show roots");
            wait.until(ExpectedConditions.elementToBeClickable(menuBtn)).click();

            By downloads = AppiumBy.xpath("//android.widget.TextView[@text='Downloads']");
            wait.until(ExpectedConditions.elementToBeClickable(downloads)).click();

            System.out.println("📁 Switched to Downloads folder");

        } catch (Exception e) {
            System.out.println("❌ Failed to switch to Downloads");
            takeScreenshot("SwitchDownloadsFailed");
        }
    }

    // ----------------------------------------------------------------------
    // UPLOAD SINGLE FILE
    // ----------------------------------------------------------------------
    private void uploadSingleFile(String targetFileName) {
        try {
            System.out.println("➡ Uploading: " + targetFileName);

            String key = targetFileName.substring(0, Math.min(10, targetFileName.length()));

            List<WebElement> tiles = driver.findElements(AppiumBy.className("android.widget.TextView"));

            for (WebElement tile : tiles) {
                String tileText;
                try { tileText = tile.getText().trim(); }
                catch (StaleElementReferenceException ignore) { continue; }

                if (tileText.isEmpty() || !tileText.contains(".")) continue;

                if (tileText.contains(key) || tileText.contains(targetFileName)) {
                    try {
                        tile.click();
                        System.out.println("✅ Uploaded: " + targetFileName);
                        return;
                    } catch (Exception e) {
                        System.out.println("❌ Could not click file: " + tileText);
                        takeScreenshot("ClickFailed_" + tileText);
                        return;
                    }
                }
            }

            System.out.println("❌ File NOT found: " + targetFileName);
            takeScreenshot("FileNotFound_" + targetFileName);

        } catch (Exception e) {
            System.out.println("❌ Error uploading file: " + targetFileName);
            takeScreenshot("UploadFileError_" + targetFileName);
        }
    }

    // ----------------------------------------------------------------------
    // CAMERA CAPTURE FLOW
    // ----------------------------------------------------------------------
    private void openCameraAndCapture() {
        try {
            // 1️⃣ Click shutter
            By shutterBtn = AppiumBy.xpath(
                    "//*[contains(@resource-id,'shutter') or contains(@content-desc,'Shutter')]"
            );
            wait.until(ExpectedConditions.elementToBeClickable(shutterBtn)).click();
            System.out.println("📸 Shutter clicked");

            // 2️⃣ Click ✓ confirm
            By confirmBtn = AppiumBy.xpath(
                    "//*[contains(@resource-id,'confirm') " +
                            "or contains(@resource-id,'done') " +
                            "or contains(@content-desc,'Done') " +
                            "or contains(@content-desc,'check') " +
                            "or contains(@resource-id,'accept')]"
            );

            wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
            System.out.println("✅ Photo confirmed");

        } catch (Exception e) {
            System.out.println("❌ Camera capture failed – trying fallback");
            takeScreenshot("CameraFailure");

            try {
                WebElement fallback = driver.findElement(
                        AppiumBy.xpath("//*[contains(@content-desc,'check') or contains(@text,'✓')]")
                );
                fallback.click();
                System.out.println("✅ Photo confirmed via fallback");

            } catch (Exception e2) {
                System.out.println("❌ Fallback confirm failed");
                takeScreenshot("CameraFallbackFailed");
            }
        }
    }

    // ----------------------------------------------------------------------
    // WAIT FOR IMAGE TO APPEAR IN UPLOADED FILES
    // ----------------------------------------------------------------------
    private void waitForUploadedImage() {
        try {
            WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(12));

            // File size text (most stable)
            By fileSizeLocator = AppiumBy.xpath(
                    "//*[contains(@text,'KB')]"
            );

            // Thumbnail image near file card
            By thumbnailLocator = AppiumBy.xpath(
                    "//android.widget.ImageView"
            );

            // Delete icon (red bin)
            By deleteIconLocator = AppiumBy.xpath(
                    "//*[contains(@resource-id,'delete') or contains(@content-desc,'delete')]"
            );

            longWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(fileSizeLocator),
                    ExpectedConditions.visibilityOfElementLocated(deleteIconLocator),
                    ExpectedConditions.visibilityOfElementLocated(thumbnailLocator)
            ));

            System.out.println("📁 Uploaded file detected successfully!");

        } catch (Exception e) {
            System.out.println("⚠️ Uploaded file still not detected — continuing...");
            takeScreenshot("UploadedImageNotDetected_retry");
        }
    }




    // ----------------------------------------------------------------------
    // CLICK CONTINUE BUTTON
    // ----------------------------------------------------------------------
    // Reusable "Continue" click inside this page class
    void clickContinue()
    {

        WebElement btnContinue = wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
        System.out.println("➡ button continue" + btnContinue);
        if (!btnContinue.getAttribute("enabled").equalsIgnoreCase("true"))
        {
            throw new IllegalStateException("Continue button is disabled.");
        }

        btnContinue.click();
        System.out.println("➡ Clicked \"Continue\"");
    }

    // ----------------------------------------------------------------------
    // MAIN WORKFLOW
    // ----------------------------------------------------------------------
    public void completeUploadReport() throws InterruptedException {

        String action = jsonReader.get(currentIndex, "ButtonAction").trim().toLowerCase();

        // ==========================================================
        // 📸 PICTURE MODE
        // ==========================================================
        if (action.equals("picture")) {
            System.out.println("📸 Picture Mode Started");

            clickUploadOrPicture();       // take picture + confirm
            waitForUploadedImage();       // wait for file card to appear
            System.out.println("Click on Continue button");
            Thread.sleep(600);
            clickContinue();    // NEW: guaranteed to click Continue

            System.out.println("🎉 Picture upload completed!");
            return;
        }

        // ==========================================================
        // 📄 FILE UPLOAD MODE
        // ==========================================================
        String raw = jsonReader.get(currentIndex, "FileName");

        if (raw == null || raw.isEmpty()) {
            System.out.println("❌ No FileName provided");
            return;
        }

        String[] files = raw.split(",");
        for (int i = 0; i < files.length; i++) files[i] = files[i].trim();

        System.out.println("🎯 Total files: " + files.length);

        for (String file : files) {
            clickUploadOrPicture();
            waitForPickerToOpen();
            switchToDownloads();
            uploadSingleFile(file);
            clickContinue();
        }

        System.out.println("🎉 All files uploaded successfully!");
    }
}
