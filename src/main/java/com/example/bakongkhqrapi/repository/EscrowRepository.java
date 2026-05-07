package com.example.bakongkhqrapi.repository;

import com.example.bakongkhqrapi.model.entity.EscrowTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EscrowRepository extends JpaRepository<EscrowTransaction, Long> {
    // Find a contract by its unique Contract ID
    Optional<EscrowTransaction> findByContractId(String contractId);

    // Find the exact transaction based on the Bakong KHQR MD5 hash
    Optional<EscrowTransaction> findByMd5Hash(String md5Hash);
}
