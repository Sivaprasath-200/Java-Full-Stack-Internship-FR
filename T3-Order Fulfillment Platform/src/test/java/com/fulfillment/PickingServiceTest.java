package com.fulfillment;

import com.fulfillment.model.Order;
import com.fulfillment.model.OrderItem;
import com.fulfillment.model.PickingList;
import com.fulfillment.repository.*;
import com.fulfillment.service.PickingService;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.PickingStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PickingServiceTest {

    @Mock private PickingListRepository pickingListRepository;
    @Mock private PickingItemRepository pickingItemRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;
    @Mock private WarehouseRepository warehouseRepository;

    @InjectMocks
    private PickingService pickingService;

    @Test
    void generatePickingList_createsPickingListAndUpdatesOrderStatus() {
        OrderItem item = OrderItem.builder().id(10L).productSku("WH-001").quantity(2).build();
        Order order = Order.builder().id(1L).orderNumber("ORD-1").status(OrderStatus.PENDING).items(List.of(item)).build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(pickingListRepository.findByOrderId(1L)).thenReturn(Optional.empty());
        when(warehouseRepository.findFirstByProductSku("WH-001")).thenReturn(Optional.empty());
        when(pickingListRepository.save(any(PickingList.class))).thenAnswer(inv -> inv.getArgument(0));

        PickingList pl = pickingService.generatePickingList(1L, null, "Test pick");
        assertEquals(PickingStatus.PENDING, pl.getStatus());
        assertEquals(1, pl.getItems().size());
        assertEquals(OrderStatus.PICKING, order.getStatus());
    }
}
