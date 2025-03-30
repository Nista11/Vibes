package org.cyberasap.vibes.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Vibes Email Verification Code");
        message.setText("Hello!\n\nYour verification code for the Vibes application is:\n\n" + code
                + "\n\nIf you did not attempt to register, please ignore this mail.");
        mailSender.send(message);
    }
}
