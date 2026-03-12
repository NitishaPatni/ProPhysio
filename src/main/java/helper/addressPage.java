package helper;


import core.ButtonActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONArray;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.physio.reviewMarketPlacePage;
import utils.ScreenshotManager;
import utils.jsonReader;


import java.time.Duration;
import java.util.*;


public class addressPage {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final ButtonActions button;
    private final paymentPage payment;
    private final reviewMarketPlacePage checkout;


    public addressPage(AppiumDriver driver, int index) {
        this.driver = driver;
        this.currentIndex = index;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        this.button = new ButtonActions(driver);
        this.payment = new paymentPage(driver);
        this.checkout = new reviewMarketPlacePage(driver, index);
    }


    /* -------------------------
       Scrolling helper
       ------------------------- */
    private void scrollTo(By locator) {
        for (int i = 0; i < 6; i++) {
            try {
                WebElement el = driver.findElement(locator);
                if (el.isDisplayed()) return;
            } catch (Exception ignored) {
            }


            int h = driver.manage().window().getSize().height;
            int w = driver.manage().window().getSize().width;
            int startX = w / 2;
            int startY = (int) (h * 0.80);
            int endY = (int) (h * 0.50);


            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence swipe = new Sequence(finger, 1);


            swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
            swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            swipe.addAction(finger.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), startX, endY));
            swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));


            driver.perform(Collections.singletonList(swipe));
        }
        throw new RuntimeException("❌ Element NOT found after scrolling → " + locator);
    }


    /* -------------------------
       Typing helper
       ------------------------- */
    private void typeField(By locator, String value, String label) {
        try {
            if (value == null || value.trim().isEmpty()) {
                System.out.println("⏭ Skipping " + label + " (empty)");
                return;
            }
            scrollTo(locator);
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
            field.click();
            field.clear();
            field.sendKeys(value);
            System.out.println("✔ Entered " + label + ": " + value);
        } catch (Exception e) {
            throw new AssertionError("❌ Failed typing " + label + " → " + e.getMessage());
        }
    }


    /* -------------------------
       Validation helpers
       ------------------------- */
    private boolean validateMandatory(String label, String value, List<String> list) {
        if (value == null || value.trim().isEmpty()) {
            list.add(label + " is mandatory!");
            return false;
        }
        return true;
    }

    private boolean validateDigits(String label, String value, List<String> list) {
        if (value != null && !value.matches("\\d+")) {
            list.add(label + " must contain digits only → " + value);
            return false;
        }
        return true;
    }

    private boolean validateAlphabets(String label, String value, List<String> list) {
        if (value != null && !value.matches("[a-zA-Z ]+")) {
            list.add(label + " must contain alphabets only → " + value);
            return false;
        }
        return true;
    }

    private boolean validateLength(String label, String value, int min, int max, List<String> errors) {
        if (value == null) {
            errors.add(label + " is missing!");
            return false;
        }
        if (value.trim().length() < min || value.trim().length() > max) {
            errors.add(label + " must be between " + min + " and " + max + " characters → (" + value.trim().length() + ")");
            return false;
        }
        return true;
    }


    /* -------------------------
       Locators
       ------------------------- */
    private final By btnAddAddress = AppiumBy.accessibilityId("Add Address");


    private final By fieldLine1 = By.xpath("(//android.widget.EditText)[1]");
    private final By fieldLine2 = By.xpath("(//android.widget.EditText)[2]");
    private final By fieldLand = By.xpath("(//android.widget.EditText)[3]");
    private final By fieldCity = By.xpath("(//android.widget.EditText)[4]");
    private final By fieldPin = By.xpath("(//android.widget.EditText)[5]");
    private final By fieldState = By.xpath("(//android.widget.EditText)[6]");
    private final By fieldCountry = By.xpath("(//android.widget.EditText)[7]");


    private final By btnSave = AppiumBy.accessibilityId("Save Address");


    // Button that opens address selection panel (present on checkout)
    private final By selectDeliveryBtn = AppiumBy.accessibilityId("Select Delivery Address");


    // address card detection: looks for view nodes with content-desc indicating address type
    private final By addressCardLocator = By.xpath("//android.view.View[contains(@content-desc,'HOME') or contains(@content-desc,'OFFICE') or contains(@content-desc,'BILLING')]");


    // Buttons inside first address card (used when selecting first card)
    private final By firstAddressCard = By.xpath("(//android.view.View[@clickable='true'])[1]");


    private final By editIcon = By.xpath("(//android.view.View[@clickable='true'])[1]/android.widget.Button[1]");
    private final By deleteIcon = By.xpath("(//android.view.View[@clickable='true'])[1]/android.widget.Button[2]");


    private final By popupDeleteBtn = By.xpath("//android.widget.Button[@content-desc='Delete']");
    private final By popupCancelBtn = By.xpath("//android.widget.Button[@content-desc='Cancel']");


    private final By btnUpdate = AppiumBy.accessibilityId("Update Address");


    private final By continueBtn = AppiumBy.accessibilityId("Continue");

    //CLick On Add address Button

    public void clickAddAddressButton()
    {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddAddress)).click();
        System.out.println("📍 Add Address clicked");
    }

    private void selectType(String type)
    {
        if (type == null || type.trim().isEmpty()) return;
        By opt = AppiumBy.accessibilityId(type.toUpperCase());
        wait.until(ExpectedConditions.elementToBeClickable(opt)).click();
        System.out.println("🏷 Type selected: " + type);
    }

    private void clickSave()
    {
        wait.until(ExpectedConditions.elementToBeClickable(btnSave)).click();
        System.out.println("💾 Save Address clicked");
    }

    // click the small plus (add another) inside the address panel (relies on clickable following-sibling pattern)
    private final By btnPlus = By.xpath("//android.view.View[@content-desc='Select Delivery Address']/following-sibling::android.view.View[@clickable='true']");
    private final By realPlusButton = By.xpath(
            "//android.widget.Button[@clickable='true' and (contains(@content-desc,'+') or contains(@resource-id,'add'))]");

    private void tapCenter(WebElement el) {
        int x = el.getLocation().getX() + (el.getSize().getWidth() / 2);
        int y = el.getLocation().getY() + (el.getSize().getHeight() / 2);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(tap));
    }

    private void clickPlusButton() {
        try {
            By plusBtn = By.xpath("//android.widget.Button[contains(@content-desc,'add_address_button')]");

            scrollTo(plusBtn);

            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(plusBtn));

            tapCenter(el);  // <-- IMPORTANT: Tap coordinate instead of click()

            System.out.println("➕ REAL PLUS button tapped!");

            waitForAddAddressPage();

        } catch (Exception e) {
            ScreenshotManager.snapNow(driver, "PLUS_BUTTON_NOT_WORKING");
            throw new AssertionError("❌ Add Address page did NOT open → " + e.getMessage());
        }
    }


    private final By addAddressHeader = By.xpath("//*[contains(@content-desc,'Add Address')]");

    private void waitForAddAddressPage()
    {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(addAddressHeader));
            System.out.println("📄 Add Address page opened successfully!");
        } catch (Exception e) {
            ScreenshotManager.snapNow(driver, "ADD_ADDRESS_NOT_OPENED");
            throw new AssertionError("❌ Add Address page did NOT open after clicking PLUS!");
        }
    }

    //Existence & verification helpers

    private boolean existingAddressVisible()
    {
        try {
            List<WebElement> cards = driver.findElements(addressCardLocator);
            return cards != null && !cards.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private void verifyNoAddressState()
    {
        boolean noAddressPresent = driver.findElements(addressCardLocator).isEmpty();
        boolean continueEnabled;
        try {
            WebElement cont = wait.until(ExpectedConditions.visibilityOfElementLocated(continueBtn));
            continueEnabled = cont.isEnabled();
        } catch (Exception e) {
            // Continue not found / not clickable
            continueEnabled = false;
        }

        if (noAddressPresent && continueEnabled) {
            System.out.println("❌ BUG DETECTED: No address available BUT Continue button is enabled!");
            ScreenshotManager.snapNow(driver, "NO_ADDRESS_BUT_CONTINUE_ENABLED");
            throw new AssertionError("❌ Critical Bug: Continue is enabled when there are NO addresses!");
        }
    }


    /* -------------------------
       Fill/update helpers
       ------------------------- */
    private String get(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v == null ? "" : v.toString();
    }

    private void fillAddress(Map<String, Object> data) {
        String type = get(data, "type");
        String line1 = get(data, "line1");
        String line2 = get(data, "line2");
        String landmark = get(data, "landmark");
        String city = get(data, "city");
        String pincode = get(data, "pincode");
        String state = get(data, "state");
        String country = get(data, "country");

        List<String> errors = new ArrayList<>();

        // validations
        validateMandatory("Address Line 1", line1, errors);
        validateMandatory("City", city, errors);
        validateMandatory("State", state, errors);
        validateMandatory("Pincode", pincode, errors);
        validateMandatory("Country", country, errors);

        validateDigits("Pincode", pincode, errors);
        validateAlphabets("Country", country, errors);

        validateLength("Address Line 1", line1, 2, 200, errors);
        validateLength("Address Line 2", line2, 2, 200, errors);
        validateLength("Landmark", landmark, 2, 200, errors);
        validateLength("City", city, 2, 200, errors);
        validateLength("State", state, 2, 200, errors);

        // Fill UI
        selectType(type);
        typeField(fieldLine1, line1, "Line 1");
        typeField(fieldLine2, line2, "Line 2");
        typeField(fieldLand, landmark, "Landmark");
        typeField(fieldCity, city, "City");
        typeField(fieldPin, pincode, "Pincode");
        typeField(fieldState, state, "State");
        typeField(fieldCountry, country, "Country");

        clickSave();

        // Show errors AFTER clicking Save so app can show validation UI and we capture it
        if (!errors.isEmpty()) {
            System.out.println("\n❌❌ VALIDATION ERRORS FOUND ❌❌");
            for (String err : errors) System.out.println("❌ " + err);
            ScreenshotManager.snapNow(driver, "ADDRESS_VALIDATION_ERROR");
            throw new AssertionError("❌ Address validation failed!");
        }
    }

    //Edit / Delete helpers

    private void openFirstAddressCard()
    {
        try {
            WebElement card = wait.until(ExpectedConditions.elementToBeClickable(firstAddressCard));
            card.click();
            System.out.println("📦 Selected first address card");
        } catch (Exception e) {
            throw new AssertionError("❌ Unable to open first address card → " + e.getMessage());
        }
    }

    private void clickEditButton()
    {
        try {
            WebElement edit = wait.until(ExpectedConditions.elementToBeClickable(editIcon));
            edit.click();
            System.out.println("✏️ Edit icon clicked");
        } catch (Exception e) {
            throw new AssertionError("❌ Unable to click EDIT icon → " + e.getMessage());
        }
    }

    private void clickDeleteButton()
    {
        try {
            WebElement delete = wait.until(ExpectedConditions.elementToBeClickable(deleteIcon));
            delete.click();
            System.out.println("🗑 Delete icon clicked");
        } catch (Exception e) {
            throw new AssertionError("❌ Unable to click DELETE icon → " + e.getMessage());
        }
    }

    private void handleDeleteConfirmation(String confirmChoice)
    {
        confirmChoice = confirmChoice.toLowerCase().trim();
        try {
            if (confirmChoice.equals("delete")) {
                wait.until(ExpectedConditions.elementToBeClickable(popupDeleteBtn)).click();
                System.out.println("🗑️ Confirmed DELETE in popup");
            } else if (confirmChoice.equals("cancel")) {
                wait.until(ExpectedConditions.elementToBeClickable(popupCancelBtn)).click();
                System.out.println("❎ Canceled delete in popup");
            } else {
                System.out.println("⚠ Invalid confirm value. Use 'delete' or 'cancel': " + confirmChoice);
            }
        } catch (Exception e) {
            throw new AssertionError("❌ Delete confirmation failed → " + e.getMessage());
        }
    }

    private void updateAddress(Map<String, Object> newData)
    {
        System.out.println("✏️ Updating Address Fields...");
        updateField(fieldLine1, newData.get("line1"), "Line 1");
        updateField(fieldLine2, newData.get("line2"), "Line 2");
        updateField(fieldLand, newData.get("landmark"), "Landmark");
        updateField(fieldCity, newData.get("city"), "City");
        updateField(fieldPin, newData.get("pincode"), "Pincode");
        updateField(fieldState, newData.get("state"), "State");
        updateField(fieldCountry, newData.get("country"), "Country");

        wait.until(ExpectedConditions.elementToBeClickable(btnUpdate)).click();
        System.out.println("💾 Address Updated Successfully!");
    }

    private void updateField(By locator, Object value, String label)
    {
        if (value == null || value.toString().trim().isEmpty()) {
            System.out.println("⏭ Skipped " + label + " (not provided in JSON)");
            return;
        }
        scrollTo(locator);
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        field.click();
        field.clear();
        field.sendKeys(value.toString());
        System.out.println("✔ Updated " + label + " → " + value);
    }


    private void performAddressActions(Map<String, Object> actionData)
    {
        String action = ("" + actionData.getOrDefault("action", "")).toLowerCase().trim();

        switch (action)
        {
            case "edit":
                openFirstAddressCard();
                clickEditButton();
                updateAddress(actionData);
                // after edit, proceed to continue & payment and finish
                System.out.println("✔ Edit completed → continuing flow...");
                button.clickContinue();
                payment.completePayment();
                checkout.validateCheckoutPage();
                checkout.clickPlaceOrder();
                checkout.finalizeOrderAndVerify();
                break;


            case "delete":
                openFirstAddressCard();
                clickDeleteButton();
                String confirmChoice = "" + actionData.getOrDefault("confirm", "delete");
                handleDeleteConfirmation(confirmChoice);


                // small wait to allow UI to update
                try {
                    Thread.sleep(800);
                } catch (InterruptedException ignored) {
                }


                // Verify state: if no address and Continue still enabled -> BUG
                verifyNoAddressState();


                // If there are addresses left -> continue normally
                if (existingAddressVisible()) {
                    System.out.println("📌 Address(s) still exist after delete. Continuing flow...");
                    button.clickContinue();
                    payment.completePayment();
                    checkout.validateCheckoutPage();
                    checkout.clickPlaceOrder();
                    checkout.finalizeOrderAndVerify();
                    return;
                }


                // No addresses left -> try to add fallback address from JSON (first element)
                System.out.println("📭 No addresses exist after delete → trying to add new address from JSON");
                Map<String, Object> marketplace = jsonReader.getObject(currentIndex, "marketplace");

                if (marketplace == null) throw new RuntimeException("❌ marketplace object missing in JSON");

                Object addrObj = marketplace.get("address");

                if (!(addrObj instanceof JSONArray)) throw new RuntimeException("❌ 'address' array missing inside marketplace!");

                JSONArray list = (JSONArray) addrObj;

                if (list != null && !list.isEmpty())
                {
                    Object o = list.get(0);
                    if (o instanceof Map) {
                        Map<String, Object> newAddr = (Map<String, Object>) o;
                        clickAddAddressButton();
                        fillAddress(newAddr);
                        button.clickContinue();
                        payment.completePayment();
                        checkout.validateCheckoutPage();
                        checkout.clickPlaceOrder();
                        checkout.finalizeOrderAndVerify();
                        return;
                    }
                }


                // If nothing to add → fail
                ScreenshotManager.snapNow(driver, "NO_ADDRESS_AFTER_DELETE");
                throw new AssertionError("❌ No addresses remain after delete and no fallback address provided in JSON!");
            case "continue":
                System.out.println("➡️ Continue action requested. Clicking Continue...");
                button.clickContinue();
                payment.completePayment();
                checkout.validateCheckoutPage();
                checkout.clickPlaceOrder();
                checkout.finalizeOrderAndVerify();
                break;


            default:
                System.out.println("ℹ️ No action for this address.");
        }
    }


    /* -------------------------
       Main flow
       ------------------------- */
    public void completeAddressFlow()
    {
        System.out.println("🟦 Address FLOW started");

        // A — If addressActions provided, run them and finish
        Map<String, Object> actionBlock = jsonReader.getObject(currentIndex, "addressActions");
        if (actionBlock != null && !actionBlock.isEmpty()) {
            System.out.println("🔍 Action mode detected → " + actionBlock);
            performAddressActions(actionBlock);
            System.out.println("🎉 Address action completed!");
            return;
        }

        // B — Normal add-address flow (array of addresses)
        Map<String, Object> market = jsonReader.getObject(currentIndex, "marketplace");
        if (market == null)
            throw new RuntimeException("❌ marketplace object missing in JSON");

        Object addrObj = market.get("address");

        if (!(addrObj instanceof JSONArray))
            throw new RuntimeException("❌ 'address' array missing inside marketplace!");

        JSONArray list = (JSONArray) addrObj;

        for (Object obj : list) {
            Map<String, Object> address = (Map<String, Object>) obj;
            boolean clickPlus = Boolean.parseBoolean("" + address.getOrDefault("clickPlus", "false"));

            if (existingAddressVisible()) {
                if (clickPlus) {
                    clickPlusButton();
                    waitForAddAddressPage();   // <-- MANDATORY
                } else {
                    clickAddAddressButton();
                }
            } else {
                clickAddAddressButton();
            }

            fillAddress(address);

            // After adding addresses -> proceed to payment & place order
            button.clickContinue();
            payment.completePayment();
            checkout.validateCheckoutPage();
            checkout.clickPlaceOrder();
            checkout.finalizeOrderAndVerify();


            System.out.println("🎉 All addresses added successfully!");
        }
    }
}

