package com.example.userservice.dto;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class WalletResponseDTO {

    private String message;
    private String error;
    private Wallet wallet;
}