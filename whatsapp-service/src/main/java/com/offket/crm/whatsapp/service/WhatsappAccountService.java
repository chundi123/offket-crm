package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.WhatsappAccountDto;
import com.offket.crm.whatsapp.model.WhatsappAccount;

import java.util.List;
import java.util.Optional;

public interface WhatsappAccountService {
    List<WhatsappAccountDto> getAllAccounts();
    Optional<WhatsappAccountDto> getAccountById(Long id);
    Optional<WhatsappAccountDto> getAccountByBusinessAccountId(String businessAccountId);
    Optional<WhatsappAccountDto> getAccountByPhoneNumberId(String phoneNumberId);
    WhatsappAccountDto createAccount(WhatsappAccountDto accountDto);
    WhatsappAccountDto updateAccount(Long id, WhatsappAccountDto accountDto);
    void deleteAccount(Long id);
    Optional<WhatsappAccount> getAccountEntityById(Long id);
}