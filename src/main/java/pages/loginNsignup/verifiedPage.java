package pages.loginNsignup;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.patient.assessmentHealthPage;
import pages.patient.patientOnboarding;
import pages.physio.physioOnboarding;

import java.time.Duration;

public class verifiedPage {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final String userType;
    private patientOnboarding patientonboarding;
    private physioOnboarding physioonboarding;
    private final String action;

    private final By patientTermsAgreeButton = AppiumBy.accessibilityId("I Agree");
    private final By physioGetStartedButton = AppiumBy.accessibilityId("Get Started");
    private final By dashboardHome = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Home\")");
    private final By dashboardBottomNav = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Dashboard\")");
    private final By dashboardScrollable = AppiumBy.xpath("//android.view.View[@scrollable='true']");
    private final By continueBtn = AppiumBy.accessibilityId("Continue");

    public verifiedPage(AppiumDriver driver, int i, String userType, String action, assessmentHealthPage health) {
        this.driver = (AndroidDriver) driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.userType = userType.toLowerCase();
        this.action = action.toLowerCase();

        if (this.userType.equals("patient")) {
            patientonboarding = new patientOnboarding(driver, i, health);
        } else if (this.userType.equals("physio")) {
            physioonboarding = new physioOnboarding(driver, i);
        } else {
            throw new RuntimeException("Invalid userType: " + userType);
        }
    }

    private final By onboardingProgress = AppiumBy.xpath("//android.view.View[contains(@content-desc,'%')]");

    private final By signUpTitle = AppiumBy.accessibilityId("Sign-Up");

    private final By profileField = AppiumBy.accessibilityId("First Name *");

    public boolean isOnboardingVisible() {
        try {
            return !driver.findElements(patientTermsAgreeButton).isEmpty()
                    || !driver.findElements(physioGetStartedButton).isEmpty()
                    || !driver.findElements(onboardingProgress).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }


    /* ---------- DEBUG HELP ---------- */
    private void dumpVisibleTexts() {
        System.out.println("📋 Dumping visible texts on screen:");
        for (WebElement el : driver.findElements(AppiumBy.className("android.view.View"))) {
            try {
                String desc = el.getAttribute("content-desc");
                String text = el.getText();
                if ((text != null && !text.isBlank()) || (desc != null && !desc.isBlank())) {
                    System.out.println("   🔹 text=[" + text + "] desc=[" + desc + "]");
                }
            } catch (Exception ignored) {
            }
        }
    }

    /* ---------- CONTINUE ---------- */
    private void clickContinue() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
        btn.click();
    }

    /* ---------- NAVIGATION WAIT (COMPOSE SAFE) ---------- */
    private void waitForNavigation() {
        WebDriverWait navWait = new WebDriverWait(driver, Duration.ofSeconds(40));

        navWait.until(d -> isOnboardingVisible() || (userType.equals("physio") && isPhysioDashboardVisible())
                || (userType.equals("patient") && isPatientDashboardVisible()));
    }


    private boolean isPhysioDashboardVisible() {
        // 1️⃣ No onboarding elements anymore
        boolean onboardingGone = driver.findElements(AppiumBy.accessibilityId("Address *")).isEmpty()
                && driver.findElements(AppiumBy.accessibilityId("Charges per hour *")).isEmpty()
                && driver.findElements(AppiumBy.accessibilityId("Create Profile")).isEmpty();

        // 2️⃣ Presence of scrollable dashboard container
        boolean scrollablePresent = !driver.findElements(
                By.xpath("//android.view.View[@scrollable='true']")).isEmpty();

        return onboardingGone && scrollablePresent;
    }

    private boolean isPatientDashboardVisible() {
        // Patient dashboard usually has Home / bottom nav
        boolean homeVisible = !driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"Home\")")).isEmpty();

        // Or any scrollable main container
        boolean scrollablePresent = !driver.findElements(
                By.xpath("//android.view.View[@scrollable='true']")).isEmpty();

        return homeVisible || scrollablePresent;
    }


    private boolean isDashboardVisible() {
        return !driver.findElements(dashboardHome).isEmpty()
                || !driver.findElements(dashboardBottomNav).isEmpty()
                || !driver.findElements(dashboardScrollable).isEmpty();
    }


    /* ---------- MAIN FLOW ---------- */
    public void completeVerifiedPageflow()
    {
        // STEP 1 — Continue is ALWAYS required
        clickContinue();
        System.out.println("⏳ Continue clicked, waiting for navigation...");

        // STEP 2 — Any onboarding (new, resumed, or mid-flow)
        // -------- PHYSIO --------
        if (userType.equals("physio"))
        {
            System.out.println("🧭 Physio onboarding on same screen");
            physioonboarding.completeOnboardingFlow();
            return;
        }

        // -------- PATIENT --------
        if (userType.equals("patient"))
        {
            System.out.println("⏳ Waiting for patient navigation...");
            waitForNavigation();

            if (isOnboardingVisible())
            {
                try
                {
                    patientonboarding.completeOnboradingFlow();
                } catch (Exception e)
                {
                    throw new RuntimeException("Onboarding failed", e);
                }
                if (isPatientDashboardVisible())
                {
                    System.out.println("🏠 Patient dashboard reached");
                    return;
                }
            }

            // STEP 3 — Dashboard detection (role-specific)
            if (userType.equals("physio") && isPhysioDashboardVisible())
            {
                System.out.println("🏠 Physio dashboard reached");
                return;
            }

            if (userType.equals("patient") && isPatientDashboardVisible())
            {
                System.out.println("🏠 Patient dashboard reached");
                return;
            }

            // STEP 4 — HARD FAIL (do NOT assume dashboard)
            System.out.println("❌ Unknown screen — neither onboarding nor dashboard");
            dumpVisibleTexts();
            throw new RuntimeException("Unknown app state after Continue");
        }
    }
}
