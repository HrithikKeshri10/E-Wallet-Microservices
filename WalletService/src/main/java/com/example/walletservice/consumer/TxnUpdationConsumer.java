package com.example.walletservice.consumer;

import com.example.utilities.CommonConstants;
import com.example.walletservice.repository.WalletRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class TxnUpdationConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WalletRepo walletRepo;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @KafkaListener(topics = {CommonConstants.TXN_UPDATION_TOPIC},
            groupId = "${Wallet.group.id}",
            containerFactory = "factory1",
            autoStartup = "true")
    @Transactional
    public void walletCreation(String message, Acknowledgment acknowledgment) throws JsonProcessingException {

        JSONObject object = objectMapper.readValue(message, JSONObject.class);

        String sender = (String) object.get("sender");
        String receiver = (String) object.get("receiver");
        String txnId = (String) object.get("txnId");
        Double amount = (Double) object.get("amount");


        walletRepo.updateWallet(receiver, amount);
        walletRepo.updateWallet(sender, -amount);

        JSONObject object1 = new JSONObject();
        object1.put("message", "wallet updated");
        object1.put("status", "success");
        object1.put("txnId", txnId);
        kafkaTemplate.send(CommonConstants.WALLET_UPDATED_TOPIC, objectMapper.writeValueAsString(object1));
        acknowledgment.acknowledge();
    }
}
