
package com.inventory.inventory_management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.inventory.inventory_management.dto.*;
import com.inventory.inventory_management.service.PurchaseService;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping
    public ResponseEntity<List<PurchaseResponse>> getAllPurchases() {

        return ResponseEntity.ok(purchaseService.getAllPurchases());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseResponse> getPurchaseById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(purchaseService.getPurchaseById(id));
    }

    @PostMapping
    public ResponseEntity<PurchaseResponse> createPurchase(
            @RequestBody PurchaseRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseService.createPurchase(request));
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<PurchaseResponse>> getPurchasesBySupplier(
            @PathVariable Integer supplierId) {

        return ResponseEntity.ok(
                purchaseService.getPurchasesBySupplier(supplierId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PurchaseResponse> updatePurchaseStatus(
            @PathVariable Integer id,
            @RequestBody PurchaseStatusRequest request) {

        return ResponseEntity.ok(
                purchaseService.updatePurchaseStatus(
                        id, request.getPurchaseStatus()));
    }
}
