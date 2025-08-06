package com.example.notificationservice.Consumer;

import com.example.utilities.CommonConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class WalletCreatedNotification {

    @Autowired
    private SimpleMailMessage simpleMailMessage;

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = {CommonConstants.WALLET_CREATION_TOPIC}, groupId = "${notification.kafka.groupId}")
    public void sendNotification(String message) throws JsonProcessingException {

        System.out.println(message);

        JSONObject object = objectMapper.readValue(message, JSONObject.class);
        String userId = object.get(CommonConstants.USER_ID).toString();
        String email =  object.get(CommonConstants.USER_EMAIL).toString();
        String balance = object.get("balance").toString();

        simpleMailMessage.setTo(email);
        simpleMailMessage.setSubject("E-Wallet Created Successfully!");
        simpleMailMessage.setFrom("ewallet@ewallet.com");
        simpleMailMessage.setText("Welcome " + userId + " to E-Wallet! " +
                "Your wallet has been created with an initial balance of Rs. " + balance + ". " +
                "Start enjoying our services!");

        javaMailSender.send(simpleMailMessage);
    }
}
