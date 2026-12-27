package com.supplychain.service;

import com.supplychain.model.Inventory;
import com.supplychain.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }

    public Optional<Inventory> findById(Long id) {
        return inventoryRepository.findById(id);
    }

    public Optional<Inventory> findBySku(String sku) {
        return inventoryRepository.findBySku(sku);
    }

    public List<Inventory> findLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }

    @Transactional
    public Inventory save(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public void deleteById(Long id) {
        inventoryRepository.deleteById(id);
    }

    public BigDecimal getTotalInventoryValue() {
        return inventoryRepository.findAll().stream()
                .map(Inventory::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> getInventoryValueByCategory() {
        return inventoryRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Inventory::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Inventory::getTotalValue, BigDecimal::add)
                ));
    }
}
