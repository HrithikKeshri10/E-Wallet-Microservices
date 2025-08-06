package com.example.userservice.userController;

import com.example.userservice.dto.SenderReceiverInfo;
import com.example.userservice.dto.UserTxnDTO;
import com.example.userservice.dto.WalletResponseDTO;
import com.example.userservice.model.Users;
import com.example.utilities.CommonConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class UserValidationBeforeTxn {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private KafkaTemplate<String, SenderReceiverInfo> kafkaTemplate;

    @PostMapping("/start-txn")
    public String validateUserBeforeStartTxn(@RequestBody UserTxnDTO userTxnDTO,
                                             @AuthenticationPrincipal Users user) {

        WalletResponseDTO senderDTO  = restTemplate.exchange("http://localhost:7778/walletDetails?contact=" + user.getPhoneNo() +"&type=sender&amount=" +userTxnDTO.getTxnAmount(),
                HttpMethod.GET, null,  WalletResponseDTO.class).getBody();

        WalletResponseDTO  receiverDTO  = restTemplate.exchange("http://localhost:7778/walletDetails?contact=" + userTxnDTO.getReceiverContact() +"&type=receiver",
                HttpMethod.GET, null,  WalletResponseDTO.class).getBody();


        if (!receiverDTO.getMessage().equalsIgnoreCase("success")) {
            return receiverDTO.getError();
        }
        if (!senderDTO.getMessage().equalsIgnoreCase("success")) {
            return senderDTO.getError();
        }

        SenderReceiverInfo info = SenderReceiverInfo.builder().
                senderContact(user.getPhoneNo()).
                receiverContact(userTxnDTO.getReceiverContact()).
                msg(userTxnDTO.getMessage()).
                amount(userTxnDTO.getTxnAmount()).
                build();
        kafkaTemplate.send(CommonConstants.TXN_CREATION_TOPIC, info);

        return "txn has been started, you will be notified once transaction is done";
    }
}