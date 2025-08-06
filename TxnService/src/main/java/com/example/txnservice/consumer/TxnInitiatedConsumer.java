package com.example.txnservice.consumer;

import com.example.txnservice.dto.SenderReceiverInfo;
import com.example.txnservice.model.Txn;
import com.example.txnservice.model.TxnStatus;
import com.example.txnservice.repo.TxnRepository;
import com.example.utilities.CommonConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TxnInitiatedConsumer {

    @Autowired
    private TxnRepository txnRepository;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper mapper;

    @KafkaListener(topics = {CommonConstants.TXN_CREATION_TOPIC},
            groupId = "${txn.kafka.groupId}",
            containerFactory = "factory2",
            autoStartup = "true")
    public void txnCreation(SenderReceiverInfo message, Acknowledgment acknowledgment) throws JsonProcessingException {

        try {
            Txn txn = Txn.builder().
                    txnId(UUID.randomUUID().toString()).
                    amount(message.getAmount()).
                    receiverContact(message.getReceiverContact()).
                    senderContact(message.getSenderContact()).
                    msg(message.getMsg()).
                    txnStatus(TxnStatus.INITIATED).
                    build();
            txn = txnRepository.save(txn);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("amount", txn.getAmount());
            jsonObject.put("sender", txn.getSenderContact());
            jsonObject.put("receiver", txn.getReceiverContact());
            jsonObject.put("status", txn.getTxnStatus());
            jsonObject.put("message", txn.getMsg());
            jsonObject.put("txnId", txn.getTxnId());

            kafkaTemplate.send(CommonConstants.TXN_UPDATION_TOPIC, mapper.writeValueAsString(jsonObject));
            acknowledgment.acknowledge();
        } catch (Exception e) {
            System.out.println();
        }
    }
}