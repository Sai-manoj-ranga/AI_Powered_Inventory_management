
package com.inventory.inventory_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventory.inventory_management.entity.Purchase;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {

    boolean existsByInvoiceNumber(String invoiceNumber);

    List<Purchase> findBySupplier_SupplierId(Integer supplierId);
}
