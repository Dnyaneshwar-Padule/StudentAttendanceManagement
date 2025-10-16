package com.attendance.service;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;


public class EmailService {

	public static void main(String[] args) {
		//sendEmail("kaushal1137828@gmail.com", "Subject", "Hello from dnyaneshwarpadule6@gmail.com !!");
		sendEmail("dnyaneshwarpadule83@gmail.com", "Subject", "Hello from dnyaneshwarpadule6@gmail.com !!");
		//sendEmail("sanketshinde6118@gmail.com", "Subject", "Hello from dnyaneshwarpadule6@gmail.com !!");
	}
	
	public static boolean sendEmail(String recipient, String subject, String content) {
        // Sender's email credentials
        final String senderEmail = "noreply.student.attendance@gmail.com"; // Email ID
        final String password = "yldb tdsx qzle pmye"; // Email password or App Password
        // Properties for Gmail's SMTP server
        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");
        // Session instance with Gmail's properties
        Session session = Session.getInstance(prop, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, password);
            }
        });
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(
                Message.RecipientType.TO, InternetAddress.parse(recipient));
            message.setSubject(subject);
            
            message.setText(content);
            
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            return false;
        }
    }
}