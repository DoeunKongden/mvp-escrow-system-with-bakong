package com.example.bakongkhqrapi.model.dto;

import com.example.bakongkhqrapi.model.enums.EscrowStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class DepositResponse {
    private String contractId;
    private String qrString;
    private EscrowStatus status;
}
