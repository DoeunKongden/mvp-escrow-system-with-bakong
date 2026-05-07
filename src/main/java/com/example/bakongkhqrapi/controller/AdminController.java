package com.example.bakongkhqrapi.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bakongkhqrapi.service.EscrowService;
import com.example.bakongkhqrapi.service.KHQRService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final EscrowService escrowService;
    private final KHQRService khqrService;

    public AdminController(EscrowService escrowService, KHQRService khqrService) {
        this.escrowService = escrowService;
        this.khqrService = khqrService;
    }

    @GetMapping("/payout-qr/{contractId}")
    public ResponseEntity<Map<String, String>> getPayoutQR(@PathVariable String contractId) {
        String qrString = escrowService.getFarmerPayoutQR(contractId, khqrService);

        if (qrString != null) {
            Map<String, String> response = new HashMap<>();
            response.put("qrString", qrString);
            response.put("message", "Scan this with your Bank App to pay the farmer.");
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Contract not found or not ready for payout."));
    }

    @PostMapping("/mark-released/{contractId}")
    public ResponseEntity<String> confirmManualPayout(@PathVariable String contractId) {
        boolean success = escrowService.markContractAsReleased(contractId);

        if (success) {
            return ResponseEntity.ok("Success! Contract is now closed and RELEASED.");
        }
        return ResponseEntity.badRequest().body("Failed to mark as released. Check contract status.");
    }
}
