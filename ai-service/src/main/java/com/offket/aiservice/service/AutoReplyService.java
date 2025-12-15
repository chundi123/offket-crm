package com.offket.aiservice.service;

import com.offket.aiservice.dto.AutoReplyRequest;
import com.offket.aiservice.dto.AutoReplyResponse;

import java.util.List;

public interface AutoReplyService {
    AutoReplyResponse generateAutoReply(AutoReplyRequest request);
    AutoReplyResponse approveAutoReply(Long id);
    AutoReplyResponse rejectAutoReply(Long id);
    List<AutoReplyResponse> getAutoRepliesForTicket(Long ticketId);
}

