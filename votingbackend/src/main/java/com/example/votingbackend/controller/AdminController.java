package com.example.votingbackend.controller;

import com.example.votingbackend.model.Admin;
import com.example.votingbackend.repository.AdminRepository;
import com.example.votingbackend.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private OtpService otpService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Step 1: Verify username/password and send OTP
    @PostMapping("/login")
    public String login(@RequestBody Admin loginData) {
        Admin admin = adminRepository.findByUsername(loginData.getName());
        if (admin == null) return "Invalid username or password";

        if (!passwordEncoder.matches(loginData.getPassword(), admin.getPassword())) {
            return "Invalid username or password";
        }

        // Generate OTP
        String otp = otpService.generateOtp(admin.getName());

        // Send OTP via email
        try {
            sendEmail(admin.getEmail(), "Your OTP for Admin Login", "Your OTP is: " + otp + " (expires in 5 mins)");
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to send OTP. Check email configuration.";
        }

        return "Password correct. OTP sent to your email.";
    }

    // Step 2: Verify OTP
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody Admin loginData) {
        boolean valid = otpService.verifyOtp(loginData.getName(), loginData.getPassword()); 
        // Here loginData.password holds the OTP from frontend
        if (!valid) return "Invalid or expired OTP";
        return "Login successful";
    }

    // Email sender
    private void sendEmail(String toEmail, String subject, String body) throws MessagingException {
        final String fromEmail = "youremail@gmail.com";
        final String password = "your-app-password";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        Message msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(fromEmail));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        msg.setSubject(subject);
        msg.setText(body);

        Transport.send(msg);
    }
}
