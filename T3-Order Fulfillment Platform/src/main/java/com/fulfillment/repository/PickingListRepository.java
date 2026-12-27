package com.fulfillment.repository;

import com.fulfillment.model.PickingList;
import com.fulfillment.util.PickingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PickingListRepository extends JpaRepository<PickingList, Long> {
    List<PickingList> findByStatusOrderByCreatedAtDesc(PickingStatus status);
    List<PickingList> findByAssignedToIdOrderByCreatedAtDesc(Long userId);
    List<PickingList> findAllByOrderByCreatedAtDesc();
    Optional<PickingList> findByOrderId(Long orderId);
    long countByStatus(PickingStatus status);
}
