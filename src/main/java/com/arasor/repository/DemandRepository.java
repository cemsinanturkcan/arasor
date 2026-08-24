package com.arasor.repository;

import com.arasor.entity.Demand;
import com.arasor.enums.DemandStatus;
import com.arasor.enums.DemandType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DemandRepository extends JpaRepository<Demand, Long> {

    Page<Demand> findByStatusOrderByCreatedAtDesc(DemandStatus status, Pageable pageable);

    Page<Demand> findByCategoryIgnoreCaseAndStatusOrderByCreatedAtDesc(String category, DemandStatus status, Pageable pageable);

    Page<Demand> findByCityIgnoreCaseAndStatusOrderByCreatedAtDesc(String city, DemandStatus status, Pageable pageable);

    Page<Demand> findByTypeAndStatusOrderByCreatedAtDesc(DemandType type, DemandStatus status, Pageable pageable);

    Page<Demand> findByCategoryIgnoreCaseAndCityIgnoreCaseAndStatusOrderByCreatedAtDesc(String category, String city, DemandStatus status, Pageable pageable);

    Page<Demand> findByCategoryIgnoreCaseAndCityIgnoreCaseAndTypeAndStatusOrderByCreatedAtDesc(String category, String city, DemandType type, DemandStatus status, Pageable pageable);

    Page<Demand> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("""
            SELECT d FROM Demand d
            WHERE (:category IS NULL OR LOWER(d.category) = LOWER(CAST(:category AS string)))
              AND (:city IS NULL OR LOWER(d.city) = LOWER(CAST(:city AS string)))
              AND (:type IS NULL OR d.type = :type)
              AND (:status IS NULL OR d.status = :status)
            ORDER BY d.createdAt DESC
            """)
    Page<Demand> search(@Param("category") String category,
                        @Param("city") String city,
                        @Param("type") DemandType type,
                        @Param("status") DemandStatus status,
                        Pageable pageable);
}
