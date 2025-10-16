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

    // Sender's email credentials
	private static final String senderEmail = "noreply.student.attendance@gmail.com";
	private static final String password = "yldb tdsx qzle pmye"; // Email password or App Password
	
	
	public static boolean sendEmail(String recipient, String subject, String content) {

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
            
            message.setContent(content, "text/html");
            
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
        	e.printStackTrace();
            return false;
        }
    }
	
	public static boolean sendOtpForRegistration(String email, String otp) {
		String subject = "Student Attendance Management System";
		String content = composeOtpContent(otp);
		return sendEmail(email, subject, content);
	}
	
	public static boolean sendOtpForForgotPassword(String email, String otp) {
		String subject = "Student Attendance Management System";
		String content = composeOtpContent(otp);
		return sendEmail(email, subject, content);
	}
	
	/**
	 * Composes the HTML content for an OTP verification email.
	 *
	 * @param otp The one-time password to include in the email.
	 * @return The complete HTML email content.
	 */
	private static String composeOtpContent(String otp) {
		return "<!DOCTYPE html>"
			    + "<html>"
			    + "<head>"
			    + "    <style>"
			    + "        @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap');"
			    + "        body { font-family: 'Poppins', Arial, sans-serif; background-color: #f4f7fc; margin: 0; padding: 0; }"
			    + "        .container { max-width: 600px; margin: 20px auto; background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 5px 20px rgba(0,0,0,0.05); }"
			    + "        .header { background: linear-gradient(135deg, #2196f3 0%, #3f51b5 100%); padding: 30px; text-align: center; }"
			    + "        .logo { color: white; font-size: 28px; font-weight: 700; }"
			    + "        .content { padding: 30px; }"
			    + "        .otp-display { background: #e3f2fd; border-radius: 8px; padding: 20px; text-align: center; margin: 25px 0; }"
			    + "        .otp-code { font-size: 32px; letter-spacing: 5px; color: #1a237e; font-weight: 700; }"
			    + "        .footer { background: #f0f4f8; padding: 20px; text-align: center; font-size: 12px; color: #666; }"
			    + "        .btn-primary { background: #3f51b5; color: white; text-decoration: none; padding: 12px 25px; border-radius: 6px; display: inline-block; font-weight: 500; margin-top: 15px; }"
			    + "        .divider { height: 1px; background: #e0e0e0; margin: 25px 0; }"
			    + "    </style>"
			    + "</head>"
			    + "<body>"
			    + "    <div class='container'>"
			    + "        <div class='header'>"
			    + "            <div class='logo'>Student Attendance System</div>"
			    + "        </div>"
			    + "        <div class='content'>"
			    + "            <h2 style='color: #1e3a8a; margin-top: 0;'>Your One-Time Password</h2>"
			    + "            <p style='color: #455a64; line-height: 1.6;'>To verify your identity and proceed with your attendance, use the following OTP:</p>"
			    + "            <div class='otp-display'>"
			    + "                <div style='color: #37474f; font-size: 14px; margin-bottom: 8px;'>Your OTP Code</div>"
			    + "                <div class='otp-code'>" + otp + "</div>"
			    + "                <div style='color: #607d8b; font-size: 12px; margin-top: 8px;'>Valid for 5 minutes</div>"
			    + "            </div>"
			    + "            <p style='color: #607d8b; font-size: 13px;'>If you did not request this code, please ignore this email.</p>"
			    + "            <div class='divider'></div>"
			    + "        </div>"
			    + "        <div class='footer'>"
			    + "            © 2025 Student Attendance System. All rights reserved.<br>"
			    + "        </div>"
			    + "    </div>"
			    + "</body>"
			    + "</html>";

		}

	public static void main(String[] args) {
		//sendEmail("kaushal1137828@gmail.com", "Subject", "Hello from dnyaneshwarpadule6@gmail.com !!");
		sendEmail("dnyaneshwarpadule83@gmail.com", "Subject", "Hello from dnyaneshwarpadule6@gmail.com !!");
		//sendEmail("sanketshinde6118@gmail.com", "Subject", "Hello from dnyaneshwarpadule6@gmail.com !!");
	}
}