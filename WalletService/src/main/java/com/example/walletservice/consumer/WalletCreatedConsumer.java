package com.example.walletservice.consumer;

import com.example.utilities.CommonConstants;
import com.example.walletservice.model.Wallet;
import com.example.walletservice.repository.WalletRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service

public class WalletCreatedConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${user.creation.time.balance}")
    private double balance;

    @Autowired
    private WalletRepo walletRepo;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @KafkaListener(topics = {CommonConstants.USER_CREATION_TOPIC},
            groupId = "${Wallet.group.id}",
            containerFactory = "factory1",
            autoStartup = "true")
    public void walletCreation(String message, Acknowledgment acknowledgment) throws JsonProcessingException {

        try {

            JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
            Integer userId = (Integer) jsonObject.get(CommonConstants.USER_ID);
            String contact = (String) jsonObject.get(CommonConstants.USER_CONTACT);

            Wallet wallet = Wallet.builder().
                    userId(userId).
                    contact(contact).
                    balance(balance).
                    build();

            walletRepo.save(wallet);

            JSONObject object = new JSONObject();
            object.put(CommonConstants.USER_ID, userId);
            object.put(CommonConstants.USER_EMAIL, jsonObject.get(CommonConstants.USER_EMAIL));
            object.put("balance", balance);

            kafkaTemplate.send(CommonConstants.WALLET_CREATION_TOPIC,objectMapper.writeValueAsString(object));

        } catch (Exception e) {
            throw new RuntimeException();
        }

        acknowledgment.acknowledge();
    }
}