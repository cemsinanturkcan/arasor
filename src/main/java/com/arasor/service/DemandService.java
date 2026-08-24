package com.arasor.service;

import com.arasor.dto.DemandCreateRequest;
import com.arasor.dto.DemandResponse;
import com.arasor.entity.Demand;
import com.arasor.entity.User;
import com.arasor.enums.DemandStatus;
import com.arasor.enums.DemandType;
import com.arasor.exception.BadRequestException;
import com.arasor.exception.ResourceNotFoundException;
import com.arasor.repository.DemandRepository;
import com.arasor.repository.OfferRepository;
import com.arasor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DemandService {

    private final DemandRepository demandRepository;
    private final UserRepository userRepository;
    private final OfferRepository offerRepository;

    @Transactional
    public DemandResponse createDemand(DemandCreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        Demand demand = Demand.builder()
                .user(user)
                .title(request.getTitle())
                .rawText(request.getRawText())
                .type(request.getType())
                .category(request.getCategory())
                .city(request.getCity())
                .budgetMin(request.getBudgetMin())
                .budgetMax(request.getBudgetMax())
                .status(DemandStatus.OPEN)
                .build();

        Demand saved = demandRepository.save(demand);

        // HOOK: Yeni talep olusturuldu; burada kategori/sehir abonelerine bildirim
        // tetiklemek icin event yayinlanacak (orn. ApplicationEventPublisher ile
        // DemandCreatedEvent). Simdilik bilincli olarak birakildi.

        return toResponse(saved, 0);
    }

    @Transactional(readOnly = true)
    public Page<DemandResponse> getDemands(String keyword, String category, String city,
                                           DemandType type, DemandStatus status,
                                           Pageable pageable) {
        String normalizedKeyword = normalize(keyword);
        String normalizedCategory = normalize(category);
        String normalizedCity = normalize(city);

        Page<Demand> page = (normalizedKeyword == null && normalizedCategory == null
                && normalizedCity == null && type == null && status == null)
                ? demandRepository.findAllByOrderByCreatedAtDesc(pageable)
                : demandRepository.search(normalizedKeyword, normalizedCategory, normalizedCity, type, status, pageable);

        Map<Long, Long> counts = countOffersByDemandIds(page.getContent());
        return page.map(demand -> toResponse(demand,
                counts.getOrDefault(demand.getId(), 0L).intValue()));
    }

    /**
     * Giris yapmis kullanicinin actigi tum talepler (Taleplerim sekmesi).
     */
    @Transactional(readOnly = true)
    public List<DemandResponse> getDemandsByUser(Long userId) {
        if (userId == null) {
            throw new BadRequestException("Bu işlem için giriş yapmalısınız");
        }
        List<Demand> demands = demandRepository.findByUserIdOrderByCreatedAtDesc(userId);
        Map<Long, Long> counts = countOffersByDemandIds(demands);
        return demands.stream()
                .map(demand -> toResponse(demand, counts.getOrDefault(demand.getId(), 0L).intValue()))
                .toList();
    }

    /**
     * Herkese acik vitrin: kullanicinin acik (OPEN) arama talepleri.
     */
    @Transactional(readOnly = true)
    public List<DemandResponse> getOpenDemandsByUser(Long userId) {
        List<Demand> demands = demandRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, DemandStatus.OPEN);
        Map<Long, Long> counts = countOffersByDemandIds(demands);
        return demands.stream()
                .map(demand -> toResponse(demand, counts.getOrDefault(demand.getId(), 0L).intValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public DemandResponse getDemandById(Long id) {
        Demand demand = getDemandEntity(id);
        long offerCount = offerRepository.countByDemandId(id);
        return toResponse(demand, (int) offerCount);
    }

    @Transactional
    public DemandResponse closeDemand(Long id, Long userId) {
        if (userId == null) {
            throw new BadRequestException("Kullanıcı ID boş olamaz");
        }

        Demand demand = getDemandEntity(id);

        if (!demand.getUser().getId().equals(userId)) {
            throw new BadRequestException("Sadece talebi açan kullanıcı talebi kapatabilir");
        }

        if (demand.getStatus() != DemandStatus.OPEN) {
            throw new BadRequestException("Talep zaten açık değil: " + demand.getStatus());
        }

        demand.setStatus(DemandStatus.CLOSED);
        Demand saved = demandRepository.save(demand);
        return toResponse(saved, (int) offerRepository.countByDemandId(id));
    }

    public Demand getDemandEntity(Long id) {
        return demandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demand", id));
    }

    private Map<Long, Long> countOffersByDemandIds(List<Demand> demands) {
        Map<Long, Long> counts = new HashMap<>();
        if (demands.isEmpty()) {
            return counts;
        }
        List<Long> ids = demands.stream().map(Demand::getId).toList();
        for (Object[] row : offerRepository.countByDemandIds(ids)) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private DemandResponse toResponse(Demand demand, int offerCount) {
        return DemandResponse.builder()
                .id(demand.getId())
                .userId(demand.getUser().getId())
                .userName(demand.getUser().getName())
                .title(demand.getTitle())
                .rawText(demand.getRawText())
                .type(demand.getType())
                .category(demand.getCategory())
                .city(demand.getCity())
                .budgetMin(demand.getBudgetMin())
                .budgetMax(demand.getBudgetMax())
                .status(demand.getStatus())
                .createdAt(demand.getCreatedAt())
                .offerCount(offerCount)
                .build();
    }
}
