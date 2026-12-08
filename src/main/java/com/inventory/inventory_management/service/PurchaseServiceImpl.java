
package com.inventory.inventory_management.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventory.inventory_management.dto.*;
import com.inventory.inventory_management.entity.*;
import com.inventory.inventory_management.repository.*;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public PurchaseServiceImpl(
            PurchaseRepository purchaseRepository,
            SupplierRepository supplierRepository,
            ProductRepository productRepository) {

        this.purchaseRepository = purchaseRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseResponse> getAllPurchases() {

        return purchaseRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseResponse getPurchaseById(Integer id) {

        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Purchase not found with ID: " + id));

        return convertToResponse(purchase);
    }

    @Override
    @Transactional
    public PurchaseResponse createPurchase(PurchaseRequest request) {

        if (request == null) {
            throw new RuntimeException("Purchase request cannot be empty");
        }

        if (request.getSupplierId() == null) {
            throw new RuntimeException("Supplier ID is required");
        }

        if (request.getInvoiceNumber() == null
                || request.getInvoiceNumber().isBlank()) {
            throw new RuntimeException("Invoice number is required");
        }

        String invoiceNumber = request.getInvoiceNumber().trim();

        if (invoiceNumber.length() > 50) {
            throw new RuntimeException("Invoice number cannot exceed 50 characters");
        }

        if (request.getPurchaseDate() == null) {
            throw new RuntimeException("Purchase date is required");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("At least one purchase item is required");
        }

        if (purchaseRepository.existsByInvoiceNumber(invoiceNumber)) {
            throw new RuntimeException("Invoice number already exists");
        }

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() ->
                        new RuntimeException("Supplier not found"));

        if (!Boolean.TRUE.equals(supplier.getStatus())) {
            throw new RuntimeException("Cannot create purchase for an inactive supplier");
        }

        Purchase purchase = new Purchase();
        purchase.setSupplier(supplier);
        purchase.setInvoiceNumber(invoiceNumber);
        purchase.setPurchaseDate(request.getPurchaseDate());
        purchase.setPurchaseStatus("PENDING");

        BigDecimal totalAmount = BigDecimal.ZERO;
        Set<Integer> productIds = new HashSet<>();

        for (PurchaseItemRequest itemRequest : request.getItems()) {

            if (itemRequest == null || itemRequest.getProductId() == null) {
                throw new RuntimeException("Product ID is required for every item");
            }

            if (itemRequest.getQuantity() == null
                    || itemRequest.getQuantity() <= 0) {
                throw new RuntimeException("Quantity must be greater than zero");
            }

            if (itemRequest.getUnitPrice() == null
                    || itemRequest.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Unit price cannot be negative");
            }

            if (!productIds.add(itemRequest.getProductId())) {
                throw new RuntimeException("Duplicate product in purchase items");
            }

            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() ->
                            new RuntimeException("Product not found with ID: "
                                    + itemRequest.getProductId()));

            if (!Boolean.TRUE.equals(product.getStatus())) {
                throw new RuntimeException("Cannot purchase an inactive product: "
                        + product.getProductName());
            }

            BigDecimal subtotal = itemRequest.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            totalAmount = totalAmount.add(subtotal);

            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setPurchase(purchase);
            purchaseItem.setProduct(product);
            purchaseItem.setQuantity(itemRequest.getQuantity());
            purchaseItem.setUnitPrice(itemRequest.getUnitPrice());

            // Do not set subtotal. MySQL generates it automatically.
            purchase.getItems().add(purchaseItem);
        }

        purchase.setTotalAmount(totalAmount);

        // PENDING purchase does not change product stock.
        Purchase savedPurchase = purchaseRepository.saveAndFlush(purchase);

        return convertToResponse(savedPurchase);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseResponse> getPurchasesBySupplier(Integer supplierId) {

        if (!supplierRepository.existsById(supplierId)) {
            throw new RuntimeException("Supplier not found with ID: " + supplierId);
        }

        return purchaseRepository.findBySupplier_SupplierId(supplierId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional
    public PurchaseResponse updatePurchaseStatus(
            Integer id, String purchaseStatus) {

        if (purchaseStatus == null || purchaseStatus.isBlank()) {
            throw new RuntimeException("Purchase status is required");
        }

        String newStatus = purchaseStatus.trim().toUpperCase();

        if (!newStatus.equals("COMPLETED")
                && !newStatus.equals("CANCELLED")) {
            throw new RuntimeException(
                    "Allowed status values are COMPLETED and CANCELLED");
        }

        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Purchase not found with ID: " + id));

        String currentStatus = purchase.getPurchaseStatus();

        if (currentStatus.equals(newStatus)) {
            throw new RuntimeException("Purchase already has status: " + newStatus);
        }

        if (currentStatus.equals("CANCELLED")) {
            throw new RuntimeException("A cancelled purchase cannot be changed");
        }

        if (currentStatus.equals("PENDING") && newStatus.equals("COMPLETED")) {

            // Add purchased quantities to product stock.
            for (PurchaseItem item : purchase.getItems()) {

                Product product = item.getProduct();

                int updatedStock = Math.addExact(
                        product.getCurrentStock(), item.getQuantity());

                product.setCurrentStock(updatedStock);
                productRepository.save(product);
            }

        } else if (currentStatus.equals("COMPLETED")
                && newStatus.equals("CANCELLED")) {

            // First validate every product to avoid partial stock reversal.
            for (PurchaseItem item : purchase.getItems()) {

                Product product = item.getProduct();

                if (product.getCurrentStock() < item.getQuantity()) {
                    throw new RuntimeException(
                            "Cannot cancel purchase. Insufficient stock for product: "
                                    + product.getProductName());
                }
            }

            // Reverse the stock added by this purchase.
            for (PurchaseItem item : purchase.getItems()) {

                Product product = item.getProduct();

                product.setCurrentStock(
                        product.getCurrentStock() - item.getQuantity());

                productRepository.save(product);
            }

        } else if (currentStatus.equals("PENDING")
                && newStatus.equals("CANCELLED")) {

            // No stock changes are required for a pending purchase.

        } else {
            throw new RuntimeException("Invalid purchase status transition");
        }

        purchase.setPurchaseStatus(newStatus);

        Purchase updatedPurchase = purchaseRepository.saveAndFlush(purchase);

        return convertToResponse(updatedPurchase);
    }

    private PurchaseResponse convertToResponse(Purchase purchase) {

        PurchaseResponse response = new PurchaseResponse();

        response.setPurchaseId(purchase.getPurchaseId());
        response.setSupplierId(purchase.getSupplier().getSupplierId());
        response.setSupplierName(purchase.getSupplier().getSupplierName());
        response.setInvoiceNumber(purchase.getInvoiceNumber());
        response.setPurchaseDate(purchase.getPurchaseDate());
        response.setTotalAmount(purchase.getTotalAmount());
        response.setPurchaseStatus(purchase.getPurchaseStatus());
        response.setCreatedAt(purchase.getCreatedAt());

        List<PurchaseItemResponse> itemResponses = new ArrayList<>();

        for (PurchaseItem item : purchase.getItems()) {

            PurchaseItemResponse itemResponse = new PurchaseItemResponse();

            Product product = item.getProduct();

            itemResponse.setPurchaseItemId(item.getPurchaseItemId());
            itemResponse.setProductId(product.getProductId());
            itemResponse.setProductName(product.getProductName());
            itemResponse.setSku(product.getSku());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setUnitPrice(item.getUnitPrice());

            // This matches the value generated and stored by MySQL.
            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            itemResponse.setSubtotal(subtotal);

            itemResponses.add(itemResponse);
        }

        response.setItems(itemResponses);

        return response;
    }
}
