package com.supplychain;

import com.supplychain.model.Forecast;
import com.supplychain.model.Inventory;
import com.supplychain.repository.ForecastRepository;
import com.supplychain.service.ForecastService;
import com.supplychain.util.ForecastConfidence;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ForecastServiceTest {

    @Mock
    private ForecastRepository forecastRepository;

    @InjectMocks
    private ForecastService forecastService;

    @Test
    void testAverageForecastAccuracy() {
        Inventory inv = new Inventory();
        inv.setId(1L);
        inv.setProductName("Wireless Hub Pro");
        inv.setSku("WH-001");

        Forecast f1 = new Forecast(1L, inv, "Dec 2024", 100, ForecastConfidence.HIGH, 90);
        when(forecastRepository.findAll()).thenReturn(List.of(f1));

        BigDecimal accuracy = forecastService.getAverageForecastAccuracy();
        assertEquals(BigDecimal.valueOf(90.0), accuracy);
    }
}
