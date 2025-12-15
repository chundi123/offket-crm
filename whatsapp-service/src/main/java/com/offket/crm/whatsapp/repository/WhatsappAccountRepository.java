package com.offket.crm.whatsapp.repository;

import com.offket.crm.whatsapp.model.WhatsappAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhatsappAccountRepository extends JpaRepository<WhatsappAccount, Long> {
    Optional<WhatsappAccount> findByBusinessAccountId(String businessAccountId);
    Optional<WhatsappAccount> findByPhoneNumberId(String phoneNumberId);
    Optional<WhatsappAccount> findByPhoneNumber(String phoneNumber);
}