package com.example.txnservice.consumer;

import com.example.txnservice.model.TxnStatus;
import com.example.txnservice.repo.TxnRepository;
import com.example.utilities.CommonConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;


@Service
public class WalletUpdatedConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TxnRepository txnRepository;

    @KafkaListener(topics = {CommonConstants.WALLET_UPDATED_TOPIC},
            groupId = "${txn.kafka.groupId}",
            containerFactory = "factory1",
            autoStartup = "true")
    public void updateTxnStatus(String message, Acknowledgment acknowledgment) throws JsonProcessingException {

        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);

        String txnId = (String) jsonObject.get("txnId");
        String status = (String) jsonObject.get("status");

        TxnStatus txnStatus;
        if ("success".equals(status)) {
            txnStatus = TxnStatus.SUCCESS;
        } else {
            txnStatus = TxnStatus.FAILURE;
        }

        txnRepository.updateTxnStatus(txnStatus, txnId);
        acknowledgment.acknowledge();
    }
}
