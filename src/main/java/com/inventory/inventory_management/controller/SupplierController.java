
package com.inventory.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inventory.inventory_management.dto.SupplierRequest;
import com.inventory.inventory_management.dto.SupplierResponse;
import com.inventory.inventory_management.dto.SupplierStatusRequest;
import com.inventory.inventory_management.service.SupplierService;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    // Get all active suppliers
    @GetMapping
    public ResponseEntity<List<SupplierResponse>> getAllSuppliers() {

        List<SupplierResponse> suppliers =
                supplierService.getAllSuppliers();

        return ResponseEntity.ok(suppliers);
    }

    // Get supplier by ID
    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> getSupplierById(
            @PathVariable Integer id) {

        SupplierResponse supplier =
                supplierService.getSupplierById(id);

        return ResponseEntity.ok(supplier);
    }

    // Add a new supplier
    @PostMapping
    public ResponseEntity<SupplierResponse> addSupplier(
            @RequestBody SupplierRequest request) {

        SupplierResponse savedSupplier =
                supplierService.addSupplier(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedSupplier);
    }

    // Update supplier details
    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponse> updateSupplier(
            @PathVariable Integer id,
            @RequestBody SupplierRequest request) {

        SupplierResponse updatedSupplier =
                supplierService.updateSupplier(id, request);

        return ResponseEntity.ok(updatedSupplier);
    }

    // Update supplier status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateSupplierStatus(
            @PathVariable Integer id,
            @RequestBody SupplierStatusRequest request) {

        if (request == null || request.getStatus() == null) {
            return ResponseEntity.badRequest()
                    .body("Supplier status cannot be empty");
        }

        SupplierResponse updatedSupplier =
                supplierService.updateSupplierStatus(
                        id, request.getStatus());

        return ResponseEntity.ok(updatedSupplier);
    }

    // Delete supplier (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSupplier(
            @PathVariable Integer id) {

        supplierService.deleteSupplier(id);

        return ResponseEntity.ok(
                "Supplier deactivated successfully");
    }
}
