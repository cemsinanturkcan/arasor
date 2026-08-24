package com.arasor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferCreateRequest {

    @NotNull(message = "Talep ID boş olamaz")
    private Long demandId;

    @NotNull(message = "Satıcı ID boş olamaz")
    private Long sellerId;

    @NotNull(message = "Fiyat boş olamaz")
    private BigDecimal price;

    @NotBlank(message = "Açıklama boş olamaz")
    private String description;

    @NotBlank(message = "Hızlı temas şablonu seçmelisiniz")
    private String contactTemplate;

    private String imageUrl;
}
