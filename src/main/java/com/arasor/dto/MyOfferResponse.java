package com.arasor.dto;

import com.arasor.enums.OfferStatus;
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
public class MyOfferResponse {

    private Long id;

    private Long demandId;

    private String demandTitle;

    private BigDecimal price;

    private String description;

    private OfferStatus status;

    private LocalDateTime createdAt;
}
