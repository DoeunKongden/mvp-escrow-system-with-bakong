package com.example.bakongkhqrapi.controller;

import com.example.bakongkhqrapi.model.dto.DepositRequest;
import com.example.bakongkhqrapi.model.dto.DepositResponse;
import com.example.bakongkhqrapi.model.entity.EscrowTransaction;
import com.example.bakongkhqrapi.model.enums.EscrowStatus;
import com.example.bakongkhqrapi.service.BakongApiClient;
import com.example.bakongkhqrapi.service.EscrowService;
import com.example.bakongkhqrapi.service.KHQRService;
import kh.gov.nbc.bakong_khqr.model.KHQRData;
import kh.gov.nbc.bakong_khqr.model.KHQRResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/escrow")
public class EscrowController {

    private final EscrowService escrowService;
    private final KHQRService khqrService;
    private final BakongApiClient bakongApiClient;

    public EscrowController(KHQRService khqrService, EscrowService escrowService, BakongApiClient bakongApiClient) {
        this.khqrService = khqrService;
        this.escrowService = escrowService;
        this.bakongApiClient = bakongApiClient;
    }

    @PostMapping("/deposit")
    public ResponseEntity<DepositResponse> initiateDeposit(@RequestBody DepositRequest request) {

        // 1. Generate a unique contract ID for tracking (e.g., "CONTRACT_a1b2c3d4")
        String contractId = "CONTRACT_" + UUID.randomUUID().toString().substring(0, 8);

        // 2. Generate the KHQR Code using the Bakong SDK
        KHQRResponse<KHQRData> response = khqrService.generateEscrowDepositQR(request.getAmount(), contractId);

        // Code 0 means the Bakong SDK successfully generated the QR
        if (response.getKHQRStatus().getCode() == 0) {

            // Extract the necessary data from the Bakong response
            String qrString = response.getData().getQr();
            String md5Hash = response.getData().getMd5();

            // 3. Save the transaction to the database as PENDING
            escrowService.createPendingTransaction(
                    contractId,
                    request.getBuyerId(),
                    request.getFarmerId(),
                    request.getAmount(),
                    qrString,
                    md5Hash);

            // 4. Return the clean DTO back to the frontend/mobile app
            DepositResponse depositResponse = new DepositResponse(contractId, qrString, EscrowStatus.PENDING);
            return ResponseEntity.ok(depositResponse);

        } else {
            // If the SDK fails (e.g., invalid merchant data), return a 500 server error
            System.err.println("Bakong SDK Error: " + response.getKHQRStatus().getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/status/{contractId}")
    public ResponseEntity<EscrowStatus> checkStatus(@PathVariable String contractId) {

        Optional<EscrowTransaction> txOpt = escrowService.getTransactionByContractId(contractId);

        if (txOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        EscrowTransaction tx = txOpt.get();

        // If it is already funded or released, just return the status instantly.
        // This prevents us from spamming the Bakong API for completed contracts!
        if (tx.getStatus() != EscrowStatus.PENDING) {
            return ResponseEntity.ok(tx.getStatus());
        }

        // If it IS pending, let's actively check with Bakong
        String actualPayerId = bakongApiClient.verifyTransactionWithBakong(tx.getMd5Hash());

        if (actualPayerId != null) {
            // Bakong says they paid! Update our database immediately.
            escrowService.confirmPaymentReceived(tx.getMd5Hash(), actualPayerId);

            // Return the new FUNDED status to the frontend
            return ResponseEntity.ok(EscrowStatus.FUNDED);
        }

        // Still pending on Bakong's side
        return ResponseEntity.ok(EscrowStatus.PENDING);
    }
}
