package com.arasor.repository;

import com.arasor.entity.Offer;
import com.arasor.enums.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findByDemandId(Long demandId);

    List<Offer> findBySellerId(Long sellerId);

    List<Offer> findByDemandIdAndStatus(Long demandId, OfferStatus status);

    long countByDemandId(Long demandId);

    @Query("""
            SELECT DISTINCT o FROM Offer o
            WHERE o.seller.id = :userId OR o.demand.user.id = :userId
            """)
    List<Offer> findOffersInvolvingUser(@Param("userId") Long userId);

    @Query("""
            SELECT o.demand.id, COUNT(o)
            FROM Offer o
            WHERE o.demand.id IN :demandIds
            GROUP BY o.demand.id
            """)
    List<Object[]> countByDemandIds(@Param("demandIds") Collection<Long> demandIds);
}
