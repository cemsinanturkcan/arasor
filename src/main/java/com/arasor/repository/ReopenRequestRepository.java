package com.arasor.repository;

import com.arasor.entity.ReopenRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReopenRequestRepository extends JpaRepository<ReopenRequest, Long> {

    Optional<ReopenRequest> findByOfferIdAndStatus(Long offerId, String status);
}
