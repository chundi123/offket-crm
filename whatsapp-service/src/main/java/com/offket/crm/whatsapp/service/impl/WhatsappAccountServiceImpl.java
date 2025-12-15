package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.WhatsappAccountDto;
import com.offket.crm.whatsapp.mapper.WhatsappAccountMapper;
import com.offket.crm.whatsapp.model.WhatsappAccount;
import com.offket.crm.whatsapp.repository.WhatsappAccountRepository;
import com.offket.crm.whatsapp.service.WhatsappAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WhatsappAccountServiceImpl implements WhatsappAccountService {

    @Autowired
    private WhatsappAccountRepository whatsappAccountRepository;

    @Autowired
    private WhatsappAccountMapper whatsappAccountMapper;

    @Override
    public List<WhatsappAccountDto> getAllAccounts() {
        return whatsappAccountRepository.findAll().stream()
                .map(whatsappAccountMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<WhatsappAccountDto> getAccountById(Long id) {
        return whatsappAccountRepository.findById(id)
                .map(whatsappAccountMapper::toDto);
    }

    @Override
    public Optional<WhatsappAccountDto> getAccountByBusinessAccountId(String businessAccountId) {
        return whatsappAccountRepository.findByBusinessAccountId(businessAccountId)
                .map(whatsappAccountMapper::toDto);
    }

    @Override
    public Optional<WhatsappAccountDto> getAccountByPhoneNumberId(String phoneNumberId) {
        return whatsappAccountRepository.findByPhoneNumberId(phoneNumberId)
                .map(whatsappAccountMapper::toDto);
    }

    @Override
    public WhatsappAccountDto createAccount(WhatsappAccountDto accountDto) {
        WhatsappAccount account = whatsappAccountMapper.toEntity(accountDto);
        WhatsappAccount savedAccount = whatsappAccountRepository.save(account);
        return whatsappAccountMapper.toDto(savedAccount);
    }

    @Override
    public WhatsappAccountDto updateAccount(Long id, WhatsappAccountDto accountDto) {
        Optional<WhatsappAccount> accountOpt = whatsappAccountRepository.findById(id);
        if (accountOpt.isPresent()) {
            WhatsappAccount account = accountOpt.get();
            // Update fields
            account.setBusinessAccountId(accountDto.getBusinessAccountId());
            account.setPhoneNumberId(accountDto.getPhoneNumberId());
            account.setPhoneNumber(accountDto.getPhoneNumber());
            account.setDisplayPhoneNumber(accountDto.getDisplayPhoneNumber());
            account.setVerifiedName(accountDto.getVerifiedName());
            account.setQualityRating(WhatsappAccount.QualityRating.valueOf(accountDto.getQualityRating()));
            account.setBusinessInitiatedConversationEnabled(accountDto.getBusinessInitiatedConversationEnabled());
            account.setCustomerInitiatedConversationEnabled(accountDto.getCustomerInitiatedConversationEnabled());
            account.setReferralConversionEnabled(accountDto.getReferralConversionEnabled());
            account.setStatus(WhatsappAccount.AccountStatus.valueOf(accountDto.getStatus()));
            account.setWebhookVerifyToken(accountDto.getWebhookVerifyToken());
            
            // Only update access token if provided
            if (accountDto.getAccessToken() != null && !accountDto.getAccessToken().isEmpty()) {
                account.setAccessToken(accountDto.getAccessToken());
            }
            
            WhatsappAccount updatedAccount = whatsappAccountRepository.save(account);
            return whatsappAccountMapper.toDto(updatedAccount);
        }
        return null;
    }

    @Override
    public void deleteAccount(Long id) {
        whatsappAccountRepository.deleteById(id);
    }

    @Override
    public Optional<WhatsappAccount> getAccountEntityById(Long id) {
        return whatsappAccountRepository.findById(id);
    }
}