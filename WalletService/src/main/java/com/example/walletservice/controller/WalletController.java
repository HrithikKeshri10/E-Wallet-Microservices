package com.example.walletservice.controller;

import com.example.walletservice.dto.WalletResponseDTO;
import com.example.walletservice.service.WalletDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class WalletController {

    @Autowired
    private WalletDetailService walletDetailService;

    @GetMapping("/walletDetails")
    public ResponseEntity<WalletResponseDTO> walletDetails(@RequestParam("contact") String contact,
                                                           @RequestParam("type") String type,
                                                           @RequestParam(value = "amount", required = false) Double amount) {
        WalletResponseDTO walletDTO =  walletDetailService.walletDetails(contact, type, amount);
        ResponseEntity<WalletResponseDTO> response = new ResponseEntity<>(walletDTO, HttpStatus.OK);
        return response;
    }
}
