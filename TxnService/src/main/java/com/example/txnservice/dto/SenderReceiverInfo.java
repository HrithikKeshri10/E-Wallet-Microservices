package com.example.txnservice.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder

public class SenderReceiverInfo {
    private String senderContact;
    private String receiverContact;
    private String msg;
    private double amount;
}
