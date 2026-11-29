package com.ecommerce.inventory_service.service.impl;

import com.ecommerce.inventory_service.dto.InventoryRequestDTO;
import com.ecommerce.inventory_service.dto.InventoryResponseDTO;
import com.ecommerce.inventory_service.exception.ResourceAlreadyExistsException;
import com.ecommerce.inventory_service.exception.ResourceNotAvailableException;
import com.ecommerce.inventory_service.exception.ResourceNotFoundException;
import com.ecommerce.inventory_service.mapper.InventoryMapper;
import com.ecommerce.inventory_service.model.Inventory;
import com.ecommerce.inventory_service.repository.InventoryRepository;
import com.ecommerce.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@RefreshScope
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository repository;
    private final InventoryMapper mapper;

    @Value("${app.allow-backorders:false}")
    private boolean allowBackorders;

    @Override
    @Transactional(readOnly = true)
    public boolean isInStock(String sku, Integer quantity) {
        if (allowBackorders) {
            log.warn("Backorders mode is enabled: Authorising stock for SKU {}", sku);
            return true;
        }
        return repository.findBySku(sku)
                .map(e -> e.getQuantity() >= quantity)
                .orElse(false);
    }

    @Override
    @Transactional
    public InventoryResponseDTO createInventory(InventoryRequestDTO inventoryRequestDTO) {
        if (repository.existsBySku(inventoryRequestDTO.sku())) {
            throw new ResourceAlreadyExistsException("Inventory", "sku", inventoryRequestDTO.sku());
        }
        Inventory inventory = mapper.toInventory(inventoryRequestDTO);
        Inventory savedInventory = repository.save(inventory);
        log.info("Created inventory with SKU {}", savedInventory.getSku());

        return mapper.toInventoryResponseDTO(savedInventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getAllInventory() {
        return repository.findAll().stream().map(mapper::toInventoryResponseDTO).toList();
    }

    @Override
    @Transactional
    public InventoryResponseDTO updateInventory(String sku, InventoryRequestDTO inventoryRequestDTO) {
        Inventory inventory = repository.findBySku(sku).orElseThrow(
                () -> new ResourceNotFoundException("Inventory", "sku", sku)
        );
        mapper.updateInventoryFromRequest(inventoryRequestDTO, inventory);
        Inventory savedInventory = repository.save(inventory);
        log.info("Updated inventory with SKU {}", savedInventory.getId());

        return mapper.toInventoryResponseDTO(savedInventory);
    }

    @Override
    @Transactional
    public void deleteInventory(String sku) {
        if (!repository.existsBySku(sku)) {
            throw new ResourceNotFoundException("Inventory", "sku", sku);
        }
        repository.deleteBySku(sku);
        log.info("Deleted inventory with SKU {}", sku);
    }

    @Override
    @Transactional
    public void reduceStock(String sku, Integer quantity) {
        Inventory inventory = repository.findBySku(sku).orElseThrow(
                () -> new ResourceNotFoundException("Inventory", "sku", sku)
        );

        if (inventory.getQuantity() < quantity) {
            throw new ResourceNotAvailableException("Inventory", "sku", sku);
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
        repository.save(inventory);
    }
}
