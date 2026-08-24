package com.arasor.dto;

import com.arasor.enums.DemandType;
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
public class DemandCreateRequest {

    @NotNull(message = "Kullanıcı ID boş olamaz")
    private Long userId;

    @NotBlank(message = "Talep metni boş olamaz")
    private String rawText;

    private String title;

    @NotNull(message = "Talep tipi boş olamaz")
    private DemandType type;

    @NotBlank(message = "Kategori boş olamaz")
    private String category;

    private String city;

    private BigDecimal budgetMin;

    private BigDecimal budgetMax;
}
