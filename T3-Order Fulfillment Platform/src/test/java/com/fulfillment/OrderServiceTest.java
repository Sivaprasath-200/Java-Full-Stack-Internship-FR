package com.fulfillment;

import com.fulfillment.config.AppConfig;
import com.fulfillment.dto.OrderDto;
import com.fulfillment.model.Order;
import com.fulfillment.repository.OrderRepository;
import com.fulfillment.service.OrderService;
import com.fulfillment.util.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private AppConfig appConfig;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_calculatesTotalAndSaves() {
        when(appConfig.getOrderPrefix()).thenReturn("ORD-");
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto dto = OrderDto.builder()
                .customerName("Alice")
                .customerEmail("alice@example.com")
                .shippingAddress("123 Test St")
                .items(List.of(OrderDto.OrderItemDto.builder()
                        .productName("Headphones")
                        .productSku("WH-001")
                        .quantity(2)
                        .unitPrice(new BigDecimal("50.00"))
                        .build()))
                .build();

        Order created = orderService.createOrder(dto);
        assertNotNull(created.getOrderNumber());
        assertEquals(new BigDecimal("100.00"), created.getTotalAmount());
        assertEquals(OrderStatus.PENDING, created.getStatus());
    }

    @Test
    void updateStatus_updatesOrderStatus() {
        Order order = Order.builder().id(1L).orderNumber("ORD-2024-001").status(OrderStatus.PENDING).build();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.updateStatus(1L, OrderStatus.PACKED);
        assertEquals(OrderStatus.PACKED, updated.getStatus());
    }
}
