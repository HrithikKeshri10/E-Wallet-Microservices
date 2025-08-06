package com.example.userservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder

public class UserTxnDTO {

    private double txnAmount;

    private String message;

    private String receiverContact;
}
