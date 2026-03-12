import core.baseTest;
import helper.selectslot;
import org.json.simple.JSONArray;
import pages.loginNsignup.*;
import pages.patient.*;
import pages.physio.*;
import utils.EmailReportSender;
import utils.ReportManagerXlsx;
import utils.ScreenshotManager;
import utils.jsonReader;

import java.awt.Desktop;
import java.io.File;

import static core.baseTest.driver;

public class MainFlowTest
{
    public static void main(String[] args) throws Exception
    {
        System.out.println("🚀 Starting Main Test Execution...");
        jsonReader.loadJson();
        String reportPath = "";  // Will hold Excel file path if generated

        for (int i = 0; i < jsonReader.getTotalTests(); i++)
        {
            System.out.println("\n==============================");
            System.out.println("▶ Executing Test Case: " + (i + 1));
            System.out.println("==============================");

            baseTest.setUp();

            String userType = jsonReader.get(i, "userType");
            String action = jsonReader.get(i, "action");
            String phone = jsonReader.get(i, "phone");
            String otp = jsonReader.get(i, "otp");
            String dashboardAction = jsonReader.get(i, "dashboardAction");

            // Page Objects
            signupPage signupPage = new signupPage(driver);
            completeSignup patientSignup = new completeSignup(driver, i);
            completePhysioFlow physioSignup = new completePhysioFlow(driver, i);
            loginPage login = new loginPage(driver);
            OTPVerificationPage otpPage = new OTPVerificationPage(driver, i);
            assessmentHealthPage health = new assessmentHealthPage(driver, i);
            verifiedPage verified = new verifiedPage(driver, i, userType, action, health);

            patientDashboardPage patientDashboard = new patientDashboardPage(driver, i);
            assessmentHealthPage assessment = new assessmentHealthPage(driver, i);
            fitnessAssessmentPage fitness = new fitnessAssessmentPage(driver, i);
            bookPhysioAppointment appointment = new bookPhysioAppointment(driver, i);
            myCare Care = new myCare(driver, i);
            myDoc Doc = new myDoc(driver, i);

            physioDashboardPage physioDashboard = new physioDashboardPage(driver, i);
            schedulepage schedule = new schedulepage(driver, i);
            marketPlace market = new marketPlace(driver, i);

            StringBuilder logs = new StringBuilder();
            String screenshotLink = "";
            String runtimeError = "";

            logs.append("📌 Test Started\n");
            logs.append("UserType: ").append(userType).append(" | Action: ").append(action).append("\n");

            try
            {
                /* ================= LOGIN FLOW ================= */
                if (action.equalsIgnoreCase("login"))
                {
                    try
                    {
                        login.performLogin(phone);
                        logs.append("✅ Login Successful\n");
                    } catch (Exception e)
                    {
                        runtimeError = e.getMessage();
                        logs.append("❌ Login Failed → ").append(runtimeError).append("\n");
                        screenshotLink = ScreenshotManager.snapNow(driver, "LOGIN_ERROR");

                        ReportManagerXlsx.writeReport("Login Flow", "FAILED", logs.toString(), runtimeError, phone, otp, screenshotLink);

                        baseTest.tearDown();
                        continue;
                }
            }
                /* ================= SIGNUP FLOW ================= */
                if (action.equalsIgnoreCase("signup"))
                {
                    signupPage.startFlow(userType, action);
                    try
                    {
                        if (userType.equalsIgnoreCase("patient"))
                        {
                            patientSignup.fillUserDetailsAndSendOtp(
                                    jsonReader.get(i, "firstName"),
                                    jsonReader.get(i, "lastName"),
                                    jsonReader.get(i, "emailId"),
                                    phone,
                                    jsonReader.get(i, "password"),
                                    jsonReader.get(i, "gender"));
                            logs.append("🧑 Patient Signup OTP Sent\n");

                        } else if (userType.equalsIgnoreCase("physio"))
                        {
                            physioSignup.fillUserDetailsAndSendOtp(
                                    jsonReader.get(i, "firstName"),
                                    jsonReader.get(i, "lastName"),
                                    phone);
                            logs.append("🩺 Physio Signup OTP Sent\n");
                        } else
                        {
                            throw new RuntimeException("Invalid userType: " + userType);
                        }
                    } catch (RuntimeException e)
                        {
                            runtimeError = e.getMessage();
                            logs.append("❌ Signup Failed → ").append(runtimeError).append("\n");

                            ReportManagerXlsx.writeReport(
                                    "Signup Flow",
                                    "FAILED",
                                    logs.toString(),
                                    runtimeError,
                                    phone,
                                    otp,
                                    "");
                            baseTest.tearDown();
                            continue;
                        }
                    }

                /* ================= OTP FLOW (COMMON) ================= */
                if (!otpPage.enterOtpAndVerify(i))
                {
                    runtimeError = "OTP Verification Failed";
                    logs.append("❌ ").append(runtimeError).append("\n");
                    screenshotLink = ScreenshotManager.snapNow(driver, "OTP_ERROR");
                    ReportManagerXlsx.writeReport("OTP Flow", "FAILED", logs.toString(), runtimeError, phone, otp, screenshotLink);

                    baseTest.tearDown();
                    continue;
                }
                logs.append("✅ OTP Verified\n");

                /* ================= POST-OTP VERIFIED ================= */
                verified.completeVerifiedPageflow();
                logs.append("✅ Post-OTP Continue handled\n");

                /* ================= DASHBOARD DETECTION ================= */
                Thread.sleep(2000); // small wait for redirect

                /* -------- PATIENT -------- */
                if (patientDashboard.isDashboardDisplayed())
                {
                    logs.append("🧑 Patient Dashboard Detected\n");
                    patientDashboard.navigateTo(dashboardAction, i);
                    try
                    {
                        switch (dashboardAction.toLowerCase().trim())
                        {
                        case "complete your profile":
                            assessment.completeAssessmentFlow();
                            fitness.completeFitnessAssessment();
                            logs.append("✅ Profile Completed\n");
                            break;

                        case "my care":
                            Care.completeMyCareFlow();
                            logs.append("✅ My Care flow completed\n");
                            break;

                        case "my doc" :
                           Doc.completeMyDocFlow();
                           break;

                        default:
                            logs.append("⚠ Unknown Patient Action: ").append(dashboardAction).append("\n");
                        }

                    ReportManagerXlsx.writeReport("Patient Flow", "PASSED",
                            logs.toString(), "", phone, otp, "");
                    } catch (Exception e)
                    {
                        runtimeError = e.getMessage();
                        logs.append("❌ Patient Flow Failed → ").append(runtimeError).append("\n");
                        screenshotLink = ScreenshotManager.snapNow(driver, "PATIENT_FLOW_ERROR");

                        ReportManagerXlsx.writeReport("Patient Flow", "FAILED", logs.toString(),
                                runtimeError, phone, otp, screenshotLink);
                    }
                    baseTest.tearDown();
                    continue;
                }

                /* -------- PHYSIO -------- */
                else if (physioDashboard.isDisplayed())
                {
                    logs.append("🩺 Physio Dashboard Detected\n");
                    System.out.println("🩺 Physio Dashboard Detected");
                    try
                    {
                        physioDashboard.executeDashboardActions();

                        ReportManagerXlsx.writeReport("Physio Flow", "PASSED",
                                logs.toString(), "", phone, otp, "");

                    } catch (Exception e)
                    {
                        runtimeError = e.getMessage();
                        logs.append("❌ Physio Flow Failed → ").append(runtimeError).append("\n");

                        screenshotLink = ScreenshotManager.snapNow(driver, "PHYSIO_FLOW_ERROR");

                        ReportManagerXlsx.writeReport(
                                "Physio Flow",
                                "FAILED",
                                logs.toString(),
                                runtimeError,
                                phone,
                                otp,
                                screenshotLink
                        );
                    }
                    baseTest.tearDown();
                    continue;
                }

                // No dashboard detected
                else
                {
                    runtimeError = "No valid dashboard loaded";
                    logs.append("❌ ").append(runtimeError).append("\n");
                    screenshotLink = ScreenshotManager.snapNow(driver, "DASHBOARD_ERROR");

                    ReportManagerXlsx.writeReport("Dashboard Flow", "FAILED", logs.toString(),
                            runtimeError, phone, otp, screenshotLink);

                    baseTest.tearDown();
                    continue;
                }
            } catch (Exception ex)
            {
                runtimeError = ex.getMessage();
                logs.append("❌ Unexpected Fatal Exception → ").append(runtimeError);
                screenshotLink = ScreenshotManager.snapNow(driver, "UNEXPECTED_ERROR");

                ReportManagerXlsx.writeReport("Main Flow", "FAILED", logs.toString(),
                        runtimeError, phone, otp, screenshotLink);
            }
            baseTest.tearDown();
        }

        //ReportManagerXlsx.openReportAfterExecution();
        //EmailReportSender.sendReport(); //comment by sourabh

        /** ✅ Open Excel Report Once After All Tests **/
        if (!reportPath.isEmpty() && Desktop.isDesktopSupported())
        {
            Desktop.getDesktop().open(new File(reportPath));
        }
        System.out.println("\n✅ TEST EXECUTION COMPLETED\n");
    }
}