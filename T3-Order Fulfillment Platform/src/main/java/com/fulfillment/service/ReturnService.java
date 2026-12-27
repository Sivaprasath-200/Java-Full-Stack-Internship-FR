package com.fulfillment.service;

import com.fulfillment.model.Order;
import com.fulfillment.model.Return;
import com.fulfillment.repository.OrderRepository;
import com.fulfillment.repository.ReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReturnService {

    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;

    public List<Return> findAll() {
        return returnRepository.findAllByOrderByReturnDateDesc();
    }

    public Optional<Return> findById(Long id) {
        return returnRepository.findById(id);
    }

    @Transactional
    public Return createReturn(Long orderId, String reason, BigDecimal refundAmount, String notes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        Return ret = Return.builder()
                .order(order)
                .returnReason(reason)
                .returnDate(LocalDateTime.now())
                .status("REQUESTED")
                .refundAmount(refundAmount != null ? refundAmount : order.getTotalAmount())
                .notes(notes)
                .build();
        return returnRepository.save(ret);
    }

    @Transactional
    public Return processReturn(Long returnId, String status, BigDecimal refundAmount, String notes) {
        Return ret = returnRepository.findById(returnId)
                .orElseThrow(() -> new IllegalArgumentException("Return not found: " + returnId));
        ret.setStatus(status);
        if (refundAmount != null) {
            ret.setRefundAmount(refundAmount);
        }
        if (notes != null && !notes.isBlank()) {
            ret.setNotes(notes);
        }
        return returnRepository.save(ret);
    }
}
