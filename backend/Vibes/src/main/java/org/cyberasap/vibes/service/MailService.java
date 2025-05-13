package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String toEmail, String code) throws CustomException {
        try {

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Vibes Email Verification Code");
            message.setText("Hello!\n\nYour verification code for the Vibes application is:\n\n" + code
                    + "\n\nIf you did not attempt to register, please ignore this mail.");
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("VerificationEmailService sendVerificationMail error: " + e.getMessage());
            throw new CustomException(CustomErrorCode.MAIL_SEND_ERROR,
                    "Error when trying to send verification email. Try requesting a new verification code.");
        }
    }
}
