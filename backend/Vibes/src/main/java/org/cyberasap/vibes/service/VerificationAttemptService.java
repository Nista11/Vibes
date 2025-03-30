package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.UserInfo;
import org.cyberasap.vibes.domain.VerificationAttempt;
import org.cyberasap.vibes.repository.IVerificationAttemptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Date;
import java.util.Optional;

@Service
@Transactional
public class VerificationAttemptService {
    @Autowired
    private IVerificationAttemptRepository verificationAttemptRepository;

    @Autowired
    private MailService mailService;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;
    private static final long VERIFICATION_CODE_EXPIRATION_TIME = 15 * 60 * 1000; // 15 minutes
    private static final int MAX_ATTEMPTS_PER_CURRENT_CODE = 5;
    private static final int MIN_NEW_ATTEMPT_TIME = 15 * 1000; // 15 seconds
    private static final int MIN_NEW_CODE_TIME = 5 * 60 * 1000; // 5 minutes
    private static final int MAX_CODE_CREATIONS = 3; // actually 4, because first time happens in user register
    private static final int MIN_CODE_CREATIONS_EXCEEDED_WAIT_TIME = 24 * 60 * 60 * 1000; // 24 hours

    public void createVerificationAttempt(UserInfo userInfo) {
        String code = generateVerificationCode();
        VerificationAttempt verificationAttempt = VerificationAttempt.builder()
                .verificationCode(code)
                .verificationCodeCreationDate(new Date(System.currentTimeMillis()))
                .attemptsPerCurrentCode(0)
                .codeCreationAttempts(0)
                .user(userInfo)
                .build();

        verificationAttemptRepository.save(verificationAttempt);

        try {
            //mailService.sendVerificationEmail(userInfo.getEmail(), code);
        } catch (Exception e) {
            System.out.println("VerificationAttemptService sendVerificationMail error: " + e.getMessage());
        }
    }

    public void verify(String email, String verificationCode) throws Exception {
        Optional<VerificationAttempt> verificationAttemptOptional = verificationAttemptRepository.findByUser_Email(email);
        if (verificationAttemptOptional.isEmpty()) {
            throw new Exception("Invalid credentials");
        }

        VerificationAttempt verificationAttempt = verificationAttemptOptional.get();

        try {
            isValidAttempt(verificationAttempt);
            if (!verificationCode.equals(verificationAttempt.getVerificationCode())) {
                throw new Exception("Invalid verification code");
            }
        } catch (Exception e) {
            saveNewAttempt(verificationAttempt);
            throw new Exception(e.getMessage());
        }

        UserInfo user = verificationAttempt.getUser();
        user.setVerificationAttempt(null);
        verificationAttemptRepository.deleteById(verificationAttempt.getId());
    }

    public void newVerificationCode(String email) throws Exception {
        Optional<VerificationAttempt> verificationAttemptOptional = verificationAttemptRepository.findByUser_Email(email);
        if (verificationAttemptOptional.isEmpty()) {
            throw new Exception("Invalid credentials");
        }

        VerificationAttempt verificationAttempt = verificationAttemptOptional.get();

        isValidNewCodeAttempt(verificationAttempt);

        String code = generateVerificationCode();
        verificationAttempt.setVerificationCode(code);
        verificationAttempt.setVerificationCodeCreationDate(new Date(System.currentTimeMillis()));
        verificationAttempt.setAttemptsPerCurrentCode(0);
        verificationAttempt.setLastAttemptDate(null);
        verificationAttempt.setCodeCreationAttempts(verificationAttempt.getCodeCreationAttempts() + 1);
        verificationAttemptRepository.save(verificationAttempt);

        try {
            //mailService.sendVerificationEmail(email, code);
        } catch (Exception e) {
            System.out.println("VerificationAttemptService sendVerificationMail error: " + e.getMessage());
        }
    }

    private void saveNewAttempt(VerificationAttempt verificationAttempt) {
        if (verificationAttempt.getAttemptsPerCurrentCode() < MAX_ATTEMPTS_PER_CURRENT_CODE) {
            verificationAttempt.setAttemptsPerCurrentCode(verificationAttempt.getAttemptsPerCurrentCode() + 1);
        }
        verificationAttempt.setLastAttemptDate(new Date(System.currentTimeMillis()));
        verificationAttemptRepository.save(verificationAttempt);
    }

    private void isValidAttempt(VerificationAttempt verificationAttempt) throws Exception {
        if ((verificationAttempt.getVerificationCodeCreationDate().getTime() + VERIFICATION_CODE_EXPIRATION_TIME
                < System.currentTimeMillis())) {
           throw new Exception("Verification code expired");
        }

        if (verificationAttempt.getAttemptsPerCurrentCode() >= MAX_ATTEMPTS_PER_CURRENT_CODE) {
            throw new Exception("Too many attempts for current code");
        }

        if (verificationAttempt.getAttemptsPerCurrentCode() > 0 &&
                verificationAttempt.getLastAttemptDate() != null &&
                (verificationAttempt.getLastAttemptDate().getTime() + MIN_NEW_ATTEMPT_TIME > System.currentTimeMillis())) {
            throw new Exception("Wait longer between attempts");
        }
    }

    private void isValidNewCodeAttempt(VerificationAttempt verificationAttempt) throws Exception {
        if (verificationAttempt.getVerificationCodeCreationDate().getTime() + MIN_NEW_CODE_TIME
                > System.currentTimeMillis()) {
            throw new Exception("Wait longer between new code creation attempts");
        }

        if (verificationAttempt.getCodeCreationAttempts() >= MAX_CODE_CREATIONS) {
            if (verificationAttempt.getVerificationCodeCreationDate().getTime() + MIN_CODE_CREATIONS_EXCEEDED_WAIT_TIME
                    > System.currentTimeMillis()) {
                throw new Exception("Exceeded code creation attempts");
            } else {
                verificationAttempt.setCodeCreationAttempts(0);
            }
        }
    }

    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }

        return code.toString();
    }
}
