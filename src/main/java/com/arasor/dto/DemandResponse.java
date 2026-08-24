package com.arasor.dto;

import com.arasor.enums.DemandStatus;
import com.arasor.enums.DemandType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandResponse {

    private Long id;

    private Long userId;

    private String userName;

    private String title;

    private String rawText;

    private DemandType type;

    private String category;

    private String city;

    private BigDecimal budgetMin;

    private BigDecimal budgetMax;

    private DemandStatus status;

    private LocalDateTime createdAt;

    private int offerCount;
}
