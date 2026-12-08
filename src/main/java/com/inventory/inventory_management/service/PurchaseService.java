
package com.inventory.inventory_management.service;

import java.util.List;

import com.inventory.inventory_management.dto.PurchaseRequest;
import com.inventory.inventory_management.dto.PurchaseResponse;

public interface PurchaseService {

    List<PurchaseResponse> getAllPurchases();

    PurchaseResponse getPurchaseById(Integer id);

    PurchaseResponse createPurchase(PurchaseRequest request);

    List<PurchaseResponse> getPurchasesBySupplier(Integer supplierId);

    PurchaseResponse updatePurchaseStatus(Integer id, String purchaseStatus);
}
