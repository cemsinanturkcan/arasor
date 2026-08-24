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
public class OfferResponse {

    private Long id;

    private Long demandId;

    private Long sellerId;

    private String sellerName;

    private String sellerPhone;

    private BigDecimal price;

    private String description;

    private String imageUrl;

    private OfferStatus status;

    private String contactStatus;

    private String contactTemplate;

    private LocalDateTime createdAt;
}
