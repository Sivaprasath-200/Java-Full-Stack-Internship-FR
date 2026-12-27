package com.fulfillment.repository;

import com.fulfillment.model.Packing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PackingRepository extends JpaRepository<Packing, Long> {
    Optional<Packing> findByOrderId(Long orderId);
    List<Packing> findAllByOrderByPackingDateDesc();
}
