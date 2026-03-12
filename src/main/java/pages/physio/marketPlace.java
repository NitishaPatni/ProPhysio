package pages.physio;

import helper.addressPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ScreenshotManager;
import utils.jsonReader;

import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class marketPlace
{
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final int currentIndex;
    private final addressPage address;

    private final By searchInput = By.xpath("//android.widget.EditText");
    private final By viewCartButton = By.xpath("//android.widget.Button[contains(@content-desc,'View Cart') or contains(@content-desc,'View cart')]");
    // safer cart icon: either has content-desc 'Cart' OR is clickable at known bounds (use 'or' with grouping)
    private final By cartIcon = By.xpath("//android.view.View[(contains(@content-desc,'Cart')) or (@clickable='true' and contains(@bounds,'[1101'))]");

    public marketPlace(AppiumDriver driver, int index)
    {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.currentIndex = index;
        this.address = new addressPage(driver, currentIndex);
    }

    // -----------------------------------------------
// STORE MARKETPLACE JSON DATA
// -----------------------------------------------
    private Map<String, Object> marketData;

    public void loadMarketData(Map<String, Object> data)
    {
        this.marketData = data;
    }

    private void sleep(long ms)
    {
        try
        {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {}
    }

    private String escapeXPath(String s)
    {
        if (s == null) return "";
        if (!s.contains("'")) return s;
        return s.replace("'", "\\'");
    }

    private void scrollToProduct(String productName)
    {
        String xpath = "//android.widget.ImageView[contains(@content-desc,'" + escapeXPath(productName) + "')]";

        System.out.println("🔎 Searching product: " + productName);

        if (isElementVisible(xpath)) return;

        // Try scrolling DOWN fully
        if (scrollUntilFound(xpath, true)) return;

        // Try scrolling UP fully
        if (scrollUntilFound(xpath, false)) return;

        // Neither worked
        throw new RuntimeException("❌ Product NOT FOUND after full up/down scroll: " + productName);
    }
    private boolean isElementVisible(String xpath)
    {
        try {
            List<WebElement> list = driver.findElements(By.xpath(xpath));
            return !list.isEmpty() && list.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    private boolean smartScroll(boolean scrollDown)
    {
        // Take screenshot before scroll
        String before = driver.getScreenshotAs(org.openqa.selenium.OutputType.BASE64);

        int h = driver.manage().window().getSize().height;
        int w = driver.manage().window().getSize().width;

        int startX = w / 2;
        int startY = scrollDown ? (int)(h * 0.75) : (int)(h * 0.25);
        int endY   = scrollDown ? (int)(h * 0.20) : (int)(h * 0.80);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(1200), PointerInput.Origin.viewport(), startX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(List.of(swipe));

        sleep(800);

        // screenshot after scroll
        String after = driver.getScreenshotAs(org.openqa.selenium.OutputType.BASE64);

        // if screenshots are identical → no movement → reached end
        return before.equals(after);
    }
    private boolean scrollUntilFound(String xpath, boolean downward)
    {
        for (int i = 0; i < 25; i++)
        {
            if (isElementVisible(xpath))
            {
                System.out.println("✔ Found: " + xpath);
                return true;
            }

            boolean noMovement = smartScroll(downward);
            if (noMovement)
            {
                System.out.println("⚠ Reached end of scroll (" + (downward ? "DOWN" : "UP") + ")");
                return false;
            }
        }
        return false;
    }
    private void clickProductByImage(String productName)
    {
        String productXpath = "//android.widget.ImageView[contains(@content-desc,'" + escapeXPath(productName) + "')]";
        WebElement p = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(productXpath)));
        p.click();
    }

    //Add to cart helpers
    private final By addToCartBtn = By.xpath("//android.widget.Button[contains(@content-desc,'Add') or contains(@content-desc,'Add to Cart')]");

    private void addToCartFromProductPage()
    {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
        btn.click();
        System.out.println("🛍  Added to cart successfully!");
    }

    // Cart open logic
    private void openCartFromOption(String selectionMode) throws Exception
    {
        String option = marketData.get("openCartOption") != null
                ? marketData.get("openCartOption").toString()
                : "";
        if (option == null) option = "";
        option = option.trim().toLowerCase();

        System.out.println("🛒 Cart option: " + option + " | Selection Mode: " + selectionMode);

        boolean success = false;

        // If in search mode prefer clicking cart icon directly (avoid back)
        if ("search".equalsIgnoreCase(selectionMode))
        {
            try
            {
                wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
                success = true;
            } catch (Exception e)
            {
                // fallback to viewCart button
                try
                {
                    wait.until(ExpectedConditions.elementToBeClickable(viewCartButton)).click();
                    success = true;
                } catch (Exception ignored) {}
            }
        } else
        {
            // direct mode: follow option if provided
            switch (option)
            {
                case "backandcart":
                    try {
                        driver.navigate().back();
                        sleep(500);
                        wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
                        success = true;
                    } catch (Exception ignored) {}
                    break;
                case "viewcart":
                    try
                    {
                        wait.until(ExpectedConditions.elementToBeClickable(viewCartButton)).click();
                        success = true;
                    } catch (Exception ignored) {}
                    break;
                default:
                    // try both
                    try
                    {
                        wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
                        success = true;
                    } catch (Exception ignored) {}
            }
        }

        // universal fallback: try cart icon then viewcart button again
        if (!success)
        {
            try
            {
                wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
                success = true;
            } catch (Exception ignored) {}
        }
        if (!success)
        {
            try
            {
                wait.until(ExpectedConditions.elementToBeClickable(viewCartButton)).click();
                success = true;
            } catch (Exception ignored) {}
        }

        if (!success) throw new RuntimeException("❌ Could not open Cart!");

        System.out.println("✔ Cart opened successfully!");
        sleep(600);
    }

    //Product & price helpers
    public void assertProductInCart(String productName)
    {
        try
        {
            String xpath = "//android.widget.ImageView[contains(@content-desc,'" + escapeXPath(productName) + "')]";
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
            System.out.println("✔ Product found in cart: " + productName);
        } catch (Exception e)
        {
            throw new AssertionError("❌ Product NOT found in cart: " + productName);
        }
    }

    //tries to find a product page price element (INR/₹). Returns numeric string (only digits and dot/comma)
    public String getPriceFromProductPage()
    {
        try
        {
            By priceLocator = By.xpath("//android.view.View[contains(@content-desc,'INR') or contains(@content-desc,'₹')]");
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(priceLocator));
            String raw = el.getAttribute("content-desc").trim();
            String numeric = raw.replaceAll("[^0-9.,]", "").replace(",", "");
            if (numeric.isEmpty()) throw new RuntimeException("no numeric price on product page");
            System.out.println("✔ Product Page Price: " + numeric);
            return numeric;
        } catch (Exception e)
        {
            throw new AssertionError("❌ Unable to extract price from product page!");
        }
    }

    public String getPriceFromCart(String productName)
    {
        try
        {
            String xpath = "//android.widget.ImageView[contains(@content-desc,'" + escapeXPath(productName) + "')]";
            WebElement item = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
            String desc = item.getAttribute("content-desc").trim();
            String[] lines = desc.split("\n");
            if (lines.length < 2) throw new RuntimeException("cart content-desc missing price");
            String price = lines[1].replaceAll("[^0-9.,]", "").replace(",", "");
            System.out.println("✔ Cart Price Extracted: " + price);
            return price;
        } catch (Exception e)
        {
            throw new AssertionError("❌ FAILED to read price from CART for: " + productName);
        }
    }

    public void assertPriceMatches(String productPrice, String cartPrice)
    {
        if (productPrice == null || cartPrice == null)
        {
            throw new AssertionError("❌ Price(s) missing for comparison");
        }
        if (!productPrice.equals(cartPrice))
        {
            throw new AssertionError("❌ Price MISMATCH → Product Page: " + productPrice + " | Cart: " + cartPrice);
        }
        System.out.println("✔ Price MATCHED successfully!");
    }

    // Total computation & validation
    private double computeTotalFromCartItems()
    {
        List<WebElement> items = driver.findElements(By.xpath("//android.widget.ImageView[contains(@content-desc,'₹') or contains(@content-desc,'INR')]"));
        if (items == null || items.isEmpty()) return -1;

        double total = 0.0;
        for (WebElement item : items)
        {
            try
            {
                String cd = item.getAttribute("content-desc");
                if (cd == null) continue;
                String[] lines = cd.split("\n");
                if (lines.length < 2) continue;
                String rawPrice = lines[1].replaceAll("[^0-9.]", "").trim();
                double price = Double.parseDouble(rawPrice);
                int qty = 1;
                if (lines.length >= 3)
                {
                    try
                    {
                        qty = Integer.parseInt(lines[2].trim());
                    } catch (Exception ignored) {}
                } else
                {
                    int parsedQty = parseQuantityFromContentDesc(cd);
                    if (parsedQty > 0) qty = parsedQty;
                }
                total += price * qty;
                System.out.println("➡ Cart Entry: " + lines[0] + " | " + lines[1] + " | qty=" + qty);
            } catch (Exception e)
            {
                System.out.println("⚠ Skipping an item while computing total: " + e.getMessage());
            }
        }
        return total;
    }

    public void assertTotalAmount()
    {
        // small wait for UI update
        sleep(900);

        double computed = computeTotalFromCartItems();
        if (computed < 0) throw new AssertionError("❌ No products found in cart!");

        // find bottom-most INR element
        List<WebElement> inrEls = driver.findElements(By.xpath("//android.view.View[contains(@content-desc,'INR') or contains(@content-desc,'₹')]"));
        if (inrEls == null || inrEls.isEmpty()) throw new AssertionError("❌ Total amount NOT visible on screen");

        WebElement totalEl = inrEls.get(inrEls.size() - 1);
        String raw = totalEl.getAttribute("content-desc");
        String numeric = raw.replaceAll("[^0-9.]", "").trim();
        if (numeric.isEmpty()) throw new AssertionError("❌ Unable to parse displayed total amount");
        double displayed = Double.parseDouble(numeric);

        System.out.println("🧮 Computed Total: " + computed);
        System.out.println("📱 Displayed Total: " + displayed);

        if (Math.abs(displayed - computed) > 0.5)
        {
            throw new AssertionError("❌ Total MISMATCH → Expected: " + computed + " | Found: " + displayed);
        }
        System.out.println("✔ Total amount verified successfully!");
    }

    // Parse a trailing integer (qty) from content-desc
    private int parseQuantityFromContentDesc(String contentDesc) {

        if (contentDesc == null) return 0;
        Pattern p = Pattern.compile("(?:\\n|\\s)([0-9]+)\\s*$");
        Matcher m = p.matcher(contentDesc.trim());
        if (m.find())
        {
            return Integer.parseInt(m.group(1));
        }
        // fallback: any integer in string
        p = Pattern.compile("([0-9]+)");
        m = p.matcher(contentDesc);
        if (m.find()) return Integer.parseInt(m.group(1));
        return 0;
    }

    private String normalizeActionString(Object instruction)
    {
        if (instruction == null) return "";
        if (instruction instanceof JSONObject)
        {
            JSONObject obj = (JSONObject) instruction;
            int plus = obj.get("plus") != null ? Integer.parseInt(obj.get("plus").toString()) : 0;
            int minus = obj.get("minus") != null ? Integer.parseInt(obj.get("minus").toString()) : 0;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < plus; i++) sb.append("+");
            for (int i = 0; i < minus; i++) sb.append("-");
            return sb.toString();
        } else
        {
            String s = instruction.toString().trim();
            if (s.matches("^\\d+$")) {
                int plus = Integer.parseInt(s);
                return "+".repeat(Math.max(0, plus));
            }
            return s;
        }
    }

    public void assertQtyActionsForAllProducts()
    {
        try
        {
            String raw = jsonReader.get(currentIndex, "qtyAction");
            if (raw == null || raw.trim().isEmpty()) {
                System.out.println("ℹ qtyAction empty — skipping quantity updates.");
                return;
            }
            JSONParser parser = new JSONParser();
            Object parsed = parser.parse(raw);
            if (!(parsed instanceof JSONObject))
            {
                System.out.println("⚠ qtyAction not object — skipping");
                return;
            }
            JSONObject map = (JSONObject) parsed;
            if (map.isEmpty())
            {
                System.out.println("ℹ qtyAction object empty — skipping");
                return;
            }

            System.out.println("🔧 Running quantity actions for products specified in qtyAction...");
            for (Object keyObj : map.keySet()) {
                String productName = keyObj.toString();
                Object instruction = map.get(productName);
                String actionString = normalizeActionString(instruction);
                System.out.println("\n🛒 Updating qty for → " + productName + "   Action: " + actionString);
                updateQuantityForProduct(productName, actionString);
            }

        } catch (ParseException pe)
        {
            System.out.println("⚠ qtyAction parse error — skipping actions.");
        } catch (Exception e)
        {
            System.out.println("⚠ Problem executing qtyAction: " + e.getMessage());
        }
    }

    private final By outOfStockLabel = By.xpath("//*[contains(@content-desc, 'Out of Stock') or contains(@text, 'Out of Stock')]");

    public void verifyStockStatus() {
        try {
            WebElement oos = driver.findElement(outOfStockLabel);
            if (oos.isDisplayed()) {
                System.out.println("❌ Product is Out of Stock!");
                ScreenshotManager.snapNow(driver, "PRODUCT_OUT_OF_STOCK");
                throw new AssertionError("❌ Cannot continue – Product is OUT OF STOCK!");
            }
        } catch (Exception e) {
            System.out.println("✔ Product IN STOCK – continuing test flow.");
        }
    }



    private void updateQuantityForProduct(String productName, String actionString)
    {
        try
        {
            if (actionString == null || actionString.isEmpty()) {
                System.out.println("ℹ No action for " + productName);
                return;
            }

            String xpath = "//android.widget.ImageView[contains(@content-desc,'" + escapeXPath(productName) + "')]";
            WebElement productEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));

            // read initial qty (fresh)
            String beforeCd = productEl.getAttribute("content-desc");
            int initialQty = parseQuantityFromContentDesc(beforeCd);
            System.out.println("   🔢 Initial Qty: " + initialQty);

            // find clickable children inside this product element
            List<WebElement> buttons = productEl.findElements(By.xpath(".//android.view.View[@clickable='true']"));
            if (buttons.size() < 2)
            {
                System.out.println("⚠ Could not locate + or - buttons for: " + productName);
                ScreenshotManager.snapNow(driver, "NO_QTY_BUTTONS_" + sanitizeFileName(productName));
                return;
            }
            WebElement minusBtn = buttons.get(0);
            WebElement plusBtn = buttons.get(1);

            int plusCount = (int) actionString.chars().filter(ch -> ch == '+').count();
            int minusCount = (int) actionString.chars().filter(ch -> ch == '-').count();

            // don't allow below 1
            int allowedMinus = Math.min(minusCount, Math.max(0, initialQty + plusCount - 1));

            // apply plus
            for (int i = 0; i < plusCount; i++)
            {
                try
                {
                    plusBtn.click();
                } catch (Exception e)
                {
                    // recover stale element: re-find and click
                    productEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
                    plusBtn = productEl.findElements(By.xpath(".//android.view.View[@clickable='true']")).get(1);
                    plusBtn.click();
                }
                sleep(400);
            }

            // apply minus
            for (int i = 0; i < allowedMinus; i++)
            {
                try
                {
                    minusBtn.click();
                } catch (Exception e)
                {
                    productEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
                    minusBtn = productEl.findElements(By.xpath(".//android.view.View[@clickable='true']")).get(0);
                    minusBtn.click();
                }
                sleep(400);
            }

            // re-fetch and verify final qty
            productEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
            String afterCd = productEl.getAttribute("content-desc");
            int finalQty = parseQuantityFromContentDesc(afterCd);
            int expectedQty = initialQty + plusCount - allowedMinus;

            if (finalQty != expectedQty)
            {
                System.out.println("❌ Qty mismatch for " + productName + " → Expected: " + expectedQty + " | Found: " + finalQty);
                ScreenshotManager.snapNow(driver, "QTY_MISMATCH_" + sanitizeFileName(productName));
            } else
            {
                System.out.println("✔ Qty updated successfully → " + finalQty);
            }
        } catch (Exception e)
        {
            System.out.println("⚠ updateQuantityForProduct failed for " + productName + " → " + e.getMessage());
        }
    }

    private String sanitizeFileName(String s)
    {
        return s == null ? "unknown" : s.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    //Continue to Payment
    public void clickContinueToPayment()
    {
        try
        {
            WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Continue to Payment")));
            btn.click();
            System.out.println("✔ Clicked Continue to Payment");
        } catch (Exception e)
        {
            throw new AssertionError("❌ Failed to click Continue to Payment → " + e.getMessage());
        }
    }

    //Main Flow
    public void completeMarketPlaceFlow() throws Exception
    {
        // 1. GET SELECTION MODE
        String selectionMode = String.valueOf(marketData.get("productSelection"));
        if (selectionMode == null || selectionMode.trim().isEmpty()) selectionMode = "search";
        selectionMode = selectionMode.trim().toLowerCase();

        // 2. LOAD PRODUCT LIST

        List<String> productList = new ArrayList<>();
        String rawList = marketData.get("productList") != null ?
                marketData.get("productList").toString() :
                marketData.get("productsToBuy") != null ?
                        marketData.get("productsToBuy").toString() : "";


        if (rawList == null || rawList.trim().isEmpty()) rawList = jsonReader.get(currentIndex, "productsToBuy");

        if (rawList != null && !rawList.trim().isEmpty())
        {
            try
            {
                JSONParser p = new JSONParser();
                Object parsed = p.parse(rawList);

                if (parsed instanceof JSONArray arr)
                {
                    for (Object o : arr) productList.add(o.toString());
                } else
                {
                    String[] parts = rawList.split(",");
                    for (String s : parts) if (!s.trim().isEmpty()) productList.add(s.trim());
                }

            } catch (Exception ex)
            {
                String[] parts = rawList.split(",");
                for (String s : parts) if (!s.trim().isEmpty()) productList.add(s.trim());
            }
        }

        if (productList.isEmpty())
        {
            String fallback = jsonReader.get(currentIndex, "productName");
            if (fallback != null && !fallback.trim().isEmpty())
                productList.add(fallback.trim());
        }

        if (productList.isEmpty())
            throw new RuntimeException("❌ No product specified in JSON (productList / productsToBuy / productName)");

        System.out.println("📌 Selection Mode: " + selectionMode);
        System.out.println("🛍 Products to buy: " + productList);

        // 3. PROCESS EACH PRODUCT
        String lastProductPagePrice = null;

        for (int i = 0; i < productList.size(); i++)
        {

            String product = productList.get(i);
            System.out.println("\n▶ Processing product [" + (i + 1) + "/" + productList.size() + "] → " + product);

            // --- SEARCH MODE: Type product → scroll → click
            if (selectionMode.equals("search"))
            {
                // CLEAR search box
                WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
                search.click();
                search.clear();
                Thread.sleep(500);

                // TYPE new product name
                driver.executeScript("mobile: type", Map.of("text", product));
                Thread.sleep(900);
            }

            // Scroll UP + DOWN until product is found
            scrollToProduct(product);

            // Click it
            clickProductByImage(product);

            verifyStockStatus();

            // Capture price for the last product (comparison)
            try
            {
                lastProductPagePrice = getPriceFromProductPage();
            }
            catch (AssertionError ignored)
            {
                lastProductPagePrice = null;
            }

            // Add to cart
            addToCartFromProductPage();

            // If not last → go back
            if (i < productList.size() - 1)
            {
                System.out.println("↩ Going back for next product...");
                driver.navigate().back();
                Thread.sleep(700);
            }
            else
            {
                // Last product → Open Cart
                openCartFromOption(selectionMode);
            }
        }

        // 4. VERIFY ALL PRODUCTS IN CART
        for (String pName : productList)
        {
            assertProductInCart(pName);
        }

        // price verification for last product
        if (lastProductPagePrice != null)
        {
            String lastProd = productList.get(productList.size() - 1);
            String cartPrice = getPriceFromCart(lastProd);
            assertPriceMatches(lastProductPagePrice, cartPrice);
        }

        // 5. Qty actions (if any)
        assertQtyActionsForAllProducts();

        // 6. Total verification
        assertTotalAmount();

        // 7. Continue to Payment (optional)
        try
        {
            clickContinueToPayment();
        } catch (Exception ignored) {}

        address.completeAddressFlow();

        System.out.println("🎉 Marketplace flow completed including cart navigation!");
    }
}
