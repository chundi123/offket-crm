package com.offket.crm.whatsapp.service.impl;

import com.offket.crm.whatsapp.dto.WhatsappBroadcastDto;
import com.offket.crm.whatsapp.dto.WhatsappBroadcastRequestDto;
import com.offket.crm.whatsapp.mapper.WhatsappBroadcastMapper;
import com.offket.crm.whatsapp.model.WhatsappAccount;
import com.offket.crm.whatsapp.model.WhatsappBroadcast;
import com.offket.crm.whatsapp.model.WhatsappBroadcastRecipient;
import com.offket.crm.whatsapp.repository.WhatsappAccountRepository;
import com.offket.crm.whatsapp.repository.WhatsappBroadcastRecipientRepository;
import com.offket.crm.whatsapp.repository.WhatsappBroadcastRepository;
import com.offket.crm.whatsapp.service.WhatsappBroadcastService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WhatsappBroadcastServiceImpl implements WhatsappBroadcastService {

    private static final Logger logger = LoggerFactory.getLogger(WhatsappBroadcastServiceImpl.class);

    @Autowired
    private WhatsappBroadcastRepository whatsappBroadcastRepository;

    @Autowired
    private WhatsappBroadcastRecipientRepository whatsappBroadcastRecipientRepository;

    @Autowired
    private WhatsappAccountRepository whatsappAccountRepository;

    @Autowired
    private WhatsappBroadcastMapper whatsappBroadcastMapper;

    @Override
    @Transactional
    public WhatsappBroadcastDto createBroadcast(WhatsappBroadcastRequestDto requestDto) {
        try {
            // Create broadcast entity
            WhatsappBroadcast broadcast = new WhatsappBroadcast();
            broadcast.setName(requestDto.getName());
            broadcast.setMessageContent(requestDto.getMessageContent());
            broadcast.setRecipientFilters(requestDto.getRecipientFilters());
            broadcast.setStatus("DRAFT");
            broadcast.setCreatedBy(requestDto.getCreatedBy());
            broadcast.setUpdatedBy(requestDto.getCreatedBy());

            // Set account
            WhatsappAccount account = whatsappAccountRepository.findById(requestDto.getAccountId())
                    .orElseThrow(() -> new RuntimeException("Account not found"));
            broadcast.setAccount(account);

            // Save broadcast
            broadcast = whatsappBroadcastRepository.save(broadcast);

            // Create recipients if provided
            if (requestDto.getRecipientPhones() != null && !requestDto.getRecipientPhones().isEmpty()) {
                createRecipients(broadcast, requestDto.getRecipientPhones());
                broadcast.setTotalRecipients(requestDto.getRecipientPhones().size());
                broadcast = whatsappBroadcastRepository.save(broadcast);
            }

            logger.info("Created WhatsApp broadcast with ID: {}", broadcast.getId());
            return whatsappBroadcastMapper.toDto(broadcast);
        } catch (Exception e) {
            logger.error("Error creating WhatsApp broadcast: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create broadcast", e);
        }
    }

    @Override
    public WhatsappBroadcastDto getBroadcastById(Long id) {
        WhatsappBroadcast broadcast = whatsappBroadcastRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Broadcast not found with id: " + id));
        return whatsappBroadcastMapper.toDto(broadcast);
    }

    @Override
    public Page<WhatsappBroadcastDto> getBroadcastsByAccount(Long accountId, Pageable pageable) {
        Page<WhatsappBroadcast> broadcasts = whatsappBroadcastRepository.findByAccountIdOrderByCreatedAtDesc(accountId, pageable);
        return broadcasts.map(whatsappBroadcastMapper::toDto);
    }

    @Override
    @Transactional
    public WhatsappBroadcastDto updateBroadcast(Long id, WhatsappBroadcastRequestDto requestDto) {
        try {
            WhatsappBroadcast broadcast = whatsappBroadcastRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Broadcast not found with id: " + id));

            // Update broadcast fields
            broadcast.setName(requestDto.getName());
            broadcast.setMessageContent(requestDto.getMessageContent());
            broadcast.setRecipientFilters(requestDto.getRecipientFilters());
            broadcast.setScheduledTime(requestDto.getScheduledTime());
            broadcast.setUpdatedBy(requestDto.getCreatedBy());

            // Update recipients if provided
            if (requestDto.getRecipientPhones() != null) {
                // Delete existing recipients
                whatsappBroadcastRecipientRepository.deleteByBroadcastId(id);
                
                // Create new recipients
                createRecipients(broadcast, requestDto.getRecipientPhones());
                broadcast.setTotalRecipients(requestDto.getRecipientPhones().size());
            }

            broadcast = whatsappBroadcastRepository.save(broadcast);

            logger.info("Updated WhatsApp broadcast with ID: {}", broadcast.getId());
            return whatsappBroadcastMapper.toDto(broadcast);
        } catch (Exception e) {
            logger.error("Error updating WhatsApp broadcast ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to update broadcast", e);
        }
    }

    @Override
    @Transactional
    public void deleteBroadcast(Long id) {
        try {
            WhatsappBroadcast broadcast = whatsappBroadcastRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Broadcast not found with id: " + id));

            // Delete recipients first
            whatsappBroadcastRecipientRepository.deleteByBroadcastId(id);

            // Delete broadcast
            whatsappBroadcastRepository.deleteById(id);

            logger.info("Deleted WhatsApp broadcast with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error deleting WhatsApp broadcast ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to delete broadcast", e);
        }
    }

    @Override
    @Transactional
    public void scheduleBroadcast(Long id) {
        try {
            WhatsappBroadcast broadcast = whatsappBroadcastRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Broadcast not found with id: " + id));

            if (!"DRAFT".equals(broadcast.getStatus())) {
                throw new RuntimeException("Only draft broadcasts can be scheduled");
            }

            broadcast.setStatus("SCHEDULED");
            broadcast.setUpdatedAt(LocalDateTime.now());
            whatsappBroadcastRepository.save(broadcast);

            logger.info("Scheduled WhatsApp broadcast with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error scheduling WhatsApp broadcast ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to schedule broadcast", e);
        }
    }

    @Override
    @Transactional
    public void cancelBroadcast(Long id) {
        try {
            WhatsappBroadcast broadcast = whatsappBroadcastRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Broadcast not found with id: " + id));

            if (!"SCHEDULED".equals(broadcast.getStatus())) {
                throw new RuntimeException("Only scheduled broadcasts can be cancelled");
            }

            broadcast.setStatus("CANCELLED");
            broadcast.setUpdatedAt(LocalDateTime.now());
            whatsappBroadcastRepository.save(broadcast);

            logger.info("Cancelled WhatsApp broadcast with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error cancelling WhatsApp broadcast ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to cancel broadcast", e);
        }
    }

    @Override
    @Transactional
    public void processScheduledBroadcasts() {
        try {
            List<WhatsappBroadcast> scheduledBroadcasts = whatsappBroadcastRepository
                    .findByStatusAndScheduledTimeBefore("SCHEDULED", LocalDateTime.now());

            for (WhatsappBroadcast broadcast : scheduledBroadcasts) {
                // Update status to SENDING
                broadcast.setStatus("SENDING");
                broadcast.setUpdatedAt(LocalDateTime.now());
                whatsappBroadcastRepository.save(broadcast);

                logger.info("Processing scheduled WhatsApp broadcast ID: {}", broadcast.getId());
                // Actual sending would be handled by a separate process or job
            }
        } catch (Exception e) {
            logger.error("Error processing scheduled WhatsApp broadcasts: {}", e.getMessage(), e);
        }
    }

    @Override
    public List<WhatsappBroadcastDto> getPendingBroadcasts() {
        List<WhatsappBroadcast> pendingBroadcasts = whatsappBroadcastRepository
                .findByStatusAndScheduledTimeBefore("SCHEDULED", LocalDateTime.now());
        return pendingBroadcasts.stream()
                .map(whatsappBroadcastMapper::toDto)
                .collect(Collectors.toList());
    }

    private void createRecipients(WhatsappBroadcast broadcast, List<String> recipientPhones) {
        for (String phone : recipientPhones) {
            WhatsappBroadcastRecipient recipient = new WhatsappBroadcastRecipient();
            recipient.setBroadcast(broadcast);
            recipient.setRecipientPhone(phone);
            recipient.setRecipientWaId(phone); // In real implementation, this would be resolved
            recipient.setStatus("PENDING");
            whatsappBroadcastRecipientRepository.save(recipient);
        }
    }
}