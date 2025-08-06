package com.example.walletservice.dto;

import com.example.walletservice.model.Wallet;
import lombok.*;

import java.io.Serializable;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class WalletResponseDTO implements Serializable {

    private String message;
    private String error;
    private Wallet wallet;
}