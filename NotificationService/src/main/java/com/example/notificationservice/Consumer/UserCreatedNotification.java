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
public class UserCreatedNotification {

    @Autowired
    private SimpleMailMessage simpleMailMessage;

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = {CommonConstants.USER_CREATION_TOPIC}, groupId = "${notification.kafka.groupId}")
    public void sendNotification(String message) throws JsonProcessingException {

        JSONObject object = objectMapper.readValue(message, JSONObject.class);
        String name = (String) object.get(CommonConstants.USER_NAME);
        System.out.println("name = " + name);
        String email = (String) object.get(CommonConstants.USER_EMAIL);

        simpleMailMessage.setTo(email);
        simpleMailMessage.setSubject("E-Wallet user created !!!");
        simpleMailMessage.setFrom("ewallet@ewallet.com");
        simpleMailMessage.setText("Welcome "+ name + " to Ewallet. " +
                "User has been Created, wallet will created in while.");
        javaMailSender.send(simpleMailMessage);
    }
}
