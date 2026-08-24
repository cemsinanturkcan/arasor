package com.arasor.repository;

import com.arasor.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findByDemandId(Long demandId);

    List<Offer> findBySellerId(Long sellerId);
}
