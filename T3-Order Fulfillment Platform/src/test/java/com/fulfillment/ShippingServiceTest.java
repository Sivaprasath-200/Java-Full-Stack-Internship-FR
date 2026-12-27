package com.fulfillment;

import com.fulfillment.config.AppConfig;
import com.fulfillment.dto.ShippingDto;
import com.fulfillment.model.Order;
import com.fulfillment.model.Shipment;
import com.fulfillment.repository.*;
import com.fulfillment.service.ShippingService;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.ShippingStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShippingServiceTest {

    @Mock private ShipmentRepository shipmentRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private PackingRepository packingRepository;
    @Mock private ShippingLabelRepository shippingLabelRepository;
    @Mock private TrackingRepository trackingRepository;
    @Mock private AppConfig appConfig;

    @InjectMocks
    private ShippingService shippingService;

    @Test
    void createShipment_generatesTrackingNumberAndUpdatesOrder() {
        Order order = Order.builder().id(1L).orderNumber("ORD-1").status(OrderStatus.PACKED).build();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(packingRepository.findByOrderId(1L)).thenReturn(Optional.empty());
        when(appConfig.getShippingPrefix()).thenReturn("SH-");
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(inv -> {
            Shipment s = inv.getArgument(0);
            s.setId(100L);
            return s;
        });

        ShippingDto dto = ShippingDto.builder().orderId(1L).carrier("UPS").build();
        Shipment created = shippingService.createShipment(dto);

        assertTrue(created.getTrackingNumber().startsWith("SH-"));
        assertEquals(ShippingStatus.LABEL_CREATED, created.getStatus());
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
    }
}
