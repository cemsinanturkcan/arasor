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
public class ConversationResponse {

    private Long offerId;

    private Long demandId;

    private String demandTitle;

    private Long otherPartyId;

    private String otherPartyName;

    private String otherPartyPhone;

    /**
     * Giris yapan kullanicinin bu teklifteki rolu: BUYER (talep sahibi) veya SELLER.
     */
    private String myRole;

    private OfferStatus offerStatus;

    private boolean archived;

    /**
     * Ilk temas istegi durumu: PENDING | APPROVED | REJECTED.
     */
    private String contactStatus;

    private String contactTemplate;

    private BigDecimal price;

    /**
     * Yeniden iletisim isteği durumu:
     * - pending=true ve byMe=false -> karsi taraftan gelen isteği onaylamamiz bekleniyor
     * - pending=true ve byMe=true  -> gonderdigimiz istek yanit bekliyor
     */
    private boolean reopenRequestPending;

    private boolean reopenRequestByMe;

    private String lastMessage;

    private LocalDateTime lastMessageTime;
}
