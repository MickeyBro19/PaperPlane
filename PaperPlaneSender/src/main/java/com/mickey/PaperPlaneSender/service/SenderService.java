package com.mickey.PaperPlaneSender.service;

import com.mickey.PaperPlaneSender.entity.Sender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class SenderService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String senderEmail;

    public SenderService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendMail(Sender sender) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(senderEmail);
        mailMessage.setTo(sender.getTo());
        mailMessage.setSubject(sender.getSubject());
        mailMessage.setText(sender.getMessage());
        mailSender.send(mailMessage);
    }
}