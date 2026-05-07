package com.example.bakongkhqrapi.service;

import com.example.bakongkhqrapi.model.entity.EscrowTransaction;
import com.example.bakongkhqrapi.model.enums.EscrowStatus;
import com.example.bakongkhqrapi.repository.EscrowRepository;

import kh.gov.nbc.bakong_khqr.model.KHQRData;
import kh.gov.nbc.bakong_khqr.model.KHQRResponse;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.classfile.ClassFile.Option;
import java.util.Optional;

@Getter
@Service
public class EscrowService {

    public final EscrowRepository escrowRepository;

    public EscrowService(EscrowRepository escrowRepository) {
        this.escrowRepository = escrowRepository;
    }

    /**
     * Saves a new contract to the database with a PENDING status.
     * This is called right after the KHQR is generated.
     */
    @Transactional
    public EscrowTransaction createPendingTransaction(
            String contractId, String buyerId, String farmerId,
            double amount, String qrString, String md5Hash) {

        EscrowTransaction transaction = new EscrowTransaction();
        transaction.setContractId(contractId);
        transaction.setBuyerId(buyerId);
        transaction.setFarmerId(farmerId);
        transaction.setAmount(amount);
        transaction.setQrString(qrString);
        transaction.setMd5Hash(md5Hash);

        // Start as pending until the bank confirms payment
        transaction.setStatus(EscrowStatus.PENDING);

        return escrowRepository.save(transaction);
    }

    /**
     * Called by the Bank Webhook when money actually hits the escrow account.
     * We look up the transaction by MD5 and mark it FUNDED.
     */
    @Transactional
    public boolean confirmPaymentReceived(String md5Hash, String actualPayerAccountId) {
        Optional<EscrowTransaction> txOpt = escrowRepository.findByMd5Hash(md5Hash);

        if (txOpt.isPresent()) {
            EscrowTransaction tx = txOpt.get();

            if (tx.getStatus() == EscrowStatus.PENDING) {
                tx.setStatus(EscrowStatus.FUNDED);

                // Override the buyerId with the confirmed Bakong ID that actually sent the
                // money
                tx.setBuyerId(actualPayerAccountId);

                escrowRepository.save(tx);
                System.out
                        .println("Contract " + tx.getContractId() + " successfully FUNDED by " + actualPayerAccountId);
                return true;
            }
        }
        return false;
    }

    public String getFarmerPayoutQR(String contractId, KHQRService khqrService) {
        Optional<EscrowTransaction> txOpt = escrowRepository.findByContractId(contractId);

        if (txOpt.isPresent()) {
            EscrowTransaction tx = txOpt.get();


            // Security Check: Make sure the money is actually in Escrow!
            if (tx.getStatus() == EscrowStatus.FUNDED) {
                // Generate the QR for the exact amount to the farmer
                KHQRResponse<KHQRData> response = khqrService.generateFarmerPayoutQR(tx.getAmount(), tx.getFarmerId(),
                        contractId);

                System.out.println("KHQR Response " + response.toString());           
                if (response.getKHQRStatus().getCode() == 0) {
                    return response.getData().getQr(); // Return the raw QR string
                }
            }
        }
        return null; // Failed or not funded
    }

    // Marking the contract as Release service logic
    @Transactional
    public boolean markContractAsReleased(String contractId) {
        Optional<EscrowTransaction> txOpt = escrowRepository.findByContractId(contractId);

        if (txOpt.isPresent()) {
            EscrowTransaction tx = txOpt.get();

            // Only release if it was funded
            if (tx.getStatus() == EscrowStatus.FUNDED) {
                tx.setStatus(EscrowStatus.RELEASED);
                escrowRepository.save(tx);
                System.out.println("Contract " + contractId + " manually marked as RELEASED by Admin.");
                return true;
            }
        }
        return false;
    }

    public Optional<EscrowTransaction> getTransactionByContractId(String contractId) {

        Optional<EscrowTransaction> txtOtp = escrowRepository.findByContractId(contractId);
        return txtOtp;
    }
}