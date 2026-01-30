package com.example.entity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendCustomerInfoMail(String to, String name, String message) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject("Appointment Confirmation");
        mail.setText(
                "Hello " + name + ",\n\n" +
                message + "\n\n" +
                "Thank you.\nCRM Team"
        );

        mailSender.send(mail);
    }
}
