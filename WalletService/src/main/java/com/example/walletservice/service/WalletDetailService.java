package com.example.walletservice.service;

import com.example.walletservice.dto.WalletResponseDTO;
import com.example.walletservice.model.Wallet;
import com.example.walletservice.repository.WalletRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WalletDetailService {

    @Autowired
    private WalletRepo walletRepo;

    public WalletResponseDTO walletDetails(String contact, String type, Double amount) {

        Wallet wallet = walletRepo.findByContact(contact);
        if (wallet == null) {
            return WalletResponseDTO.builder().
                    error("wallet is not present for sender").
                    wallet(null).
                    message("failed").
                    build();
        }
        if (type.equals("sender")) {
            if (amount != null && wallet.getBalance() < amount) {
                return WalletResponseDTO.builder().
                        error("wallet amount is less than txn amount").
                        wallet(null).
                        message("failed").
                        build();
            }
        }
        return WalletResponseDTO.builder().
                error(null).
                wallet(wallet).
                message("success").
                build();
    }
}

