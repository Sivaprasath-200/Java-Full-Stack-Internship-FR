package com.fulfillment.service;

import com.fulfillment.dto.WarehouseDto;
import com.fulfillment.model.WarehouseLocation;
import com.fulfillment.model.WarehouseZone;
import com.fulfillment.repository.WarehouseRepository;
import com.fulfillment.repository.WarehouseZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseZoneRepository warehouseZoneRepository;

    public List<WarehouseLocation> findAllLocations() {
        return warehouseRepository.findAll();
    }

    public List<WarehouseLocation> findByZone(String zone) {
        return warehouseRepository.findByZone(zone);
    }

    public Optional<WarehouseLocation> findLocationById(Long id) {
        return warehouseRepository.findById(id);
    }

    @Transactional
    public WarehouseLocation saveLocation(WarehouseDto dto) {
        WarehouseLocation loc = dto.getId() != null
                ? warehouseRepository.findById(dto.getId()).orElse(new WarehouseLocation())
                : new WarehouseLocation();
        loc.setZone(dto.getZone());
        loc.setAisle(dto.getAisle());
        loc.setShelf(dto.getShelf());
        loc.setBin(dto.getBin());
        loc.setProductSku(dto.getProductSku());
        loc.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);
        loc.setMaxCapacity(dto.getMaxCapacity() != null ? dto.getMaxCapacity() : 100);
        return warehouseRepository.save(loc);
    }

    @Transactional
    public void deleteLocation(Long id) {
        warehouseRepository.deleteById(id);
    }

    public List<WarehouseZone> findAllZones() {
        return warehouseZoneRepository.findAll();
    }

    @Transactional
    public WarehouseZone saveZone(WarehouseZone zone) {
        return warehouseZoneRepository.save(zone);
    }
}
