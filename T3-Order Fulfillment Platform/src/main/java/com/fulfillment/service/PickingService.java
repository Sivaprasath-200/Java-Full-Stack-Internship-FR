package com.fulfillment.service;

import com.fulfillment.model.*;
import com.fulfillment.repository.*;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.PickingStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PickingService {

    private final PickingListRepository pickingListRepository;
    private final PickingItemRepository pickingItemRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final WarehouseRepository warehouseRepository;

    public List<PickingList> findAll() {
        return pickingListRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<PickingList> findByStatus(PickingStatus status) {
        return pickingListRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<PickingList> findByAssignedUser(Long userId) {
        return pickingListRepository.findByAssignedToIdOrderByCreatedAtDesc(userId);
    }

    public Optional<PickingList> findById(Long id) {
        return pickingListRepository.findById(id);
    }

    public long countByStatus(PickingStatus status) {
        return pickingListRepository.countByStatus(status);
    }

    @Transactional
    public PickingList generatePickingList(Long orderId, Long assignedToUserId, String notes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        Optional<PickingList> existing = pickingListRepository.findByOrderId(orderId);
        if (existing.isPresent()) {
            return existing.get();
        }

        User assignee = assignedToUserId != null
                ? userRepository.findById(assignedToUserId).orElse(null)
                : null;

        PickingList pickingList = PickingList.builder()
                .order(order)
                .assignedTo(assignee)
                .status(assignee != null ? PickingStatus.IN_PROGRESS : PickingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .startedAt(assignee != null ? LocalDateTime.now() : null)
                .notes(notes)
                .build();

        for (OrderItem orderItem : order.getItems()) {
            WarehouseLocation location = warehouseRepository
                    .findFirstByProductSku(orderItem.getProductSku())
                    .orElse(null);

            PickingItem pickingItem = PickingItem.builder()
                    .pickingList(pickingList)
                    .orderItem(orderItem)
                    .warehouseLocation(location)
                    .pickedQuantity(0)
                    .status(PickingStatus.PENDING)
                    .build();
            pickingList.getItems().add(pickingItem);
        }

        order.setStatus(OrderStatus.PICKING);
        orderRepository.save(order);

        return pickingListRepository.save(pickingList);
    }

    @Transactional
    public PickingList assignPicker(Long pickingListId, Long userId) {
        PickingList pickingList = pickingListRepository.findById(pickingListId)
                .orElseThrow(() -> new IllegalArgumentException("Picking list not found: " + pickingListId));
        User picker = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        pickingList.setAssignedTo(picker);
        if (pickingList.getStatus() == PickingStatus.PENDING) {
            pickingList.setStatus(PickingStatus.IN_PROGRESS);
            pickingList.setStartedAt(LocalDateTime.now());
        }
        return pickingListRepository.save(pickingList);
    }

    @Transactional
    public PickingList updatePickedQuantities(Long pickingListId, Map<Long, Integer> pickedQuantities, boolean complete) {
        PickingList pickingList = pickingListRepository.findById(pickingListId)
                .orElseThrow(() -> new IllegalArgumentException("Picking list not found: " + pickingListId));

        if (pickingList.getStartedAt() == null) {
            pickingList.setStartedAt(LocalDateTime.now());
        }

        for (PickingItem item : pickingList.getItems()) {
            Integer qty = pickedQuantities.get(item.getId());
            if (qty != null) {
                item.setPickedQuantity(qty);
                if (qty >= item.getOrderItem().getQuantity()) {
                    item.setStatus(PickingStatus.COMPLETED);
                } else if (qty > 0) {
                    item.setStatus(PickingStatus.IN_PROGRESS);
                }
                pickingItemRepository.save(item);
            }
        }

        if (complete) {
            pickingList.setStatus(PickingStatus.COMPLETED);
            pickingList.setCompletedAt(LocalDateTime.now());
        } else {
            pickingList.setStatus(PickingStatus.IN_PROGRESS);
        }

        return pickingListRepository.save(pickingList);
    }
}
