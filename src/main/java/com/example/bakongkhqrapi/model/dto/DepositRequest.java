package com.example.bakongkhqrapi.model.dto;

import lombok.Data;

@Data
public class DepositRequest {
    private String buyerId;
    private String farmerId;
    private double amount;
}
