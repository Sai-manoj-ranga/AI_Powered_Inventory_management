
package com.inventory.inventory_management.service;

import java.util.List;

import com.inventory.inventory_management.dto.SupplierRequest;
import com.inventory.inventory_management.dto.SupplierResponse;

public interface SupplierService {

    // Get all active suppliers
    List<SupplierResponse> getAllSuppliers();

    // Get supplier by ID
    SupplierResponse getSupplierById(Integer id);

    // Add a new supplier
    SupplierResponse addSupplier(SupplierRequest request);

    // Update supplier details
    SupplierResponse updateSupplier(Integer id, SupplierRequest request);

    // Update supplier status
    SupplierResponse updateSupplierStatus(Integer id, Boolean status);

    // Delete supplier (soft delete)
    void deleteSupplier(Integer id);
}
