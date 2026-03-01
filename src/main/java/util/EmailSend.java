package util;

import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Properties;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.*;
import javax.net.ssl.*;

public class EmailSend {

    private static final String FROM_EMAIL = "archpp22@gmail.com";
    private static final String APP_PASSWORD = "zhisnnvrnlnntqxe";

    // 🔹 COMMON MAIL SESSION (ONE TIME ONLY)
    private static Session getSession() throws Exception {

        TrustManager[] trustAllCerts = new TrustManager[]{
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return null; }
                public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                public void checkServerTrusted(X509Certificate[] certs, String authType) {}
            }
        };

        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, trustAllCerts, new SecureRandom());
        SSLContext.setDefault(sc);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        return Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });
    }

    // 🔹 SIMPLE EMAIL
    public static void sendEmail(String toEmail, String subject, String messageText) {
        try {
            Session session = getSession();

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(messageText);

            Transport.send(message);
            System.out.println("✅ EMAIL SENT");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 EMAIL WITH PDF ATTACHMENT
    public static void sendEmailWithAttachment(
            String toEmail,
            String subject,
            String messageText,
            String pdfPath) {

        try {
            Session session = getSession();

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(toEmail));
            message.setSubject(subject);

            // Text
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(messageText);

            // PDF
            MimeBodyPart pdfPart = new MimeBodyPart();
            DataSource source = new FileDataSource(pdfPath);
            pdfPart.setDataHandler(new DataHandler(source));
            pdfPart.setFileName("StudentDetails.pdf");

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(pdfPart);

            message.setContent(multipart);

            Transport.send(message);
            System.out.println("✅ EMAIL WITH PDF SENT");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
