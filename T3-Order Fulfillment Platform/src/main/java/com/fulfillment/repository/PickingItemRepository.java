package com.fulfillment.repository;

import com.fulfillment.model.PickingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PickingItemRepository extends JpaRepository<PickingItem, Long> {
    List<PickingItem> findByPickingListId(Long pickingListId);
}
