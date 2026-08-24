package com.arasor.service;

import com.arasor.dto.MyOfferResponse;
import com.arasor.dto.OfferCreateRequest;
import com.arasor.dto.OfferResponse;
import com.arasor.entity.Demand;
import com.arasor.entity.Offer;
import com.arasor.entity.User;
import com.arasor.enums.DemandStatus;
import com.arasor.enums.OfferStatus;
import com.arasor.exception.BadRequestException;
import com.arasor.exception.ResourceNotFoundException;
import com.arasor.repository.DemandRepository;
import com.arasor.repository.OfferRepository;
import com.arasor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final DemandRepository demandRepository;
    private final UserRepository userRepository;
    private final DemandService demandService;

    @Transactional
    public OfferResponse createOffer(OfferCreateRequest request) {
        Demand demand = demandService.getDemandEntity(request.getDemandId());
        User seller = userRepository.findById(request.getSellerId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getSellerId()));

        if (demand.getStatus() != DemandStatus.OPEN) {
            throw new IllegalStateException("Bu talep teklif almaya kapalı: " + demand.getStatus());
        }

        if (demand.getUser().getId().equals(seller.getId())) {
            throw new BadRequestException("Kendi ilanınıza teklif veremezsiniz!");
        }

        Offer offer = Offer.builder()
                .demand(demand)
                .seller(seller)
                .price(request.getPrice())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .status(OfferStatus.PENDING)
                .build();

        return toResponse(offerRepository.save(offer));
    }

    /**
     * Blind bidding: Talebin sahibi tum teklifleri gorur; diger kullanicilar
     * yalnizca kendi verdikleri teklifleri gorebilir. Anonim isteklere bos liste doner.
     */
    @Transactional(readOnly = true)
    public List<OfferResponse> getOffersByDemand(Long demandId, Long currentUserId) {
        Demand demand = demandService.getDemandEntity(demandId);
        List<Offer> offers = offerRepository.findByDemandId(demandId);

        if (currentUserId == null) {
            return List.of();
        }

        boolean isDemandOwner = demand.getUser().getId().equals(currentUserId);
        if (!isDemandOwner) {
            offers = offers.stream()
                    .filter(offer -> offer.getSeller().getId().equals(currentUserId))
                    .toList();
        }

        return offers.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OfferResponse acceptOffer(Long offerId, Long userId) {
        return updateOfferStatus(offerId, OfferStatus.ACCEPTED, userId);
    }

    /**
     * Teklif durumu guncelleme + yetki kontrolleri:
     * - Satici yalnizca KENDI teklifini CANCELLED yapabilir.
     * - Alici (talep sahibi) yalnizca KENDI ilanina gelen teklifi ACCEPTED/REJECTED yapabilir.
     */
    @Transactional
    public OfferResponse updateOfferStatus(Long offerId, OfferStatus newStatus, Long userId) {
        if (userId == null) {
            throw new BadRequestException("Bu işlem için giriş yapmalısınız");
        }
        if (newStatus == null) {
            throw new BadRequestException("Teklif durumu boş olamaz");
        }

        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", offerId));
        Demand demand = offer.getDemand();

        switch (newStatus) {
            case CANCELLED -> {
                if (!offer.getSeller().getId().equals(userId)) {
                    throw new BadRequestException("Sadece teklifin sahibi teklifi geri çekebilir");
                }
                if (offer.getStatus() != OfferStatus.PENDING) {
                    throw new BadRequestException("Yalnızca bekleyen teklif geri çekilebilir: " + offer.getStatus());
                }
                offer.setStatus(OfferStatus.CANCELLED);
                return toResponse(offerRepository.save(offer));
            }
            case ACCEPTED, REJECTED -> {
                if (!demand.getUser().getId().equals(userId)) {
                    throw new BadRequestException("Sadece talebin sahibi teklife karar verebilir");
                }
                if (offer.getStatus() != OfferStatus.PENDING) {
                    throw new BadRequestException("Teklif zaten sonuçlanmış: " + offer.getStatus());
                }
                if (newStatus == OfferStatus.REJECTED) {
                    offer.setStatus(OfferStatus.REJECTED);
                    return toResponse(offerRepository.save(offer));
                }
                return acceptInternal(offer, demand);
            }
            default -> throw new BadRequestException("Geçersiz durum geçişi: " + newStatus);
        }
    }

    private OfferResponse acceptInternal(Offer offer, Demand demand) {
        if (demand.getStatus() != DemandStatus.OPEN) {
            throw new BadRequestException("Talep açık değil, teklif kabul edilemez: " + demand.getStatus());
        }

        offer.setStatus(OfferStatus.ACCEPTED);
        demand.setStatus(DemandStatus.CLOSED);

        List<Offer> otherPendingOffers =
                offerRepository.findByDemandIdAndStatus(demand.getId(), OfferStatus.PENDING).stream()
                        .filter(other -> !other.getId().equals(offer.getId()))
                        .toList();
        otherPendingOffers.forEach(other -> other.setStatus(OfferStatus.REJECTED));

        demandRepository.save(demand);

        // HOOK: Teklif kabul edildi; satıcıya ve reddedilen teklif sahiplerine
        // bildirim gondermek icin event yayinlanacak (orn. OfferAcceptedEvent).
        // Simdilik bilincli olarak birakildi.

        return toResponse(offer);
    }

    /**
     * Kullanicinin satici olarak verdigi tum teklifler.
     */
    @Transactional(readOnly = true)
    public List<MyOfferResponse> getMyOffers(Long userId) {
        if (userId == null) {
            throw new BadRequestException("Bu işlem için giriş yapmalısınız");
        }
        return offerRepository.findBySellerId(userId).stream()
                .map(this::toMyOfferResponse)
                .sorted(Comparator.comparing(MyOfferResponse::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private OfferResponse toResponse(Offer offer) {
        User seller = offer.getSeller();
        return OfferResponse.builder()
                .id(offer.getId())
                .demandId(offer.getDemand().getId())
                .sellerId(seller.getId())
                .sellerName(seller.getName())
                .sellerPhone(seller.getPhone())
                .price(offer.getPrice())
                .description(offer.getDescription())
                .imageUrl(offer.getImageUrl())
                .status(offer.getStatus())
                .createdAt(offer.getCreatedAt())
                .build();
    }

    private MyOfferResponse toMyOfferResponse(Offer offer) {
        return MyOfferResponse.builder()
                .id(offer.getId())
                .demandId(offer.getDemand().getId())
                .demandTitle(offer.getDemand().getTitle() != null
                        ? offer.getDemand().getTitle()
                        : "Başlıksız Talep #" + offer.getDemand().getId())
                .price(offer.getPrice())
                .description(offer.getDescription())
                .status(offer.getStatus())
                .createdAt(offer.getCreatedAt())
                .build();
    }
}
