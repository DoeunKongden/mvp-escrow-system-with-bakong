package com.example.bakongkhqrapi.service;

import com.example.bakongkhqrapi.config.BakongConfig;
import kh.gov.nbc.bakong_khqr.BakongKHQR;
import kh.gov.nbc.bakong_khqr.model.*;
import org.springframework.stereotype.Service;

@Service
public class KHQRService {

    private final BakongConfig bakongConfig;

    // We inject the config here so we don't hardcode sensitive info
    public KHQRService(BakongConfig bakongConfig) {
        this.bakongConfig = bakongConfig;
    }

    /**
     * Generates a KHQR for the buyer to deposit money into the Escrow.
     */
    public KHQRResponse<KHQRData> generateEscrowDepositQR(double amount, String contractId) {
// 1. Instantiate IndividualInfo instead of MerchantInfo
        IndividualInfo individualInfo = new IndividualInfo();

        // 2. Set Core Individual Account Settings
        individualInfo.setBakongAccountId(bakongConfig.getEscrowAccountId());

        // Account Information is required for Individual QRs.
        // This is usually the account number or mobile number linked to the Bakong ID.
        // We will use the Escrow Account ID here, but if your bank requires a specific account number, put it here.
        individualInfo.setAccountInformation(bakongConfig.getEscrowAccountId());

        // We map the configured merchant name to the individual's "Account Name"
        individualInfo.setMerchantName(bakongConfig.getMerchantName());
        individualInfo.setAcquiringBank(bakongConfig.getAcquiringBank());

        // 3. Set Dynamic Transaction Details
        individualInfo.setAmount(amount);
        individualInfo.setCurrency(KHQRCurrency.USD); // Ensure currency matches your bank's requirement

        // 4. Tracking & Expiration
        individualInfo.setBillNumber(contractId); // Still used to track the specific contract
        individualInfo.setExpirationTimestamp(4101354327000L); // 60 minutes expiration for dynamic QR

        // 5. Generate using the Individual SDK method
        return BakongKHQR.generateIndividual(individualInfo);
    }


    public KHQRResponse<KHQRData> generateFarmerPayoutQR(double amount, String farmerBakongId, String contractId) {
        IndividualInfo individualInfo = new IndividualInfo();
        
        // 1. Set the destination to the Farmer's Bakong ID
        individualInfo.setBakongAccountId(farmerBakongId);
        individualInfo.setAccountInformation(farmerBakongId); 
        
        // 2. Set the name to help the Admin verify who they are paying
        individualInfo.setMerchantName("Payout-" + contractId); 
        
        // 3. Set the exact payout amount
        individualInfo.setAmount(amount);
        individualInfo.setCurrency(KHQRCurrency.USD); // Or USD
        individualInfo.setBillNumber(contractId);
        individualInfo.setExpirationTimestamp(4101354327000L);
        
        // 4. Generate the QR
        return BakongKHQR.generateIndividual(individualInfo);
    }
}