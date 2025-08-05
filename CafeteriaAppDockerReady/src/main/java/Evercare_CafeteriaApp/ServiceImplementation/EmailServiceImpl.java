package Evercare_CafeteriaApp.ServiceImplementation;

import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Services.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException; // Added for clarity, though already in catch block
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private CustomerRepository customerRepository;


    @Async
    public void sendTransferNotification(String email, String subject, String message) {
        MimeMessage mimeMessage = this.mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(message, true);
            helper.setFrom("noreply@evercare.ng", "Evercare Cafeteria Lekki");
            this.mailSender.send(mimeMessage);
        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println("Failed to send transfer notification email to " + email + ": " + e.getMessage());
            throw new RuntimeException("Cannot send mail", e);
        }
    }

    @Async
    public void sendTransactionSuccessEmail(String recipientEmail, String reference, String amount) {
        // Retrieve customer details; throw RuntimeException if not found
        Customer customer = this.customerRepository.findByEmailIgnoreCase(recipientEmail)
                .orElseThrow(() -> new RuntimeException("Customer not found for email: " + recipientEmail));

        try {
            MimeMessage message = this.mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8"); // 'true' for multipart/HTML

            helper.setTo(recipientEmail);
            helper.setSubject("Transaction Confirmation - Evercare Cafeteria");

            // Build the HTML email content
            String emailContent = "<!DOCTYPE html>" +
                    "<html lang='en'>" +
                    "<head>" +
                    "    <meta charset='UTF-8'>" +
                    "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                    "    <title>Transaction Confirmation</title>" +
                    "</head>" +
                    "<body style='margin: 0; padding: 0; font-family: \"Segoe UI\", Arial, sans-serif;'>" +
                    "    <div style='max-width: 600px; margin: 0 auto; padding: 0;'>" +
                    "        <!-- Header -->" +
                    "        <div style='background-color: #0078D4; padding: 20px; text-align: center;'>" +
                    "            <h1 style='color: white; margin: 0;'>Evercare Cafeteria</h1>" +
                    "        </div>" +
                    "        <!-- Main Content -->" +
                    "        <div style='background-color: #ffffff; padding: 30px; border-left: 1px solid #E0E0E0; border-right: 1px solid #E0E0E0;'>" +
                    "            <h2 style='color: #333333; margin-top: 0;'>Transaction Successful</h2>" +
                    "            <p style='color: #555555; line-height: 1.5;'>Dear " + customer.getName() + ",</p>" +
                    "            <p style='color: #555555; line-height: 1.5;'>Your wallet has been successfully credited with the following details:</p>" +
                    "            <div style='background-color: #F9F9F9; border-left: 4px solid #0078D4; padding: 15px; margin: 20px 0;'>" +
                    "                <p style='margin: 8px 0; color: #333333;'><strong>Amount:</strong> ₦" + amount + "</p>" +
                    "                <p style='margin: 8px 0; color: #333333;'><strong>Reference:</strong> " + reference + "</p>" +
                    "                <p style='margin: 8px 0; color: #333333;'><strong>Date:</strong> " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm:ss a")) + "</p>" +
                    "            </div>" +
                    "            <p style='color: #555555; line-height: 1.5;'>Thank you for using Evercare Lekki Cafeteria services. If you have any questions about this transaction, please contact our customer service team.</p>" +
                    "        </div>" +
                    "        <!-- Footer -->" +
                    "        <div style='background-color: #F5F5F5; padding: 20px; text-align: center; border-bottom: 1px solid #E0E0E0; border-left: 1px solid #E0E0E0; border-right: 1px solid #E0E0E0;'>" +
                    "            <p style='margin: 5px 0; color: #666666; font-size: 14px;'>© " + Year.now().getValue() + " Evercare Hospital Lekki</p>" +
                    "            <p style='margin: 5px 0; color: #666666; font-size: 14px;'>This is an automated message. Please do not reply to this email.</p>" +
                    "        </div>" +
                    "    </div>" +
                    "</body>" +
                    "</html>";

            helper.setText(emailContent, true); // 'true' indicates HTML content
            helper.setFrom("noreply@evercare.ng", "Evercare Cafeteria Lekki"); // Set the sender's email and personal name

            this.mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            // Log the exception for debugging purposes
            System.err.println("Failed to send transaction confirmation email to " + recipientEmail + ": " + e.getMessage());
            throw new RuntimeException("Failed to send transaction confirmation email", e); // Re-throw with original cause
        }
    }
    @Async
    public void sendOrderServedNotification(String customerEmail, Long orderId, String customerName) {
        try {
            MimeMessage message = this.mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(customerEmail);
            helper.setSubject("Evercare Cafeteria Order Served");

            // Get current time in West Africa Time (Lagos)
            LocalDateTime now = LocalDateTime.now(java.time.ZoneId.of("Africa/Lagos"));
            String formattedDateTime = now.format(DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm:ss a"));

            // Build the HTML email content
            String emailContent = "<!DOCTYPE html>" +
                    "<html lang='en'>" +
                    "<head>" +
                    "    <meta charset='UTF-8'>" +
                    "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                    "    <title>Order Served</title>" +
                    "</head>" +
                    "<body style='margin: 0; padding: 0; font-family: \"Segoe UI\", Arial, sans-serif;'>" +
                    "    <div style='max-width: 600px; margin: 0 auto; padding: 0;'>" +
                    "        <!-- Header -->" +
                    "        <div style='background-color: #28A745; padding: 20px; text-align: center;'>" +
                    "            <h1 style='color: white; margin: 0;'>Your Order has been served</h1>" +
                    "        </div>" +
                    "        <!-- Main Content -->" +
                    "        <div style='background-color: #ffffff; padding: 30px; border-left: 1px solid #E0E0E0; border-right: 1px solid #E0E0E0;'>" +
                    "            <h2 style='color: #333333; margin-top: 0;'>🍽️ Order Ready!</h2>" +
                    "            <p style='color: #555555; line-height: 1.5;'>Hello " + customerName + ", your order has been served and ready for pickup.</p>" +
                    "            <div style='background-color: #F8F9FA; border-left: 4px solid #28A745; padding: 20px; margin: 20px 0; border-radius: 5px;'>" +
                    "                <p style='margin: 8px 0; color: #333333; font-size: 18px;'><strong>Order ID:</strong> #" + orderId + "</p>" +
                    "                <p style='margin: 8px 0; color: #333333;'><strong>Status:</strong> <span style='color: #28A745; font-weight: bold;'>SERVED</span></p>" +
                    "                <p style='margin: 8px 0; color: #333333;'><strong>Date & Time:</strong> " + formattedDateTime + "</p>" +
                    "            </div>" +
                    "            <p style='color: #555555; line-height: 1.5;'>Thank you for choosing Evercare Cafeteria.</p>" +
                    "            <p style='color: #555555; line-height: 1.5;'>Have a wonderful day!</p>" +
                    "        </div>" +
                    "        <!-- Footer -->" +
                    "        <div style='background-color: #F5F5F5; padding: 20px; text-align: center; border-bottom: 1px solid #E0E0E0; border-left: 1px solid #E0E0E0; border-right: 1px solid #E0E0E0;'>" +
                    "            <p style='margin: 5px 0; color: #666666; font-size: 14px;'>© " + Year.now().getValue() + " Evercare Hospital Lekki</p>" +
                    "            <p style='margin: 5px 0; color: #666666; font-size: 14px;'>This is an automated message. Please do not reply to this email.</p>" +
                    "        </div>" +
                    "    </div>" +
                    "</body>" +
                    "</html>";

            helper.setText(emailContent, true);
            helper.setFrom("noreply@evercare.ng", "Evercare Cafeteria Lekki");

            this.mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            // Log the exception for debugging purposes
            System.err.println("Failed to send order served notification email to " + customerEmail + ": " + e.getMessage());
            throw new RuntimeException("Failed to send order served notification email", e);
        }
    }


}