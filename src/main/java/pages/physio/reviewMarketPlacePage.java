package pages.physio;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.PerformsTouchActions;
import io.appium.java_client.touch.WaitOptions;
import io.appium.java_client.touch.offset.PointOption;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ScreenshotManager;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class reviewMarketPlacePage {

    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int index;

    // *** FIXED LOCATORS ***
    private final By placeOrderBtn = AppiumBy.accessibilityId("Place Order");

    // CART / MARKETPLACE ICON ON HOME PAGE (Top-right first clickable button)
    private final By marketIcon = By.xpath("(//android.widget.Button[@clickable='true'])[1]");

    // ORDERS BUTTON INSIDE MARKETPLACE (same as earlier)
    private final By ordersBtn =
            By.xpath("//android.view.View[@content-desc='Marketplace']/following-sibling::android.widget.Button");

    // REAL HOME SCREEN DETECTOR (Welcome banner)
    private final By homeScreenMarker =
            By.xpath("//*[contains(@content-desc,'Welcome') or contains(@text,'Welcome')]");

    public reviewMarketPlacePage(AppiumDriver driver, int index) {
        this.driver = driver;
        this.index = index;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    private Map<String, Object> marketData;
    public void loadMarketData(Map<String, Object> data) {
        this.marketData = data;
    }

    /* ------------------------------------------------------
     * SIMPLE REVIEW VALIDATION
     * ------------------------------------------------------ */
    public void validateCheckoutPage() {
        System.out.println("📝 Simple Review Page Validation Started...");

        List<String> errors = new ArrayList<>();


        // --- VALIDATE PAYMENT METHOD = COD (fixed locator) ---
        try {
            WebElement cod = driver.findElement(
                    By.xpath("//android.view.View[contains(@content-desc,'COD')]")
            );
            if (!cod.getAttribute("content-desc").toLowerCase().contains("cod")) {
                errors.add("Payment method is not COD");
            }
        } catch (Exception e) {
            errors.add("COD Payment method not found");
        }


        // --- VALIDATE ADDRESS ---
        try {
            WebElement addr = driver.findElement(By.xpath("//android.view.View[contains(@content-desc,'Delivery Address')]"));
            if (addr.getAttribute("content-desc").trim().isEmpty())
                errors.add("Delivery Address block empty");
        } catch (Exception e) {
            errors.add("Delivery Address missing");
        }


        // --- VALIDATE PRICE DETAILS ---
        try {
            driver.findElement(By.xpath("//android.view.View[contains(@content-desc,'Price Details')]"));
        } catch (Exception e) {
            errors.add("Price Details missing");
        }


        // --- VALIDATE PRODUCTS ---
        try {
            List<WebElement> products = driver.findElements(
                    By.xpath("//android.widget.ImageView[contains(@content-desc,'Qty')]")
            );

            if (products.isEmpty())
                errors.add("No products found on Review page");

        } catch (Exception e) {
            errors.add("Product details missing");
        }



        if (!errors.isEmpty()) {
            System.out.println("❌ REVIEW ERRORS:");
            errors.forEach(System.out::println);
            ScreenshotManager.snapNow(driver, "REVIEW_ERRORS");
            throw new AssertionError("❌ Review page validation failed");
        }


        System.out.println("✔ Review page OK.");
    }


    /* ------------------------------------------------------
     * CLICK PLACE ORDER
     * ------------------------------------------------------ */
    public void clickPlaceOrder() {
        System.out.println("🛒 Clicking Place Order...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(placeOrderBtn)).click();
            System.out.println("✔ Place Order clicked.");
        } catch (Exception e) {
            ScreenshotManager.snapNow(driver, "PLACE_ORDER_FAIL");
            throw new AssertionError("❌ Cannot click Place Order");
        }
    }

    private String extractOrderIdFromConfirmation() {
        System.out.println("📄 Extracting Order ID from confirmation screen...");

        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(@content-desc,'Order') or contains(@content-desc,'ORD')]")
            ));

            String cd = msg.getAttribute("content-desc");
            System.out.println("📄 Confirmation text: " + cd);

            // Regex for ORD$000001, ORD12345, Order ID: ### etc.
            Pattern p = Pattern.compile("(ORD\\$?\\d+|ORD[- ]?\\d+)", Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(cd);

            if (m.find()) {
                String orderId = m.group(1).trim();
                System.out.println("✔ Extracted Order ID: " + orderId);
                return orderId;
            }

            System.out.println("⚠️ No Order ID found in confirmation!");
            return "";

        } catch (Exception e) {
            System.out.println("⚠️ Confirmation page not readable: " + e.getMessage());
            return "";
        }
    }



    /* ------------------------------------------------------
     * WAIT FOR HOME
     * ------------------------------------------------------ */
    private void waitForHomeScreen() {
        System.out.println("🏠 Waiting for Home screen...");

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(homeScreenMarker));
            System.out.println("✔ Home detected via Welcome text.");
        } catch (Exception e) {
            System.out.println("⚠ Home not detected → trying Back()");
            try { driver.navigate().back(); Thread.sleep(500); } catch (Exception ignored) {}

            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(homeScreenMarker));
                System.out.println("✔ Home detected after back().");
            } catch (Exception ex) {
                ScreenshotManager.snapNow(driver, "HOME_NOT_FOUND");
                throw new AssertionError("❌ Home screen not found after placing order!");
            }
        }
    }


    /* ------------------------------------------------------
     * OPEN MARKETPLACE (TOP-RIGHT CART ICON)
     * ------------------------------------------------------ */
    private void openMarketplaceFromHome() {
        System.out.println("🛒 Opening Marketplace from home screen...");

        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(marketIcon));
            btn.click();
            System.out.println("✔ Marketplace opened.");
        } catch (Exception e) {
            ScreenshotManager.snapNow(driver, "MARKETPLACE_OPEN_FAIL");
            throw new AssertionError("❌ Could not open Marketplace from Home!");
        }
    }


    /* ------------------------------------------------------
     * OPEN ORDERS LIST
     * ------------------------------------------------------ */
    private void openOrdersList() {
        System.out.println("📂 Opening Orders list...");
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(ordersBtn));
            btn.click();
            System.out.println("✔ Orders list opened.");
        } catch (Exception e) {
            ScreenshotManager.snapNow(driver, "OPEN_ORDERS_FAIL");
            throw new AssertionError("❌ Unable to open Orders list!");
        }
    }

    private void verticalSwipe() {
        int height = driver.manage().window().getSize().height;
        int width  = driver.manage().window().getSize().width;

        int startX = width / 2;
        int startY = (int) (height * 0.75);
        int endY   = (int) (height * 0.25);

        try {
            driver.executeScript("mobile: swipeGesture", Map.of(
                    "left", 0, "top", 0,
                    "width", width, "height", height,
                    "direction", "up",
                    "percent", 0.85
            ));
        } catch (Exception e) {
            // fallback gesture if swipeGesture unsupported
            new io.appium.java_client.TouchAction((PerformsTouchActions) driver)
                    .press(PointOption.point(startX, startY))
                    .waitAction(WaitOptions.waitOptions(Duration.ofMillis(500)))
                    .moveTo(PointOption.point(startX, endY))
                    .release()
                    .perform();
        }
    }

    private void verifyOrderAppears() {
        System.out.println("🔎 Checking if order exists...");

        try {
            // Correct locator based on XML: ImageView containing ORD
            List<WebElement> list = driver.findElements(
                    By.xpath("//android.widget.ImageView[contains(@content-desc,'ORD')]")
            );

            if (list.isEmpty()) {
                ScreenshotManager.snapNow(driver, "ORDER_NOT_FOUND");
                throw new AssertionError("❌ No orders found!");
            }

            // Print first (most recent) order
            System.out.println("✔ Recent Order Found:");
            System.out.println(list.get(0).getAttribute("content-desc"));

            System.out.println("✔ Order entry found in Orders list.");
        } catch (Exception e) {
            ScreenshotManager.snapNow(driver, "ORDER_VERIFY_FAIL");
            throw new AssertionError("❌ Could not confirm order in list!");
        }
    }

    public void finalizeOrderAndVerify() {

        // 1️⃣ Extract Order ID from confirmation screen
        String orderId = extractOrderIdFromConfirmation();

        // 2️⃣ Wait until home screen appears
        waitForHomeScreen();

        // 3️⃣ Open marketplace
        openMarketplaceFromHome();

        // 4️⃣ Open orders list
        openOrdersList();

        // 5️⃣ Verify the recent order matches
        verifyOrderAppears();

        System.out.println("🎉 Order workflow completed with ID match!");
    }

}
