package com.offket.contactservice.dto;

import com.offket.contactservice.model.ContactStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactDirectoryResponse {

    private List<ContactResponse> contacts;
    private Long totalCount;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer totalPages;
    
    // Summary statistics
    private Long activeCount;
    private Long inactiveCount;
    private Long archivedCount;
    private Long withLeadCount;
    private Long withDealCount;
}

