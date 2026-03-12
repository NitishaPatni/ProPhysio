package utils;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import jakarta.activation.*;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

public class EmailReportSender
{
    private static final String REPORT_PATH = System.getProperty("user.dir") + "/test-output/TestReport.xlsx";
    private static final String CONFIG_PATH = System.getProperty("user.dir") + "/testResources/config/email-config.properties";

    public static void sendReport()
    {
        Properties config = new Properties();

        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            config.load(fis);
        } catch (Exception e) {
            System.out.println("❌ Cannot load email-config.properties : " + e.getMessage());
            return;
        }

        String host = config.getProperty("smtp.host");
        String port = config.getProperty("smtp.port");
        String fromEmail = config.getProperty("email.from");
        String appPassword = config.getProperty("email.password");

        String toEmail = config.getProperty("email.to");
        String ccEmail = config.getProperty("email.cc");
        String bccEmail = config.getProperty("email.bcc");

        Properties props = new Properties();
        props.put("mail.smtp.auth", config.getProperty("smtp.auth"));
        props.put("mail.smtp.starttls.enable", config.getProperty("smtp.starttls"));
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        System.out.println("TO  → " + toEmail);
        System.out.println("CC  → " + ccEmail);
        System.out.println("BCC → " + bccEmail);

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "Automation Test Report"));

            message.addRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            if (ccEmail != null && !ccEmail.trim().isEmpty())
                message.addRecipients(Message.RecipientType.CC, InternetAddress.parse(ccEmail));

            if (bccEmail != null && !bccEmail.trim().isEmpty())
                message.addRecipients(Message.RecipientType.BCC, InternetAddress.parse(bccEmail));

            message.setSubject("Automation Test Report - Execution Summary");

            MimeBodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setText(
                    "Hi,\n\n" +
                            "Please find attached the automation execution report.\n\n" +
                            "Regards,\nAutomation Team"
            );

            MimeBodyPart attachmentPart = new MimeBodyPart();
            attachmentPart.attachFile(new File(REPORT_PATH));

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);
            multipart.addBodyPart(attachmentPart);
            message.setContent(multipart);

            Transport.send(message);
            System.out.println("✅ Report emailed successfully!");

        } catch (Exception e) {
            System.out.println("❌ Email Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

