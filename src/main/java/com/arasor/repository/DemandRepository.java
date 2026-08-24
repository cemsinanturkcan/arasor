package com.arasor.repository;

import com.arasor.entity.Demand;
import com.arasor.enums.DemandStatus;
import com.arasor.enums.DemandType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandRepository extends JpaRepository<Demand, Long> {

    Page<Demand> findByStatusOrderByCreatedAtDesc(DemandStatus status, Pageable pageable);

    Page<Demand> findByCategoryIgnoreCaseAndStatusOrderByCreatedAtDesc(String category, DemandStatus status, Pageable pageable);

    Page<Demand> findByCityIgnoreCaseAndStatusOrderByCreatedAtDesc(String city, DemandStatus status, Pageable pageable);

    Page<Demand> findByTypeAndStatusOrderByCreatedAtDesc(DemandType type, DemandStatus status, Pageable pageable);

    Page<Demand> findByCategoryIgnoreCaseAndCityIgnoreCaseAndStatusOrderByCreatedAtDesc(String category, String city, DemandStatus status, Pageable pageable);

    Page<Demand> findByCategoryIgnoreCaseAndCityIgnoreCaseAndTypeAndStatusOrderByCreatedAtDesc(String category, String city, DemandType type, DemandStatus status, Pageable pageable);
}
